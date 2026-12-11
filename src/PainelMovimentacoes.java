package Padaria.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelMovimentacoes extends JPanel {
    private GestaoService service;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JComboBox<Object> cmbPao;
    private JSpinner spnQuantidade;
    private JComboBox<String> cmbTipo;
    private JTextArea txtDescricao;
    private JCheckBox chkRevendedor;
    private JLabel lblPrecoTotal;
    private Runnable onAtualizar;

    public PainelMovimentacoes(Runnable onAtualizar) {
        this.service = GestaoService.getInstance();
        this.onAtualizar = onAtualizar;
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        atualizarTabela();
    }

    private void construirUI() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.setBackground(Cores.FUNDO_PRINCIPAL);
        painelTopo.add(ComponentesUI.criarTitulo("📦  Controlo de Inventário"));
        add(painelTopo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(600);
        split.setBackground(Cores.FUNDO_PRINCIPAL);
        split.setBorder(null);
        split.setDividerSize(6);
        split.setLeftComponent(criarPainelTabela());
        split.setRightComponent(criarPainelRegistro());
        add(split, BorderLayout.CENTER);
    }

    private JPanel criarPainelTabela() {
        JPanel painel = ComponentesUI.criarCard("Histórico de Movimentações");
        painel.setLayout(new BorderLayout(0, 8));

        String[] cols = {"ID", "Data/Hora", "Tipo", "Pão", "Qtd", "Valor (MT)", "Descrição"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = ComponentesUI.criarTabela(modeloTabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);
        tabela.getColumnModel().getColumn(2).setMaxWidth(90);
        tabela.getColumnModel().getColumn(4).setMaxWidth(60);
        tabela.getColumnModel().getColumn(5).setMaxWidth(90);
        painel.add(ComponentesUI.criarScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelRegistro() {
        JPanel card = ComponentesUI.criarCard("Registar Movimentação");
        JPanel form = ComponentesUI.criarPainelFormulario();

        // Preencher combo de pães
        List<Pao> paes = service.listarPaes();
        Object[] itemsPao = new Object[paes.size() + 1];
        itemsPao[0] = "-- Seleccione o Pão --";
        for (int i = 0; i < paes.size(); i++) itemsPao[i + 1] = paes.get(i);
        cmbPao = ComponentesUI.criarCombo(itemsPao);

        String[] tipos = {"ENTRADA (Fornada)", "SAÍDA/VENDA", "DEVOLUÇÃO", "AJUSTE"};
        cmbTipo = new JComboBox<>(tipos);
        cmbTipo.setFont(Cores.FONTE_CORPO);

        spnQuantidade = ComponentesUI.criarSpinner(1, 10000, 1);
        txtDescricao = ComponentesUI.criarAreaTexto(3, 15);
        chkRevendedor = new JCheckBox("Cliente Revendedor (≥100 un.)");
        chkRevendedor.setBackground(Cores.FUNDO_CARD);
        chkRevendedor.setFont(Cores.FONTE_CORPO);
        chkRevendedor.setForeground(Cores.TEXTO_ESCURO);

        lblPrecoTotal = new JLabel("0,00 MT");
        lblPrecoTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblPrecoTotal.setForeground(Cores.SUCESSO);

        // Preview preço
        ChangeListener precoCalc = e -> calcularPrecoPreview();
        cmbPao.addActionListener(e -> calcularPrecoPreview());
        spnQuantidade.addChangeListener(e -> calcularPrecoPreview());
        chkRevendedor.addActionListener(e -> calcularPrecoPreview());

        int y = 0;
        form.add(ComponentesUI.criarLabel("Pão:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbPao, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Tipo de Movimento:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbTipo, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Quantidade:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(spnQuantidade, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Descrição:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(new JScrollPane(txtDescricao), ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(chkRevendedor, ComponentesUI.criarGbc(0, y++, 2, false));

        JPanel precoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        precoPanel.setBackground(Cores.FUNDO_CARD);
        precoPanel.add(ComponentesUI.criarLabel("Valor Total: "));
        precoPanel.add(lblPrecoTotal);
        form.add(precoPanel, ComponentesUI.criarGbc(0, y++, 2, false));

        JButton btnRegistrar = ComponentesUI.criarBotaoPrimario("✓ Registar Movimentação");
        btnRegistrar.addActionListener(e -> registrarMovimentacao());
        form.add(btnRegistrar, ComponentesUI.criarGbc(0, y, 2, false));

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void calcularPrecoPreview() {
        Object sel = cmbPao.getSelectedItem();
        if (!(sel instanceof Pao)) { lblPrecoTotal.setText("0,00 MT"); return; }
        Pao pao = (Pao) sel;
        int qtd = (int) spnQuantidade.getValue();
        double preco = pao.calcularPrecoVenda(chkRevendedor.isSelected()) * qtd;
        lblPrecoTotal.setText(String.format("%.2f MT", preco));
    }

    private void registrarMovimentacao() {
        Object sel = cmbPao.getSelectedItem();
        if (!(sel instanceof Pao)) { ComponentesUI.mostrarErro(this, "Seleccione um pão!"); return; }
        Pao pao = (Pao) sel;
        int qtd = (int) spnQuantidade.getValue();
        String desc = txtDescricao.getText().trim();
        if (desc.isEmpty()) desc = "Sem descrição";
        boolean rev = chkRevendedor.isSelected();
        int tipoIdx = cmbTipo.getSelectedIndex();
        String resultado;

        switch (tipoIdx) {
            case 0: resultado = service.registrarEntrada(pao, qtd, desc); break;
            case 1: resultado = service.registrarSaida(pao, qtd, rev); break;
            case 2: service.registrarDevolucao(pao, qtd, desc); resultado = "OK"; break;
            default:
                String novoQtdStr = JOptionPane.showInputDialog(this, "Nova quantidade total:");
                if (novoQtdStr == null) return;
                try {
                    service.registrarAjuste(pao, Integer.parseInt(novoQtdStr), desc);
                    resultado = "OK";
                } catch (NumberFormatException e) { resultado = "ERRO: Valor inválido"; }
        }

        if (resultado.startsWith("ERRO")) {
            ComponentesUI.mostrarErro(this, resultado.substring(5));
        } else {
            if (resultado.startsWith("AVISO")) ComponentesUI.mostrarErro(this, resultado.substring(6));
            else ComponentesUI.mostrarSucesso(this, "Movimentação registada com sucesso!");
            atualizarTabela();
            atualizarComboPao();
            if (onAtualizar != null) onAtualizar.run();
        }
    }

    private void atualizarComboPao() {
        Object selAnterior = cmbPao.getSelectedItem();
        cmbPao.removeAllItems();
        cmbPao.addItem("-- Seleccione o Pão --");
        for (Pao p : service.listarPaes()) cmbPao.addItem(p);
        if (selAnterior instanceof Pao) {
            for (int i = 0; i < cmbPao.getItemCount(); i++) {
                if (cmbPao.getItemAt(i) instanceof Pao) {
                    Pao p = (Pao) cmbPao.getItemAt(i);
                    if (p.getId() == ((Pao) selAnterior).getId()) {
                        cmbPao.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Movimentacao> movs = service.listarMovimentacoes();
        // Mostrar em ordem inversa (mais recente primeiro)
        for (int i = movs.size() - 1; i >= 0; i--) {
            Movimentacao m = movs.get(i);
            modeloTabela.addRow(new Object[]{
                m.getId(), m.getDataHoraFormatada(), m.getTipo(),
                m.getPao().getNome(), m.getQuantidade(),
                String.format("%.2f", m.getValorTotal()), m.getDescricao()
            });
        }
        atualizarComboPao();
    }

    // Interface ChangeListener inline
    interface ChangeListener extends javax.swing.event.ChangeListener {}
}
