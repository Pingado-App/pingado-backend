package br.com.pingado.autenticacao.service;

import br.com.pingado.autenticacao.dto.CadastroClienteRequisicao;
import br.com.pingado.autenticacao.dto.CadastroParceiroRequisicao;
import br.com.pingado.autenticacao.dto.LoginRequisicao;
import br.com.pingado.autenticacao.dto.RedefinirSenhaRequisicao;
import br.com.pingado.autenticacao.dto.TokenResposta;
import br.com.pingado.autenticacao.entidade.TokenRecuperacaoSenha;
import br.com.pingado.autenticacao.repository.TokenRecuperacaoSenhaRepository;
import br.com.pingado.compartilhado.excecao.ConflitoException;
import br.com.pingado.compartilhado.excecao.TokenInvalidoException;
import br.com.pingado.compartilhado.seguranca.JwtService;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.service.FazendaService;
import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.mapper.UsuarioMapper;
import br.com.pingado.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

/**
 * Cadastro, login, renovação de sessão e recuperação de senha.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int VALIDADE_RECUPERACAO_HORAS = 1;

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacaoSenhaRepository recuperacaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final FazendaService fazendaService;
    private final NotificacaoService notificacaoService;
    private final UsuarioMapper usuarioMapper;

    /**
     * Cadastra um cliente e já devolve os tokens (o usuário entra logado).
     *
     * @throws ConflitoException se o e-mail já estiver em uso
     */
    @Transactional
    public TokenResposta cadastrarCliente(CadastroClienteRequisicao req) {
        Usuario usuario = novoUsuario(req.nome(), req.email(), req.senha(), req.telefone(), Perfil.CLIENTE);
        notificacaoService.boasVindasCliente(usuario.getEmail(), usuario.getNome());
        return emitirTokens(usuario);
    }

    /**
     * Cadastra o responsável pela fazenda (perfil PARCEIRO) junto com a fazenda,
     * que nasce com parceria PENDENTE (RN01).
     */
    @Transactional
    public TokenResposta cadastrarParceiro(CadastroParceiroRequisicao req) {
        Usuario usuario = novoUsuario(req.nome(), req.email(), req.senha(), req.telefone(), Perfil.PARCEIRO);
        Fazenda fazenda = fazendaService.criarParaParceiro(usuario, req.fazenda());
        notificacaoService.boasVindasParceiro(usuario.getEmail(), usuario.getNome(), fazenda.getNome());
        return emitirTokens(usuario);
    }

    /**
     * Confere e-mail e senha pelo {@link AuthenticationManager} e devolve os tokens.
     * Senha errada vira 401; conta desativada vira 403 (tratados no handler global).
     */
    @Transactional
    public TokenResposta login(LoginRequisicao req) {
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizarEmail(req.email()), req.senha()));
        Usuario usuario = (Usuario) autenticacao.getPrincipal();
        return emitirTokens(usuario);
    }

    /** Troca um refresh token válido por um par novo (rotação). */
    @Transactional
    public TokenResposta renovar(String refreshToken) {
        Usuario usuario = refreshTokenService.consumir(refreshToken);
        return emitirTokens(usuario);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenService.revogar(refreshToken);
    }

    /**
     * Gera o link de redefinição e envia por e-mail.
     *
     * <p>Sempre termina "com sucesso", mesmo se o e-mail não existir: assim ninguém usa
     * este endpoint para descobrir quais e-mails têm conta no Pingado.</p>
     */
    @Transactional
    public void solicitarRecuperacao(String email) {
        usuarioRepository.findByEmailIgnoreCase(normalizarEmail(email))
                .filter(Usuario::isAtivo)
                .ifPresent(usuario -> {
                    recuperacaoRepository.invalidarAnteriores(usuario.getId());
                    TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
                    token.setUsuario(usuario);
                    token.setToken(UUID.randomUUID().toString().replace("-", ""));
                    token.setExpiraEm(LocalDateTime.now().plusHours(VALIDADE_RECUPERACAO_HORAS));
                    recuperacaoRepository.save(token);
                    notificacaoService.recuperacaoSenha(usuario.getEmail(), usuario.getNome(), token.getToken());
                });
    }

    /** Define a nova senha a partir do token do e-mail e encerra todas as sessões abertas. */
    @Transactional
    public void redefinirSenha(RedefinirSenhaRequisicao req) {
        TokenRecuperacaoSenha token = recuperacaoRepository.findByToken(req.token())
                .filter(TokenRecuperacaoSenha::isValido)
                .orElseThrow(() -> new TokenInvalidoException(
                        "Link de redefinição inválido ou expirado. Peça um novo link."));
        Usuario usuario = token.getUsuario();
        usuario.setSenha(passwordEncoder.encode(req.novaSenha()));
        token.setUsado(true);
        refreshTokenService.revogarTodos(usuario);
    }

    // ------------------------------------------------------------------ apoio

    private Usuario novoUsuario(String nome, String email, String senha, String telefone, Perfil perfil) {
        String emailNormalizado = normalizarEmail(email);
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ConflitoException("Já existe uma conta com este e-mail.");
        }
        Usuario usuario = new Usuario(nome.trim(), emailNormalizado, passwordEncoder.encode(senha),
                StringUtils.hasText(telefone) ? telefone : null, perfil);
        return usuarioRepository.save(usuario);
    }

    private TokenResposta emitirTokens(Usuario usuario) {
        String accessToken = jwtService.gerarToken(usuario);
        String refreshToken = refreshTokenService.criar(usuario).getToken();
        return new TokenResposta(accessToken, refreshToken, "Bearer",
                jwtService.getValidadeEmSegundos(), usuarioMapper.paraResposta(usuario));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
