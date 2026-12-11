package Padaria.src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class JanelaPrincipal extends JFrame {
    private CardLayout cardLayout;
    private JPanel painelConteudo;
    private PainelDashboard dashboard;
    private PainelPaes painelPaes;
    private PainelMovimentacoes painelMovs;
    private PainelFornecedores painelForn;
    private PainelReposicao painelRepos;
    private PainelVendas painelVendas;
    private PainelRelatorios painelRelat;
    private JLabel lblAlertaBadge;
    private JPanel btnAtual;

    public JanelaPrincipal() {
        super("🍞 Sistema de Gestão — Padaria");
        configurarJanela();
        construirUI();
        setVisible(true);
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
    }

    private void construirUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Cores.FUNDO_PRINCIPAL);
        add(criarSidebar(), BorderLayout.WEST);
        add(criarConteudo(), BorderLayout.CENTER);
    }

    private JPanel criarSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Cores.FUNDO_SIDEBAR,
                        0, getHeight(), new Color(0x1A0E3A));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(200, 0));

        JPanel cabecalho = new JPanel();
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.setOpaque(false);
        cabecalho.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("🍞", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nomeApp = new JLabel("PADARIA");
        nomeApp.setFont(new Font("Georgia", Font.BOLD, 16));
        nomeApp.setForeground(Cores.ACENTO);
        nomeApp.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subNome = new JLabel("Gestão & Controlo");
        subNome.setFont(new Font("Arial", Font.PLAIN, 10));
        subNome.setForeground(Cores.TEXTO_MUTED);
        subNome.setAlignmentX(Component.CENTER_ALIGNMENT);

        cabecalho.add(logo);
        cabecalho.add(Box.createVerticalStrut(8));
        cabecalho.add(nomeApp);
        cabecalho.add(Box.createVerticalStrut(2));
        cabecalho.add(subNome);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x4A3070));
        cabecalho.add(Box.createVerticalStrut(15));
        cabecalho.add(sep);

        sidebar.add(cabecalho, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel[] secaoLabels = { new JLabel("PRINCIPAL"), new JLabel("OPERAÇÕES"), new JLabel("ANÁLISE") };
        for (JLabel s : secaoLabels) {
            s.setFont(new Font("Arial", Font.BOLD, 9));
            s.setForeground(new Color(0x7A60AA));
        }

        menu.add(secaoLabels[0]);
        menu.add(Box.createVerticalStrut(4));
        menu.add(criarBotaoMenu("🏠  Dashboard", "dashboard", () -> mostrarPainel("dashboard")));
        menu.add(Box.createVerticalStrut(12));
        menu.add(secaoLabels[1]);
        menu.add(Box.createVerticalStrut(4));
        menu.add(criarBotaoMenu("🍞  Pães", "paes", () -> mostrarPainel("paes")));
        menu.add(Box.createVerticalStrut(3));
        menu.add(criarBotaoMenu("💰  Vendas", "vendas", () -> mostrarPainel("vendas")));
        menu.add(Box.createVerticalStrut(3));
        menu.add(criarBotaoMenu("📦  Inventário", "movs", () -> mostrarPainel("movs")));
        menu.add(Box.createVerticalStrut(3));
        menu.add(criarBotaoMenuComBadge("🔔  Reposição", "repos", () -> mostrarPainel("repos")));
        menu.add(Box.createVerticalStrut(3));
        menu.add(criarBotaoMenu("🏭  Fornecedores", "forn", () -> mostrarPainel("forn")));
        menu.add(Box.createVerticalStrut(12));
        menu.add(secaoLabels[2]);
        menu.add(Box.createVerticalStrut(4));
        menu.add(criarBotaoMenu("📊  Relatórios", "relat", () -> mostrarPainel("relat")));

        sidebar.add(menu, BorderLayout.CENTER);

        JPanel rodape = new JPanel();
        rodape.setOpaque(false);
        rodape.setBorder(new EmptyBorder(10, 15, 15, 15));
        rodape.setLayout(new BoxLayout(rodape, BoxLayout.Y_AXIS));
        JLabel versao = new JLabel("v1.0 — TAD Fila Ligada");
        versao.setFont(new Font("Arial", Font.PLAIN, 9));
        versao.setForeground(new Color(0x6A50A0));
        versao.setAlignmentX(Component.CENTER_ALIGNMENT);
        rodape.add(versao);
        sidebar.add(rodape, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel criarBotaoMenu(String texto, String id, Runnable acao) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getClientProperty("ativo") != null && (boolean) getClientProperty("ativo")) {
                    g2.setColor(Cores.PRIMARIO);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0xFF, 0xFF, 0xFF, 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Cores.FONTE_SIDEBAR_ITEM);
        btn.setForeground(new Color(0xD4BBFF));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        btn.putClientProperty("menuId", id);
        btn.addActionListener(e -> {
            setAtivo(btn);
            acao.run();
        });

        wrapper.add(btn, BorderLayout.CENTER);
        wrapper.putClientProperty("btn", btn);
        return wrapper;
    }

    private JPanel criarBotaoMenuComBadge(String texto, String id, Runnable acao) {
        JPanel wrapper = criarBotaoMenu(texto, id, acao);
        lblAlertaBadge = new JLabel(" ");
        lblAlertaBadge.setFont(Cores.FONTE_BADGE);
        lblAlertaBadge.setForeground(Color.WHITE);
        lblAlertaBadge.setBackground(Cores.ERRO);
        lblAlertaBadge.setOpaque(true);
        lblAlertaBadge.setBorder(new EmptyBorder(1, 5, 1, 5));
        lblAlertaBadge.setVisible(false);
        wrapper.add(lblAlertaBadge, BorderLayout.EAST);
        return wrapper;
    }

    private void setAtivo(JButton btnAtivado) {
        Component[] comps = ((JPanel) btnAtivado.getParent().getParent()).getComponents();
        resetarBotoes(comps);
        btnAtivado.putClientProperty("ativo", true);
        btnAtivado.setForeground(Color.WHITE);
        btnAtivado.repaint();
    }

    private void resetarBotoes(Component[] comps) {
        for (Component c : comps) {
            if (c instanceof JPanel) {
                JPanel p = (JPanel) c;
                Object btnObj = p.getClientProperty("btn");
                if (btnObj instanceof JButton) {
                    JButton b = (JButton) btnObj;
                    b.putClientProperty("ativo", false);
                    b.setForeground(new Color(0xD4BBFF));
                    b.repaint();
                }
                resetarBotoes(((JPanel) c).getComponents());
            }
        }
    }

    private JPanel criarConteudo() {
        cardLayout = new CardLayout();
        painelConteudo = new JPanel(cardLayout);
        painelConteudo.setBackground(Cores.FUNDO_PRINCIPAL);

        Runnable onAtualizar = this::atualizarGlobal;

        dashboard = new PainelDashboard();
        painelPaes = new PainelPaes(onAtualizar);
        painelMovs = new PainelMovimentacoes(onAtualizar);
        painelForn = new PainelFornecedores();
        painelRepos = new PainelReposicao(onAtualizar);
        painelVendas = new PainelVendas(onAtualizar);
        painelRelat = new PainelRelatorios();

        painelConteudo.add(dashboard, "dashboard");
        painelConteudo.add(painelPaes, "paes");
        painelConteudo.add(painelVendas, "vendas");
        painelConteudo.add(painelMovs, "movs");
        painelConteudo.add(painelForn, "forn");
        painelConteudo.add(painelRepos, "repos");
        painelConteudo.add(painelRelat, "relat");

        return painelConteudo;
    }

    private void mostrarPainel(String id) {
        cardLayout.show(painelConteudo, id);
        if (id.equals("relat")) painelRelat.atualizar();
        if (id.equals("dashboard")) dashboard.atualizar();
        if (id.equals("vendas")) painelVendas.atualizarFila();
    }

    private void atualizarGlobal() {
        dashboard.atualizar();
        painelPaes.atualizarTabela();
        painelMovs.atualizarTabela();
        painelRepos.atualizarTudo();
        painelVendas.atualizarFila();
        int alertas = GestaoService.getInstance().totalAlertas();
        if (alertas > 0) {
            lblAlertaBadge.setText(String.valueOf(alertas));
            lblAlertaBadge.setVisible(true);
        } else {
            lblAlertaBadge.setVisible(false);
        }
    }
}