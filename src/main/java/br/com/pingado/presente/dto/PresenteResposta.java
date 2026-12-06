package br.com.pingado.presente.dto;

import br.com.pingado.pagamento.dto.PagamentoResumo;
import br.com.pingado.plano.dto.PlanoResposta;
import br.com.pingado.presente.entidade.StatusPresente;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Presente na visão de quem comprou.
 *
 * @param valorSemDesconto preço cheio (plano × meses), para mostrar a economia no de 12 meses
 * @param pagamento        use {@code pagamento.id} para simular o pagamento
 */
public record PresenteResposta(
        Long id,
        String codigo,
        PlanoResposta plano,
        Integer meses,
        BigDecimal valorSemDesconto,
        BigDecimal valor,
        String nomePresenteado,
        String emailPresenteado,
        String mensagem,
        StatusPresente status,
        LocalDate validadeResgate,
        LocalDateTime resgatadoEm,
        LocalDateTime criadoEm,
        PagamentoResumo pagamento
) {
}
