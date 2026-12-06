package br.com.pingado.usuario.controller;

import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.usuario.dto.AlterarStatusUsuarioRequisicao;
import br.com.pingado.usuario.dto.UsuarioResposta;
import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gestão de usuários pelo admin. Protegido por {@code /api/v1/admin/**} na configuração de segurança.
 */
@RestController
@RequestMapping("/api/v1/admin/usuarios")
@RequiredArgsConstructor
@Tag(name = "Admin — Usuários")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Filtros opcionais por perfil e por trecho do nome/e-mail.")
    public PaginaResposta<UsuarioResposta> listar(
            @RequestParam(required = false) Perfil perfil,
            @RequestParam(required = false) String busca,
            @PageableDefault(size = 20, sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable) {
        return usuarioService.listar(perfil, busca, pageable);
    }

    @PatchMapping("/{id}/ativo")
    @Operation(summary = "Ativar ou desativar conta")
    public UsuarioResposta alterarStatus(@PathVariable Long id,
                                         @Valid @RequestBody AlterarStatusUsuarioRequisicao req,
                                         @AuthenticationPrincipal Usuario admin) {
        return usuarioService.alterarStatus(id, req.ativo(), admin);
    }
}
