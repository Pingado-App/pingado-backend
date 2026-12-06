package br.com.pingado.cafe.dto;

/**
 * Perfil sensorial do café em três eixos de 1 a 5. O front pode desenhar como barrinhas
 * ou um gráfico de radar, o que ajuda muito o cliente leigo a entender o café.
 *
 * @param docura quão doce o café é percebido
 * @param acidez quão viva/brilhante é a acidez (acidez boa, de fruta, não de "azedo")
 * @param corpo  sensação de peso na boca (leve como chá → encorpado como xarope)
 */
public record PerfilSensorial(Integer docura, Integer acidez, Integer corpo) {
}
