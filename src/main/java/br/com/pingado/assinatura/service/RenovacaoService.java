package br.com.pingado.assinatura.service;

import br.com.pingado.assinatura.dto.ResultadoRenovacao;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.assinatura.repository.AssinaturaRepository;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.service.CuradoriaService;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * Renovação mensal das assinaturas (RN13 a RN17).
 *
 * <p>Roda todo dia 5 (pelo agendador) ou manualmente pelo admin. Para cada assinatura com renovação
 * vencida: segue em pausa, pula o mês, encerra (presente) ou gera o pedido com a curadoria do mês.</p>
 *
 * <p><b>RN17:</b> se não houver curadoria publicada para o mês, nada é gerado, as datas não andam e os
 * admins recebem um alerta. Depois de publicar, basta disparar a renovação de novo pelo painel.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RenovacaoService {

    private static final EnumSet<StatusAssinatura> RENOVAVEIS = EnumSet.of(StatusAssinatura.ATIVA, StatusAssinatura.PAUSADA);

    private final AssinaturaRepository assinaturaRepository;
    private final CuradoriaService curadoriaService;
    private final RenovacaoUnitariaService renovacaoUnitaria;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoService notificacaoService;

    /**
     * Processa todas as assinaturas com renovação até {@code data}.
     *
     * @param data dia de referência (normalmente hoje, dia 5)
     * @return resumo do que aconteceu
     */
    public ResultadoRenovacao processar(LocalDate data) {
        YearMonth mes = YearMonth.from(data);
        List<Long> ids = assinaturaRepository.idsParaRenovar(RENOVAVEIS, data);
        log.info("Renovação de {}: {} assinatura(s) para processar.", data, ids.size());

        Optional<Curadoria> curadoria = curadoriaService.publicadaDoMes(mes);
        if (curadoria.isEmpty()) {
            if (!ids.isEmpty()) {
                log.warn("Renovação parada: não há curadoria publicada para {}.", mes);
                usuarioRepository.findByPerfilAndAtivoTrue(Perfil.ADMIN).forEach(admin ->
                        notificacaoService.alertaSemCuradoria(admin.getEmail(), admin.getNome(), mes.toString(), ids.size()));
            }
            return new ResultadoRenovacao(data, mes.toString(), false, ids.size(), 0, 0, 0, 0, 0, 0);
        }

        int gerados = 0, puladas = 0, emPausa = 0, reativadas = 0, encerradas = 0, falhas = 0;
        Long curadoriaId = curadoria.get().getId();
        for (Long id : ids) {
            try {
                switch (renovacaoUnitaria.processar(id, curadoriaId)) {
                    case PEDIDO_GERADO -> gerados++;
                    case REATIVADA_E_PEDIDO_GERADO -> {
                        gerados++;
                        reativadas++;
                    }
                    case PULADA -> puladas++;
                    case EM_PAUSA -> emPausa++;
                    case ENCERRADA -> encerradas++;
                }
            } catch (RuntimeException e) {
                falhas++;
                log.error("Falha ao renovar a assinatura {}: {}", id, e.getMessage());
            }
        }
        ResultadoRenovacao resultado = new ResultadoRenovacao(data, mes.toString(), true, ids.size(),
                gerados, puladas, emPausa, reativadas, encerradas, falhas);
        log.info("Renovação concluída: {}", resultado);
        return resultado;
    }
}
