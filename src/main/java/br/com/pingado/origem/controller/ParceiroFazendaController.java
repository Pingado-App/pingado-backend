package br.com.pingado.origem.controller;

import br.com.pingado.origem.dto.FazendaRequisicao;
import br.com.pingado.origem.dto.FazendaResposta;
import br.com.pingado.origem.service.FazendaService;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * A fazenda do parceiro logado. Status da parceria e comissão são somente leitura aqui.
 */
@RestController
@RequestMapping("/api/v1/parceiro/fazenda")
@RequiredArgsConstructor
@Tag(name = "Parceiro", description = "Painel da fazenda parceira")
public class ParceiroFazendaController {

    private final FazendaService fazendaService;

    @GetMapping
    @Operation(summary = "Minha fazenda")
    public FazendaResposta minhaFazenda(@AuthenticationPrincipal Usuario parceiro) {
        return fazendaService.minhaFazenda(parceiro);
    }

    @PutMapping
    @Operation(summary = "Editar minha fazenda", description = "Nome, história, fotos, região etc.")
    public FazendaResposta atualizar(@AuthenticationPrincipal Usuario parceiro,
                                     @Valid @RequestBody FazendaRequisicao req) {
        return fazendaService.atualizarMinhaFazenda(parceiro, req);
    }
}
