package br.com.pingado.cafe.controller;

import br.com.pingado.cafe.dto.CafeRequisicao;
import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.service.CafeParceiroService;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Cafés da fazenda do parceiro logado.
 */
@RestController
@RequestMapping("/api/v1/parceiro/cafes")
@RequiredArgsConstructor
@Tag(name = "Parceiro", description = "Painel da fazenda parceira")
public class ParceiroCafeController {

    private final CafeParceiroService cafeParceiroService;

    @GetMapping
    @Operation(summary = "Listar meus cafés", description = "Todos os status: rascunho, pendente, aprovado, reprovado, inativo.")
    public List<CafeResposta> listar(@AuthenticationPrincipal Usuario parceiro) {
        return cafeParceiroService.listarMeus(parceiro);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar meu café")
    public CafeResposta buscar(@AuthenticationPrincipal Usuario parceiro, @PathVariable Long id) {
        return cafeParceiroService.buscarMeu(parceiro, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar café", description = "Exige parceria ATIVA. Nasce como RASCUNHO.")
    public CafeResposta criar(@AuthenticationPrincipal Usuario parceiro, @Valid @RequestBody CafeRequisicao req) {
        return cafeParceiroService.criar(parceiro, req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar café",
            description = "Preço, estoque e fotos mudam livremente. Mudanças na descrição do café "
                    + "(variedade, processo, notas, perfil...) devolvem um café aprovado para análise.")
    public CafeResposta atualizar(@AuthenticationPrincipal Usuario parceiro, @PathVariable Long id,
                                  @Valid @RequestBody CafeRequisicao req) {
        return cafeParceiroService.atualizar(parceiro, id, req);
    }

    @PostMapping("/{id}/enviar-analise")
    @Operation(summary = "Enviar para análise", description = "Rascunho ou reprovado → PENDENTE_APROVACAO.")
    public CafeResposta enviarParaAnalise(@AuthenticationPrincipal Usuario parceiro, @PathVariable Long id) {
        return cafeParceiroService.enviarParaAnalise(parceiro, id);
    }
}
