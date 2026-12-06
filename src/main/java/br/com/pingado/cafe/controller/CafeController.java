package br.com.pingado.cafe.controller;

import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.dto.CafeResumo;
import br.com.pingado.cafe.dto.FiltroCafe;
import br.com.pingado.cafe.service.CafeConsultaService;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catálogo público de cafés.
 */
@RestController
@RequestMapping("/api/v1/cafes")
@RequiredArgsConstructor
@Tag(name = "Catálogo", description = "Cafés, notas sensoriais, curadoria e café da semana")
public class CafeController {

    private final CafeConsultaService cafeConsultaService;

    @GetMapping
    @Operation(summary = "Listar cafés do catálogo",
            description = "Todos os filtros são opcionais. O parâmetro 'status' é ignorado aqui (sempre APROVADO). "
                    + "Ordenação: sort=nome,asc | sort=precoPacote,asc | sort=pontuacaoSca,desc | sort=criadoEm,desc")
    public PaginaResposta<CafeResumo> listar(
            @ParameterObject FiltroCafe filtro,
            @ParameterObject @PageableDefault(size = 12, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return cafeConsultaService.listarCatalogo(filtro, pageable);
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Detalhar café pelo slug", description = "Ex.: /api/v1/cafes/santa-rita-bourbon-amarelo")
    public CafeResposta buscar(@PathVariable String slug) {
        return cafeConsultaService.buscarPorSlug(slug);
    }
}
