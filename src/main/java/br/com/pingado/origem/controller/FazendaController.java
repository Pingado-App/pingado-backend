package br.com.pingado.origem.controller;

import br.com.pingado.cafe.service.CafeConsultaService;
import br.com.pingado.origem.dto.FazendaDetalheResposta;
import br.com.pingado.origem.dto.FazendaResposta;
import br.com.pingado.origem.dto.FazendaResumo;
import br.com.pingado.origem.service.FazendaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Fazendas (público): só fazendas ativas aparecem.
 */
@RestController
@RequestMapping("/api/v1/fazendas")
@RequiredArgsConstructor
@Tag(name = "Origem", description = "Regiões e fazendas produtoras")
public class FazendaController {

    private final FazendaService fazendaService;
    private final CafeConsultaService cafeConsultaService;

    @GetMapping
    @Operation(summary = "Listar fazendas")
    public List<FazendaResumo> listar() {
        return fazendaService.listarPublicas();
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Página da fazenda", description = "História da fazenda e cafés disponíveis.")
    public FazendaDetalheResposta buscar(@PathVariable String slug) {
        FazendaResposta fazenda = fazendaService.buscarPublicaPorSlug(slug);
        return new FazendaDetalheResposta(fazenda, cafeConsultaService.listarDaFazenda(fazenda.id()));
    }
}
