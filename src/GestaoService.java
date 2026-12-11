package Padaria.src;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class GestaoService {
    private static GestaoService instancia;

    private FilaLigada<Pao> filaPaes;
    private FilaLigada<Fornecedor> filaFornecedores;
    private FilaLigada<Movimentacao> filaMovimentacoes;
    private FilaLigada<PedidoReposicao> filaPedidos;
    private FilaLigada<String> filaAlertas;
    private FilaLigada<VendaCliente> filaVendas;

    private static final int CAPACIDADE_FORNADA = 100;
    private static final int MAX_FORNADAS_DIA = 10;
    private static final int ESTOQUE_MAX = CAPACIDADE_FORNADA * MAX_FORNADAS_DIA;
    private final Random random = new Random();

    private GestaoService() {
        filaPaes = new FilaLigada<>();
        filaFornecedores = new FilaLigada<>();
        filaMovimentacoes = new FilaLigada<>();
        filaPedidos = new FilaLigada<>();
        filaAlertas = new FilaLigada<>();
        filaVendas = new FilaLigada<>();
        carregarDados();
    }

    public static GestaoService getInstance() {
        if (instancia == null) instancia = new GestaoService();
        return instancia;
    }

    // ===== PERSISTÊNCIA =====

    private void carregarDados() {
        ArquivoPersistencia.garantirDiretorio();
        carregarFornecedoresPadraoSeVazio();
        carregarPaes();
        carregarMovimentacoes();
        carregarFilaVendas();
        if (filaPaes.estaVazia()) carregarPaesIniciais();
        verificarAlertas();
    }

    private void carregarFornecedoresPadraoSeVazio() {
        if (!filaFornecedores.estaVazia()) return;
        filaFornecedores.enfileirar(new Fornecedor("Moagem Central Lda", "+258841112222",
                "Av. Eduardo Mondlane, 45, Maputo", "30 dias", "Farinha de trigo branca"));
        filaFornecedores.enfileirar(new Fornecedor("Grãos & Vida", "+258823334444",
                "Rua da Resistência, 12, Matola", "15 dias", "Farinha castanha, fermento"));
        filaFornecedores.enfileirar(new Fornecedor("AgroSul Moçambique", "+258865556666",
                "Av. das FPLM, 89, Maputo", "À vista", "Sal, açúcar, fermento"));
    }

    private void carregarPaesIniciais() {
        filaPaes.enfileirar(new Pao("Pão Normal Branco", 0.1, Apresentacao.NORMAL, TipoFarinha.BRANCA, 350, 50, 1));
        filaPaes.enfileirar(new Pao("Pão de Forma Branco", 0.5, Apresentacao.DE_FORMA, TipoFarinha.BRANCA, 120, 20, 1));
        filaPaes.enfileirar(new Pao("Pão Integral Castanho", 0.2, Apresentacao.NORMAL, TipoFarinha.CASTANHA, 80, 30, 2));
        filaPaes.enfileirar(new Pao("Pão de Forma Integral", 0.5, Apresentacao.DE_FORMA, TipoFarinha.CASTANHA, 45, 20, 2));
        guardarPaes();
    }

    private void carregarPaes() {
        List<String> linhas = ArquivoPersistencia.lerLinhas(ArquivoPersistencia.FICHEIRO_PAES);
        int maxId = 0;
        for (String linha : linhas) {
            if (linha.trim().isEmpty() || linha.startsWith("#")) continue;
            try {
                Pao p = Pao.fromLinhaArquivo(linha.trim());
                filaPaes.enfileirar(p);
                if (p.getId() > maxId) maxId = p.getId();
            } catch (Exception e) {
                System.err.println("Linha de pão ignorada: " + linha);
            }
        }
        if (maxId > 0) Pao.definirProximoId(maxId + 1);
    }

    private void carregarMovimentacoes() {
        List<String> linhas = ArquivoPersistencia.lerLinhas(ArquivoPersistencia.FICHEIRO_MOVIMENTACOES);
        int maxId = 0;
        for (String linha : linhas) {
            if (linha.trim().isEmpty()) continue;
            try {
                String[] p = linha.split(";", -1);
                int paoId = Integer.parseInt(p[2]);
                Pao pao = buscarPaoPorId(paoId);
                if (pao == null) continue;
                Movimentacao m = Movimentacao.fromLinhaArquivo(linha.trim(), pao);
                filaMovimentacoes.enfileirar(m);
                if (m.getId() > maxId) maxId = m.getId();
            } catch (Exception e) {
                System.err.println("Linha de movimentação ignorada: " + linha);
            }
        }
        if (maxId > 0) Movimentacao.definirProximoId(maxId + 1);
    }

    private void carregarFilaVendas() {
        List<String> linhas = ArquivoPersistencia.lerLinhas(ArquivoPersistencia.FICHEIRO_FILA_VENDAS);
        int maxId = 0;
        for (String linha : linhas) {
            if (linha.trim().isEmpty()) continue;
            try {
                VendaCliente v = parseVendaFila(linha.trim());
                if (v != null && v.getEstado() == VendaCliente.Estado.PENDENTE) {
                    filaVendas.enfileirar(v);
                    if (v.getId() > maxId) maxId = v.getId();
                }
            } catch (Exception e) {
                System.err.println("Linha de fila ignorada: " + linha);
            }
        }
        if (maxId > 0) VendaCliente.definirProximoId(maxId + 1);
    }

    private VendaCliente parseVendaFila(String linha) {
        String[] p = linha.split(";", -1);
        if (p.length < 13) return null;
        int id = Integer.parseInt(p[0]);
        String senha = p[1];
        String nome = p[2];
        String contacto = p[3];
        boolean rev = Boolean.parseBoolean(p[4]);
        TipoFarinha tf = TipoFarinha.valueOf(p[5]);
        Apresentacao ap = Apresentacao.valueOf(p[6]);
        int paoId = Integer.parseInt(p[7]);
        Pao pao = buscarPaoPorId(paoId);
        if (pao == null) return null;
        int qtd = Integer.parseInt(p[8]);
        double vu = Double.parseDouble(p[9]);
        double vt = Double.parseDouble(p[10]);
        VendaCliente.Estado est = VendaCliente.Estado.valueOf(p[11]);
        LocalDateTime dt = LocalDateTime.parse(p[12]);
        return new VendaCliente(id, senha, nome, contacto, rev, ap, tf, pao, qtd, vu, vt, est, dt);
    }

    public void guardarPaes() {
        List<String> linhas = new ArrayList<>();
        linhas.add("# Formato: Farinha;Forma;massa;id;nome;quantidade;minimo;fornada");
        for (Pao p : filaPaes.paraLista()) {
            linhas.add(p.paraLinhaArquivo());
        }
        ArquivoPersistencia.escreverLinhas(ArquivoPersistencia.FICHEIRO_PAES, linhas);
    }

    private void guardarFilaVendas() {
        List<String> linhas = new ArrayList<>();
        for (VendaCliente v : filaVendas.paraLista()) {
            if (v.getEstado() == VendaCliente.Estado.PENDENTE) {
                linhas.add(v.paraLinhaFila());
            }
        }
        ArquivoPersistencia.escreverLinhas(ArquivoPersistencia.FICHEIRO_FILA_VENDAS, linhas);
    }

    private void guardarMovimentacoes() {
        List<String> linhas = new ArrayList<>();
        linhas.add("# id;tipo;paoId;qtd;desc;rev;valor;dataHora");
        for (Movimentacao m : filaMovimentacoes.paraLista()) {
            linhas.add(m.paraLinhaArquivo());
        }
        ArquivoPersistencia.escreverLinhas(ArquivoPersistencia.FICHEIRO_MOVIMENTACOES, linhas);
    }

    private void registarHistoricoVenda(VendaCliente venda) {
        ArquivoPersistencia.acrescentarLinha(ArquivoPersistencia.FICHEIRO_VENDAS, venda.paraLinhaHistorico());
    }

    private void registarHistoricoReposicao(PedidoReposicao pedido) {
        ArquivoPersistencia.acrescentarLinha(ArquivoPersistencia.FICHEIRO_REPOSICAO, pedido.paraLinhaHistorico());
    }

    // ===== GESTÃO DE PÃES =====

    public void cadastrarPao(Pao pao) {
        filaPaes.enfileirar(pao);
        registrarMovimentacao(Movimentacao.Tipo.ENTRADA, pao, pao.getQuantidade(),
                "Cadastro inicial do produto", false);
        guardarPaes();
        verificarAlertas();
    }

    public void atualizarPao(Pao paoAtualizado) {
        guardarPaes();
        verificarAlertas();
    }

    public void removerPao(Pao pao) {
        filaPaes.remover(pao);
        guardarPaes();
    }

    public List<Pao> listarPaes() {
        return filaPaes.paraLista();
    }

    public Pao buscarPaoPorId(int id) {
        return filaPaes.paraLista().stream()
                .filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public Pao buscarPaoPorCaracteristicas(TipoFarinha farinha, Apresentacao apresentacao) {
        return filaPaes.paraLista().stream()
                .filter(p -> p.getTipoFarinha() == farinha && p.getApresentacao() == apresentacao)
                .findFirst()
                .orElse(null);
    }

    // ===== VENDAS / FILA =====

    public String gerarSenhaUnica() {
        String senha;
        do {
            senha = String.format("%04d", 1000 + random.nextInt(9000));
        } while (senhaExisteNaFila(senha));
        return senha;
    }

    private boolean senhaExisteNaFila(String senha) {
        return filaVendas.paraLista().stream().anyMatch(v -> v.getSenha().equals(senha));
    }

    public String adicionarVendaFila(VendaCliente venda) {
        if (venda.getPao() == null) return "ERRO: Produto não encontrado no stock.";
        if (venda.getQuantidade() > venda.getPao().getQuantidade()) {
            return "ERRO: Stock insuficiente! Disponível: " + venda.getPao().getQuantidade();
        }
        if (venda.isRevendedor() && venda.getQuantidade() < 100) {
            return "AVISO: Revendedor deve comprar no mínimo 100 unidades!";
        }
        filaVendas.enfileirar(venda);
        guardarFilaVendas();
        return "OK";
    }

    public String concluirVenda(String senhaOuNome) {
        VendaCliente venda = buscarVendaPendente(senhaOuNome);
        if (venda == null) return "ERRO: Venda pendente não encontrada.";
        String resultado = registrarSaida(venda.getPao(), venda.getQuantidade(), venda.isRevendedor());
        if (resultado.startsWith("ERRO") || resultado.startsWith("AVISO")) return resultado;
        venda.setEstado(VendaCliente.Estado.CONCLUIDA);
        filaVendas.remover(venda);
        registarHistoricoVenda(venda);
        guardarFilaVendas();
        guardarPaes();
        return "OK";
    }

    public String removerDaFila(String senhaOuNome) {
        VendaCliente venda = buscarVendaPendente(senhaOuNome);
        if (venda == null) return "ERRO: Cliente não encontrado na fila.";
        venda.setEstado(VendaCliente.Estado.CANCELADA);
        filaVendas.remover(venda);
        registarHistoricoVenda(venda);
        guardarFilaVendas();
        return "OK";
    }

    public VendaCliente buscarVendaPendente(String senhaOuNome) {
        String termo = senhaOuNome.trim().toLowerCase();
        return filaVendas.paraLista().stream()
                .filter(v -> v.getEstado() == VendaCliente.Estado.PENDENTE)
                .filter(v -> v.getSenha().equalsIgnoreCase(termo)
                        || v.getNomeCliente().toLowerCase().contains(termo))
                .findFirst().orElse(null);
    }

    public List<VendaCliente> listarFilaVendas() {
        return filaVendas.paraLista().stream()
                .filter(v -> v.getEstado() == VendaCliente.Estado.PENDENTE)
                .collect(Collectors.toList());
    }

    public int tamanhoFilaVendas() {
        return (int) filaVendas.paraLista().stream()
                .filter(v -> v.getEstado() == VendaCliente.Estado.PENDENTE).count();
    }

    public double calcularPrecoPreview(TipoFarinha farinha, Apresentacao apresentacao, boolean revendedor, int quantidade) {
        Pao pao = buscarPaoPorCaracteristicas(farinha, apresentacao);
        if (pao == null) return 0;
        return pao.calcularPrecoVenda(revendedor) * quantidade;
    }

    // ===== MOVIMENTAÇÕES =====

    public String registrarEntrada(Pao pao, int quantidade, String descricao) {
        int novaQtd = pao.getQuantidade() + quantidade;
        if (novaQtd > ESTOQUE_MAX) {
            return "ERRO: Estoque excederia capacidade máxima de " + ESTOQUE_MAX + " unidades!";
        }
        pao.setQuantidade(novaQtd);
        registrarMovimentacao(Movimentacao.Tipo.ENTRADA, pao, quantidade, descricao, false);
        guardarPaes();
        verificarAlertas();
        return "OK";
    }

    public String registrarSaida(Pao pao, int quantidade, boolean revendedor) {
        if (quantidade > pao.getQuantidade()) {
            return "ERRO: Estoque insuficiente! Disponível: " + pao.getQuantidade();
        }
        if (revendedor && quantidade < 100) {
            return "AVISO: Revendedor deve comprar no mínimo 100 unidades!";
        }
        pao.setQuantidade(pao.getQuantidade() - quantidade);
        registrarMovimentacao(Movimentacao.Tipo.VENDA, pao, quantidade,
                revendedor ? "Venda para revendedor" : "Venda ao consumidor", revendedor);
        guardarPaes();
        verificarAlertas();
        return "OK";
    }

    public void registrarDevolucao(Pao pao, int quantidade, String motivo) {
        pao.setQuantidade(pao.getQuantidade() + quantidade);
        registrarMovimentacao(Movimentacao.Tipo.DEVOLUCAO, pao, quantidade, "Devolução: " + motivo, false);
        guardarPaes();
        verificarAlertas();
    }

    public void registrarAjuste(Pao pao, int novaQuantidade, String motivo) {
        int diff = novaQuantidade - pao.getQuantidade();
        pao.setQuantidade(novaQuantidade);
        registrarMovimentacao(Movimentacao.Tipo.AJUSTE, pao, Math.abs(diff),
                "Ajuste (" + (diff >= 0 ? "+" : "") + diff + "): " + motivo, false);
        guardarPaes();
        verificarAlertas();
    }

    private void registrarMovimentacao(Movimentacao.Tipo tipo, Pao pao, int qtd, String desc, boolean rev) {
        filaMovimentacoes.enfileirar(new Movimentacao(tipo, pao, qtd, desc, rev));
        guardarMovimentacoes();
    }

    public List<Movimentacao> listarMovimentacoes() {
        return filaMovimentacoes.paraLista();
    }

    public List<Movimentacao> listarMovimentacoesPorPao(int paoId) {
        return filaMovimentacoes.paraLista().stream()
                .filter(m -> m.getPao().getId() == paoId)
                .collect(Collectors.toList());
    }

    // ===== FORNECEDORES =====

    public void cadastrarFornecedor(Fornecedor fornecedor) {
        filaFornecedores.enfileirar(fornecedor);
    }

    public void removerFornecedor(Fornecedor fornecedor) {
        filaFornecedores.remover(fornecedor);
    }

    public List<Fornecedor> listarFornecedores() {
        return filaFornecedores.paraLista();
    }

    public Fornecedor buscarFornecedorPorId(int id) {
        return filaFornecedores.paraLista().stream()
                .filter(f -> f.getId() == id).findFirst().orElse(null);
    }

    // ===== PEDIDOS DE REPOSIÇÃO =====

    public void criarPedidoReposicao(PedidoReposicao pedido) {
        filaPedidos.enfileirar(pedido);
        pedido.getFornecedor().adicionarCompra(
                "Pedido #" + pedido.getId() + " - " + pedido.getPao().getNome()
                        + " x" + pedido.getQuantidadeSolicitada());
        registarHistoricoReposicao(pedido);
    }

    public void atualizarStatusPedido(PedidoReposicao pedido, PedidoReposicao.Status novoStatus) {
        pedido.setStatus(novoStatus);
        registarHistoricoReposicao(pedido);
        if (novoStatus == PedidoReposicao.Status.ENTREGUE) {
            registrarEntrada(pedido.getPao(), pedido.getQuantidadeSolicitada(),
                    "Reposição via pedido #" + pedido.getId());
        }
    }

    public List<PedidoReposicao> listarPedidos() {
        return filaPedidos.paraLista();
    }

    // ===== ALERTAS =====

    public void verificarAlertas() {
        filaAlertas.limpar();
        for (Pao pao : filaPaes.paraLista()) {
            if (pao.abaixoDoMinimo()) {
                filaAlertas.enfileirar("⚠ ALERTA: \"" + pao.getNome() + "\" abaixo do mínimo! "
                        + "Stock: " + pao.getQuantidade() + " / Mínimo: " + pao.getQuantidadeMinima());
            }
        }
    }

    public List<String> listarAlertas() {
        return filaAlertas.paraLista();
    }

    public int totalAlertas() {
        return filaAlertas.tamanho();
    }

    // ===== RELATÓRIOS =====

    public double calcularTotalVendas() {
        return filaMovimentacoes.paraLista().stream()
                .filter(m -> m.getTipo() == Movimentacao.Tipo.VENDA)
                .mapToDouble(Movimentacao::getValorTotal).sum();
    }

    public int calcularTotalUnidadesVendidas() {
        return filaMovimentacoes.paraLista().stream()
                .filter(m -> m.getTipo() == Movimentacao.Tipo.VENDA)
                .mapToInt(Movimentacao::getQuantidade).sum();
    }

    public List<Pao> getPaesAbaixoMinimo() {
        return filaPaes.paraLista().stream()
                .filter(Pao::abaixoDoMinimo).collect(Collectors.toList());
    }

    public int getTotalEstoque() {
        return filaPaes.paraLista().stream().mapToInt(Pao::getQuantidade).sum();
    }

    public String gerarRelatorioStock() {
        StringBuilder sb = new StringBuilder();
        sb.append("RELATÓRIO DE STOCK\n");
        sb.append("Gerado em: ").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        sb.append("=".repeat(60)).append("\n");
        for (Pao p : listarPaes()) {
            sb.append(String.format("%-30s | %s | %s | Qtd: %d | Mín: %d | %.2f MT\n",
                    p.getNome(), p.getApresentacao(), p.getTipoFarinha(),
                    p.getQuantidade(), p.getQuantidadeMinima(), p.getPrecoUnitario()));
        }
        sb.append("\nTotal em stock: ").append(getTotalEstoque()).append(" unidades\n");
        return sb.toString();
    }

    public String gerarRelatorioVendas() {
        StringBuilder sb = new StringBuilder();
        sb.append("RELATÓRIO DE VENDAS\n");
        sb.append("Gerado em: ").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        sb.append("=".repeat(60)).append("\n");
        List<String> historico = ArquivoPersistencia.lerLinhas(ArquivoPersistencia.FICHEIRO_VENDAS);
        for (String linha : historico) {
            if (!linha.trim().isEmpty() && !linha.startsWith("#")) {
                sb.append(linha).append("\n");
            }
        }
        sb.append("\n--- Resumo movimentações de venda ---\n");
        sb.append(String.format("Total vendido: %.2f MT\n", calcularTotalVendas()));
        sb.append(String.format("Unidades: %d\n", calcularTotalUnidadesVendidas()));
        return sb.toString();
    }

    public String gerarRelatorioReposicao() {
        StringBuilder sb = new StringBuilder();
        sb.append("RELATÓRIO DE REPOSIÇÃO\n");
        sb.append("Gerado em: ").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        sb.append("=".repeat(60)).append("\n");
        List<String> historico = ArquivoPersistencia.lerLinhas(ArquivoPersistencia.FICHEIRO_REPOSICAO);
        for (String linha : historico) {
            if (!linha.trim().isEmpty()) sb.append(linha).append("\n");
        }
        return sb.toString();
    }

    public String gerarRelatorioTendencias() {
        StringBuilder sb = new StringBuilder();
        sb.append("RELATÓRIO DE TENDÊNCIAS\n");
        sb.append("Gerado em: ").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        sb.append("=".repeat(60)).append("\n");
        sb.append(String.format("Receita total: %.2f MT\n", calcularTotalVendas()));
        sb.append(String.format("Stock actual: %d / %d\n", getTotalEstoque(), ESTOQUE_MAX));
        sb.append(String.format("Clientes na fila: %d\n", tamanhoFilaVendas()));
        return sb.toString();
    }

    public String exportarRelatorio(String tipo) {
        String nome;
        String conteudo;
        switch (tipo) {
            case "stock":
                nome = "relatorio_stock_" + timestamp() + ".txt";
                conteudo = gerarRelatorioStock();
                break;
            case "vendas":
                nome = "relatorio_vendas_" + timestamp() + ".txt";
                conteudo = gerarRelatorioVendas();
                break;
            case "reposicao":
                nome = "relatorio_reposicao_" + timestamp() + ".txt";
                conteudo = gerarRelatorioReposicao();
                break;
            default:
                nome = "relatorio_tendencias_" + timestamp() + ".txt";
                conteudo = gerarRelatorioTendencias();
                break;
        }
        ArquivoPersistencia.exportarRelatorio(nome, conteudo);
        return ArquivoPersistencia.caminhoRelatorioExportado(nome);
    }

    private String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }

    public int getCapacidadeMaxima() { return ESTOQUE_MAX; }
    public int getCapacidadeFornada() { return CAPACIDADE_FORNADA; }
    public int getMaxFornadasDia() { return MAX_FORNADAS_DIA; }
}
