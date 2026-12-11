package Padaria.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelReposicao extends JPanel {
    private GestaoService service;
    private JTable tabelaPedidos, tabelaAlertas;
    private DefaultTableModel modeloPedidos, modeloAlertas;
    private JComboBox<Object> cmbPao, cmbFornecedor;
    private JSpinner spnQuantidade;
    private JTextArea txtObservacoes;
    private JComboBox<PedidoReposicao.Status> cmbStatus;
    private Runnable onAtualizar;

    public PainelReposicao(Runnable onAtualizar) {
        this.service = GestaoService.getInstance();
        this.onAtualizar = onAtualizar;
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        atualizarTudo();
    }

    private void construirUI() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.setBackground(Cores.FUNDO_PRINCIPAL);
        painelTopo.add(ComponentesUI.criarTitulo("🔔  Reabastecimento & Alertas"));
        add(painelTopo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 0));
        centro.setBackground(Cores.FUNDO_PRINCIPAL);

        // Lado esquerdo: alertas + pedidos
        JPanel esquerda = new JPanel(new GridLayout(2, 1, 0, 10));
        esquerda.setBackground(Cores.FUNDO_PRINCIPAL);
        esquerda.add(criarPainelAlertas());
        esquerda.add(criarPainelPedidos());

        // Lado direito: novo pedido
        centro.add(esquerda);
        centro.add(criarPainelNovoPedido());
        add(centro, BorderLayout.CENTER);
    }

    private JPanel criarPainelAlertas() {
        JPanel painel = ComponentesUI.criarCard("⚠  Alertas de Stock Baixo");
        painel.setLayout(new BorderLayout());
        String[] cols = {"Pão", "Stock Actual", "Mínimo", "Diferença"};
        modeloAlertas = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaAlertas = ComponentesUI.criarTabela(modeloAlertas);
        tabelaAlertas.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) { c.setBackground(new Color(0xE8DAFF)); c.setForeground(new Color(0x3D1F6E)); }                setHorizontalAlignment(col > 0 ? CENTER : LEFT);
                return c;
            }
        });
        painel.add(ComponentesUI.criarScrollPane(tabelaAlertas), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelPedidos() {
        JPanel painel = ComponentesUI.criarCard("Pedidos de Reposição");
        painel.setLayout(new BorderLayout(0, 8));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        btnPanel.setBackground(Cores.FUNDO_CARD);
        JButton btnAprovar = ComponentesUI.criarBotaoSucesso("✓ Aprovar");
        JButton btnEntregar = ComponentesUI.criarBotao("📦 Entregue", Cores.INFO, Color.WHITE);
        JButton btnCancelar = ComponentesUI.criarBotaoDanger("✕ Cancelar");
        btnAprovar.addActionListener(e -> atualizarStatus(PedidoReposicao.Status.APROVADO));
        btnEntregar.addActionListener(e -> atualizarStatus(PedidoReposicao.Status.ENTREGUE));
        btnCancelar.addActionListener(e -> atualizarStatus(PedidoReposicao.Status.CANCELADO));
        btnPanel.add(btnAprovar); btnPanel.add(btnEntregar); btnPanel.add(btnCancelar);
        painel.add(btnPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Data", "Pão", "Fornecedor", "Qtd", "Status"};
        modeloPedidos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaPedidos = ComponentesUI.criarTabela(modeloPedidos);
        tabelaPedidos.getColumnModel().getColumn(0).setMaxWidth(40);
        tabelaPedidos.getColumnModel().getColumn(4).setMaxWidth(60);
        painel.add(ComponentesUI.criarScrollPane(tabelaPedidos), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelNovoPedido() {
        JPanel card = ComponentesUI.criarCard("Criar Pedido de Reposição");
        JPanel form = ComponentesUI.criarPainelFormulario();

        List<Pao> paes = service.listarPaes();
        Object[] itemsPao = new Object[paes.size() + 1];
        itemsPao[0] = "-- Seleccione o Pão --";
        for (int i = 0; i < paes.size(); i++) itemsPao[i+1] = paes.get(i);
        cmbPao = ComponentesUI.criarCombo(itemsPao);

        List<Fornecedor> forn = service.listarFornecedores();
        Object[] itemsForn = new Object[forn.size() + 1];
        itemsForn[0] = "-- Seleccione Fornecedor --";
        for (int i = 0; i < forn.size(); i++) itemsForn[i+1] = forn.get(i);
        cmbFornecedor = ComponentesUI.criarCombo(itemsForn);

        spnQuantidade = ComponentesUI.criarSpinner(1, 10000, 100);
        txtObservacoes = ComponentesUI.criarAreaTexto(4, 15);

        int y = 0;
        form.add(ComponentesUI.criarLabel("Pão:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbPao, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Fornecedor:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbFornecedor, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Quantidade:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(spnQuantidade, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Observações:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(new JScrollPane(txtObservacoes), ComponentesUI.criarGbc(1, y++, 1, true));

        // Info de capacidade
        JLabel lblInfo = new JLabel(
            "<html><small>Capacidade: " + service.getMaxFornadasDia() + " fornadas × "
            + service.getCapacidadeFornada() + " unid./fornada<br>"
            + "= " + service.getCapacidadeMaxima() + " unid./dia</small></html>");
        lblInfo.setFont(Cores.FONTE_PEQUENA);
        lblInfo.setForeground(Cores.TEXTO_MUTED);
        form.add(lblInfo, ComponentesUI.criarGbc(0, y++, 2, false));

        JButton btnCriar = ComponentesUI.criarBotaoPrimario("📋 Criar Pedido");
        btnCriar.addActionListener(e -> criarPedido());
        form.add(btnCriar, ComponentesUI.criarGbc(0, y, 2, false));

        card.add(form, BorderLayout.NORTH);
        return card;
    }

    private void criarPedido() {
        Object selPao = cmbPao.getSelectedItem();
        Object selForn = cmbFornecedor.getSelectedItem();
        if (!(selPao instanceof Pao)) { ComponentesUI.mostrarErro(this, "Seleccione um pão!"); return; }
        if (!(selForn instanceof Fornecedor)) { ComponentesUI.mostrarErro(this, "Seleccione um fornecedor!"); return; }
        Pao pao = (Pao) selPao;
        Fornecedor forn = (Fornecedor) selForn;
        int qtd = (int) spnQuantidade.getValue();
        String obs = txtObservacoes.getText().trim();

        service.criarPedidoReposicao(new PedidoReposicao(pao, forn, qtd, obs));
        ComponentesUI.mostrarSucesso(this, "Pedido de reposição criado!");
        atualizarTudo();
        if (onAtualizar != null) onAtualizar.run();
    }

    private void atualizarStatus(PedidoReposicao.Status novoStatus) {
        int row = tabelaPedidos.getSelectedRow();
        if (row < 0) { ComponentesUI.mostrarErro(this, "Seleccione um pedido!"); return; }
        int id = (int) modeloPedidos.getValueAt(row, 0);
        List<PedidoReposicao> pedidos = service.listarPedidos();
        PedidoReposicao pedido = pedidos.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
        if (pedido == null) return;
        service.atualizarStatusPedido(pedido, novoStatus);
        ComponentesUI.mostrarSucesso(this, "Status actualizado: " + novoStatus);
        atualizarTudo();
        if (onAtualizar != null) onAtualizar.run();
    }

    public void atualizarTudo() {
        // Alertas
        modeloAlertas.setRowCount(0);
        for (Pao p : service.getPaesAbaixoMinimo()) {
            modeloAlertas.addRow(new Object[]{
                p.getNome(), p.getQuantidade(), p.getQuantidadeMinima(),
                p.getQuantidadeMinima() - p.getQuantidade()
            });
        }
        // Pedidos
        modeloPedidos.setRowCount(0);
        List<PedidoReposicao> pedidos = service.listarPedidos();
        for (int i = pedidos.size() - 1; i >= 0; i--) {
            PedidoReposicao p = pedidos.get(i);
            modeloPedidos.addRow(new Object[]{
                p.getId(), p.getDataPedidoFormatada(), p.getPao().getNome(),
                p.getFornecedor().getNome(), p.getQuantidadeSolicitada(), p.getStatus()
            });
        }
        // Atualizar combos
        atualizarCombos();
    }

    private void atualizarCombos() {
        cmbPao.removeAllItems(); cmbPao.addItem("-- Seleccione o Pão --");
        for (Pao p : service.listarPaes()) cmbPao.addItem(p);
        cmbFornecedor.removeAllItems(); cmbFornecedor.addItem("-- Seleccione Fornecedor --");
        for (Fornecedor f : service.listarFornecedores()) cmbFornecedor.addItem(f);
    }
}
