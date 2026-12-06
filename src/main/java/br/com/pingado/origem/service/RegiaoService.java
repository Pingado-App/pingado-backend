package br.com.pingado.origem.service;

import br.com.pingado.compartilhado.excecao.ConflitoException;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.origem.dto.RegiaoRequisicao;
import br.com.pingado.origem.dto.RegiaoResposta;
import br.com.pingado.origem.entidade.Regiao;
import br.com.pingado.origem.mapper.OrigemMapper;
import br.com.pingado.origem.repository.FazendaRepository;
import br.com.pingado.origem.repository.RegiaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras das regiões produtoras: nome único e exclusão só quando não há fazendas vinculadas.
 */
@Service
@RequiredArgsConstructor
public class RegiaoService {

    private final RegiaoRepository regiaoRepository;
    private final FazendaRepository fazendaRepository;
    private final OrigemMapper mapper;

    @Transactional(readOnly = true)
    public List<RegiaoResposta> listar() {
        return regiaoRepository.findAllByOrderByNomeAsc().stream().map(mapper::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public RegiaoResposta buscar(Long id) {
        return mapper.paraResposta(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Regiao buscarEntidade(Long id) {
        return regiaoRepository.findById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Região", id));
    }

    @Transactional
    public RegiaoResposta criar(RegiaoRequisicao req) {
        if (regiaoRepository.existsByNomeIgnoreCase(req.nome().trim())) {
            throw new ConflitoException("Já existe uma região com o nome \"" + req.nome().trim() + "\".");
        }
        Regiao regiao = new Regiao();
        mapper.copiar(req, regiao);
        return mapper.paraResposta(regiaoRepository.save(regiao));
    }

    @Transactional
    public RegiaoResposta atualizar(Long id, RegiaoRequisicao req) {
        Regiao regiao = buscarEntidade(id);
        if (regiaoRepository.existsByNomeIgnoreCaseAndIdNot(req.nome().trim(), id)) {
            throw new ConflitoException("Já existe uma região com o nome \"" + req.nome().trim() + "\".");
        }
        mapper.copiar(req, regiao);
        return mapper.paraResposta(regiao);
    }

    @Transactional
    public void excluir(Long id) {
        Regiao regiao = buscarEntidade(id);
        if (fazendaRepository.existsByRegiaoId(id)) {
            throw new ConflitoException("Não é possível excluir: existem fazendas cadastradas nesta região.");
        }
        regiaoRepository.delete(regiao);
    }
}
