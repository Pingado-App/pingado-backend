package br.com.pingado.notificacao;

import br.com.pingado.compartilhado.config.PingadoProperties;
import br.com.pingado.compartilhado.util.Dinheiro;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Fachada com um método por e-mail do sistema.
 *
 * <p>Os services de negócio chamam, por exemplo, {@code notificacaoService.boasVindasCliente(...)}
 * sem precisar saber o nome do template, o assunto ou quais variáveis ele usa.
 * Cada novo e-mail das próximas fases ganha um método aqui.</p>
 */
@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final EmailService emailService;
    private final PingadoProperties propriedades;

    public void boasVindasCliente(String email, String nome) {
        emailService.enviar(email, "Bem-vindo(a) ao Pingado ☕", "boas-vindas-cliente", Map.of(
                "nome", primeiroNome(nome),
                "linkSite", propriedades.frontUrl()));
    }

    public void boasVindasParceiro(String email, String nome, String nomeFazenda) {
        emailService.enviar(email, "Recebemos o cadastro da " + nomeFazenda, "boas-vindas-parceiro", Map.of(
                "nome", primeiroNome(nome),
                "nomeFazenda", nomeFazenda));
    }

    public void parceriaAprovada(String email, String nome, String nomeFazenda) {
        emailService.enviar(email, "Parceria aprovada: bem-vindos ao Pingado!", "parceria-aprovada", Map.of(
                "nome", primeiroNome(nome),
                "nomeFazenda", nomeFazenda,
                "linkPainel", propriedades.frontUrl() + "/parceiro"));
    }

    public void recuperacaoSenha(String email, String nome, String token) {
        emailService.enviar(email, "Redefinição de senha — Pingado", "recuperacao-senha", Map.of(
                "nome", primeiroNome(nome),
                "linkRedefinicao", propriedades.frontUrl() + "/redefinir-senha?token=" + token));
    }

    public void cafeAprovado(String email, String nome, String nomeCafe, String slug) {
        emailService.enviar(email, "Seu café foi aprovado: " + nomeCafe, "cafe-aprovado", Map.of(
                "nome", primeiroNome(nome),
                "nomeCafe", nomeCafe,
                "linkCafe", propriedades.frontUrl() + "/cafes/" + slug));
    }

    public void cafeReprovado(String email, String nome, String nomeCafe, String motivo) {
        emailService.enviar(email, "Seu café precisa de ajustes: " + nomeCafe, "cafe-reprovado", Map.of(
                "nome", primeiroNome(nome),
                "nomeCafe", nomeCafe,
                "motivo", motivo,
                "linkPainel", propriedades.frontUrl() + "/parceiro/cafes"));
    }

    // ------------------------------------------------------------------ fase 3: assinatura e pedidos

    public void curadoriaPublicada(String email, String nome, String tema, String mes, String textoCurto) {
        emailService.enviar(email, "A curadoria de " + mes + " chegou: " + tema, "curadoria-publicada", Map.of(
                "nome", primeiroNome(nome),
                "tema", tema,
                "mes", mes,
                "texto", textoCurto,
                "linkCuradoria", propriedades.frontUrl() + "/curadoria"));
    }

    public void pedidoConfirmado(String email, String nome, String numero, BigDecimal total, int pacotes) {
        emailService.enviar(email, "Pedido " + numero + " confirmado ☕", "pedido-confirmado", Map.of(
                "nome", primeiroNome(nome),
                "numero", numero,
                "total", Dinheiro.formatar(total),
                "pacotes", String.valueOf(pacotes),
                "linkPedidos", propriedades.frontUrl() + "/conta/pedidos"));
    }

    public void pedidoEnviado(String email, String nome, String numero, String codigoRastreio) {
        emailService.enviar(email, "Seu café está a caminho! Pedido " + numero, "pedido-enviado", Map.of(
                "nome", primeiroNome(nome),
                "numero", numero,
                "codigoRastreio", codigoRastreio,
                "linkPedidos", propriedades.frontUrl() + "/conta/pedidos"));
    }

    public void pedidoEntregue(String email, String nome, String numero) {
        emailService.enviar(email, "Chegou! Como foi o café do pedido " + numero + "?", "pedido-entregue", Map.of(
                "nome", primeiroNome(nome),
                "numero", numero,
                "linkPedidos", propriedades.frontUrl() + "/conta/pedidos"));
    }

    public void alertaSemCuradoria(String email, String nome, String mes, int assinaturas) {
        emailService.enviar(email, "⚠ Renovação parada: não há curadoria publicada para " + mes, "alerta-sem-curadoria",
                Map.of(
                        "nome", primeiroNome(nome),
                        "mes", mes,
                        "assinaturas", String.valueOf(assinaturas),
                        "linkAdmin", propriedades.frontUrl() + "/admin/curadoria"));
    }

    // ------------------------------------------------------------------ fase 3: presente

    public void presenteRecebido(String emailPresenteado, String nomePresenteado, String nomeComprador,
                                 String mensagem, String plano, int meses, String codigo, String validade) {
        emailService.enviar(emailPresenteado, primeiroNome(nomeComprador) + " te deu um presente: café especial todo mês 🎁",
                "presente-recebido", Map.of(
                        "nomePresenteado", primeiroNome(nomePresenteado),
                        "nomeComprador", primeiroNome(nomeComprador),
                        "mensagem", mensagem == null || mensagem.isBlank() ? "Aproveite cada xícara!" : mensagem,
                        "plano", plano,
                        "meses", String.valueOf(meses),
                        "codigo", codigo,
                        "validade", validade,
                        "linkResgate", propriedades.frontUrl() + "/presente/" + codigo));
    }

    public void presenteResgatado(String emailComprador, String nomeComprador, String nomePresenteado) {
        emailService.enviar(emailComprador, "Seu presente foi resgatado 🎉", "presente-resgatado", Map.of(
                "nomeComprador", primeiroNome(nomeComprador),
                "nomePresenteado", primeiroNome(nomePresenteado)));
    }

    public void presenteAcabando(String email, String nome) {
        emailService.enviar(email, "Sua assinatura de presente está chegando ao fim", "presente-acabando", Map.of(
                "nome", primeiroNome(nome),
                "linkPlanos", propriedades.frontUrl() + "/assinatura"));
    }

    private String primeiroNome(String nomeCompleto) {
        return nomeCompleto.trim().split("\\s+")[0];
    }
}
