package br.com.pingado.cafe.service;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import org.springframework.stereotype.Service;

/**
 * Movimentação de estoque de pacotes.
 *
 * <p>Regra (RN22): o estoque só baixa quando o pagamento é aprovado. Se um pedido pago for
 * cancelado antes do envio, os pacotes voltam para o estoque.</p>
 */
@Service
public class EstoqueService {

    /**
     * Retira pacotes do estoque.
     *
     * @throws RegraNegocioException se não houver pacotes suficientes
     */
    public void baixar(Cafe cafe, int quantidade) {
        if (cafe.getEstoque() < quantidade) {
            throw new RegraNegocioException("Estoque insuficiente para \"" + cafe.getNome() + "\" (disponível: "
                    + cafe.getEstoque() + ", pedido: " + quantidade + ").");
        }
        cafe.setEstoque(cafe.getEstoque() - quantidade);
    }

    /** Devolve pacotes ao estoque (cancelamento de pedido já pago). */
    public void devolver(Cafe cafe, int quantidade) {
        cafe.setEstoque(cafe.getEstoque() + quantidade);
    }

    /** Indica se há pacotes suficientes, sem alterar nada. */
    public boolean temDisponivel(Cafe cafe, int quantidade) {
        return cafe.getEstoque() >= quantidade;
    }
}
