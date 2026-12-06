package br.com.pingado.usuario.mapper;

import br.com.pingado.usuario.dto.UsuarioResposta;
import br.com.pingado.usuario.entidade.Usuario;
import org.springframework.stereotype.Component;

/**
 * Converte {@link Usuario} em DTOs. Mappers manuais deixam explícito o que sai na API
 * (e garantem que a senha nunca vaze).
 */
@Component
public class UsuarioMapper {

    public UsuarioResposta paraResposta(Usuario usuario) {
        return new UsuarioResposta(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getPerfil(),
                usuario.isAtivo(),
                usuario.getCriadoEm());
    }
}
