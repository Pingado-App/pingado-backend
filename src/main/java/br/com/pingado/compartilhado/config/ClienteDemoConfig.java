package br.com.pingado.compartilhado.config;

import br.com.pingado.assinatura.dto.AssinarRequisicao;
import br.com.pingado.assinatura.dto.AssinaturaCriadaResposta;
import br.com.pingado.assinatura.service.AssinaturaService;
import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.pagamento.dto.SimularPagamentoRequisicao;
import br.com.pingado.pagamento.entidade.MetodoPagamento;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.pedido.dto.AtualizarStatusPedidoRequisicao;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.repository.PedidoRepository;
import br.com.pingado.pedido.service.PedidoService;
import br.com.pingado.plano.entidade.Plano;
import br.com.pingado.plano.repository.PlanoRepository;
import br.com.pingado.usuario.dto.EnderecoRequisicao;
import br.com.pingado.usuario.dto.EnderecoResposta;
import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.repository.UsuarioRepository;
import br.com.pingado.usuario.service.EnderecoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Cliente de demonstração, criado só no perfil {@code dev}, para testar o front logado.
 *
 * <p>Passa pelo mesmo caminho de um cliente real (os services de endereço, assinatura, pagamento e
 * pedido), então as regras de negócio valem: ele termina com endereço, assinatura ATIVA no plano de
 * 4 pacotes e o 1º pedido ENTREGUE — assim a home mostra o rastreio completo e a seção de avaliação.</p>
 *
 * <p>Login: {@value #EMAIL} / {@value #SENHA}. O cliente só é criado se o e-mail ainda não existir.
 * Para não criar, use {@code pingado.demo.cliente=false} no .env.</p>
 */
@Slf4j
@Component
@Profile("dev")
@Order(20)
@ConditionalOnProperty(name = "pingado.demo.cliente", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class ClienteDemoConfig implements ApplicationRunner {

    static final String EMAIL = "cliente@pingado.dev";
    static final String SENHA = "Cafe@1234";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EnderecoService enderecoService;
    private final PlanoRepository planoRepository;
    private final AssinaturaService assinaturaService;
    private final PagamentoService pagamentoService;
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            Usuario cliente = usuarioRepository.findByEmailIgnoreCase(EMAIL).orElseGet(this::criarClienteAssinante);
            garantirCaixaEntregue(cliente);
        } catch (RuntimeException erro) {
            // Não derruba a subida da aplicação: o cliente de teste é só uma conveniência
            log.warn("Não foi possível montar o cliente de demonstração por completo: {}", erro.getMessage());
        }
    }

    /** Cria o cliente, o endereço e a assinatura, e aprova o pagamento do 1º pedido. */
    private Usuario criarClienteAssinante() {
        Usuario cliente = usuarioRepository.save(
                new Usuario("Daniel Teste", EMAIL, passwordEncoder.encode(SENHA), "47999998888", Perfil.CLIENTE));

        EnderecoResposta endereco = enderecoService.cadastrar(cliente, new EnderecoRequisicao(
                "Casa", "89201-000", "Rua das Palmeiras", "100", null, "Centro", "Joinville", "SC", true));

        Plano plano = escolherPlano();

        AssinaturaCriadaResposta criada = assinaturaService.assinar(cliente,
                new AssinarRequisicao(plano.getId(), Moagem.GRAO, endereco.id(), MetodoPagamento.PIX));

        pagamentoService.simular(cliente, criada.primeiroPedido().pagamento().id(),
                SimularPagamentoRequisicao.Resultado.APROVADO);

        log.info("Cliente de demonstração criado: {} / {} (plano {})", EMAIL, SENHA, plano.getNome());
        return cliente;
    }

    /**
     * Leva o pedido mais recente do cliente até ENTREGUE (em preparação → enviado → entregue),
     * pelo mesmo service que o admin usa. Não faz nada se ele já tiver uma caixa entregue.
     */
    private void garantirCaixaEntregue(Usuario cliente) {
        boolean jaTemEntregue = pedidoRepository
                .findFirstByClienteIdAndStatusOrderByEntregueEmDesc(cliente.getId(), StatusPedido.ENTREGUE)
                .isPresent();
        if (jaTemEntregue) {
            return;
        }

        Pedido pedido = pedidoRepository.findByClienteIdOrderByCriadoEmDesc(cliente.getId(), PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElse(null);
        if (pedido == null || pedido.getStatus() == StatusPedido.AGUARDANDO_PAGAMENTO
                || pedido.getStatus() == StatusPedido.CANCELADO) {
            return;
        }

        Long id = pedido.getId();
        if (pedido.getStatus() == StatusPedido.PAGO) {
            pedidoService.atualizarStatus(id, new AtualizarStatusPedidoRequisicao(StatusPedido.EM_PREPARACAO, null, null));
        }
        if (pedido.getStatus() == StatusPedido.PAGO || pedido.getStatus() == StatusPedido.EM_PREPARACAO) {
            pedidoService.atualizarStatus(id, new AtualizarStatusPedidoRequisicao(StatusPedido.ENVIADO, "PG123456789BR", null));
        }
        pedidoService.atualizarStatus(id, new AtualizarStatusPedidoRequisicao(StatusPedido.ENTREGUE, null, null));

        log.info("Cliente de demonstração: pedido {} marcado como ENTREGUE (já dá para avaliar os cafés).", id);
    }

    /** Prefere o plano de 4 pacotes; se não existir, o maior plano ativo. */
    private Plano escolherPlano() {
        List<Plano> planos = planoRepository.findByAtivoTrueOrderByQuantidadePacotesAsc();
        if (planos.isEmpty()) {
            throw new IllegalStateException("Nenhum plano ativo cadastrado.");
        }
        return planos.stream()
                .filter(p -> p.getQuantidadePacotes() == 4)
                .findFirst()
                .orElseGet(() -> planos.stream().max(Comparator.comparing(Plano::getQuantidadePacotes)).orElseThrow());
    }
}
