package br.com.pingado.pedido.entidade;

import br.com.pingado.usuario.entidade.Endereco;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cópia do endereço no momento do pedido.
 *
 * <p>Por que copiar em vez de apontar para {@link Endereco}? Se o cliente editar ou excluir o
 * endereço depois, o pedido antigo continua mostrando para onde realmente foi enviado.</p>
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class EnderecoEntrega {

    @Column(name = "entrega_destinatario", nullable = false, length = 120)
    private String destinatario;

    @Column(name = "entrega_cep", nullable = false, length = 8)
    private String cep;

    @Column(name = "entrega_logradouro", nullable = false, length = 160)
    private String logradouro;

    @Column(name = "entrega_numero", nullable = false, length = 20)
    private String numero;

    @Column(name = "entrega_complemento", length = 80)
    private String complemento;

    @Column(name = "entrega_bairro", nullable = false, length = 80)
    private String bairro;

    @Column(name = "entrega_cidade", nullable = false, length = 80)
    private String cidade;

    @Column(name = "entrega_uf", nullable = false, length = 2)
    private String uf;

    /** Copia um endereço cadastrado do cliente. */
    public static EnderecoEntrega de(Endereco e, String destinatario) {
        EnderecoEntrega copia = new EnderecoEntrega();
        copia.destinatario = destinatario;
        copia.cep = e.getCep();
        copia.logradouro = e.getLogradouro();
        copia.numero = e.getNumero();
        copia.complemento = e.getComplemento();
        copia.bairro = e.getBairro();
        copia.cidade = e.getCidade();
        copia.uf = e.getUf();
        return copia;
    }
}
