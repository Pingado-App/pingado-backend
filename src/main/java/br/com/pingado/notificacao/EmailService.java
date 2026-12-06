package br.com.pingado.notificacao;

import br.com.pingado.compartilhado.config.PingadoProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Envio dos e-mails transacionais do Pingado.
 *
 * <ul>
 *     <li>Roda em segundo plano ({@link Async}): o cadastro não espera o SMTP responder.</li>
 *     <li>Com {@code PINGADO_EMAIL_HABILITADO=false} (padrão em dev), o e-mail só é registrado no log.
 *         Assim você desenvolve sem precisar configurar SMTP.</li>
 *     <li>Falha no envio nunca derruba a operação principal: apenas gera um aviso no log.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSender;
    private final EmailTemplateService templateService;
    private final PingadoProperties propriedades;

    /**
     * Envia um e-mail baseado em template.
     *
     * @param destinatario e-mail de destino
     * @param assunto      assunto do e-mail
     * @param template     nome do template em {@code resources/emails} (sem ".html")
     * @param variaveis    variáveis do template
     */
    @Async
    public void enviar(String destinatario, String assunto, String template, Map<String, String> variaveis) {
        try {
            String html = templateService.renderizar(template, variaveis);

            if (!propriedades.email().habilitado()) {
                log.info("[E-MAIL SIMULADO] para={} | assunto=\"{}\" | template={} | variaveis={}",
                        destinatario, assunto, template, variaveis);
                return;
            }

            JavaMailSender sender = mailSender.getIfAvailable();
            if (sender == null) {
                log.warn("Envio de e-mail habilitado, mas nenhum servidor SMTP foi configurado.");
                return;
            }

            MimeMessage mensagem = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, false, StandardCharsets.UTF_8.name());
            helper.setFrom(propriedades.email().remetente());
            helper.setTo(destinatario);
            helper.setSubject(assunto);
            helper.setText(html, true);
            sender.send(mensagem);
            log.info("E-mail \"{}\" enviado para {}", assunto, destinatario);
        } catch (MessagingException | RuntimeException e) { // RuntimeException inclui MailException
            log.warn("Falha ao enviar e-mail \"{}\" para {}: {}", assunto, destinatario, e.getMessage());
        }
    }
}
