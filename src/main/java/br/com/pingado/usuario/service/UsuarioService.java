package br.com.pingado.usuario.service;

import br.com.pingado.autenticacao.service.RefreshTokenService;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.usuario.dto.AlterarSenhaRequisicao;
import br.com.pingado.usuario.dto.AtualizarUsuarioRequisicao;
import br.com.pingado.usuario.dto.UsuarioResposta;
import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.mapper.UsuarioMapper;
import br.com.pingado.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Regras de negócio da conta do usuário: perfil, senha e gestão pelo admin.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    /**
     * Busca um usuário pelo id ou lança 404.
     */
    @Transactional(readOnly = true)
    public Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Usuário", id));
    }

    /**
     * Devolve os dados do usuário logado (sempre lidos do banco, para refletir alterações recentes).
     */
    @Transactional(readOnly = true)
    public UsuarioResposta meusDados(Usuario logado) {
        return usuarioMapper.paraResposta(buscarEntidade(logado.getId()));
    }

    /**
     * Atualiza nome e telefone do usuário logado.
     */
    @Transactional
    public UsuarioResposta atualizarMeusDados(Usuario logado, AtualizarUsuarioRequisicao req) {
        Usuario usuario = buscarEntidade(logado.getId());
        usuario.setNome(req.nome().trim());
        usuario.setTelefone(StringUtils.hasText(req.telefone()) ? req.telefone() : null);
        return usuarioMapper.paraResposta(usuario);
    }

    /**
     * Troca a senha conferindo a senha atual. Por segurança, encerra todas as sessões
     * (revoga os refresh tokens), obrigando novo login nos outros dispositivos.
     */
    @Transactional
    public void alterarSenha(Usuario logado, AlterarSenhaRequisicao req) {
        Usuario usuario = buscarEntidade(logado.getId());
        if (!passwordEncoder.matches(req.senhaAtual(), usuario.getSenha())) {
            throw new RegraNegocioException("A senha atual está incorreta.");
        }
        if (passwordEncoder.matches(req.novaSenha(), usuario.getSenha())) {
            throw new RegraNegocioException("A nova senha deve ser diferente da atual.");
        }
        usuario.setSenha(passwordEncoder.encode(req.novaSenha()));
        refreshTokenService.revogarTodos(usuario);
    }

    /**
     * Lista usuários para o painel do admin.
     *
     * @param perfil filtro opcional por perfil
     * @param busca  filtro opcional por nome/e-mail
     */
    @Transactional(readOnly = true)
    public PaginaResposta<UsuarioResposta> listar(Perfil perfil, String busca, Pageable pageable) {
        String termo = StringUtils.hasText(busca) ? busca.trim() : null;
        return PaginaResposta.de(usuarioRepository.buscar(perfil, termo, pageable), usuarioMapper::paraResposta);
    }

    /**
     * Ativa ou desativa uma conta. Conta desativada não consegue mais fazer login
     * e perde as sessões abertas. O admin não pode desativar a si mesmo.
     */
    @Transactional
    public UsuarioResposta alterarStatus(Long id, boolean ativo, Usuario admin) {
        if (id.equals(admin.getId()) && !ativo) {
            throw new RegraNegocioException("Você não pode desativar a sua própria conta.");
        }
        Usuario usuario = buscarEntidade(id);
        usuario.setAtivo(ativo);
        if (!ativo) {
            refreshTokenService.revogarTodos(usuario);
        }
        return usuarioMapper.paraResposta(usuario);
    }
}
