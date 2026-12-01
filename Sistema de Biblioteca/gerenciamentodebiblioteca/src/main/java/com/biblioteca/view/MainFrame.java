package com.biblioteca.view;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/** Janela principal: uma aba para cada tela do roteiro de navegação. */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("Sistema de Biblioteca");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Acervo", new LivroPanel());
        abas.addTab("Autores", new AutorPanel());
        abas.addTab("Leitores", new LeitorPanel());
        abas.addTab("Empréstimos", new EmprestimoPanel());
        abas.addTab("Devoluções", new DevolucaoPanel());
        add(abas);

        // Sempre que o usuário troca de aba, os dados dela são recarregados do banco
        abas.addChangeListener(e -> ((Atualizavel) abas.getSelectedComponent()).atualizar());
        ((Atualizavel) abas.getSelectedComponent()).atualizar();

        pack();
        setLocationRelativeTo(null);
    }
}
