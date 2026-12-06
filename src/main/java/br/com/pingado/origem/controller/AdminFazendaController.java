package br.com.pingado.origem.controller;

import br.com.pingado.origem.dto.AlterarStatusParceriaRequisicao;
import br.com.pingado.origem.dto.FazendaRequisicao;
import br.com.pingado.origem.dto.FazendaResposta;
import br.com.pingado.origem.entidade.StatusParceria;
import br.com.pingado.origem.service.FazendaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

import java.util.List;

/**
 * Gestão de fazendas pelo admin: fazendas da casa e aprovação de parcerias.
 */
@RestController
@RequestMapping("/api/v1/admin/fazendas")
@RequiredArgsConstructor
@Tag(name = "Admin — Origem")
public class AdminFazendaController {

    private final FazendaService fazendaService;

    @GetMapping
    @Operation(summary = "Listar fazendas", description = "Filtro opcional por status da parceria.")
    public List<FazendaResposta> listar(@RequestParam(required = false) StatusParceria status) {
        return fazendaService.listarAdmin(status);
    }

    @GetMapping("/pendentes")
    @Operation(summary = "Parcerias aguardando aprovação")
    public List<FazendaResposta> pendentes() {
        return fazendaService.listarAdmin(StatusParceria.PENDENTE);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar fazenda (visão completa)")
    public FazendaResposta buscar(@PathVariable Long id) {
        return fazendaService.buscarAdmin(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar fazenda da casa", description = "Fornecedora da marca Pingado; nasce ativa.")
    public FazendaResposta criar(@Valid @RequestBody FazendaRequisicao req) {
        return fazendaService.criarDaCasa(req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar dados da fazenda")
    public FazendaResposta atualizar(@PathVariable Long id, @Valid @RequestBody FazendaRequisicao req) {
        return fazendaService.atualizarAdmin(id, req);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Aprovar/suspender parceria",
            description = "ATIVA aprova (e avisa o parceiro por e-mail); SUSPENSA tira os cafés do catálogo. "
                    + "Pode ajustar a comissão junto.")
    public FazendaResposta alterarStatus(@PathVariable Long id,
                                         @Valid @RequestBody AlterarStatusParceriaRequisicao req) {
        return fazendaService.alterarStatus(id, req);
    }
}
