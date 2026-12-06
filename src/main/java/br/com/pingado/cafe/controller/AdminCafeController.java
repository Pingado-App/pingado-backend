package br.com.pingado.cafe.controller;

import br.com.pingado.cafe.dto.CafeRequisicao;
import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.dto.FiltroCafe;
import br.com.pingado.cafe.dto.NotaSensorialRequisicao;
import br.com.pingado.cafe.dto.NotaSensorialResposta;
import br.com.pingado.cafe.dto.ReprovarCafeRequisicao;
import br.com.pingado.cafe.service.CafeAdminService;
import br.com.pingado.cafe.service.NotaSensorialService;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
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
 * Gestão de cafés pelo admin: cafés da casa, aprovação de cafés de parceiros e notas sensoriais.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin — Cafés")
public class AdminCafeController {

    private final CafeAdminService cafeAdminService;
    private final NotaSensorialService notaSensorialService;

    @GetMapping("/cafes")
    @Operation(summary = "Listar todos os cafés", description = "Inclui qualquer status. Use 'status' para filtrar.")
    public PaginaResposta<CafeResposta> listar(
            @ParameterObject FiltroCafe filtro,
            @ParameterObject @PageableDefault(size = 20, sort = "atualizadoEm", direction = Sort.Direction.DESC) Pageable pageable) {
        return cafeAdminService.listar(filtro, pageable);
    }

    @GetMapping("/cafes/pendentes")
    @Operation(summary = "Fila de aprovação", description = "Cafés de parceiros aguardando análise (mais antigos primeiro).")
    public List<CafeResposta> pendentes() {
        return cafeAdminService.pendentes();
    }

    @GetMapping("/cafes/{id}")
    @Operation(summary = "Detalhar café (visão de gestão)")
    public CafeResposta buscar(@PathVariable Long id) {
        return cafeAdminService.buscar(id);
    }

    @PostMapping("/cafes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar café da casa", description = "Exige fazendaId de uma fazenda da casa. Nasce APROVADO.")
    public CafeResposta criar(@Valid @RequestBody CafeRequisicao req) {
        return cafeAdminService.criarDaCasa(req);
    }

    @PutMapping("/cafes/{id}")
    @Operation(summary = "Editar café da casa")
    public CafeResposta atualizar(@PathVariable Long id, @Valid @RequestBody CafeRequisicao req) {
        return cafeAdminService.atualizarDaCasa(id, req);
    }

    @DeleteMapping("/cafes/{id}")
    @Operation(summary = "Inativar café", description = "Exclusão lógica: o café sai do catálogo, mas o histórico é mantido.")
    public CafeResposta inativar(@PathVariable Long id) {
        return cafeAdminService.inativar(id);
    }

    @PatchMapping("/cafes/{id}/reativar")
    @Operation(summary = "Reativar café inativo")
    public CafeResposta reativar(@PathVariable Long id) {
        return cafeAdminService.reativar(id);
    }

    @PatchMapping("/cafes/{id}/aprovar")
    @Operation(summary = "Aprovar café de parceiro", description = "O parceiro recebe e-mail.")
    public CafeResposta aprovar(@PathVariable Long id) {
        return cafeAdminService.aprovar(id);
    }

    @PatchMapping("/cafes/{id}/reprovar")
    @Operation(summary = "Reprovar café de parceiro", description = "Motivo obrigatório; o parceiro recebe e-mail.")
    public CafeResposta reprovar(@PathVariable Long id, @Valid @RequestBody ReprovarCafeRequisicao req) {
        return cafeAdminService.reprovar(id, req.motivo());
    }

    @PostMapping("/notas-sensoriais")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar nota sensorial")
    public NotaSensorialResposta criarNota(@Valid @RequestBody NotaSensorialRequisicao req) {
        return notaSensorialService.criar(req);
    }
}
