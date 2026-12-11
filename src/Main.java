package Padaria.src;

import javax.swing.*;

import trabalho_Pratico.JanelaPrincipal;

import java.awt.*;

public class Main {

    public static void main(String[] args) {
        // Configurações de renderização para melhor qualidade visual
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                // Usar Look and Feel padrão Java para compatibilidade
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

                // Personalizar cores do UIManager
                UIManager.put("OptionPane.background", new Color(0xFFF8F0));
                UIManager.put("Panel.background", new Color(0xFFF8F0));
                UIManager.put("OptionPane.messageForeground", new Color(138, 138, 255));

                new JanelaPrincipal();

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Erro ao iniciar o sistema: " + e.getMessage(),
                        "Erro Fatal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
