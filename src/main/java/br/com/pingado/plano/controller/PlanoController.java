package br.com.pingado.plano.controller;

import br.com.pingado.plano.dto.PlanoRequisicao;
import br.com.pingado.plano.dto.PlanoResposta;
import br.com.pingado.plano.service.PlanoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Planos de assinatura: listagem pública e gestão pelo admin.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Assinatura", description = "Planos e assinaturas da curadoria")
public class PlanoController {

    private final PlanoService planoService;

    @GetMapping("/planos")
    @Operation(summary = "Listar planos disponíveis", description = "Público. Ordenados pela quantidade de pacotes.")
    public List<PlanoResposta> listar() {
        return planoService.listarAtivos();
    }

    @GetMapping("/admin/planos")
    @Operation(summary = "Admin — listar todos os planos", description = "Inclui os inativos.")
    public List<PlanoResposta> listarTodos() {
        return planoService.listarTodos();
    }

    @PostMapping("/admin/planos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Admin — criar plano")
    public PlanoResposta criar(@Valid @RequestBody PlanoRequisicao req) {
        return planoService.criar(req);
    }

    @PutMapping("/admin/planos/{id}")
    @Operation(summary = "Admin — editar ou desativar plano",
            description = "Para tirar um plano do ar, envie ativo=false. Quem já assina não é afetado.")
    public PlanoResposta atualizar(@PathVariable Long id, @Valid @RequestBody PlanoRequisicao req) {
        return planoService.atualizar(id, req);
    }
}
