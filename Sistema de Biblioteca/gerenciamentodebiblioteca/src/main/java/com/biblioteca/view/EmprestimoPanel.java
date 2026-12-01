package com.biblioteca.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.biblioteca.controller.EmprestimoController;
import com.biblioteca.model.Emprestimo;

/** Tela de realização de empréstimo (UC03) e histórico de empréstimos. */
public class EmprestimoPanel extends JPanel implements Atualizavel {
    private final EmprestimoController controller = new EmprestimoController();
    private final DefaultTableModel modelo =
        Ui.modelo("Código", "Livro", "Leitor", "Empréstimo", "Prev. devolução", "Situação");
    private final JTable tabela = Ui.tabela(modelo);
    private final JTextField txtLeitor = new JTextField(8);
    private final JTextField txtIsbn = new JTextField(16);
    private final JLabel lblPrazo = new JLabel();
    private final JCheckBox chkAbertos = new JCheckBox("Mostrar apenas em aberto");
    private List<Emprestimo> lista = List.of();

    public EmprestimoPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnEmprestar = new JButton("Realizar empréstimo");
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Novo empréstimo"));
        form.add(new JLabel("Código do leitor:"));
        form.add(txtLeitor);
        form.add(new JLabel("ISBN do livro:"));
        form.add(txtIsbn);
        form.add(btnEmprestar);
        form.add(lblPrazo);

        JPanel historico = new JPanel(new BorderLayout());
        historico.setBorder(BorderFactory.createTitledBorder("Empréstimos (em vermelho: em atraso)"));
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtro.add(chkAbertos);
        historico.add(filtro, BorderLayout.NORTH);
        historico.add(new JScrollPane(tabela), BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(historico, BorderLayout.CENTER);

        tabela.setDefaultRenderer(Object.class, new AtrasoRenderer(() -> lista));
        btnEmprestar.addActionListener(e -> Ui.executar(this, this::emprestar));
        txtIsbn.addActionListener(e -> Ui.executar(this, this::emprestar));
        chkAbertos.addActionListener(e -> atualizar());
    }

    @Override
    public void atualizar() {
        lblPrazo.setText("  Prazo: " + EmprestimoController.PRAZO_DIAS + " dias (devolução em "
            + LocalDate.now().plusDays(EmprestimoController.PRAZO_DIAS).format(Ui.DATA) + ")");
        Ui.executar(this, () -> {
            lista = controller.listar(chkAbertos.isSelected());
            modelo.setRowCount(0);
            for (Emprestimo e : lista) {
                modelo.addRow(new Object[] {e.getIdEmprestimo(), e.getTituloLivro(), e.getNomeLeitor(),
                    e.getDtEmprestimo().format(Ui.DATA), e.getDtPrevisaoDevolucao().format(Ui.DATA), situacao(e)});
            }
        });
    }

    static String situacao(Emprestimo e) {
        if (e.isDevolvido()) return "Devolvido em " + e.getDtDevolucao().format(Ui.DATA);
        if (e.isAtrasado()) return "EM ATRASO (" + e.diasDeAtraso() + " dia(s))";
        return "Em aberto";
    }

    /** Fluxo do UC03: valida (passos 1-4), pede confirmação (passo 5) e grava. */
    private void emprestar() throws Exception {
        EmprestimoController.Previa p = controller.preparar(txtLeitor.getText(), txtIsbn.getText());
        String resumo = "Livro: " + p.livro().getTitulo() + "\n"
            + "Leitor: " + p.leitor().getNome() + "\n"
            + "Exemplares disponíveis: " + p.livro().getExemplaresDisponiveis() + "\n"
            + "Devolução prevista: " + p.dataPrevista().format(Ui.DATA) + "\n\nConfirmar o empréstimo?";
        if (Ui.confirmar(this, resumo)) {
            controller.confirmar(p);
            txtLeitor.setText("");
            txtIsbn.setText("");
            Ui.info(this, "Empréstimo realizado com sucesso!");
            atualizar();
        }
    }
}
