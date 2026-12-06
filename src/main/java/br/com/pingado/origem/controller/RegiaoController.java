package br.com.pingado.origem.controller;

import br.com.pingado.origem.dto.RegiaoResposta;
import br.com.pingado.origem.service.RegiaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Regiões produtoras (público).
 */
@RestController
@RequestMapping("/api/v1/regioes")
@RequiredArgsConstructor
@Tag(name = "Origem", description = "Regiões e fazendas produtoras")
public class RegiaoController {

    private final RegiaoService regiaoService;

    @GetMapping
    @Operation(summary = "Listar regiões produtoras")
    public List<RegiaoResposta> listar() {
        return regiaoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar região")
    public RegiaoResposta buscar(@PathVariable Long id) {
        return regiaoService.buscar(id);
    }
}
