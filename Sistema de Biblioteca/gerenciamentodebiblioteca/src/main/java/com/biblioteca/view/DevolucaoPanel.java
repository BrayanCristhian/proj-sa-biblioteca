package com.biblioteca.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.biblioteca.controller.EmprestimoController;
import com.biblioteca.model.Emprestimo;

/** Tela de registro e baixa de devoluções (UC04). */
public class DevolucaoPanel extends JPanel implements Atualizavel {
    private final EmprestimoController controller = new EmprestimoController();
    private final DefaultTableModel modelo =
        Ui.modelo("Código", "Livro", "Leitor", "Empréstimo", "Prev. devolução", "Situação");
    private final JTable tabela = Ui.tabela(modelo);
    private List<Emprestimo> lista = List.of();

    public DevolucaoPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnDevolver = new JButton("Registrar devolução do item selecionado");
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.add(btnDevolver);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Empréstimos em aberto (em vermelho: em atraso)"));
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);
        add(acoes, BorderLayout.SOUTH);

        tabela.setDefaultRenderer(Object.class, new AtrasoRenderer(() -> lista));
        btnDevolver.addActionListener(e -> Ui.executar(this, this::devolver));
    }

    @Override
    public void atualizar() {
        Ui.executar(this, () -> {
            lista = controller.listar(true);
            modelo.setRowCount(0);
            for (Emprestimo e : lista) {
                modelo.addRow(new Object[] {e.getIdEmprestimo(), e.getTituloLivro(), e.getNomeLeitor(),
                    e.getDtEmprestimo().format(Ui.DATA), e.getDtPrevisaoDevolucao().format(Ui.DATA),
                    EmprestimoPanel.situacao(e)});
            }
        });
    }

    private void devolver() throws Exception {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Ui.info(this, "Selecione na tabela o empréstimo a ser devolvido.");
            return;
        }
        Emprestimo e = lista.get(linha);
        if (Ui.confirmar(this, "Registrar a devolução de \"" + e.getTituloLivro() + "\" por "
                               + e.getNomeLeitor() + "?")) {
            controller.devolver(e.getIdEmprestimo());
            Ui.info(this, "Devolução registrada. O exemplar voltou ao acervo.");
            atualizar();
        }
    }
}
