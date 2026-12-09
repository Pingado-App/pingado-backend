package br.com.pingado.avaliacao.controller;

import br.com.pingado.avaliacao.dto.AvaliacaoResposta;
import br.com.pingado.avaliacao.dto.AvaliarCafeRequisicao;
import br.com.pingado.avaliacao.dto.CaixaParaAvaliarResposta;
import br.com.pingado.avaliacao.service.AvaliacaoService;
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
 * Avaliação dos cafés recebidos pelo cliente.
 */
@RestController
@RequestMapping("/api/v1/avaliacoes")
@RequiredArgsConstructor
@Tag(name = "Avaliações")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    @GetMapping("/ultima-caixa")
    @Operation(summary = "Cafés da última caixa entregue",
            description = "Agrupados por café, com a nota já dada (null = ainda não avaliado). 404 se nenhuma caixa foi entregue.")
    public CaixaParaAvaliarResposta ultimaCaixa(@AuthenticationPrincipal Usuario cliente) {
        return avaliacaoService.ultimaCaixaEntregue(cliente);
    }

    @PutMapping
    @Operation(summary = "Avaliar um café", description = "Cria ou atualiza a nota (1 a 5) de um café de uma caixa entregue.")
    public AvaliacaoResposta avaliar(@AuthenticationPrincipal Usuario cliente,
                                     @Valid @RequestBody AvaliarCafeRequisicao req) {
        return avaliacaoService.avaliar(cliente, req);
    }
}
