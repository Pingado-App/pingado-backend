package br.com.pingado.avaliacao.service;

import br.com.pingado.avaliacao.dto.AvaliacaoResposta;
import br.com.pingado.avaliacao.dto.AvaliarCafeRequisicao;
import br.com.pingado.avaliacao.dto.CaixaParaAvaliarResposta;
import br.com.pingado.avaliacao.dto.ItemParaAvaliarResposta;
import br.com.pingado.avaliacao.entidade.AvaliacaoCafe;
import br.com.pingado.avaliacao.repository.AvaliacaoCafeRepository;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.pedido.entidade.ItemPedido;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.repository.PedidoRepository;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Regras das avaliações de café.
 * <ul>
 *     <li>Só dá para avaliar cafés de uma caixa já ENTREGUE, e só cafés que vieram nela;</li>
 *     <li>Uma avaliação por café em cada pedido: avaliar de novo atualiza a nota.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AvaliacaoService {

    private final PedidoRepository pedidoRepository;
    private final AvaliacaoCafeRepository avaliacaoRepository;
    private final CafeMapper cafeMapper;

    /** Última caixa entregue, com os cafés agrupados (2 pacotes do mesmo café = 1 item). */
    @Transactional(readOnly = true)
    public CaixaParaAvaliarResposta ultimaCaixaEntregue(Usuario cliente) {
        Pedido pedido = pedidoRepository
                .findFirstByClienteIdAndStatusOrderByEntregueEmDesc(cliente.getId(), StatusPedido.ENTREGUE)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Você ainda não recebeu nenhuma caixa."));

        Map<Long, Integer> notas = avaliacaoRepository.findByClienteIdAndPedidoId(cliente.getId(), pedido.getId())
                .stream()
                .collect(Collectors.toMap(a -> a.getCafe().getId(), AvaliacaoCafe::getNota));

        // Agrupa por café mantendo a ordem dos itens do pedido
        Map<Long, Cafe> cafes = new LinkedHashMap<>();
        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (ItemPedido item : pedido.getItens()) {
            Cafe cafe = item.getCafe();
            cafes.putIfAbsent(cafe.getId(), cafe);
            quantidades.merge(cafe.getId(), item.getQuantidade(), Integer::sum);
        }

        List<ItemParaAvaliarResposta> itens = cafes.values().stream()
                .map(cafe -> new ItemParaAvaliarResposta(
                        cafeMapper.paraResumo(cafe), quantidades.get(cafe.getId()), notas.get(cafe.getId())))
                .toList();

        int totalPacotes = quantidades.values().stream().mapToInt(Integer::intValue).sum();

        return new CaixaParaAvaliarResposta(pedido.getId(), pedido.getNumero(), pedido.getEntregueEm(),
                totalPacotes, itens);
    }

    /** Cria ou atualiza a nota de um café de uma caixa entregue. */
    @Transactional
    public AvaliacaoResposta avaliar(Usuario cliente, AvaliarCafeRequisicao req) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(req.pedidoId(), cliente.getId())
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Pedido", req.pedidoId()));

        if (pedido.getStatus() != StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Você poderá avaliar os cafés quando a caixa chegar.");
        }

        Cafe cafe = pedido.getItens().stream()
                .map(ItemPedido::getCafe)
                .filter(c -> c.getId().equals(req.cafeId()))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Esse café não veio nesta caixa."));

        AvaliacaoCafe avaliacao = avaliacaoRepository
                .findByClienteIdAndCafeIdAndPedidoId(cliente.getId(), cafe.getId(), pedido.getId())
                .orElseGet(() -> new AvaliacaoCafe(cliente, cafe, pedido));

        avaliacao.setNota(req.nota());
        avaliacao.setComentario(StringUtils.hasText(req.comentario()) ? req.comentario().trim() : null);
        AvaliacaoCafe salva = avaliacaoRepository.save(avaliacao);

        return new AvaliacaoResposta(salva.getId(), pedido.getId(), cafe.getId(), salva.getNota(),
                salva.getComentario());
    }
}
