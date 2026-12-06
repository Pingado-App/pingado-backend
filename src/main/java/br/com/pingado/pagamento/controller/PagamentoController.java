package br.com.pingado.pagamento.controller;

import br.com.pingado.pagamento.dto.PagamentoResposta;
import br.com.pingado.pagamento.dto.SimularPagamentoRequisicao;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pagamentos do cliente logado (simulados).
 */
@RestController
@RequestMapping("/api/v1/pagamentos")
@RequiredArgsConstructor
@Tag(name = "Pedidos e pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @GetMapping("/{id}")
    @Operation(summary = "Consultar pagamento")
    public PagamentoResposta buscar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return pagamentoService.buscarDoCliente(cliente, id);
    }

    @PostMapping("/{id}/simular")
    @Operation(summary = "Simular retorno do pagamento",
            description = "APROVADO confirma o pedido/presente (e baixa o estoque); RECUSADO cancela. "
                    + "Imita a resposta de um gateway de Pix ou cartão.")
    public PagamentoResposta simular(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id,
                                     @Valid @RequestBody SimularPagamentoRequisicao req) {
        return pagamentoService.simular(cliente, id, req.resultado());
    }
}
