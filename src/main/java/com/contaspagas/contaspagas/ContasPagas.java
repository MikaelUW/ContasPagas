package com.contaspagas.contaspagas;

import com.contaspagas.contaspagas.controller.PayrollController;
import com.contaspagas.contaspagas.view.PayrollViewJFrame;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;

/**
 * Classe principal de entrada do sistema.
 * Configura o Look and Feel FlatLaf moderno para Swing,
 * inicializa a View e o Controller, e inicia a aplicação.
 */
public class ContasPagas {

    public static void main(String[] args) {
        // Configura o visual FlatLaf moderno (substitui o antigo Nimbus/Windows padrão)
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 8); // Botões arredondados modernos
            UIManager.put("Component.arc", 8); // Inputs arredondados
        } catch (Exception ex) {
            System.err.println("Não foi possível carregar o visual FlatLaf. Usando tema do sistema padrão.");
        }

        // Executa a inicialização da GUI na thread de eventos do Swing (EDT)
        java.awt.EventQueue.invokeLater(() -> {
            // Cria a View
            PayrollViewJFrame view = new PayrollViewJFrame();
            
            // Cria o Controller associado
            PayrollController controller = new PayrollController(view);
            
            // Liga a View ao Controller
            view.setController(controller);
            
            // Inicializa dados na tela (carrega lista de funcionários)
            controller.inicializar();
            
            // Torna a tela visível
            view.setVisible(true);
        });
    }
}
