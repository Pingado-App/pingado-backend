package br.com.pingado.usuario.controller;

import br.com.pingado.usuario.dto.EnderecoRequisicao;
import br.com.pingado.usuario.dto.EnderecoResposta;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.service.EnderecoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
 * Endereços de entrega do usuário logado.
 */
@RestController
@RequestMapping("/api/v1/usuarios/me/enderecos")
@RequiredArgsConstructor
@Tag(name = "Minha conta", description = "Dados e senha do usuário logado")
public class EnderecoController {

    private final EnderecoService enderecoService;

    @GetMapping
    @Operation(summary = "Listar meus endereços", description = "O principal vem primeiro.")
    public List<EnderecoResposta> listar(@AuthenticationPrincipal Usuario usuario) {
        return enderecoService.listar(usuario);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar endereço", description = "O primeiro endereço vira principal automaticamente.")
    public EnderecoResposta cadastrar(@AuthenticationPrincipal Usuario usuario,
                                      @Valid @RequestBody EnderecoRequisicao req) {
        return enderecoService.cadastrar(usuario, req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar endereço")
    public EnderecoResposta atualizar(@AuthenticationPrincipal Usuario usuario, @PathVariable Long id,
                                      @Valid @RequestBody EnderecoRequisicao req) {
        return enderecoService.atualizar(usuario, id, req);
    }

    @PatchMapping("/{id}/principal")
    @Operation(summary = "Tornar endereço principal")
    public EnderecoResposta tornarPrincipal(@AuthenticationPrincipal Usuario usuario, @PathVariable Long id) {
        return enderecoService.tornarPrincipal(usuario, id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir endereço")
    public ResponseEntity<Void> excluir(@AuthenticationPrincipal Usuario usuario, @PathVariable Long id) {
        enderecoService.excluir(usuario, id);
        return ResponseEntity.noContent().build();
    }
}
