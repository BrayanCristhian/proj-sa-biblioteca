package com.biblioteca.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.biblioteca.controller.AutorController;
import com.biblioteca.controller.LivroController;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Livro;

/** Consulta de acervo (busca por título ou autor) e CRUD de livros (UC01). */
public class LivroPanel extends JPanel implements Atualizavel {
    private final LivroController controller = new LivroController();
    private final AutorController autorController = new AutorController();
    private final DefaultTableModel modelo =
        Ui.modelo("Código", "Título", "Autor", "ISBN", "Ano", "Disponíveis");
    private final JTable tabela = Ui.tabela(modelo);

    private final JTextField txtBusca = new JTextField(30);
    private final JComboBox<Autor> cmbAutor = new JComboBox<>();
    private final JTextField txtTitulo = new JTextField(30);
    private final JTextField txtIsbn = new JTextField(16);
    private final JTextField txtAno = new JTextField(6);
    private final JTextField txtExemplares = new JTextField(6);
    private final JButton btnSalvar = new JButton("Cadastrar");

    private List<Livro> livros = List.of();
    private Integer idSelecionado;

    public LivroPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Barra de consulta (RNF01: busca parcial por título ou autor)
        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Mostrar todos");
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.setBorder(BorderFactory.createTitledBorder("Consulta de acervo"));
        busca.add(new JLabel("Título ou autor:"));
        busca.add(txtBusca);
        busca.add(btnBuscar);
        busca.add(btnTodos);

        // Formulário de cadastro/edição
        JPanel form = Ui.formulario(
            new String[] {"Autor:", "Título:", "ISBN:", "Ano de publicação:", "Exemplares disponíveis:"},
            new JComponent[] {cmbAutor, txtTitulo, txtIsbn, txtAno, txtExemplares});
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Novo / Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);
        JPanel cadastro = new JPanel(new BorderLayout());
        cadastro.setBorder(BorderFactory.createTitledBorder("Dados do livro"));
        cadastro.add(form, BorderLayout.CENTER);
        cadastro.add(botoes, BorderLayout.SOUTH);

        add(busca, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(cadastro, BorderLayout.SOUTH);

        txtBusca.addActionListener(e -> Ui.executar(this, this::consultar));
        btnBuscar.addActionListener(e -> Ui.executar(this, this::consultar));
        btnTodos.addActionListener(e -> {
            txtBusca.setText("");
            Ui.executar(this, this::consultar);
        });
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
            // Recarrega os autores do combo (podem ter sido cadastrados na outra aba)
            cmbAutor.removeAllItems();
            for (Autor a : autorController.listar()) cmbAutor.addItem(a);
            consultar();
        });
    }

    private void consultar() throws Exception {
        livros = controller.consultar(txtBusca.getText());
        modelo.setRowCount(0);
        for (Livro l : livros) {
            modelo.addRow(new Object[] {l.getIdLivro(), l.getTitulo(), l.getNomeAutor(), l.getIsbn(),
                                        l.getAnoPublicacao(), l.getExemplaresDisponiveis()});
        }
        limpar();
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        Livro l = livros.get(linha);
        idSelecionado = l.getIdLivro();
        for (int i = 0; i < cmbAutor.getItemCount(); i++) {
            if (cmbAutor.getItemAt(i).getIdAutor().equals(l.getIdAutor())) cmbAutor.setSelectedIndex(i);
        }
        txtTitulo.setText(l.getTitulo());
        txtIsbn.setText(l.getIsbn());
        txtAno.setText(String.valueOf(l.getAnoPublicacao()));
        txtExemplares.setText(String.valueOf(l.getExemplaresDisponiveis()));
        btnSalvar.setText("Atualizar");
    }

    private void limpar() {
        idSelecionado = null;
        txtTitulo.setText("");
        txtIsbn.setText("");
        txtAno.setText("");
        txtExemplares.setText("");
        tabela.clearSelection();
        btnSalvar.setText("Cadastrar");
    }

    private void salvar() throws Exception {
        Autor autor = (Autor) cmbAutor.getSelectedItem();
        Integer idAutor = autor == null ? null : autor.getIdAutor();
        int ano = Ui.inteiro(txtAno.getText(), "ano de publicação");
        int exemplares = Ui.inteiro(txtExemplares.getText(), "exemplares disponíveis");
        if (idSelecionado == null) {
            controller.cadastrar(idAutor, txtTitulo.getText(), txtIsbn.getText(), ano, exemplares);
        } else {
            controller.atualizar(idSelecionado, idAutor, txtTitulo.getText(), txtIsbn.getText(), ano, exemplares);
        }
        consultar();
    }

    private void excluir() throws Exception {
        if (idSelecionado == null) {
            Ui.info(this, "Selecione um livro na tabela para excluir.");
            return;
        }
        if (Ui.confirmar(this, "Excluir o livro \"" + txtTitulo.getText() + "\"?")) {
            controller.excluir(idSelecionado);
            consultar();
        }
    }
}
