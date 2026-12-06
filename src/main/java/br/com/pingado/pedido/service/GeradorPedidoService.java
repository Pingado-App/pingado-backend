package br.com.pingado.pedido.service;

import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.cafe.service.EstoqueService;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.Dinheiro;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.entidade.CuradoriaCafe;
import br.com.pingado.pedido.entidade.EnderecoEntrega;
import br.com.pingado.pedido.entidade.ItemPedido;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.entidade.TipoPedido;
import br.com.pingado.pedido.repository.PedidoRepository;
import br.com.pingado.usuario.entidade.Endereco;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Monta pedidos a partir de uma assinatura (curadoria do mês) ou de uma caixa montada pelo cliente.
 */
@Service
@RequiredArgsConstructor
public class GeradorPedidoService {

    private final PedidoRepository pedidoRepository;
    private final EstoqueService estoqueService;
    private final Clock relogio;

    /**
     * Uma linha da caixa já com o preço decidido.
     */
    public record LinhaPedido(Cafe cafe, Moagem moagem, int quantidade, BigDecimal precoUnitario) {
    }

    /**
     * Gera o pedido mensal de uma assinatura com os cafés da curadoria.
     *
     * <p><b>RN14:</b> percorre os cafés da curadoria na ordem do curador e, se o plano tiver mais
     * pacotes que cafés, volta para o primeiro. Cafés sem estoque (ou que saíram do catálogo) são pulados.</p>
     *
     * @param pago {@code true} para renovações e presentes (já cobrados): o pedido nasce PAGO e o
     *             estoque baixa na hora; {@code false} na adesão, que aguarda a simulação do pagamento
     * @throws RegraNegocioException se nenhum café da curadoria tiver estoque
     */
    @Transactional
    public Pedido gerarDeAssinatura(Assinatura assinatura, Curadoria curadoria, boolean pago) {
        int pacotes = assinatura.getPlano().getQuantidadePacotes();
        Map<Cafe, Integer> distribuicao = distribuir(curadoria, pacotes);

        Pedido pedido = novoPedido(assinatura.getCliente(), TipoPedido.ASSINATURA, assinatura.getEndereco());
        pedido.setAssinatura(assinatura);
        pedido.setCuradoria(curadoria);

        // O valor do mês é dividido igualmente entre os pacotes, para registrar o preço de cada item
        // e calcular a comissão dos cafés de parceiros.
        BigDecimal precoPorPacote = assinatura.getValorMensal()
                .divide(BigDecimal.valueOf(pacotes), 2, RoundingMode.HALF_UP);
        distribuicao.forEach((cafe, quantidade) ->
                pedido.adicionarItem(item(cafe, assinatura.getMoagem(), quantidade, precoPorPacote)));

        pedido.setSubtotal(assinatura.getValorMensal());
        pedido.setPercentualDesconto(Dinheiro.ZERO);
        pedido.setDesconto(Dinheiro.ZERO);
        pedido.setFrete(Dinheiro.ZERO); // RN18: assinatura não paga frete
        pedido.setTotal(assinatura.getValorMensal());

        if (pago) {
            confirmarPagamento(pedido);
        } else {
            pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        }
        return pedidoRepository.save(pedido);
    }

    /**
     * Gera o pedido de uma caixa montada pelo cliente (aguardando pagamento).
     */
    @Transactional
    public Pedido gerarDeCaixa(Usuario cliente, Endereco endereco, List<LinhaPedido> linhas,
                               BigDecimal percentualDesconto, BigDecimal frete) {
        Pedido pedido = novoPedido(cliente, TipoPedido.CAIXA, endereco);
        BigDecimal subtotal = Dinheiro.ZERO;
        for (LinhaPedido linha : linhas) {
            ItemPedido item = item(linha.cafe(), linha.moagem(), linha.quantidade(), linha.precoUnitario());
            pedido.adicionarItem(item);
            subtotal = subtotal.add(item.getSubtotal());
        }
        BigDecimal desconto = Dinheiro.percentual(subtotal, percentualDesconto);
        pedido.setSubtotal(subtotal);
        pedido.setPercentualDesconto(percentualDesconto);
        pedido.setDesconto(desconto);
        pedido.setFrete(frete);
        pedido.setTotal(subtotal.subtract(desconto).add(frete));
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        return pedidoRepository.save(pedido);
    }

    /**
     * Marca o pedido como pago e baixa o estoque (RN22).
     *
     * @throws RegraNegocioException se algum café não tiver mais estoque
     */
    public void confirmarPagamento(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            estoqueService.baixar(item.getCafe(), item.getQuantidade());
        }
        pedido.setStatus(StatusPedido.PAGO);
        pedido.setPagoEm(LocalDateTime.now(relogio));
    }

    // ------------------------------------------------------------------ apoio

    /** Distribui os pacotes entre os cafés da curadoria (RN14), respeitando o estoque. */
    Map<Cafe, Integer> distribuir(Curadoria curadoria, int pacotes) {
        List<Cafe> disponiveis = curadoria.getCafes().stream()
                .map(CuradoriaCafe::getCafe)
                .filter(Cafe::isVisivelNoCatalogo)
                .filter(c -> c.getEstoque() > 0)
                .toList();

        Map<Cafe, Integer> distribuicao = new LinkedHashMap<>();
        int indice = 0;
        int tentativasSemSucesso = 0;
        while (pacotes > 0 && !disponiveis.isEmpty() && tentativasSemSucesso < disponiveis.size()) {
            Cafe cafe = disponiveis.get(indice % disponiveis.size());
            int jaReservado = distribuicao.getOrDefault(cafe, 0);
            if (estoqueService.temDisponivel(cafe, jaReservado + 1)) {
                distribuicao.put(cafe, jaReservado + 1);
                pacotes--;
                tentativasSemSucesso = 0;
            } else {
                tentativasSemSucesso++;
            }
            indice++;
        }
        if (pacotes > 0) {
            throw new RegraNegocioException("Não há estoque suficiente dos cafés da curadoria "
                    + curadoria.getMesReferencia() + " para montar este pedido.");
        }
        return distribuicao;
    }

    private Pedido novoPedido(Usuario cliente, TipoPedido tipo, Endereco endereco) {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setTipo(tipo);
        pedido.setEnderecoEntrega(EnderecoEntrega.de(endereco, cliente.getNome()));
        return pedido;
    }

    /** Monta o item já com a divisão entre Pingado e parceiro (RN05). */
    private ItemPedido item(Cafe cafe, Moagem moagem, int quantidade, BigDecimal precoUnitario) {
        ItemPedido item = new ItemPedido();
        item.setCafe(cafe);
        item.setMoagem(moagem);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(Dinheiro.arredondar(precoUnitario));
        BigDecimal subtotal = Dinheiro.arredondar(precoUnitario.multiply(BigDecimal.valueOf(quantidade)));
        item.setSubtotal(subtotal);

        if (cafe.getTipo() == TipoCafe.PARCEIRO) {
            BigDecimal comissao = Dinheiro.percentual(subtotal, cafe.getFazenda().getPercentualComissao());
            item.setValorComissao(comissao);
            item.setValorParceiro(subtotal.subtract(comissao));
        } else {
            item.setValorComissao(Dinheiro.ZERO);
            item.setValorParceiro(Dinheiro.ZERO);
        }
        return item;
    }
}
