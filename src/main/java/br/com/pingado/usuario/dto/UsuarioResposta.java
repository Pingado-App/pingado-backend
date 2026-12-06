package br.com.pingado.usuario.dto;

import br.com.pingado.usuario.entidade.Perfil;

import java.time.LocalDateTime;

/**
 * Dados públicos de um usuário. Nunca inclui a senha.
 */
public record UsuarioResposta(
        Long id,
        String nome,
        String email,
        String telefone,
        Perfil perfil,
        boolean ativo,
        LocalDateTime criadoEm
) {
}
