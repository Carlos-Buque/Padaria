package Padaria.src;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class ComponentesUI {

    public static JButton criarBotao(String texto, Color fundo, Color texto_cor) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(fundo.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(fundo.brighter());
                } else {
                    g2.setColor(fundo);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(texto_cor);
        btn.setFont(Cores.FONTE_LABEL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    public static JButton criarBotaoPrimario(String texto) {
        return criarBotao(texto, Cores.PRIMARIO, Cores.TEXTO_CLARO);
    }

    public static JButton criarBotaoSecundario(String texto) {
        return criarBotao(texto, Cores.SECUNDARIO, Cores.TEXTO_CLARO);
    }

    public static JButton criarBotaoDanger(String texto) {
        return criarBotao(texto, Cores.ERRO, Cores.TEXTO_CLARO);
    }

    public static JButton criarBotaoSucesso(String texto) {
        return criarBotao(texto, Cores.SUCESSO, Cores.TEXTO_CLARO);
    }

    public static JTextField criarCampoTexto(int colunas) {
        JTextField field = new JTextField(colunas);
        field.setFont(Cores.FONTE_CORPO);
        field.setBackground(Cores.FUNDO_CARD);
        field.setForeground(Cores.TEXTO_ESCURO);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.BORDA, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Cores.BORDA_FOCO, 2),
                        BorderFactory.createEmptyBorder(5, 7, 5, 7)));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Cores.BORDA, 1),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
            }
        });
        return field;
    }

    public static JComboBox<Object> criarCombo(Object[] itens) {
        JComboBox<Object> combo = new JComboBox<>(itens);
        combo.setFont(Cores.FONTE_CORPO);
        combo.setBackground(Cores.FUNDO_CARD);
        combo.setForeground(Cores.TEXTO_ESCURO);
        return combo;
    }

    public static JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(Cores.FONTE_LABEL);
        lbl.setForeground(Cores.TEXTO_SECUNDARIO);
        return lbl;
    }

    public static JLabel criarTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(Cores.FONTE_TITULO);
        lbl.setForeground(Cores.TEXTO_ESCURO);
        return lbl;
    }

    public static JTable criarTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Cores.LINHA_TABELA_PAR : Cores.LINHA_TABELA_IMPAR);
                    c.setForeground(Cores.TEXTO_ESCURO);
                }
                return c;
            }
        };
        tabela.setFont(Cores.FONTE_CORPO);
        tabela.setRowHeight(30);
        tabela.setSelectionBackground(Cores.SECUNDARIO);
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setGridColor(Cores.BORDA);
        tabela.setShowGrid(true);
        tabela.getTableHeader().setFont(Cores.FONTE_LABEL);
        tabela.getTableHeader().setBackground(Cores.FUNDO_HEADER);
        tabela.getTableHeader().setForeground(Cores.PRIMARIO);
        tabela.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Cores.PRIMARIO));
        tabela.setDefaultEditor(Object.class, null);
        tabela.setFillsViewportHeight(true);
        return tabela;
    }

    public static JScrollPane criarScrollPane(Component comp) {
        JScrollPane scroll = new JScrollPane(comp);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.BORDA));
        scroll.getViewport().setBackground(Cores.FUNDO_TABELA);
        return scroll;
    }

    public static JPanel criarCard(String titulo) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Cores.FUNDO_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.BORDA, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        if (titulo != null && !titulo.isEmpty()) {
            JLabel lbl = new JLabel(titulo);
            lbl.setFont(Cores.FONTE_SUBTITULO);
            lbl.setForeground(Cores.PRIMARIO);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            card.add(lbl, BorderLayout.NORTH);
        }
        return card;
    }

    public static JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Cores.FUNDO_CARD);
        return painel;
    }

    public static GridBagConstraints criarGbc(int x, int y, int largura, boolean fill) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = largura;
        gbc.fill = fill ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.weightx = fill ? 1.0 : 0;
        return gbc;
    }

    public static JTextArea criarAreaTexto(int linhas, int colunas) {
        JTextArea area = new JTextArea(linhas, colunas);
        area.setFont(Cores.FONTE_CORPO);
        area.setBackground(Cores.FUNDO_CARD);
        area.setForeground(Cores.TEXTO_ESCURO);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.BORDA),
                BorderFactory.createEmptyBorder(5, 7, 5, 7)));
        return area;
    }

    public static void mostrarErro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarSucesso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static JSpinner criarSpinner(int min, int max, int inicial) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(inicial, min, max, 1));
        spinner.setFont(Cores.FONTE_CORPO);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setBackground(Cores.FUNDO_CARD);
        return spinner;
    }
}
