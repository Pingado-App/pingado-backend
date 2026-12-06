package br.com.pingado.plano.service;

import br.com.pingado.compartilhado.excecao.ConflitoException;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.Dinheiro;
import br.com.pingado.plano.dto.PlanoRequisicao;
import br.com.pingado.plano.dto.PlanoResposta;
import br.com.pingado.plano.entidade.Plano;
import br.com.pingado.plano.repository.PlanoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Planos da Assinatura da Curadoria.
 *
 * <p>Plano não é excluído: é desativado. Assim, quem já assina não é afetado e o histórico
 * de pedidos continua apontando para o plano certo.</p>
 */
@Service
@RequiredArgsConstructor
public class PlanoService {

    private final PlanoRepository planoRepository;

    @Transactional(readOnly = true)
    public List<PlanoResposta> listarAtivos() {
        return planoRepository.findByAtivoTrueOrderByQuantidadePacotesAsc().stream().map(this::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public List<PlanoResposta> listarTodos() {
        return planoRepository.findAllByOrderByQuantidadePacotesAsc().stream().map(this::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public Plano buscarEntidade(Long id) {
        return planoRepository.findById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Plano", id));
    }

    /** Busca um plano que aceite novas assinaturas. */
    @Transactional(readOnly = true)
    public Plano buscarAtivo(Long id) {
        Plano plano = buscarEntidade(id);
        if (!plano.isAtivo()) {
            throw new RegraNegocioException("O plano \"" + plano.getNome() + "\" não está disponível para novas assinaturas.");
        }
        return plano;
    }

    @Transactional
    public PlanoResposta criar(PlanoRequisicao req) {
        if (planoRepository.existsByNomeIgnoreCase(req.nome().trim())) {
            throw new ConflitoException("Já existe um plano com esse nome.");
        }
        Plano plano = new Plano();
        copiar(req, plano);
        return paraResposta(planoRepository.save(plano));
    }

    @Transactional
    public PlanoResposta atualizar(Long id, PlanoRequisicao req) {
        Plano plano = buscarEntidade(id);
        if (planoRepository.existsByNomeIgnoreCaseAndIdNot(req.nome().trim(), id)) {
            throw new ConflitoException("Já existe um plano com esse nome.");
        }
        copiar(req, plano);
        return paraResposta(plano);
    }

    public PlanoResposta paraResposta(Plano p) {
        BigDecimal porPacote = p.getPrecoMensal().divide(BigDecimal.valueOf(p.getQuantidadePacotes()), 2, RoundingMode.HALF_UP);
        return new PlanoResposta(p.getId(), p.getNome(), p.getQuantidadePacotes(), p.getPrecoMensal(),
                porPacote, p.getDescricao(), p.isAtivo());
    }

    private void copiar(PlanoRequisicao req, Plano plano) {
        plano.setNome(req.nome().trim());
        plano.setQuantidadePacotes(req.quantidadePacotes());
        plano.setPrecoMensal(Dinheiro.arredondar(req.precoMensal()));
        plano.setDescricao(req.descricao());
        plano.setAtivo(req.ativo());
    }
}
