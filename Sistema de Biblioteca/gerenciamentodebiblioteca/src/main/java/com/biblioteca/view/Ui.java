package com.biblioteca.view;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.biblioteca.util.RegraNegocioException;

/** Utilitários compartilhados pelas telas Swing. */
final class Ui {
    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Ui() {}

    /** Ação da interface que pode lançar erros de regra de negócio ou de banco. */
    @FunctionalInterface
    interface Acao {
        void executar() throws Exception;
    }

    /** Executa a ação e mostra ao usuário qualquer erro de forma amigável. */
    static void executar(Component pai, Acao acao) {
        try {
            acao.executar();
        } catch (RegraNegocioException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(pai, "Erro no banco de dados: " + e.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage() != null ? e.getMessage() : e.toString(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void info(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Biblioteca", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmar(Component pai, String msg) {
        return JOptionPane.showConfirmDialog(pai, msg, "Confirmação",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Converte campo numérico de texto, com mensagem clara em caso de erro. */
    static int inteiro(String texto, String campo) throws RegraNegocioException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Informe um número válido em: " + campo + ".");
        }
    }

    /** Modelo de tabela somente leitura. */
    static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static JTable tabela(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(24);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Monta um formulário "rótulo : campo" em duas colunas. */
    static JPanel formulario(String[] rotulos, JComponent[] campos) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rotulos.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(new JLabel(rotulos[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add(campos[i], c);
        }
        return p;
    }
}
