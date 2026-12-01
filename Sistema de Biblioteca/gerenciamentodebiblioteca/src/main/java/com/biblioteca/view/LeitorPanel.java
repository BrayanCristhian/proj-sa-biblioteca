package com.biblioteca.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.biblioteca.controller.LeitorController;
import com.biblioteca.model.Leitor;

/** Tela de CRUD de leitores (UC02). */
public class LeitorPanel extends JPanel implements Atualizavel {
    private final LeitorController controller = new LeitorController();
    private final DefaultTableModel modelo = Ui.modelo("Código", "Nome", "CPF", "E-mail");
    private final JTable tabela = Ui.tabela(modelo);
    private final JTextField txtNome = new JTextField(30);
    private final JTextField txtCpf = new JTextField(14);
    private final JTextField txtEmail = new JTextField(30);
    private final JButton btnSalvar = new JButton("Cadastrar");
    private List<Leitor> leitores = List.of();
    private Integer idSelecionado;

    public LeitorPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formulario(new String[] {"Nome:", "CPF:", "E-mail:"},
                                    new JComponent[] {txtNome, txtCpf, txtEmail});
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Novo / Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Dados do leitor"));
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selecionar();
        });
        btnSalvar.addActionListener(e -> Ui.executar(this, this::salvar));
        btnExcluir.addActionListener(e -> Ui.executar(this, this::excluir));
        btnLimpar.addActionListener(e -> limpar());
    }

    @Override
    public void atualizar() {
        Ui.executar(this, () -> {
            leitores = controller.listar();
            modelo.setRowCount(0);
            for (Leitor l : leitores) {
                modelo.addRow(new Object[] {l.getIdLeitor(), l.getNome(), l.getCpfFormatado(), l.getEmail()});
            }
            limpar();
        });
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        Leitor l = leitores.get(linha);
        idSelecionado = l.getIdLeitor();
        txtNome.setText(l.getNome());
        txtCpf.setText(l.getCpfFormatado());
        txtEmail.setText(l.getEmail());
        btnSalvar.setText("Atualizar");
    }

    private void limpar() {
        idSelecionado = null;
        txtNome.setText("");
        txtCpf.setText("");
        txtEmail.setText("");
        tabela.clearSelection();
        btnSalvar.setText("Cadastrar");
    }

    private void salvar() throws Exception {
        if (idSelecionado == null) controller.cadastrar(txtNome.getText(), txtCpf.getText(), txtEmail.getText());
        else controller.atualizar(idSelecionado, txtNome.getText(), txtCpf.getText(), txtEmail.getText());
        atualizar();
    }

    private void excluir() throws Exception {
        if (idSelecionado == null) {
            Ui.info(this, "Selecione um leitor na tabela para excluir.");
            return;
        }
        if (Ui.confirmar(this, "Excluir o leitor \"" + txtNome.getText() + "\"?")) {
            controller.excluir(idSelecionado);
            atualizar();
        }
    }
}
