package Padaria.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PainelRelatorios extends JPanel {
    private GestaoService service;

    public PainelRelatorios() {
        this.service = GestaoService.getInstance();
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
    }

    private void construirUI() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.setBackground(Cores.FUNDO_PRINCIPAL);
        painelTopo.add(ComponentesUI.criarTitulo("📊  Relatórios & Análises"));
        add(painelTopo, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Cores.FONTE_LABEL);
        tabs.setBackground(Cores.FUNDO_PRINCIPAL);
        tabs.addTab("📦 Stock", criarAbaStock());
        tabs.addTab("💰 Vendas", criarAbaVendas());
        tabs.addTab("🔄 Reposição", criarAbaReposicao());
        tabs.addTab("📈 Tendências", criarAbaTendencias());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel criarAbaStock() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(Cores.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Cards de resumo
        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setBackground(Cores.FUNDO_PRINCIPAL);
        cards.add(criarCardMetrica("Total em Stock", service.getTotalEstoque() + " unid.", Cores.INFO));
        cards.add(criarCardMetrica("Tipos de Pão", service.listarPaes().size() + " tipos", Cores.SUCESSO));
        cards.add(criarCardMetrica("Alertas Activos", service.totalAlertas() + " alertas",
                service.totalAlertas() > 0 ? Cores.AVISO : Cores.SUCESSO));
        painel.add(cards, BorderLayout.NORTH);

        // Tabela detalhada
        JPanel tabelaPanel = ComponentesUI.criarCard("Relatório Detalhado de Stock");
        tabelaPanel.setLayout(new BorderLayout(0, 8));

        JButton btnAtualizar = ComponentesUI.criarBotaoPrimario("↺ Actualizar");
        JButton btnExportar = ComponentesUI.criarBotaoSecundario("📄 Exportar .txt");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Cores.FUNDO_CARD);
        btnPanel.add(btnExportar);
        btnPanel.add(btnAtualizar);
        btnExportar.addActionListener(e -> exportarRelatorio("stock"));
        tabelaPanel.add(btnPanel, BorderLayout.NORTH);

        String[] cols = {"Pão", "Apresentação", "Farinha", "Qtd Actual", "Mín.", "Estado", "Preço Unit.(MT)"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabela = ComponentesUI.criarTabela(modelo);
        preencherTabelaStock(modelo);
        btnAtualizar.addActionListener(e -> preencherTabelaStock(modelo));
        tabelaPanel.add(ComponentesUI.criarScrollPane(tabela), BorderLayout.CENTER);
        painel.add(tabelaPanel, BorderLayout.CENTER);
        return painel;
    }

    private void preencherTabelaStock(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        for (Pao p : service.listarPaes()) {
            modelo.addRow(new Object[]{
                p.getNome(), p.getApresentacao(), p.getTipoFarinha(),
                p.getQuantidade(), p.getQuantidadeMinima(),
                p.abaixoDoMinimo() ? "⚠ BAIXO" : "✓ OK",
                String.format("%.2f", p.getPrecoUnitario())
            });
        }
    }

    private JPanel criarAbaVendas() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(Cores.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Métricas de vendas
        List<Movimentacao> vendas = service.listarMovimentacoes().stream()
                .filter(m -> m.getTipo() == Movimentacao.Tipo.VENDA)
                .collect(Collectors.toList());
        double totalVendas = vendas.stream().mapToDouble(Movimentacao::getValorTotal).sum();
        int totalUnidades = vendas.stream().mapToInt(Movimentacao::getQuantidade).sum();
        long vendasRevendedor = vendas.stream().filter(Movimentacao::isRevendedor).count();

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setBackground(Cores.FUNDO_PRINCIPAL);
        cards.add(criarCardMetrica("Total Vendido", String.format("%.2f MT", totalVendas), Cores.SUCESSO));
        cards.add(criarCardMetrica("Unidades Vendidas", totalUnidades + " un.", Cores.INFO));
        cards.add(criarCardMetrica("Vendas Revendedor", vendasRevendedor + " transacções", Cores.PRIMARIO));
        painel.add(cards, BorderLayout.NORTH);

        // Tabela de vendas
        JPanel tabelaPanel = ComponentesUI.criarCard("Análise de Vendas por Produto");
        tabelaPanel.setLayout(new BorderLayout());

        // Agrupar vendas por produto
        Map<String, Long> vendasPorProduto = vendas.stream()
                .collect(Collectors.groupingBy(m -> m.getPao().getNome(), Collectors.summingLong(Movimentacao::getQuantidade)));

        String[] cols = {"Produto", "Unidades Vendidas", "Receita (MT)", "% do Total"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Map.Entry<String, Long> entry : vendasPorProduto.entrySet()) {
            double receitaProd = vendas.stream()
                    .filter(m -> m.getPao().getNome().equals(entry.getKey()))
                    .mapToDouble(Movimentacao::getValorTotal).sum();
            double perc = totalVendas > 0 ? (receitaProd / totalVendas * 100) : 0;
            modelo.addRow(new Object[]{
                entry.getKey(), entry.getValue(),
                String.format("%.2f", receitaProd), String.format("%.1f%%", perc)
            });
        }

        if (modelo.getRowCount() == 0) {
            modelo.addRow(new Object[]{"(Nenhuma venda registada)", "", "", ""});
        }

        JPanel rodapeVendas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodapeVendas.setBackground(Cores.FUNDO_PRINCIPAL);
        JButton btnExportarVendas = ComponentesUI.criarBotaoSecundario("📄 Exportar relatório de vendas");
        btnExportarVendas.addActionListener(e -> exportarRelatorio("vendas"));
        rodapeVendas.add(btnExportarVendas);

        painel.add(tabelaPanel, BorderLayout.CENTER);
        painel.add(rodapeVendas, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaReposicao() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(Cores.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        List<PedidoReposicao> pedidos = service.listarPedidos();
        long pendentes = pedidos.stream().filter(p -> p.getStatus() == PedidoReposicao.Status.PENDENTE).count();
        long entregues = pedidos.stream().filter(p -> p.getStatus() == PedidoReposicao.Status.ENTREGUE).count();

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setBackground(Cores.FUNDO_PRINCIPAL);
        cards.add(criarCardMetrica("Total Pedidos", pedidos.size() + " pedidos", Cores.INFO));
        cards.add(criarCardMetrica("Pendentes", pendentes + " pedidos", Cores.AVISO));
        cards.add(criarCardMetrica("Entregues", entregues + " pedidos", Cores.SUCESSO));
        painel.add(cards, BorderLayout.NORTH);

        JPanel tabelaPanel = ComponentesUI.criarCard("Relatório de Pedidos de Reposição");
        tabelaPanel.setLayout(new BorderLayout());

        String[] cols = {"ID", "Data", "Pão", "Fornecedor", "Qtd Sol.", "Status"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (PedidoReposicao p : pedidos) {
            modelo.addRow(new Object[]{
                p.getId(), p.getDataPedidoFormatada(), p.getPao().getNome(),
                p.getFornecedor().getNome(), p.getQuantidadeSolicitada(), p.getStatus()
            });
        }
        if (modelo.getRowCount() == 0) modelo.addRow(new Object[]{"(Nenhum pedido)", "", "", "", "", ""});

        // Previsão de reabastecimento
        JTextArea txtPrevisao = ComponentesUI.criarAreaTexto(6, 40);
        txtPrevisao.setEditable(false);
        StringBuilder sb = new StringBuilder("PREVISÃO DE REABASTECIMENTO\n");
        sb.append("=".repeat(50)).append("\n");
        for (Pao p : service.getPaesAbaixoMinimo()) {
            int faltando = p.getQuantidadeMinima() - p.getQuantidade() + 50;
            int fornadas = (int) Math.ceil((double) faltando / service.getCapacidadeFornada());
            sb.append(String.format("%-25s → Precisa: %d un. (~%d fornadas)\n",
                    p.getNome(), faltando, fornadas));
        }
        if (service.getPaesAbaixoMinimo().isEmpty()) sb.append("✓ Todos os produtos acima do mínimo.");
        txtPrevisao.setText(sb.toString());

        JPanel split = new JPanel(new GridLayout(2, 1, 0, 10));
        split.setBackground(Cores.FUNDO_PRINCIPAL);
        split.add(ComponentesUI.criarScrollPane(ComponentesUI.criarTabela(modelo)));
        split.add(ComponentesUI.criarScrollPane(txtPrevisao));
        JPanel rodapeRepos = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodapeRepos.setBackground(Cores.FUNDO_PRINCIPAL);
        JButton btnExportarRepos = ComponentesUI.criarBotaoSecundario("📄 Exportar relatório de reposição");
        btnExportarRepos.addActionListener(e -> exportarRelatorio("reposicao"));
        rodapeRepos.add(btnExportarRepos);

        tabelaPanel.add(split, BorderLayout.CENTER);
        painel.add(tabelaPanel, BorderLayout.CENTER);
        painel.add(rodapeRepos, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaTendencias() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(Cores.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel card = ComponentesUI.criarCard("Análise de Tendências de Mercado");
        card.setLayout(new BorderLayout());

        JTextArea txtAnalize = ComponentesUI.criarAreaTexto(20, 60);
        txtAnalize.setEditable(false);
        txtAnalize.setFont(Cores.FONTE_MONO);

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════\n");
        sb.append("         RELATÓRIO DE TENDÊNCIAS - PADARIA MAPUTO\n");
        sb.append("═══════════════════════════════════════════════════════\n\n");

        List<Movimentacao> movs = service.listarMovimentacoes();
        List<Movimentacao> vendas = movs.stream()
                .filter(m -> m.getTipo() == Movimentacao.Tipo.VENDA).collect(Collectors.toList());

        // Produto mais vendido
        if (!vendas.isEmpty()) {
            Map<String, Long> freq = vendas.stream()
                    .collect(Collectors.groupingBy(m -> m.getPao().getNome(), Collectors.summingLong(Movimentacao::getQuantidade)));
            String maisVendido = freq.entrySet().stream()
                    .max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("N/A");
            sb.append("🏆 PRODUTO MAIS VENDIDO: ").append(maisVendido).append("\n\n");

            sb.append("📊 DISTRIBUIÇÃO DE VENDAS POR PRODUTO:\n");
            sb.append("─".repeat(50)).append("\n");
            int maxBar = 30;
            long maxQtd = freq.values().stream().max(Long::compareTo).orElse(1L);
            for (Map.Entry<String, Long> e : freq.entrySet()) {
                int barLen = (int) (e.getValue() * maxBar / maxQtd);
                sb.append(String.format("%-22s │%s %d un.\n",
                        e.getKey().length() > 22 ? e.getKey().substring(0, 19) + "..." : e.getKey(),
                        "█".repeat(barLen), e.getValue()));
            }
            sb.append("\n");

            double receitaTotal = vendas.stream().mapToDouble(Movimentacao::getValorTotal).sum();
            long totalUnid = vendas.stream().mapToLong(Movimentacao::getQuantidade).sum();
            double ticketMedio = totalUnid > 0 ? receitaTotal / vendas.size() : 0;

            sb.append("💰 INDICADORES FINANCEIROS:\n");
            sb.append("─".repeat(50)).append("\n");
            sb.append(String.format("   Receita Total:       %.2f MT\n", receitaTotal));
            sb.append(String.format("   Unidades Vendidas:   %d\n", totalUnid));
            sb.append(String.format("   Ticket Médio:        %.2f MT\n", ticketMedio));
            sb.append(String.format("   Nº Transacções:      %d\n\n", vendas.size()));
        } else {
            sb.append("(Sem dados de vendas suficientes para análise)\n\n");
        }

        sb.append("📦 CAPACIDADE DE PRODUÇÃO:\n");
        sb.append("─".repeat(50)).append("\n");
        sb.append(String.format("   Fornadas/dia:         %d\n", service.getMaxFornadasDia()));
        sb.append(String.format("   Unidades/fornada:     %d\n", service.getCapacidadeFornada()));
        sb.append(String.format("   Capacidade máx./dia:  %d unidades\n\n", service.getCapacidadeMaxima()));

        int estoque = service.getTotalEstoque();
        double utilizacao = (double) estoque / service.getCapacidadeMaxima() * 100;
        sb.append("🏭 OCUPAÇÃO DO STOCK:\n");
        sb.append("─".repeat(50)).append("\n");
        sb.append(String.format("   Stock actual:         %d unidades\n", estoque));
        sb.append(String.format("   Taxa de ocupação:     %.1f%%\n", utilizacao));
        int barLen = (int) (utilizacao * 40 / 100);
        sb.append("   [").append("█".repeat(barLen)).append("░".repeat(40 - barLen)).append("]\n\n");

        sb.append("⚠  RECOMENDAÇÕES:\n");
        sb.append("─".repeat(50)).append("\n");
        List<Pao> criticos = service.getPaesAbaixoMinimo();
        if (criticos.isEmpty()) {
            sb.append("   ✓ Todos os produtos estão dentro dos limites.\n");
        } else {
            for (Pao p : criticos) {
                sb.append(String.format("   → Repor urgente: %s (stock: %d, mín: %d)\n",
                        p.getNome(), p.getQuantidade(), p.getQuantidadeMinima()));
            }
        }
        sb.append("\n═══════════════════════════════════════════════════════\n");

        txtAnalize.setText(sb.toString());
        txtAnalize.setCaretPosition(0);
        card.add(ComponentesUI.criarScrollPane(txtAnalize), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setBackground(Cores.FUNDO_PRINCIPAL);
        JButton btnExportar = ComponentesUI.criarBotaoSecundario("📄 Exportar relatório de tendências");
        btnExportar.addActionListener(e -> exportarRelatorio("tendencias"));
        rodape.add(btnExportar);

        painel.add(card, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void exportarRelatorio(String tipo) {
        String caminho = service.exportarRelatorio(tipo);
        JOptionPane.showMessageDialog(this,
                "Relatório exportado com sucesso!\n\nFicheiro:\n" + caminho,
                "Exportação concluída",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel criarCardMetrica(String titulo, String valor, Color cor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Cores.FUNDO_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, cor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Cores.BORDA),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15))));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Cores.FONTE_PEQUENA);
        lblTitulo.setForeground(Cores.TEXTO_MUTED);
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Arial", Font.BOLD, 18));
        lblValor.setForeground(cor);
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public void atualizar() {
        removeAll();
        setLayout(new BorderLayout(10, 10));
        construirUI();
        revalidate();
        repaint();
    }
}
