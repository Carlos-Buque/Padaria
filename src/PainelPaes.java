package Padaria.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class PainelPaes extends JPanel {
    private GestaoService service;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JTextField txtNome, txtMassa, txtQuantidade, txtMinimo, txtFornada;
    private JComboBox<Apresentacao> cmbApresentacao;
    private JComboBox<TipoFarinha> cmbFarinha;
    private JLabel lblPreco;
    private Pao paoSelecionado;
    private Runnable onAtualizar;

    public PainelPaes(Runnable onAtualizar) {
        this.service = GestaoService.getInstance();
        this.onAtualizar = onAtualizar;
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        atualizarTabela();
    }

    private void construirUI() {
        // Título
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.setBackground(Cores.FUNDO_PRINCIPAL);
        JLabel titulo = ComponentesUI.criarTitulo("🍞  Gestão de Pães");
        painelTopo.add(titulo);
        add(painelTopo, BorderLayout.NORTH);

        // Conteúdo principal
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(520);
        split.setBackground(Cores.FUNDO_PRINCIPAL);
        split.setBorder(null);
        split.setDividerSize(6);

        split.setLeftComponent(criarPainelTabela());
        split.setRightComponent(criarPainelFormulario());
        add(split, BorderLayout.CENTER);
    }

    private JPanel criarPainelTabela() {
        JPanel painel = ComponentesUI.criarCard("");
        painel.setLayout(new BorderLayout(0, 8));

        // Botões de ação
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        painelBotoes.setBackground(Cores.FUNDO_CARD);
        JButton btnNovo = ComponentesUI.criarBotaoPrimario("+ Novo Pão");
        JButton btnEditar = ComponentesUI.criarBotaoSecundario("✎ Editar");
        JButton btnRemover = ComponentesUI.criarBotaoDanger("✕ Remover");
        btnNovo.addActionListener(e -> limparFormulario());
        btnEditar.addActionListener(e -> editarSelecionado());
        btnRemover.addActionListener(e -> removerSelecionado());
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnRemover);
        painel.add(painelBotoes, BorderLayout.NORTH);

        // Tabela
        String[] colunas = {"ID", "Nome", "Apresentação", "Farinha", "Massa(Kg)", "Qtd", "Mín.", "Preço(MT)", "Estado"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = ComponentesUI.criarTabela(modeloTabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);
        tabela.getColumnModel().getColumn(4).setMaxWidth(80);
        tabela.getColumnModel().getColumn(5).setMaxWidth(60);
        tabela.getColumnModel().getColumn(6).setMaxWidth(50);
        tabela.getColumnModel().getColumn(7).setMaxWidth(90);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarFormulario();
        });

        painel.add(ComponentesUI.criarScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelFormulario() {
        JPanel card = ComponentesUI.criarCard("Dados do Pão");
        JPanel form = ComponentesUI.criarPainelFormulario();

        txtNome = ComponentesUI.criarCampoTexto(15);
        txtMassa = ComponentesUI.criarCampoTexto(8);
        txtQuantidade = ComponentesUI.criarCampoTexto(8);
        txtMinimo = ComponentesUI.criarCampoTexto(8);
        txtFornada = ComponentesUI.criarCampoTexto(8);
        cmbApresentacao = new JComboBox<>(Apresentacao.values());
        cmbApresentacao.setFont(Cores.FONTE_CORPO);
        cmbFarinha = new JComboBox<>(TipoFarinha.values());
        cmbFarinha.setFont(Cores.FONTE_CORPO);
        lblPreco = new JLabel("12,00 MT");
        lblPreco.setFont(new Font("Arial", Font.BOLD, 14));
        lblPreco.setForeground(Cores.SUCESSO);

        ActionListener calcPreco = e -> calcularPrecoPreview();
        cmbApresentacao.addActionListener(calcPreco);
        cmbFarinha.addActionListener(calcPreco);
        txtMassa.addActionListener(calcPreco);

        int y = 0;
        form.add(ComponentesUI.criarLabel("Nome do Pão:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtNome, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Apresentação:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbApresentacao, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Tipo de Farinha:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbFarinha, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Massa (Kg):"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtMassa, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Quantidade:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtQuantidade, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Qtd. Mínima (Alerta):"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtMinimo, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Nº Fornada:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtFornada, ComponentesUI.criarGbc(1, y++, 1, true));

        JPanel painelPreco = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        painelPreco.setBackground(Cores.FUNDO_CARD);
        painelPreco.add(ComponentesUI.criarLabel("Preço Calculado: "));
        painelPreco.add(lblPreco);
        form.add(painelPreco, ComponentesUI.criarGbc(0, y++, 2, false));

        // Botões
        JPanel painelBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        painelBtns.setBackground(Cores.FUNDO_CARD);
        JButton btnSalvar = ComponentesUI.criarBotaoPrimario("💾 Salvar");
        JButton btnLimpar = ComponentesUI.criarBotaoSecundario("↺ Limpar");
        btnSalvar.addActionListener(e -> salvarPao());
        btnLimpar.addActionListener(e -> limparFormulario());
        painelBtns.add(btnSalvar);
        painelBtns.add(btnLimpar);
        form.add(painelBtns, ComponentesUI.criarGbc(0, y, 2, false));

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void calcularPrecoPreview() {
        try {
            double massa = txtMassa.getText().trim().isEmpty() ? 0.1 : Double.parseDouble(txtMassa.getText().trim());
            Apresentacao ap = (Apresentacao) cmbApresentacao.getSelectedItem();
            TipoFarinha tf = (TipoFarinha) cmbFarinha.getSelectedItem();
            Pao temp = new Pao("tmp", massa, ap, tf, 0, 0, 1);
            lblPreco.setText(String.format("%.2f MT", temp.getPrecoUnitario()));
        } catch (Exception ignored) {}
    }

    private void salvarPao() {
        try {
            String erroNome = ValidadorEntrada.validarNome(txtNome.getText());
            if (erroNome != null) { ComponentesUI.mostrarErro(this, erroNome); return; }
            String erroMassa = ValidadorEntrada.validarDecimalPositivo(txtMassa.getText(), "Massa");
            if (erroMassa != null) { ComponentesUI.mostrarErro(this, erroMassa); return; }
            String erroQtd = ValidadorEntrada.validarInteiroPositivo(txtQuantidade.getText(), "Quantidade");
            if (erroQtd != null) { ComponentesUI.mostrarErro(this, erroQtd); return; }
            String erroMin = ValidadorEntrada.validarInteiroPositivo(txtMinimo.getText(), "Quantidade mínima");
            if (erroMin != null) { ComponentesUI.mostrarErro(this, erroMin); return; }
            String erroForn = ValidadorEntrada.validarInteiroPositivo(txtFornada.getText(), "Nº fornada");
            if (erroForn != null) { ComponentesUI.mostrarErro(this, erroForn); return; }

            String nome = txtNome.getText().trim();
            double massa = Double.parseDouble(txtMassa.getText().trim());
            int qtd = Integer.parseInt(txtQuantidade.getText().trim());
            int min = Integer.parseInt(txtMinimo.getText().trim());
            int fornada = Integer.parseInt(txtFornada.getText().trim());
            Apresentacao ap = (Apresentacao) cmbApresentacao.getSelectedItem();
            TipoFarinha tf = (TipoFarinha) cmbFarinha.getSelectedItem();

            if (paoSelecionado == null) {
                Pao novo = new Pao(nome, massa, ap, tf, qtd, min, fornada);
                service.cadastrarPao(novo);
                ComponentesUI.mostrarSucesso(this, "Pão cadastrado com sucesso!");
            } else {
                paoSelecionado.setNome(nome);
                paoSelecionado.setMassa(massa);
                paoSelecionado.setApresentacao(ap);
                paoSelecionado.setTipoFarinha(tf);
                paoSelecionado.setQuantidade(qtd);
                paoSelecionado.setQuantidadeMinima(min);
                paoSelecionado.setFornada(fornada);
                service.atualizarPao(paoSelecionado);
                ComponentesUI.mostrarSucesso(this, "Pão actualizado!");
            }
            limparFormulario();
            atualizarTabela();
            if (onAtualizar != null) onAtualizar.run();
        } catch (NumberFormatException e) {
            ComponentesUI.mostrarErro(this, "Verifique os campos numéricos!");
        }
    }

    private void editarSelecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) { ComponentesUI.mostrarErro(this, "Seleccione um pão!"); return; }
        carregarFormulario();
    }

    private void removerSelecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) { ComponentesUI.mostrarErro(this, "Seleccione um pão!"); return; }
        if (!ComponentesUI.confirmar(this, "Remover este pão do sistema?")) return;
        int id = (int) modeloTabela.getValueAt(row, 0);
        Pao pao = service.buscarPaoPorId(id);
        if (pao != null) service.removerPao(pao);
        limparFormulario();
        atualizarTabela();
        if (onAtualizar != null) onAtualizar.run();
    }

    private void carregarFormulario() {
        int row = tabela.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabela.getValueAt(row, 0);
        paoSelecionado = service.buscarPaoPorId(id);
        if (paoSelecionado == null) return;
        txtNome.setText(paoSelecionado.getNome());
        txtMassa.setText(String.valueOf(paoSelecionado.getMassa()));
        txtQuantidade.setText(String.valueOf(paoSelecionado.getQuantidade()));
        txtMinimo.setText(String.valueOf(paoSelecionado.getQuantidadeMinima()));
        txtFornada.setText(String.valueOf(paoSelecionado.getFornada()));
        cmbApresentacao.setSelectedItem(paoSelecionado.getApresentacao());
        cmbFarinha.setSelectedItem(paoSelecionado.getTipoFarinha());
        lblPreco.setText(String.format("%.2f MT", paoSelecionado.getPrecoUnitario()));
    }

    private void limparFormulario() {
        paoSelecionado = null;
        txtNome.setText("");
        txtMassa.setText("0.1");
        txtQuantidade.setText("0");
        txtMinimo.setText("50");
        txtFornada.setText("1");
        cmbApresentacao.setSelectedIndex(0);
        cmbFarinha.setSelectedIndex(0);
        lblPreco.setText("12,00 MT");
        tabela.clearSelection();
    }

    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Pao> paes = service.listarPaes();
        for (Pao p : paes) {
            String estado = p.abaixoDoMinimo() ? "⚠ Baixo" : "✓ OK";
            modeloTabela.addRow(new Object[]{
                p.getId(), p.getNome(), p.getApresentacao(), p.getTipoFarinha(),
                String.format("%.2f", p.getMassa()),
                p.getQuantidade(), p.getQuantidadeMinima(),
                String.format("%.2f", p.getPrecoUnitario()), estado
            });
        }
        // Colorir linha alerta
        tabela.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                    boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    String estado = (String) modeloTabela.getValueAt(row, 8);
                    if (estado != null && estado.contains("Baixo")) {
                        c.setBackground(new Color(0xFFF3CD));
                        c.setForeground(new Color(0x7D5A00));
                    } else {
                        c.setBackground(row % 2 == 0 ? Cores.LINHA_TABELA_PAR : Cores.LINHA_TABELA_IMPAR);
                        c.setForeground(Cores.TEXTO_ESCURO);
                    }
                }
                setHorizontalAlignment(col >= 4 ? CENTER : LEFT);
                return c;
            }
        });
    }
}
