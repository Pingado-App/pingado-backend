package br.com.pingado.curadoria.controller;

import br.com.pingado.curadoria.dto.CafeDaSemanaRequisicao;
import br.com.pingado.curadoria.dto.CafeDaSemanaResposta;
import br.com.pingado.curadoria.dto.CuradoriaRequisicao;
import br.com.pingado.curadoria.dto.CuradoriaResposta;
import br.com.pingado.curadoria.dto.CuradoriaResumo;
import br.com.pingado.curadoria.service.CafeDaSemanaService;
import br.com.pingado.curadoria.service.CuradoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Montagem da curadoria mensal e escolha do café da semana (admin).
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin — Curadoria")
public class AdminCuradoriaController {

    private final CuradoriaService curadoriaService;
    private final CafeDaSemanaService cafeDaSemanaService;

    @GetMapping("/curadorias")
    @Operation(summary = "Listar curadorias", description = "Rascunhos e publicadas.")
    public List<CuradoriaResumo> listar() {
        return curadoriaService.listarTodas();
    }

    @GetMapping("/curadorias/{id}")
    @Operation(summary = "Detalhar curadoria")
    public CuradoriaResposta buscar(@PathVariable Long id) {
        return curadoriaService.buscar(id);
    }

    @PostMapping("/curadorias")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar curadoria (rascunho)")
    public CuradoriaResposta criar(@Valid @RequestBody CuradoriaRequisicao req) {
        return curadoriaService.criar(req);
    }

    @PutMapping("/curadorias/{id}")
    @Operation(summary = "Editar curadoria", description = "Só enquanto for rascunho.")
    public CuradoriaResposta atualizar(@PathVariable Long id, @Valid @RequestBody CuradoriaRequisicao req) {
        return curadoriaService.atualizar(id, req);
    }

    @DeleteMapping("/curadorias/{id}")
    @Operation(summary = "Excluir curadoria", description = "Só enquanto for rascunho.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        curadoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/curadorias/{id}/publicar")
    @Operation(summary = "Publicar curadoria", description = "Exige de 2 a 4 cafés aprovados. Depois disso não pode mais ser alterada.")
    public CuradoriaResposta publicar(@PathVariable Long id) {
        return curadoriaService.publicar(id);
    }

    @GetMapping("/cafe-da-semana")
    @Operation(summary = "Histórico do café da semana", description = "Últimas 12 semanas, incluindo futuras já programadas.")
    public List<CafeDaSemanaResposta> historicoCafeDaSemana() {
        return cafeDaSemanaService.historico();
    }

    @PostMapping("/cafe-da-semana")
    @Operation(summary = "Definir café da semana", description = "Se a semana já tiver um café, ele é substituído.")
    public CafeDaSemanaResposta definirCafeDaSemana(@Valid @RequestBody CafeDaSemanaRequisicao req) {
        return cafeDaSemanaService.definir(req);
    }
}
