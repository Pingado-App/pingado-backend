package br.com.pingado.assinatura.service;

import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.assinatura.repository.AssinaturaRepository;
import br.com.pingado.curadoria.evento.CuradoriaPublicadaEvento;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * RN08: quando a curadoria é publicada, avisa por e-mail todos os assinantes ativos.
 *
 * <p>{@link TransactionalEventListener} com fase AFTER_COMMIT (padrão) só dispara depois que a
 * publicação foi gravada de verdade. Se a publicação falhar, ninguém recebe e-mail.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CuradoriaPublicadaListener {

    private static final int TAMANHO_TRECHO = 220;

    private final AssinaturaRepository assinaturaRepository;
    private final NotificacaoService notificacaoService;

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void avisarAssinantes(CuradoriaPublicadaEvento evento) {
        // Um cliente pode ter assinatura própria e de presente: manda um e-mail só.
        Map<Long, Usuario> destinatarios = new LinkedHashMap<>();
        for (Assinatura assinatura : assinaturaRepository.findByStatus(StatusAssinatura.ATIVA)) {
            destinatarios.putIfAbsent(assinatura.getCliente().getId(), assinatura.getCliente());
        }
        String mes = nomeDoMes(evento.mes());
        String trecho = evento.textoCurador().length() > TAMANHO_TRECHO
                ? evento.textoCurador().substring(0, TAMANHO_TRECHO).trim() + "…"
                : evento.textoCurador();
        destinatarios.values().forEach(cliente ->
                notificacaoService.curadoriaPublicada(cliente.getEmail(), cliente.getNome(), evento.tema(), mes, trecho));
        log.info("Curadoria {} publicada: {} assinante(s) avisado(s).", evento.mes(), destinatarios.size());
    }

    /** "2026-12" → "dezembro". */
    private String nomeDoMes(String mes) {
        return YearMonth.parse(mes).getMonth().getDisplayName(TextStyle.FULL, Locale.of("pt", "BR"));
    }
}
