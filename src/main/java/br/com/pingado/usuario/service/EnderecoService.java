package br.com.pingado.usuario.service;

import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.usuario.dto.EnderecoRequisicao;
import br.com.pingado.usuario.dto.EnderecoResposta;
import br.com.pingado.usuario.entidade.Endereco;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.mapper.EnderecoMapper;
import br.com.pingado.usuario.repository.EnderecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Endereços de entrega do usuário logado.
 *
 * <p>Regras: o primeiro endereço vira principal automaticamente; só existe um principal por vez;
 * ao excluir o principal, o endereço mais antigo restante assume o posto. Limite de 10 endereços.</p>
 */
@Service
@RequiredArgsConstructor
public class EnderecoService {

    private static final int LIMITE_ENDERECOS = 10;

    private final EnderecoRepository enderecoRepository;
    private final EnderecoMapper enderecoMapper;

    @Transactional(readOnly = true)
    public List<EnderecoResposta> listar(Usuario logado) {
        return enderecoRepository.findByUsuarioIdOrderByPrincipalDescIdAsc(logado.getId())
                .stream().map(enderecoMapper::paraResposta).toList();
    }

    @Transactional
    public EnderecoResposta cadastrar(Usuario logado, EnderecoRequisicao req) {
        long quantidade = enderecoRepository.countByUsuarioId(logado.getId());
        if (quantidade >= LIMITE_ENDERECOS) {
            throw new RegraNegocioException("Você atingiu o limite de " + LIMITE_ENDERECOS + " endereços.");
        }
        Endereco endereco = new Endereco();
        endereco.setUsuario(logado);
        enderecoMapper.copiar(req, endereco);

        boolean principal = quantidade == 0 || req.principal();
        if (principal) {
            enderecoRepository.desmarcarPrincipais(logado.getId());
        }
        endereco.setPrincipal(principal);
        return enderecoMapper.paraResposta(enderecoRepository.save(endereco));
    }

    @Transactional
    public EnderecoResposta atualizar(Usuario logado, Long id, EnderecoRequisicao req) {
        Endereco endereco = buscarDoUsuario(logado, id);
        enderecoMapper.copiar(req, endereco);
        if (req.principal()) {
            enderecoRepository.desmarcarPrincipais(logado.getId());
            endereco.setPrincipal(true);
        }
        return enderecoMapper.paraResposta(enderecoRepository.save(endereco));
    }

    @Transactional
    public EnderecoResposta tornarPrincipal(Usuario logado, Long id) {
        Endereco endereco = buscarDoUsuario(logado, id);
        enderecoRepository.desmarcarPrincipais(logado.getId());
        endereco.setPrincipal(true);
        return enderecoMapper.paraResposta(enderecoRepository.save(endereco));
    }

    @Transactional
    public void excluir(Usuario logado, Long id) {
        Endereco endereco = buscarDoUsuario(logado, id);
        boolean eraPrincipal = endereco.isPrincipal();
        enderecoRepository.delete(endereco);
        enderecoRepository.flush();
        if (eraPrincipal) {
            enderecoRepository.findFirstByUsuarioIdOrderByIdAsc(logado.getId())
                    .ifPresent(proximo -> proximo.setPrincipal(true));
        }
    }

    /**
     * Busca um endereço garantindo que ele pertence ao usuário logado.
     * Se for de outra pessoa, responde 404 (e não 403) para não revelar que o id existe.
     */
    @Transactional(readOnly = true)
    public Endereco buscarDoUsuario(Usuario logado, Long id) {
        return enderecoRepository.findByIdAndUsuarioId(id, logado.getId())
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Endereço", id));
    }
}
