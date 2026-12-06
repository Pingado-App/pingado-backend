package br.com.pingado.cafe.controller;

import br.com.pingado.cafe.dto.NotaSensorialResposta;
import br.com.pingado.cafe.service.NotaSensorialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Notas sensoriais (público): alimenta os filtros do catálogo e o formulário de cafés.
 */
@RestController
@RequestMapping("/api/v1/notas-sensoriais")
@RequiredArgsConstructor
@Tag(name = "Catálogo", description = "Cafés, notas sensoriais, curadoria e café da semana")
public class NotaSensorialController {

    private final NotaSensorialService notaSensorialService;

    @GetMapping
    @Operation(summary = "Listar notas sensoriais", description = "Ordenadas por categoria e nome.")
    public List<NotaSensorialResposta> listar() {
        return notaSensorialService.listar();
    }
}
