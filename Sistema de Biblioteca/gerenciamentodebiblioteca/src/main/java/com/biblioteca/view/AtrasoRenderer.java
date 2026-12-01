package com.biblioteca.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import com.biblioteca.model.Emprestimo;

/** RNF02: pinta de vermelho as linhas dos empréstimos em atraso. */
class AtrasoRenderer extends DefaultTableCellRenderer {
    private static final Color VERMELHO = new Color(0xC62828);
    private final Supplier<List<Emprestimo>> fonte;

    AtrasoRenderer(Supplier<List<Emprestimo>> fonte) {
        this.fonte = fonte;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        List<Emprestimo> lista = fonte.get();
        boolean atrasado = row < lista.size() && lista.get(row).isAtrasado();
        Font base = table.getFont();
        c.setFont(atrasado ? base.deriveFont(Font.BOLD) : base);
        if (atrasado) {
            c.setForeground(isSelected ? Color.WHITE : VERMELHO);
            if (isSelected) c.setBackground(VERMELHO);
        }
        return c;
    }
}
