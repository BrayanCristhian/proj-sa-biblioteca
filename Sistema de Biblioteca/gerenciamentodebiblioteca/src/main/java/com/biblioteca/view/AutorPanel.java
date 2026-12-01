package com.biblioteca.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.biblioteca.controller.AutorController;
import com.biblioteca.model.Autor;

/** Tela de CRUD de autores. */
public class AutorPanel extends JPanel implements Atualizavel {
    private final AutorController controller = new AutorController();
    private final DefaultTableModel modelo = Ui.modelo("Código", "Nome", "Nacionalidade");
    private final JTable tabela = Ui.tabela(modelo);
    private final JTextField txtNome = new JTextField(30);
    private final JTextField txtNacionalidade = new JTextField(20);
    private final JButton btnSalvar = new JButton("Cadastrar");
    private List<Autor> autores = List.of();
    private Integer idSelecionado; // null = novo autor

    public AutorPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formulario(new String[] {"Nome:", "Nacionalidade:"},
                                    new javax.swing.JComponent[] {txtNome, txtNacionalidade});
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Novo / Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Dados do autor"));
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
            autores = controller.listar();
            modelo.setRowCount(0);
            for (Autor a : autores) modelo.addRow(new Object[] {a.getIdAutor(), a.getNome(), a.getNacionalidade()});
            limpar();
        });
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        Autor a = autores.get(linha);
        idSelecionado = a.getIdAutor();
        txtNome.setText(a.getNome());
        txtNacionalidade.setText(a.getNacionalidade());
        btnSalvar.setText("Atualizar");
    }

    private void limpar() {
        idSelecionado = null;
        txtNome.setText("");
        txtNacionalidade.setText("");
        tabela.clearSelection();
        btnSalvar.setText("Cadastrar");
    }

    private void salvar() throws Exception {
        if (idSelecionado == null) controller.cadastrar(txtNome.getText(), txtNacionalidade.getText());
        else controller.atualizar(idSelecionado, txtNome.getText(), txtNacionalidade.getText());
        atualizar();
    }

    private void excluir() throws Exception {
        if (idSelecionado == null) {
            Ui.info(this, "Selecione um autor na tabela para excluir.");
            return;
        }
        if (Ui.confirmar(this, "Excluir o autor \"" + txtNome.getText() + "\"?")) {
            controller.excluir(idSelecionado);
            atualizar();
        }
    }
}
