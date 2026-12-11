package Padaria.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class PainelVendas extends JPanel {
    private final GestaoService service;
    private final Runnable onAtualizar;

    private JComboBox<Apresentacao> cmbForma;
    private JComboBox<TipoFarinha> cmbFarinha;
    private JTextField txtNome, txtContacto, txtPesquisa;
    private JCheckBox chkRevendedor;
    private JSpinner spnQuantidade;
    private JLabel lblPreco, lblSenha, lblStock, lblFilaContagem;
    private JTable tabelaFila;
    private DefaultTableModel modeloFila;
    private Timer timerAtualizacao;
    private String senhaGerada;

    public PainelVendas(Runnable onAtualizar) {
        this.service = GestaoService.getInstance();
        this.onAtualizar = onAtualizar;
        setLayout(new BorderLayout(10, 10));
        setBackground(Cores.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        iniciarAtualizacaoAutomatica();
        atualizarFila();
    }

    private void construirUI() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Cores.FUNDO_PRINCIPAL);
        topo.add(ComponentesUI.criarTitulo("💰  Vendas & Fila de Atendimento"), BorderLayout.WEST);
        lblFilaContagem = new JLabel("Na fila: 0 cliente(s)");
        lblFilaContagem.setFont(new Font("Arial", Font.BOLD, 13));
        lblFilaContagem.setForeground(Cores.PRIMARIO);
        topo.add(lblFilaContagem, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(420);
        split.setBorder(null);
        split.setDividerSize(6);
        split.setBackground(Cores.FUNDO_PRINCIPAL);
        split.setLeftComponent(criarPainelAtendimento());
        split.setRightComponent(criarPainelFila());
        add(split, BorderLayout.CENTER);
    }

    private JPanel criarPainelAtendimento() {
        JPanel card = ComponentesUI.criarCard("Atender Cliente");
        JPanel form = ComponentesUI.criarPainelFormulario();

        cmbForma = new JComboBox<>(Apresentacao.values());
        cmbForma.setFont(Cores.FONTE_CORPO);
        cmbFarinha = new JComboBox<>(TipoFarinha.values());
        cmbFarinha.setFont(Cores.FONTE_CORPO);
        txtNome = ComponentesUI.criarCampoTexto(18);
        txtContacto = ComponentesUI.criarCampoTexto(14);
        txtContacto.setToolTipText("Formato: +2588XXXXXXXX");
        txtContacto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && e.getKeyChar() != '+') {
                    e.consume();
                }
            }
        });
        txtContacto.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                txtContacto.setText(ValidadorEntrada.filtrarEntradaTelefone(txtContacto.getText()));
            }
        });
        chkRevendedor = new JCheckBox("Cliente revendedor (preço 11 MT em pão normal)");
        chkRevendedor.setBackground(Cores.FUNDO_CARD);
        chkRevendedor.setFont(Cores.FONTE_CORPO);
        spnQuantidade = ComponentesUI.criarSpinner(1, 10000, 1);

        lblPreco = new JLabel("0,00 MT");
        lblPreco.setFont(new Font("Arial", Font.BOLD, 16));
        lblPreco.setForeground(Cores.SUCESSO);
        lblSenha = new JLabel("—");
        lblSenha.setFont(new Font("Arial", Font.BOLD, 20));
        lblSenha.setForeground(Cores.PRIMARIO);
        lblStock = new JLabel("");
        lblStock.setFont(Cores.FONTE_PEQUENA);
        lblStock.setForeground(Cores.TEXTO_MUTED);

        ActionListener atualizarPreco = e -> actualizarPrecoTempoReal();
        cmbForma.addActionListener(atualizarPreco);
        cmbFarinha.addActionListener(atualizarPreco);
        chkRevendedor.addActionListener(atualizarPreco);
        spnQuantidade.addChangeListener(e -> actualizarPrecoTempoReal());

        int y = 0;
        form.add(ComponentesUI.criarLabel("Forma do pão:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbForma, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Tipo de farinha:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(cmbFarinha, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Nome do cliente:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtNome, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(ComponentesUI.criarLabel("Contacto (+2588...):"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(txtContacto, ComponentesUI.criarGbc(1, y++, 1, true));
        form.add(chkRevendedor, ComponentesUI.criarGbc(0, y++, 2, false));
        form.add(ComponentesUI.criarLabel("Quantidade:"), ComponentesUI.criarGbc(0, y, 1, false));
        form.add(spnQuantidade, ComponentesUI.criarGbc(1, y++, 1, true));

        JPanel painelPreco = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelPreco.setBackground(Cores.FUNDO_CARD);
        painelPreco.add(ComponentesUI.criarLabel("Valor a pagar: "));
        painelPreco.add(lblPreco);
        form.add(painelPreco, ComponentesUI.criarGbc(0, y++, 2, false));
        form.add(lblStock, ComponentesUI.criarGbc(0, y++, 2, false));

        JPanel painelSenha = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelSenha.setBackground(Cores.FUNDO_CARD);
        painelSenha.add(ComponentesUI.criarLabel("Senha do cliente: "));
        painelSenha.add(lblSenha);
        form.add(painelSenha, ComponentesUI.criarGbc(0, y++, 2, false));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        botoes.setBackground(Cores.FUNDO_CARD);
        JButton btnFila = ComponentesUI.criarBotaoPrimario("➕ Adicionar à fila");
        JButton btnConcluir = ComponentesUI.criarBotaoSucesso("✓ Concluir venda");
        JButton btnLimpar = ComponentesUI.criarBotaoSecundario("↺ Limpar");
        btnFila.addActionListener(e -> adicionarAFila());
        btnConcluir.addActionListener(e -> concluirVendaSelecionada());
        btnLimpar.addActionListener(e -> limparFormulario());
        botoes.add(btnFila);
        botoes.add(btnConcluir);
        botoes.add(btnLimpar);
        form.add(botoes, ComponentesUI.criarGbc(0, y, 2, false));

        card.add(form, BorderLayout.CENTER);
        actualizarPrecoTempoReal();
        return card;
    }

    private JPanel criarPainelFila() {
        JPanel painel = ComponentesUI.criarCard("Fila de clientes (tempo real)");
        painel.setLayout(new BorderLayout(0, 8));

        JPanel pesquisa = new JPanel(new BorderLayout(5, 0));
        pesquisa.setBackground(Cores.FUNDO_CARD);
        txtPesquisa = ComponentesUI.criarCampoTexto(12);
        txtPesquisa.setToolTipText("Pesquisar por nome ou senha");
        JButton btnRemover = ComponentesUI.criarBotaoDanger("✕ Remover da fila");
        btnRemover.addActionListener(e -> removerDaFila());
        pesquisa.add(txtPesquisa, BorderLayout.CENTER);
        pesquisa.add(btnRemover, BorderLayout.EAST);
        painel.add(pesquisa, BorderLayout.NORTH);

        String[] cols = {"Senha", "Cliente", "Contacto", "Pão", "Qtd", "Valor (MT)", "Rev.", "Hora"};
        modeloFila = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaFila = ComponentesUI.criarTabela(modeloFila);
        tabelaFila.getColumnModel().getColumn(0).setMaxWidth(60);
        tabelaFila.getColumnModel().getColumn(4).setMaxWidth(50);
        tabelaFila.getColumnModel().getColumn(5).setMaxWidth(80);
        tabelaFila.getColumnModel().getColumn(6).setMaxWidth(45);
        painel.add(ComponentesUI.criarScrollPane(tabelaFila), BorderLayout.CENTER);
        return painel;
    }

    private void iniciarAtualizacaoAutomatica() {
        timerAtualizacao = new Timer(1500, e -> atualizarFila());
        timerAtualizacao.start();
    }

    public void pararTimer() {
        if (timerAtualizacao != null) timerAtualizacao.stop();
    }

    private void actualizarPrecoTempoReal() {
        Apresentacao ap = (Apresentacao) cmbForma.getSelectedItem();
        TipoFarinha tf = (TipoFarinha) cmbFarinha.getSelectedItem();
        boolean rev = chkRevendedor.isSelected();
        int qtd = (int) spnQuantidade.getValue();
        Pao pao = service.buscarPaoPorCaracteristicas(tf, ap);
        if (pao == null) {
            lblPreco.setText("— (produto não cadastrado)");
            lblStock.setText("Cadastre este tipo de pão na secção Pães.");
            return;
        }
        double total = service.calcularPrecoPreview(tf, ap, rev, qtd);
        lblPreco.setText(String.format("%.2f MT", total));
        lblStock.setText(String.format("Stock disponível: %d un. | Preço unit.: %.2f MT",
                pao.getQuantidade(), pao.calcularPrecoVenda(rev)));
        if (senhaGerada == null) {
            senhaGerada = service.gerarSenhaUnica();
            lblSenha.setText(senhaGerada);
        }
    }

    private void adicionarAFila() {
        String erroNome = ValidadorEntrada.validarNome(txtNome.getText());
        if (erroNome != null) { ComponentesUI.mostrarErro(this, erroNome); return; }

        txtContacto.setText(ValidadorEntrada.filtrarEntradaTelefone(txtContacto.getText()));
        String erroTel = ValidadorEntrada.validarTelefone(txtContacto.getText());
        if (erroTel != null) { ComponentesUI.mostrarErro(this, erroTel); return; }

        Apresentacao ap = (Apresentacao) cmbForma.getSelectedItem();
        TipoFarinha tf = (TipoFarinha) cmbFarinha.getSelectedItem();
        Pao pao = service.buscarPaoPorCaracteristicas(tf, ap);
        if (pao == null) {
            ComponentesUI.mostrarErro(this, "Não existe pão cadastrado com esta forma e farinha.");
            return;
        }

        int qtd = (int) spnQuantidade.getValue();
        if (qtd < 1) {
            ComponentesUI.mostrarErro(this, "A quantidade deve ser pelo menos 1.");
            return;
        }

        boolean rev = chkRevendedor.isSelected();
        if (senhaGerada == null) senhaGerada = service.gerarSenhaUnica();

        VendaCliente venda = new VendaCliente(
                senhaGerada,
                txtNome.getText().trim(),
                txtContacto.getText().trim(),
                rev, ap, tf, pao, qtd
        );

        String resultado = service.adicionarVendaFila(venda);
        if (resultado.startsWith("ERRO")) {
            ComponentesUI.mostrarErro(this, resultado.substring(5).trim());
            return;
        }
        if (resultado.startsWith("AVISO")) {
            ComponentesUI.mostrarErro(this, resultado.substring(6).trim());
            return;
        }

        ComponentesUI.mostrarSucesso(this,
                "Cliente adicionado à fila!\nSenha: " + senhaGerada + "\nEstado: PENDENTE");
        limparFormulario();
        atualizarFila();
        if (onAtualizar != null) onAtualizar.run();
    }

    private void concluirVendaSelecionada() {
        int row = tabelaFila.getSelectedRow();
        String termo;
        if (row >= 0) {
            termo = (String) modeloFila.getValueAt(row, 0);
        } else if (!txtPesquisa.getText().trim().isEmpty()) {
            termo = txtPesquisa.getText().trim();
        } else {
            ComponentesUI.mostrarErro(this, "Seleccione um cliente na fila ou pesquise pela senha/nome.");
            return;
        }
        if (!ComponentesUI.confirmar(this, "Concluir venda da senha " + termo + "?")) return;

        String resultado = service.concluirVenda(termo);
        if (resultado.startsWith("ERRO") || resultado.startsWith("AVISO")) {
            ComponentesUI.mostrarErro(this, resultado.replaceFirst("^(ERRO|AVISO):\\s*", ""));
            return;
        }
        ComponentesUI.mostrarSucesso(this, "Venda concluída! Stock actualizado.");
        atualizarFila();
        actualizarPrecoTempoReal();
        if (onAtualizar != null) onAtualizar.run();
    }

    private void removerDaFila() {
        String termo = txtPesquisa.getText().trim();
        if (termo.isEmpty()) {
            int row = tabelaFila.getSelectedRow();
            if (row < 0) {
                ComponentesUI.mostrarErro(this, "Indique o nome ou a senha do cliente a remover.");
                return;
            }
            termo = (String) modeloFila.getValueAt(row, 0);
        }
        if (!ComponentesUI.confirmar(this, "Remover cliente \"" + termo + "\" da fila?")) return;

        String resultado = service.removerDaFila(termo);
        if (resultado.startsWith("ERRO")) {
            ComponentesUI.mostrarErro(this, resultado.substring(5).trim());
            return;
        }
        ComponentesUI.mostrarSucesso(this, "Cliente removido da fila.");
        txtPesquisa.setText("");
        atualizarFila();
    }

    private void limparFormulario() {
        txtNome.setText("");
        txtContacto.setText("");
        chkRevendedor.setSelected(false);
        spnQuantidade.setValue(1);
        senhaGerada = null;
        lblSenha.setText("—");
        actualizarPrecoTempoReal();
    }

    public void atualizarFila() {
        modeloFila.setRowCount(0);
        List<VendaCliente> fila = service.listarFilaVendas();
        for (VendaCliente v : fila) {
            modeloFila.addRow(new Object[]{
                    v.getSenha(),
                    v.getNomeCliente(),
                    v.getContacto(),
                    v.getPao().getNome(),
                    v.getQuantidade(),
                    String.format("%.2f", v.getValorTotal()),
                    v.isRevendedor() ? "Sim" : "Não",
                    v.getDataRegistoFormatada()
            });
        }
        lblFilaContagem.setText("Na fila: " + fila.size() + " cliente(s)");
    }
}
