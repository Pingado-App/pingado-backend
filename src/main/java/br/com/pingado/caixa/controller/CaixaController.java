package br.com.pingado.caixa.controller;

import br.com.pingado.caixa.dto.AdicionarItemCaixaRequisicao;
import br.com.pingado.caixa.dto.AlterarItemCaixaRequisicao;
import br.com.pingado.caixa.dto.CaixaResposta;
import br.com.pingado.caixa.dto.FecharCaixaRequisicao;
import br.com.pingado.caixa.service.CaixaService;
import br.com.pingado.pedido.dto.PedidoResposta;
import br.com.pingado.usuario.entidade.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * "Monte sua caixa" do cliente logado. Toda resposta traz a caixa recalculada
 * (subtotal, desconto progressivo, frete e quanto falta para o próximo desconto).
 */
@RestController
@RequestMapping("/api/v1/caixa")
@RequiredArgsConstructor
@Tag(name = "Monte sua caixa", description = "Caixa de 2 a 6 pacotes com desconto progressivo")
public class CaixaController {

    private final CaixaService caixaService;

    @GetMapping
    @Operation(summary = "Minha caixa", description = "Se o cliente ainda não começou, devolve uma caixa vazia.")
    public CaixaResposta minhaCaixa(@AuthenticationPrincipal Usuario cliente) {
        return caixaService.minhaCaixa(cliente);
    }

    @PostMapping("/itens")
    @Operation(summary = "Colocar café na caixa", description = "Mesmo café + mesma moagem soma a quantidade.")
    public CaixaResposta adicionar(@AuthenticationPrincipal Usuario cliente,
                                   @Valid @RequestBody AdicionarItemCaixaRequisicao req) {
        return caixaService.adicionar(cliente, req);
    }

    @PutMapping("/itens/{itemId}")
    @Operation(summary = "Alterar quantidade/moagem de um item")
    public CaixaResposta alterar(@AuthenticationPrincipal Usuario cliente, @PathVariable Long itemId,
                                 @Valid @RequestBody AlterarItemCaixaRequisicao req) {
        return caixaService.alterar(cliente, itemId, req);
    }

    @DeleteMapping("/itens/{itemId}")
    @Operation(summary = "Tirar café da caixa")
    public CaixaResposta remover(@AuthenticationPrincipal Usuario cliente, @PathVariable Long itemId) {
        return caixaService.remover(cliente, itemId);
    }

    @DeleteMapping
    @Operation(summary = "Esvaziar a caixa")
    public CaixaResposta esvaziar(@AuthenticationPrincipal Usuario cliente) {
        return caixaService.esvaziar(cliente);
    }

    @PostMapping("/fechar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Fechar a caixa",
            description = "Gera o pedido (aguardando pagamento). Simule o pagamento em pagamento.id.")
    public PedidoResposta fechar(@AuthenticationPrincipal Usuario cliente, @Valid @RequestBody FecharCaixaRequisicao req) {
        return caixaService.fechar(cliente, req);
    }
}
