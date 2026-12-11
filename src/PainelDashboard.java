package Padaria.src;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PainelDashboard extends JPanel {
    private GestaoService service;
    private JPanel painelAlertas;
    private JLabel lblStock, lblTipos, lblAlertas, lblVendas;
    private float hue[]= {0f};

    public PainelDashboard() {
        this.service = GestaoService.getInstance();
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
    }

    private void construirUI() {
        // Cabeçalho
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Cores.FUNDO_PRINCIPAL);

        JLabel titulo = new JLabel("Sistema de gestao de Padaria");
        titulo.setFont(new Font("Georgia", Font.BOLD, 24));

        Timer timer = new Timer(30, e->
        {
            hue[0]+= 0.005f;

            if(hue[0]>1f)
                hue[0]=0f;

            Color color = Color.getHSBColor(hue[0], 1, 1);
            titulo.setForeground(color);
        });
        timer.start();
        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy HH:mm"));
        JLabel dataLabel = new JLabel(dataHora);
        dataLabel.setFont(Cores.FONTE_PEQUENA);
        dataLabel.setForeground(Cores.TEXTO_MUTED);

        header.add(titulo, BorderLayout.WEST);
        header.add(dataLabel, BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(header, BorderLayout.NORTH);

        // Conteúdo central
        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(Cores.FUNDO_PRINCIPAL);

        // Métricas
        JPanel metricas = new JPanel(new GridLayout(1, 4, 10, 0));
        metricas.setBackground(Cores.FUNDO_PRINCIPAL);
        lblStock  = criarLabelMetrica("0 un.");
        lblTipos  = criarLabelMetrica("0");
        lblAlertas= criarLabelMetrica("0");
        lblVendas = criarLabelMetrica("0,00 MT");
        metricas.add(criarCardMetrica("📦 Total em Stock",   lblStock,  Cores.INFO));
        metricas.add(criarCardMetrica("🍞 Tipos de Pão",     lblTipos,  Cores.PRIMARIO));
        metricas.add(criarCardMetrica("⚠  Alertas",          lblAlertas,Cores.AVISO));
        metricas.add(criarCardMetrica("💰 Total Vendas",      lblVendas, Cores.SUCESSO));
        centro.add(metricas, BorderLayout.NORTH);

        // Parte inferior: Alertas + Movimentações recentes
        JPanel inferior = new JPanel(new GridLayout(1, 2, 10, 0));
        inferior.setBackground(Cores.FUNDO_PRINCIPAL);
        inferior.add(criarPainelAlertasDetalhes());
        inferior.add(criarPainelMovimentacoesRecentes());
        centro.add(inferior, BorderLayout.CENTER);

        // Capacidade
        centro.add(criarPainelCapacidade(), BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);
        atualizar();
    }

    private JLabel criarLabelMetrica(String valor) {
        JLabel lbl = new JLabel(valor);
        lbl.setFont(new Font("Arial", Font.BOLD, 22));
        return lbl;
    }

    private JPanel criarCardMetrica(String titulo, JLabel lblValor, Color cor) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(Cores.FUNDO_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, cor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Cores.BORDA),
                        BorderFactory.createEmptyBorder(18, 15, 18, 15))));
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(Cores.FONTE_LABEL);
        lblTit.setForeground(Cores.TEXTO_MUTED);
        lblValor.setForeground(cor);
        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private JPanel criarPainelAlertasDetalhes() {
        JPanel painel = ComponentesUI.criarCard("⚠  Alertas de Stock Crítico");
        painel.setLayout(new BorderLayout());
        painelAlertas = new JPanel();
        painelAlertas.setLayout(new BoxLayout(painelAlertas, BoxLayout.Y_AXIS));
        painelAlertas.setBackground(Cores.FUNDO_CARD);
        JScrollPane scroll = new JScrollPane(painelAlertas);
        scroll.setBorder(null);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelMovimentacoesRecentes() {
        JPanel painel = ComponentesUI.criarCard("🕒  Últimas Movimentações");
        painel.setLayout(new BorderLayout());

        String[] cols = {"Tipo", "Pão", "Qtd", "Valor(MT)", "Data"};
        javax.swing.table.DefaultTableModel modelo = new javax.swing.table.DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        List<Movimentacao> movs = service.listarMovimentacoes();
        int inicio = Math.max(0, movs.size() - 8);
        for (int i = movs.size() - 1; i >= inicio; i--) {
            Movimentacao m = movs.get(i);
            modelo.addRow(new Object[]{
                m.getTipo(), m.getPao().getNome(), m.getQuantidade(),
                String.format("%.2f", m.getValorTotal()),
                m.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))
            });
        }
        JTable tabela = ComponentesUI.criarTabela(modelo);
        painel.add(ComponentesUI.criarScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelCapacidade() {
        JPanel painel = ComponentesUI.criarCard("🏭  Capacidade de Produção Diária");
        painel.setLayout(new GridLayout(1, 4, 15, 0));

        int estoque = service.getTotalEstoque();
        int max = service.getCapacidadeMaxima();
        double ocup = max > 0 ? (double) estoque / max * 100 : 0;

        adicionarInfoCapacidade(painel, "Fornadas/Dia", service.getMaxFornadasDia() + " fornadas", Cores.INFO);
        adicionarInfoCapacidade(painel, "Unidades/Fornada", service.getCapacidadeFornada() + " un.", Cores.PRIMARIO);
        adicionarInfoCapacidade(painel, "Capacidade Máx.", service.getCapacidadeMaxima() + " un./dia", Cores.SUCESSO);
        adicionarInfoCapacidade(painel, "Ocupação Actual", String.format("%.1f%%", ocup),
                ocup > 80 ? Cores.SUCESSO : ocup > 40 ? Cores.AVISO : Cores.ERRO);

        return painel;
    }

    private void adicionarInfoCapacidade(JPanel parent, String titulo, String valor, Color cor) {
        JPanel item = new JPanel(new BorderLayout(0, 3));
        item.setBackground(Cores.FUNDO_CARD);
        JLabel t = new JLabel(titulo);
        t.setFont(Cores.FONTE_PEQUENA);
        t.setForeground(Cores.TEXTO_MUTED);
        JLabel v = new JLabel(valor);
        v.setFont(new Font("Arial", Font.BOLD, 14));
        v.setForeground(cor);
        item.add(t, BorderLayout.NORTH);
        item.add(v, BorderLayout.CENTER);
        parent.add(item);
    }

    public void atualizar() {
        service.verificarAlertas();
        lblStock.setText(service.getTotalEstoque() + " un.");
        lblTipos.setText(service.listarPaes().size() + " tipos");
        int numAlertas = service.totalAlertas();
        lblAlertas.setText(numAlertas + (numAlertas == 1 ? " alerta" : " alertas"));
        lblAlertas.setForeground(numAlertas > 0 ? Cores.AVISO : Cores.SUCESSO);
        lblVendas.setText(String.format("%.2f MT", service.calcularTotalVendas()));

        // Atualizar painel alertas
        painelAlertas.removeAll();
        List<String> alertas = service.listarAlertas();
        if (alertas.isEmpty()) {
            JLabel ok = new JLabel("  ✓ Nenhum alerta no momento.");
            ok.setFont(Cores.FONTE_CORPO);
            ok.setForeground(Cores.SUCESSO);
            ok.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
            painelAlertas.add(ok);
        } else {
            for (String alerta : alertas) {
                JLabel lblAlerta = new JLabel("<html><body style='padding:4px'>" + alerta + "</body></html>");
                lblAlerta.setFont(Cores.FONTE_PEQUENA);
                lblAlerta.setForeground(new Color(0x7D4E00));
                lblAlerta.setBackground(new Color(0xFFF3CD));
                lblAlerta.setOpaque(true);
                lblAlerta.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, Cores.AVISO),
                        BorderFactory.createEmptyBorder(5, 8, 5, 5)));
                lblAlerta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                painelAlertas.add(lblAlerta);
                painelAlertas.add(Box.createVerticalStrut(3));
            }
        }
        painelAlertas.revalidate();
        painelAlertas.repaint();
    }
}
