package br.com.pingado.cafe.service;

import br.com.pingado.cafe.dto.NotaSensorialRequisicao;
import br.com.pingado.cafe.dto.NotaSensorialResposta;
import br.com.pingado.cafe.entidade.NotaSensorial;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.repository.NotaSensorialRepository;
import br.com.pingado.compartilhado.excecao.ConflitoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Notas sensoriais (tags de sabor) disponíveis para os cafés.
 */
@Service
@RequiredArgsConstructor
public class NotaSensorialService {

    private final NotaSensorialRepository repository;
    private final CafeMapper cafeMapper;

    @Transactional(readOnly = true)
    public List<NotaSensorialResposta> listar() {
        return repository.findAllByOrderByCategoriaAscNomeAsc().stream().map(cafeMapper::paraResposta).toList();
    }

    @Transactional
    public NotaSensorialResposta criar(NotaSensorialRequisicao req) {
        String nome = req.nome().trim().toLowerCase();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new ConflitoException("A nota \"" + nome + "\" já existe.");
        }
        NotaSensorial nota = new NotaSensorial();
        nota.setNome(nome);
        nota.setCategoria(req.categoria());
        return cafeMapper.paraResposta(repository.save(nota));
    }

    /**
     * Busca as notas pelos ids, garantindo que todas existem.
     *
     * @throws RegraNegocioException se algum id não existir
     */
    @Transactional(readOnly = true)
    public List<NotaSensorial> buscarTodas(List<Long> ids) {
        Set<Long> unicos = new HashSet<>(ids);
        List<NotaSensorial> notas = repository.findAllById(unicos);
        if (notas.size() != unicos.size()) {
            throw new RegraNegocioException("Uma ou mais notas sensoriais informadas não existem.");
        }
        return notas;
    }
}
