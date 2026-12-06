package br.com.pingado.usuario.controller;

import br.com.pingado.usuario.dto.AlterarSenhaRequisicao;
import br.com.pingado.usuario.dto.AtualizarUsuarioRequisicao;
import br.com.pingado.usuario.dto.UsuarioResposta;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Conta do usuário logado (qualquer perfil).
 */
@RestController
@RequestMapping("/api/v1/usuarios/me")
@RequiredArgsConstructor
@Tag(name = "Minha conta", description = "Dados e senha do usuário logado")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Dados do usuário logado")
    public UsuarioResposta meusDados(@AuthenticationPrincipal Usuario usuario) {
        return usuarioService.meusDados(usuario);
    }

    @PutMapping
    @Operation(summary = "Atualizar nome e telefone")
    public UsuarioResposta atualizar(@AuthenticationPrincipal Usuario usuario,
                                     @Valid @RequestBody AtualizarUsuarioRequisicao req) {
        return usuarioService.atualizarMeusDados(usuario, req);
    }

    @PutMapping("/senha")
    @Operation(summary = "Alterar senha", description = "Exige a senha atual e encerra as sessões abertas em outros dispositivos.")
    public ResponseEntity<Void> alterarSenha(@AuthenticationPrincipal Usuario usuario,
                                             @Valid @RequestBody AlterarSenhaRequisicao req) {
        usuarioService.alterarSenha(usuario, req);
        return ResponseEntity.noContent().build();
    }
}
