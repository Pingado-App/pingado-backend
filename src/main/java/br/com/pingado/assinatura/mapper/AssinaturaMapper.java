package br.com.pingado.assinatura.mapper;

import br.com.pingado.assinatura.dto.AssinaturaResposta;
import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.plano.service.PlanoService;
import br.com.pingado.usuario.mapper.EnderecoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Conversões do domínio de assinatura.
 */
@Component
@RequiredArgsConstructor
public class AssinaturaMapper {

    private final PlanoService planoService;
    private final EnderecoMapper enderecoMapper;
    private final Clock relogio;

    public AssinaturaResposta paraResposta(Assinatura a) {
        boolean podePular = a.getStatus() == StatusAssinatura.ATIVA
                && !a.isPularProximoMes()
                && LocalDate.now(relogio).isBefore(a.getProximaRenovacao());
        return new AssinaturaResposta(a.getId(), planoService.paraResposta(a.getPlano()), a.getMoagem(),
                enderecoMapper.paraResposta(a.getEndereco()), a.getStatus(), a.getOrigem(), a.getValorMensal(),
                a.getProximaRenovacao(), a.isPularProximoMes(), podePular, a.getPausadaAte(),
                a.getMesesRestantes(), a.getCriadaEm());
    }
}
