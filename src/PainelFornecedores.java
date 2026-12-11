package Padaria.src;

import java.awt.event.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelFornecedores extends JPanel {
    private GestaoService service;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JTextField txtNome, txtContato, txtEndereco, txtCondicoes, txtMateriais;
    private Fornecedor fornecedorSelecionado;

    public PainelFornecedores() {
        this.service = GestaoService.getInstance();
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        atualizarTabela();
    }

    private void construirUI() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.setBackground(Cores.FUNDO_PRINCIPAL);
        painelTopo.add(ComponentesUI.criarTitulo("🏭  Gestão de Fornecedores"));
        add(painelTopo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(500);
        split.setBorder(null);
        split.setDividerSize(6);
        split.setBackground(Cores.FUNDO_PRINCIPAL);
        split.setLeftComponent(criarPainelTabela());
        split.setRightComponent(criarPainelFormulario());
        add(split, BorderLayout.CENTER);
    }

    private JPanel criarPainelTabela() {
        JPanel painel = ComponentesUI.criarCard("Fornecedores Registados");
        painel.setLayout(new BorderLayout(0, 8));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        btnPanel.setBackground(Cores.FUNDO_CARD);
        JButton btnNovo = ComponentesUI.criarBotaoPrimario("+ Novo");
        JButton btnEditar = ComponentesUI.criarBotaoSecundario("✎ Editar");
        JButton btnRemover = ComponentesUI.criarBotaoDanger("✕ Remover");
        JButton btnHistorico = ComponentesUI.criarBotao("📋 Histórico", Cores.INFO, Color.WHITE);
        btnNovo.addActionListener(e -> limparFormulario());
        btnEditar.addActionListener(e -> carregarFormulario());
        btnRemover.addActionListener(e -> removerSelecionado());
        btnHistorico.addActionListener(e -> mostrarHistorico());
        btnPanel.add(btnNovo); btnPanel.add(btnEditar);
        btnPanel.add(btnRemover); btnPanel.add(btnHistorico);
        painel.add(btnPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Nome", "Contacto", "Materiais", "Cond. Pagamento"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = ComponentesUI.criarTabela(modeloTabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarFormulario();
        });
        painel.add(ComponentesUI.criarScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelFormulario() {
        JPanel card = ComponentesUI.criarCard("Dados do Fornecedor");
        JPanel form = ComponentesUI.criarPainelFormulario();

        txtNome = ComponentesUI.criarCampoTexto(15);
        txtContato = ComponentesUI.criarCampoTexto(15);
        txtContato.setToolTipText("Formato: +2588XXXXXXXX");
        txtContato.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && e.getKeyChar() != '+') e.consume();
            }
        });
        txtContato.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                txtContato.setText(ValidadorEntrada.filtrarEntradaTelefone(txtContato.getText()));
            }
        });
        txtEndereco = ComponentesUI.criarCampoTexto(15);
        txtCondicoes = ComponentesUI.criarCampoTexto(15);
        txtMateriais = ComponentesUI.criarCampoTexto(15);

        int y = 0;
        form.add(ComponentesUI.criarLabel("Nome:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtNome, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Contacto:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtContato, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Endereço:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtEndereco, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Cond. Pagamento:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtCondicoes, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Materiais Fornecidos:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtMateriais, ComponentesUI.criarGbc(1, y++, 1, true));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnPanel.setBackground(Cores.FUNDO_CARD);
        JButton btnSalvar = ComponentesUI.criarBotaoPrimario("💾 Salvar");
        JButton btnLimpar = ComponentesUI.criarBotaoSecundario("↺ Limpar");
        btnSalvar.addActionListener(e -> salvarFornecedor());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnPanel.add(btnSalvar); btnPanel.add(btnLimpar);
        form.add(btnPanel, ComponentesUI.criarGbc(0, y, 2, false));

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void salvarFornecedor() {
        String nome = txtNome.getText().trim();
        String contato = txtContato.getText().trim();
        String end = txtEndereco.getText().trim();
        String cond = txtCondicoes.getText().trim();
        String mat = txtMateriais.getText().trim();
        String erroNome = ValidadorEntrada.validarNome(nome);
        if (erroNome != null) { ComponentesUI.mostrarErro(this, erroNome); return; }
        contato = ValidadorEntrada.filtrarEntradaTelefone(contato);
        String erroTel = ValidadorEntrada.validarTelefone(contato);
        if (erroTel != null) { ComponentesUI.mostrarErro(this, erroTel); return; }
        String erroEnd = ValidadorEntrada.validarTextoObrigatorio(end, "Endereço");
        if (erroEnd != null) { ComponentesUI.mostrarErro(this, erroEnd); return; }

        if (fornecedorSelecionado == null) {
            service.cadastrarFornecedor(new Fornecedor(nome, contato, end, cond, mat));
            ComponentesUI.mostrarSucesso(this, "Fornecedor cadastrado!");
        } else {
            fornecedorSelecionado.setNome(nome);
            fornecedorSelecionado.setContato(contato);
            fornecedorSelecionado.setEndereco(end);
            fornecedorSelecionado.setCondicoesPagamento(cond);
            fornecedorSelecionado.setMateriaisForneced(mat);
            ComponentesUI.mostrarSucesso(this, "Fornecedor actualizado!");
        }
        limparFormulario();
        atualizarTabela();
    }

    private void removerSelecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) { ComponentesUI.mostrarErro(this, "Seleccione um fornecedor!"); return; }
        if (!ComponentesUI.confirmar(this, "Remover este fornecedor?")) return;
        int id = (int) modeloTabela.getValueAt(row, 0);
        Fornecedor f = service.buscarFornecedorPorId(id);
        if (f != null) service.removerFornecedor(f);
        limparFormulario();
        atualizarTabela();
    }

    private void mostrarHistorico() {
        int row = tabela.getSelectedRow();
        if (row < 0) { ComponentesUI.mostrarErro(this, "Seleccione um fornecedor!"); return; }
        int id = (int) modeloTabela.getValueAt(row, 0);
        Fornecedor f = service.buscarFornecedorPorId(id);
        if (f == null) return;

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Histórico - " + f.getNome(), true);
        dlg.setSize(500, 400);
        dlg.setLocationRelativeTo(this);

        JTextArea area = ComponentesUI.criarAreaTexto(15, 40);
        area.setEditable(false);
        if (f.getHistoricoCompras().isEmpty()) {
            area.setText("Nenhuma compra registada para este fornecedor.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String h : f.getHistoricoCompras()) sb.append(h).append("\n");
            area.setText(sb.toString());
        }
        dlg.add(new JScrollPane(area));
        dlg.setVisible(true);
    }

    private void carregarFormulario() {
        int row = tabela.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabela.getValueAt(row, 0);
        fornecedorSelecionado = service.buscarFornecedorPorId(id);
        if (fornecedorSelecionado == null) return;
        txtNome.setText(fornecedorSelecionado.getNome());
        txtContato.setText(fornecedorSelecionado.getContato());
        txtEndereco.setText(fornecedorSelecionado.getEndereco());
        txtCondicoes.setText(fornecedorSelecionado.getCondicoesPagamento());
        txtMateriais.setText(fornecedorSelecionado.getMateriaisForneced());
    }

    private void limparFormulario() {
        fornecedorSelecionado = null;
        txtNome.setText(""); txtContato.setText(""); txtEndereco.setText("");
        txtCondicoes.setText(""); txtMateriais.setText("");
        tabela.clearSelection();
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (Fornecedor f : service.listarFornecedores()) {
            modeloTabela.addRow(new Object[]{
                f.getId(), f.getNome(), f.getContato(), f.getMateriaisForneced(), f.getCondicoesPagamento()
            });
        }
    }
}
