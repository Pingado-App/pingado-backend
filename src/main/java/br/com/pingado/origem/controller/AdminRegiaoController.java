package br.com.pingado.origem.controller;

import br.com.pingado.origem.dto.RegiaoRequisicao;
import br.com.pingado.origem.dto.RegiaoResposta;
import br.com.pingado.origem.service.RegiaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cadastro de regiões (admin). A listagem é a mesma do endpoint público.
 */
@RestController
@RequestMapping("/api/v1/admin/regioes")
@RequiredArgsConstructor
@Tag(name = "Admin — Origem")
public class AdminRegiaoController {

    private final RegiaoService regiaoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar região")
    public RegiaoResposta criar(@Valid @RequestBody RegiaoRequisicao req) {
        return regiaoService.criar(req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar região")
    public RegiaoResposta atualizar(@PathVariable Long id, @Valid @RequestBody RegiaoRequisicao req) {
        return regiaoService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir região", description = "Só é possível se nenhuma fazenda estiver nela.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        regiaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
