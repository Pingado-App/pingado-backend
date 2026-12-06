package br.com.pingado.compartilhado.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Envelope de paginação simples e estável para o front.
 *
 * <p>Usamos este record em vez de devolver o {@code Page} do Spring diretamente porque o JSON
 * do {@code Page} é enorme e pode mudar entre versões do framework.</p>
 *
 * @param conteudo        itens da página atual
 * @param pagina          número da página (começa em 0)
 * @param tamanho         tamanho da página
 * @param totalElementos  total de itens em todas as páginas
 * @param totalPaginas    total de páginas
 * @param ultima          indica se esta é a última página
 * @param <T>             tipo dos itens
 */
public record PaginaResposta<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean ultima
) {

    /**
     * Converte um {@link Page} de entidades em uma página de DTOs.
     *
     * @param pagina    página vinda do repositório
     * @param conversor função que transforma cada entidade em DTO
     * @return página pronta para a resposta
     */
    public static <E, T> PaginaResposta<T> de(Page<E> pagina, Function<E, T> conversor) {
        return new PaginaResposta<>(
                pagina.getContent().stream().map(conversor).toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isLast());
    }
}
