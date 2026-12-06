package br.com.pingado.pedido.mapper;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.pagamento.dto.PagamentoResumo;
import br.com.pingado.pedido.dto.EnderecoEntregaResposta;
import br.com.pingado.pedido.dto.ItemPedidoResposta;
import br.com.pingado.pedido.dto.PedidoResposta;
import br.com.pingado.pedido.dto.PedidoResumo;
import br.com.pingado.pedido.entidade.EnderecoEntrega;
import br.com.pingado.pedido.entidade.ItemPedido;
import br.com.pingado.pedido.entidade.Pedido;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Conversões do domínio de pedido.
 */
@Component
public class PedidoMapper {

    public PedidoResposta paraResposta(Pedido p, PagamentoResumo pagamento) {
        return new PedidoResposta(p.getId(), p.getNumero(), p.getTipo(), p.getStatus(),
                p.getItens().stream().map(this::paraResposta).toList(), p.getQuantidadePacotes(),
                paraResposta(p.getEnderecoEntrega()), p.getSubtotal(), p.getPercentualDesconto(), p.getDesconto(),
                p.getFrete(), p.getTotal(), p.getCodigoRastreio(),
                p.getCuradoria() == null ? null : p.getCuradoria().getMesReferencia().toString(),
                p.getAssinatura() == null ? null : p.getAssinatura().getId(),
                p.getCliente().getNome(), p.getCriadoEm(), p.getPagoEm(), p.getEnviadoEm(), p.getEntregueEm(),
                p.getCanceladoEm(), p.getMotivoCancelamento(), pagamento);
    }

    public PedidoResumo paraResumo(Pedido p) {
        List<String> miniaturas = p.getItens().stream()
                .map(ItemPedido::getCafe)
                .map(Cafe::getFotos)
                .filter(fotos -> !fotos.isEmpty())
                .map(fotos -> fotos.getFirst())
                .limit(3)
                .toList();
        return new PedidoResumo(p.getId(), p.getNumero(), p.getTipo(), p.getStatus(), p.getQuantidadePacotes(),
                p.getTotal(), miniaturas, p.getCliente().getNome(), p.getCriadoEm());
    }

    private ItemPedidoResposta paraResposta(ItemPedido i) {
        Cafe cafe = i.getCafe();
        return new ItemPedidoResposta(cafe.getId(), cafe.getNome(), cafe.getSlug(),
                cafe.getFotos().isEmpty() ? null : cafe.getFotos().getFirst(),
                i.getMoagem(), i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal());
    }

    private EnderecoEntregaResposta paraResposta(EnderecoEntrega e) {
        String cep = e.getCep().substring(0, 5) + "-" + e.getCep().substring(5);
        return new EnderecoEntregaResposta(e.getDestinatario(), cep, e.getLogradouro(), e.getNumero(),
                e.getComplemento(), e.getBairro(), e.getCidade(), e.getUf());
    }
}
