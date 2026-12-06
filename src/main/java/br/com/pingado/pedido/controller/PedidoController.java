package br.com.pingado.pedido.controller;

import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.pedido.dto.AtualizarStatusPedidoRequisicao;
import br.com.pingado.pedido.dto.PedidoResposta;
import br.com.pingado.pedido.dto.PedidoResumo;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.entidade.TipoPedido;
import br.com.pingado.pedido.service.PedidoService;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pedidos do cliente e operação dos pedidos pelo admin.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Pedidos e pagamentos")
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping("/pedidos/meus")
    @Operation(summary = "Meus pedidos", description = "Mais recentes primeiro.")
    public PaginaResposta<PedidoResumo> meus(@AuthenticationPrincipal Usuario cliente,
                                             @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return pedidoService.listarMeus(cliente, pageable);
    }

    @GetMapping("/pedidos/{id}")
    @Operation(summary = "Detalhar meu pedido")
    public PedidoResposta buscar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return pedidoService.buscarMeu(cliente, id);
    }

    @PatchMapping("/pedidos/{id}/cancelar")
    @Operation(summary = "Cancelar meu pedido", description = "Só enquanto aguarda pagamento.")
    public PedidoResposta cancelar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return pedidoService.cancelarMeu(cliente, id);
    }

    @GetMapping("/admin/pedidos")
    @Operation(summary = "Admin — listar pedidos", description = "Filtros opcionais por status e tipo.")
    public PaginaResposta<PedidoResumo> listar(
            @RequestParam(required = false) StatusPedido status,
            @RequestParam(required = false) TipoPedido tipo,
            @ParameterObject @PageableDefault(size = 20, sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listar(status, tipo, pageable);
    }

    @GetMapping("/admin/pedidos/{id}")
    @Operation(summary = "Admin — detalhar pedido")
    public PedidoResposta buscarAdmin(@PathVariable Long id) {
        return pedidoService.buscar(id);
    }

    @PatchMapping("/admin/pedidos/{id}/status")
    @Operation(summary = "Admin — avançar status do pedido",
            description = "PAGO → EM_PREPARACAO → ENVIADO (exige codigoRastreio) → ENTREGUE. "
                    + "CANCELADO até antes do envio (devolve o estoque).")
    public PedidoResposta atualizarStatus(@PathVariable Long id, @Valid @RequestBody AtualizarStatusPedidoRequisicao req) {
        return pedidoService.atualizarStatus(id, req);
    }
}
