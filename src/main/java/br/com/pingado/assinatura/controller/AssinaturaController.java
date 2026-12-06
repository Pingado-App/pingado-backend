package br.com.pingado.assinatura.controller;

import br.com.pingado.assinatura.dto.AlterarAssinaturaRequisicao;
import br.com.pingado.assinatura.dto.AssinarRequisicao;
import br.com.pingado.assinatura.dto.AssinaturaCriadaResposta;
import br.com.pingado.assinatura.dto.AssinaturaResposta;
import br.com.pingado.assinatura.dto.PausarAssinaturaRequisicao;
import br.com.pingado.assinatura.dto.ResultadoRenovacao;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.assinatura.service.AssinaturaService;
import br.com.pingado.assinatura.service.RenovacaoService;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Assinatura da Curadoria (cliente) e renovação (admin).
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Assinatura", description = "Planos e assinaturas da curadoria")
public class AssinaturaController {

    private final AssinaturaService assinaturaService;
    private final RenovacaoService renovacaoService;
    private final Clock relogio;

    @PostMapping("/assinaturas")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Assinar a curadoria",
            description = "Cria a assinatura e o 1º pedido (curadoria vigente). Simule o pagamento em "
                    + "primeiroPedido.pagamento.id para ativar.")
    public AssinaturaCriadaResposta assinar(@AuthenticationPrincipal Usuario cliente,
                                            @Valid @RequestBody AssinarRequisicao req) {
        return assinaturaService.assinar(cliente, req);
    }

    @GetMapping("/assinaturas/minhas")
    @Operation(summary = "Minhas assinaturas", description = "Inclui assinaturas recebidas de presente.")
    public List<AssinaturaResposta> minhas(@AuthenticationPrincipal Usuario cliente) {
        return assinaturaService.listarMinhas(cliente);
    }

    @GetMapping("/assinaturas/{id}")
    @Operation(summary = "Detalhar assinatura")
    public AssinaturaResposta buscar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return assinaturaService.buscarMinha(cliente, id);
    }

    @PutMapping("/assinaturas/{id}")
    @Operation(summary = "Alterar plano, moagem ou endereço", description = "Vale a partir da próxima renovação.")
    public AssinaturaResposta alterar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id,
                                      @RequestBody AlterarAssinaturaRequisicao req) {
        return assinaturaService.alterar(cliente, id, req);
    }

    @PatchMapping("/assinaturas/{id}/pular-mes")
    @Operation(summary = "Pular o próximo mês", description = "Permitido até o dia 4 (véspera da renovação).")
    public AssinaturaResposta pularMes(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return assinaturaService.pularProximoMes(cliente, id);
    }

    @PatchMapping("/assinaturas/{id}/desfazer-pulo")
    @Operation(summary = "Desfazer o pulo do mês")
    public AssinaturaResposta desfazerPulo(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return assinaturaService.desfazerPulo(cliente, id);
    }

    @PatchMapping("/assinaturas/{id}/pausar")
    @Operation(summary = "Pausar assinatura", description = "De 1 a 3 meses; volta sozinha.")
    public AssinaturaResposta pausar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id,
                                     @Valid @RequestBody PausarAssinaturaRequisicao req) {
        return assinaturaService.pausar(cliente, id, req.meses());
    }

    @PatchMapping("/assinaturas/{id}/reativar")
    @Operation(summary = "Reativar assinatura pausada")
    public AssinaturaResposta reativar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return assinaturaService.reativar(cliente, id);
    }

    @PatchMapping("/assinaturas/{id}/cancelar")
    @Operation(summary = "Cancelar assinatura", description = "Vale a partir do próximo ciclo.")
    public AssinaturaResposta cancelar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long id) {
        return assinaturaService.cancelar(cliente, id);
    }

    // ------------------------------------------------------------------ admin

    @GetMapping("/admin/assinaturas")
    @Operation(summary = "Admin — listar assinaturas", description = "Filtro opcional por status.")
    public PaginaResposta<AssinaturaResposta> listar(@RequestParam(required = false) StatusAssinatura status,
                                                     @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return assinaturaService.listarAdmin(status, pageable);
    }

    @PostMapping("/admin/assinaturas/renovacao")
    @Operation(summary = "Admin — disparar renovação",
            description = "Roda a renovação do dia 5 manualmente (ex.: depois de publicar uma curadoria atrasada, "
                    + "ou para testar). Data opcional no formato AAAA-MM-DD; padrão = hoje.")
    public ResultadoRenovacao renovar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return renovacaoService.processar(data != null ? data : LocalDate.now(relogio));
    }
}
