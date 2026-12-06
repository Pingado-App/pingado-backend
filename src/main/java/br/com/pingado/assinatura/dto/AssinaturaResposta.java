package br.com.pingado.assinatura.dto;

import br.com.pingado.assinatura.entidade.OrigemAssinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.plano.dto.PlanoResposta;
import br.com.pingado.usuario.dto.EnderecoResposta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Assinatura devolvida pela API.
 *
 * @param podePularMes   {@code true} se ainda dá para pular a próxima entrega (até o dia 4)
 * @param mesesRestantes só em assinaturas de presente
 */
public record AssinaturaResposta(
        Long id,
        PlanoResposta plano,
        Moagem moagem,
        EnderecoResposta endereco,
        StatusAssinatura status,
        OrigemAssinatura origem,
        BigDecimal valorMensal,
        LocalDate proximaRenovacao,
        boolean pularProximoMes,
        boolean podePularMes,
        LocalDate pausadaAte,
        Integer mesesRestantes,
        LocalDateTime criadaEm
) {
}
