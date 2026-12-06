package br.com.pingado.autenticacao.controller;

import br.com.pingado.autenticacao.dto.CadastroClienteRequisicao;
import br.com.pingado.autenticacao.dto.CadastroParceiroRequisicao;
import br.com.pingado.autenticacao.dto.EsqueciSenhaRequisicao;
import br.com.pingado.autenticacao.dto.LoginRequisicao;
import br.com.pingado.autenticacao.dto.RedefinirSenhaRequisicao;
import br.com.pingado.autenticacao.dto.RefreshTokenRequisicao;
import br.com.pingado.autenticacao.dto.TokenResposta;
import br.com.pingado.autenticacao.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints públicos de autenticação.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@SecurityRequirements
@Tag(name = "Autenticação", description = "Cadastro, login, sessão e recuperação de senha")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar cliente", description = "Cria a conta e já devolve os tokens (entra logado).")
    public TokenResposta cadastrarCliente(@Valid @RequestBody CadastroClienteRequisicao req) {
        return authService.cadastrarCliente(req);
    }

    @PostMapping("/cadastro-parceiro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar fazenda parceira",
            description = "Cria o usuário PARCEIRO e a fazenda. A parceria fica PENDENTE até o admin aprovar.")
    public TokenResposta cadastrarParceiro(@Valid @RequestBody CadastroParceiroRequisicao req) {
        return authService.cadastrarParceiro(req);
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Devolve access token (JWT) e refresh token.")
    public TokenResposta login(@Valid @RequestBody LoginRequisicao req) {
        return authService.login(req);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar sessão", description = "Troca o refresh token por um par novo. O antigo deixa de valer.")
    public TokenResposta renovar(@Valid @RequestBody RefreshTokenRequisicao req) {
        return authService.renovar(req.refreshToken());
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revoga o refresh token informado.")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequisicao req) {
        authService.logout(req.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/esqueci-senha")
    @Operation(summary = "Esqueci minha senha",
            description = "Envia o link de redefinição por e-mail. Sempre responde 204, exista ou não a conta.")
    public ResponseEntity<Void> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequisicao req) {
        authService.solicitarRecuperacao(req.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Redefinir senha", description = "Usa o token recebido por e-mail (válido por 1 hora).")
    public ResponseEntity<Void> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequisicao req) {
        authService.redefinirSenha(req);
        return ResponseEntity.noContent().build();
    }
}
