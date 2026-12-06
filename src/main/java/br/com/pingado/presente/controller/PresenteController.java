package br.com.pingado.presente.controller;

import br.com.pingado.assinatura.dto.AssinaturaResposta;
import br.com.pingado.presente.dto.PresentePublicoResposta;
import br.com.pingado.presente.dto.PresenteRequisicao;
import br.com.pingado.presente.dto.PresenteResposta;
import br.com.pingado.presente.dto.ResgatarPresenteRequisicao;
import br.com.pingado.presente.service.PresenteService;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Assinatura de presente: compra, página pública do código e resgate.
 */
@RestController
@RequestMapping("/api/v1/presentes")
@RequiredArgsConstructor
@Tag(name = "Presente", description = "Assinatura de presente de 3, 6 ou 12 meses")
public class PresenteController {

    private final PresenteService presenteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Comprar presente",
            description = "3, 6 ou 12 meses (12 meses com 10% de desconto). Simule o pagamento em pagamento.id; "
                    + "aprovado, quem ganha recebe o e-mail com o código.")
    public PresenteResposta comprar(@AuthenticationPrincipal Usuario comprador, @Valid @RequestBody PresenteRequisicao req) {
        return presenteService.comprar(comprador, req);
    }

    @GetMapping("/enviados")
    @Operation(summary = "Presentes que eu dei")
    public List<PresenteResposta> enviados(@AuthenticationPrincipal Usuario comprador) {
        return presenteService.listarEnviados(comprador);
    }

    @GetMapping("/resgate/{codigo}")
    @Operation(summary = "Ver presente pelo código (público)", description = "Página que abre pelo link do e-mail.")
    public PresentePublicoResposta verPresente(@PathVariable String codigo) {
        return presenteService.buscarPublico(codigo);
    }

    @PostMapping("/resgate/{codigo}")
    @Operation(summary = "Resgatar presente",
            description = "Exige login. Cria a assinatura de presente com o primeiro pedido já pago.")
    public AssinaturaResposta resgatar(@AuthenticationPrincipal Usuario usuario, @PathVariable String codigo,
                                       @Valid @RequestBody ResgatarPresenteRequisicao req) {
        return presenteService.resgatar(usuario, codigo, req);
    }
}
