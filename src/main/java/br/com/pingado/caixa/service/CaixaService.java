package br.com.pingado.caixa.service;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.service.CafeConsultaService;
import br.com.pingado.caixa.dto.AdicionarItemCaixaRequisicao;
import br.com.pingado.caixa.dto.AlterarItemCaixaRequisicao;
import br.com.pingado.caixa.dto.CaixaResposta;
import br.com.pingado.caixa.dto.FecharCaixaRequisicao;
import br.com.pingado.caixa.dto.ItemCaixaResposta;
import br.com.pingado.caixa.entidade.Caixa;
import br.com.pingado.caixa.entidade.ItemCaixa;
import br.com.pingado.caixa.entidade.StatusCaixa;
import br.com.pingado.caixa.repository.CaixaRepository;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.Dinheiro;
import br.com.pingado.pagamento.dto.PagamentoResumo;
import br.com.pingado.pagamento.entidade.Pagamento;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.pedido.dto.PedidoResposta;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.mapper.PedidoMapper;
import br.com.pingado.pedido.service.GeradorPedidoService;
import br.com.pingado.pedido.service.GeradorPedidoService.LinhaPedido;
import br.com.pingado.usuario.entidade.Endereco;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.service.EnderecoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * "Monte sua caixa": o cliente escolhe de 2 a 6 pacotes do catálogo e fecha a caixa,
 * que vira um pedido aguardando pagamento (RN19 a RN22).
 */
@Service
@RequiredArgsConstructor
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final CafeConsultaService cafeConsultaService;
    private final CalculadoraCaixa calculadora;
    private final CafeMapper cafeMapper;
    private final EnderecoService enderecoService;
    private final GeradorPedidoService geradorPedidoService;
    private final PagamentoService pagamentoService;
    private final PedidoMapper pedidoMapper;

    /** A caixa aberta do cliente (ou uma caixa vazia, se ele ainda não começou). */
    @Transactional(readOnly = true)
    public CaixaResposta minhaCaixa(Usuario cliente) {
        return caixaAberta(cliente).map(this::paraResposta).orElseGet(this::caixaVazia);
    }

    /** Coloca pacotes de um café na caixa (soma se o mesmo café e moagem já estiverem lá). */
    @Transactional
    public CaixaResposta adicionar(Usuario cliente, AdicionarItemCaixaRequisicao req) {
        int quantidade = req.quantidade() == null ? 1 : req.quantidade();
        Caixa caixa = caixaAberta(cliente).orElseGet(() -> novaCaixa(cliente));
        Cafe cafe = cafeConsultaService.buscarEntidade(req.cafeId());
        if (!cafe.isVisivelNoCatalogo()) {
            throw new RegraNegocioException("Este café não está disponível no momento.");
        }
        exigirCapacidade(caixa.getTotalPacotes() + quantidade);
        exigirEstoque(cafe, pacotesDoCafe(caixa, cafe) + quantidade);

        Optional<ItemCaixa> existente = buscarItem(caixa, cafe, req.moagem());
        if (existente.isPresent()) {
            existente.get().setQuantidade(existente.get().getQuantidade() + quantidade);
        } else {
            ItemCaixa item = new ItemCaixa();
            item.setCaixa(caixa);
            item.setCafe(cafe);
            item.setMoagem(req.moagem());
            item.setQuantidade(quantidade);
            caixa.getItens().add(item);
        }
        // Caixa nova: persist (em cascata grava o item). Caixa existente: flush grava o item novo.
        // Nos dois casos os ids ficam preenchidos antes de montar a resposta.
        if (caixa.getId() == null) {
            caixaRepository.save(caixa);
        } else {
            caixaRepository.flush();
        }
        return paraResposta(caixa);
    }

    /** Muda quantidade e/ou moagem de um item. Se a nova moagem já existir para o café, junta os dois. */
    @Transactional
    public CaixaResposta alterar(Usuario cliente, Long itemId, AlterarItemCaixaRequisicao req) {
        Caixa caixa = exigirCaixaAberta(cliente);
        ItemCaixa item = buscarItemPorId(caixa, itemId);
        int diferenca = req.quantidade() - item.getQuantidade();
        exigirCapacidade(caixa.getTotalPacotes() + diferenca);
        exigirEstoque(item.getCafe(), pacotesDoCafe(caixa, item.getCafe()) + diferenca);

        Moagem novaMoagem = req.moagem() != null ? req.moagem() : item.getMoagem();
        Optional<ItemCaixa> mesmoCafeEMoagem = buscarItem(caixa, item.getCafe(), novaMoagem)
                .filter(outro -> !outro.getId().equals(item.getId()));
        if (mesmoCafeEMoagem.isPresent()) {
            // Junta no item que já existe e remove este (evita dois itens iguais).
            mesmoCafeEMoagem.get().setQuantidade(mesmoCafeEMoagem.get().getQuantidade() + req.quantidade());
            caixa.getItens().remove(item);
        } else {
            item.setQuantidade(req.quantidade());
            item.setMoagem(novaMoagem);
        }
        return paraResposta(caixa);
    }

    @Transactional
    public CaixaResposta remover(Usuario cliente, Long itemId) {
        Caixa caixa = exigirCaixaAberta(cliente);
        caixa.getItens().remove(buscarItemPorId(caixa, itemId));
        return paraResposta(caixa);
    }

    @Transactional
    public CaixaResposta esvaziar(Usuario cliente) {
        caixaAberta(cliente).ifPresent(caixa -> caixa.getItens().clear());
        return caixaVazia();
    }

    /**
     * Fecha a caixa: confere as regras de novo (o estoque pode ter mudado), gera o pedido
     * aguardando pagamento e o pagamento pendente.
     */
    @Transactional
    public PedidoResposta fechar(Usuario cliente, FecharCaixaRequisicao req) {
        Caixa caixa = exigirCaixaAberta(cliente);
        int pacotes = caixa.getTotalPacotes();
        if (!calculadora.podeFechar(pacotes)) {
            throw new RegraNegocioException("A caixa precisa ter de " + CalculadoraCaixa.MINIMO_PACOTES + " a "
                    + CalculadoraCaixa.MAXIMO_PACOTES + " pacotes (hoje tem " + pacotes + ").");
        }
        List<String> indisponiveis = caixa.getItens().stream()
                .filter(item -> !itemDisponivel(caixa, item))
                .map(item -> item.getCafe().getNome())
                .distinct()
                .toList();
        if (!indisponiveis.isEmpty()) {
            throw new RegraNegocioException("Estes cafés não estão mais disponíveis na quantidade escolhida: "
                    + String.join(", ", indisponiveis) + ". Ajuste a caixa para continuar.");
        }
        Endereco endereco = enderecoService.buscarDoUsuario(cliente, req.enderecoId());

        List<LinhaPedido> linhas = caixa.getItens().stream()
                .map(i -> new LinhaPedido(i.getCafe(), i.getMoagem(), i.getQuantidade(), i.getCafe().getPrecoPacote()))
                .toList();
        BigDecimal subtotal = subtotal(caixa);
        BigDecimal percentual = calculadora.percentualDesconto(pacotes);
        BigDecimal comDesconto = subtotal.subtract(Dinheiro.percentual(subtotal, percentual));
        BigDecimal frete = calculadora.frete(comDesconto, pacotes);

        Pedido pedido = geradorPedidoService.gerarDeCaixa(cliente, endereco, linhas, percentual, frete);
        Pagamento pagamento = pagamentoService.criarPendente(cliente, TipoReferenciaPagamento.PEDIDO, pedido.getId(),
                pedido.getTotal(), req.metodoPagamento());
        caixa.setStatus(StatusCaixa.FINALIZADA);

        return pedidoMapper.paraResposta(pedido, new PagamentoResumo(pagamento.getId(), pagamento.getValor(),
                pagamento.getMetodo(), pagamento.getStatus(), pagamento.getPagoEm()));
    }

    // ------------------------------------------------------------------ apoio

    private Optional<Caixa> caixaAberta(Usuario cliente) {
        return caixaRepository.findFirstByClienteIdAndStatusOrderByIdDesc(cliente.getId(), StatusCaixa.ABERTA);
    }

    private Caixa exigirCaixaAberta(Usuario cliente) {
        return caixaAberta(cliente).orElseThrow(() -> new RecursoNaoEncontradoException("Sua caixa está vazia."));
    }

    private Caixa novaCaixa(Usuario cliente) {
        Caixa caixa = new Caixa();
        caixa.setCliente(cliente);
        return caixa;
    }

    private Optional<ItemCaixa> buscarItem(Caixa caixa, Cafe cafe, Moagem moagem) {
        return caixa.getItens().stream()
                .filter(i -> i.getCafe().getId().equals(cafe.getId()) && i.getMoagem() == moagem)
                .findFirst();
    }

    private ItemCaixa buscarItemPorId(Caixa caixa, Long itemId) {
        return caixa.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Item da caixa", itemId));
    }

    /** Pacotes de um café na caixa somando todas as moagens (para conferir o estoque). */
    private int pacotesDoCafe(Caixa caixa, Cafe cafe) {
        return caixa.getItens().stream()
                .filter(i -> i.getCafe().getId().equals(cafe.getId()))
                .mapToInt(ItemCaixa::getQuantidade)
                .sum();
    }

    private void exigirCapacidade(int totalPacotes) {
        if (totalPacotes > CalculadoraCaixa.MAXIMO_PACOTES) {
            throw new RegraNegocioException("A caixa comporta no máximo " + CalculadoraCaixa.MAXIMO_PACOTES + " pacotes.");
        }
    }

    private void exigirEstoque(Cafe cafe, int quantidadeTotal) {
        if (cafe.getEstoque() < quantidadeTotal) {
            throw new RegraNegocioException("Só temos " + cafe.getEstoque() + " pacote(s) de \"" + cafe.getNome() + "\" no momento.");
        }
    }

    private boolean itemDisponivel(Caixa caixa, ItemCaixa item) {
        return item.getCafe().isVisivelNoCatalogo() && item.getCafe().getEstoque() >= pacotesDoCafe(caixa, item.getCafe());
    }

    private BigDecimal subtotal(Caixa caixa) {
        return caixa.getItens().stream()
                .map(i -> i.getCafe().getPrecoPacote().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .reduce(Dinheiro.ZERO, BigDecimal::add);
    }

    private CaixaResposta paraResposta(Caixa caixa) {
        Map<Long, Boolean> disponibilidade = caixa.getItens().stream()
                .collect(Collectors.toMap(ItemCaixa::getId, i -> itemDisponivel(caixa, i), (a, b) -> a));
        List<ItemCaixaResposta> itens = caixa.getItens().stream()
                .map(i -> new ItemCaixaResposta(i.getId(), cafeMapper.paraResumo(i.getCafe()), i.getMoagem(),
                        i.getQuantidade(), i.getCafe().getPrecoPacote(),
                        Dinheiro.arredondar(i.getCafe().getPrecoPacote().multiply(BigDecimal.valueOf(i.getQuantidade()))),
                        disponibilidade.getOrDefault(i.getId(), true)))
                .toList();
        int pacotes = caixa.getTotalPacotes();
        BigDecimal subtotal = Dinheiro.arredondar(subtotal(caixa));
        BigDecimal percentual = calculadora.percentualDesconto(pacotes);
        BigDecimal desconto = Dinheiro.percentual(subtotal, percentual);
        BigDecimal comDesconto = subtotal.subtract(desconto);
        BigDecimal frete = calculadora.frete(comDesconto, pacotes);
        boolean todosDisponiveis = !disponibilidade.containsValue(false);

        return new CaixaResposta(caixa.getId(), itens, pacotes, CalculadoraCaixa.MINIMO_PACOTES,
                CalculadoraCaixa.MAXIMO_PACOTES, subtotal, percentual, desconto, frete, comDesconto.add(frete),
                calculadora.pacotesParaProximoDesconto(pacotes), calculadora.proximoPercentual(pacotes),
                CalculadoraCaixa.FRETE_GRATIS_A_PARTIR_DE, calculadora.faltaParaFreteGratis(comDesconto),
                calculadora.podeFechar(pacotes) && todosDisponiveis);
    }

    private CaixaResposta caixaVazia() {
        return new CaixaResposta(null, List.of(), 0, CalculadoraCaixa.MINIMO_PACOTES, CalculadoraCaixa.MAXIMO_PACOTES,
                Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.ZERO,
                calculadora.pacotesParaProximoDesconto(0), calculadora.proximoPercentual(0),
                CalculadoraCaixa.FRETE_GRATIS_A_PARTIR_DE, CalculadoraCaixa.FRETE_GRATIS_A_PARTIR_DE, false);
    }
}
