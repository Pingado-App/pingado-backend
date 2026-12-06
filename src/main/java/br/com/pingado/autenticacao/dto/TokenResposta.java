package br.com.pingado.autenticacao.dto;

import br.com.pingado.usuario.dto.UsuarioResposta;

/**
 * Resposta de login, cadastro e refresh.
 *
 * <p><b>Como o front usa:</b> envia {@code accessToken} no cabeçalho
 * {@code Authorization: Bearer ...} em toda chamada. Quando receber 401 (token expirado),
 * chama {@code /auth/refresh} com o {@code refreshToken} para ganhar um par novo.</p>
 *
 * @param accessToken      JWT de curta duração
 * @param refreshToken     token de longa duração, para renovar o access token
 * @param tipo             sempre "Bearer"
 * @param expiraEmSegundos validade do access token
 * @param usuario          dados do usuário logado
 */
public record TokenResposta(
        String accessToken,
        String refreshToken,
        String tipo,
        long expiraEmSegundos,
        UsuarioResposta usuario
) {
}
