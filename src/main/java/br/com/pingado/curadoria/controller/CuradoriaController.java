package br.com.pingado.curadoria.controller;

import br.com.pingado.curadoria.dto.CafeDaSemanaResposta;
import br.com.pingado.curadoria.dto.CuradoriaResposta;
import br.com.pingado.curadoria.dto.CuradoriaResumo;
import br.com.pingado.curadoria.service.CafeDaSemanaService;
import br.com.pingado.curadoria.service.CuradoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Curadoria mensal e café da semana (público). Alimentam a home e a página "Curadoria Mensal".
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Catálogo", description = "Cafés, notas sensoriais, curadoria e café da semana")
public class CuradoriaController {

    private final CuradoriaService curadoriaService;
    private final CafeDaSemanaService cafeDaSemanaService;

    @GetMapping("/curadorias")
    @Operation(summary = "Histórico de curadorias publicadas")
    public List<CuradoriaResumo> listar() {
        return curadoriaService.listarPublicadas();
    }

    @GetMapping("/curadorias/atual")
    @Operation(summary = "Curadoria em vigor", description = "A do mês atual ou, se ainda não houver, a mais recente.")
    public CuradoriaResposta atual() {
        return curadoriaService.atual();
    }

    @GetMapping("/curadorias/{mes}")
    @Operation(summary = "Curadoria de um mês", description = "Mês no formato AAAA-MM, ex.: /curadorias/2026-12")
    public CuradoriaResposta buscarPorMes(@PathVariable String mes) {
        return curadoriaService.buscarPublicadaPorMes(mes);
    }

    @GetMapping("/cafe-da-semana")
    @Operation(summary = "Café da semana")
    public CafeDaSemanaResposta cafeDaSemana() {
        return cafeDaSemanaService.atual();
    }
}
