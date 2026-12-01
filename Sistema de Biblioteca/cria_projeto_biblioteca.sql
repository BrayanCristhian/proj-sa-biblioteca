-- =====================================================================
-- Sistema de Biblioteca - Script de criação do banco de dados (MySQL)
-- Entidades: Autor, Livro, Leitor e Empréstimo
-- =====================================================================

-- Remove o banco caso já exista e recria do zero
DROP DATABASE IF EXISTS DB_BIBLIOTECA;
CREATE DATABASE DB_BIBLIOTECA CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE DB_BIBLIOTECA;

-- Tabela de Autor (TB_SB_AUTOR)
CREATE TABLE TB_SB_AUTOR (
    id_autor        INT         NOT NULL,
    nm_autor        VARCHAR(80) NOT NULL,
    ds_nacionalidade VARCHAR(40) NOT NULL
);

-- Tabela de Livro (TB_SB_LIVRO)
CREATE TABLE TB_SB_LIVRO (
    id_livro                 INT          NOT NULL,
    id_autor                 INT          NOT NULL,
    nm_titulo                VARCHAR(150) NOT NULL,
    nr_isbn                  VARCHAR(13)  NOT NULL,
    nr_ano_publicacao        SMALLINT     NOT NULL,
    qt_exemplares_disponiveis INT         NOT NULL DEFAULT 0
);

-- Tabela de Leitor (TB_SB_LEITOR)
CREATE TABLE TB_SB_LEITOR (
    id_leitor  INT          NOT NULL,
    nm_leitor  VARCHAR(80)  NOT NULL,
    nr_cpf     CHAR(11)     NOT NULL,
    ds_email   VARCHAR(100) NOT NULL
);

-- Tabela de Empréstimo (TB_SB_EMPRESTIMO)
CREATE TABLE TB_SB_EMPRESTIMO (
    id_emprestimo         INT     NOT NULL,
    id_livro              INT     NOT NULL,
    id_leitor             INT     NOT NULL,
    dt_emprestimo         DATE    NOT NULL,
    dt_previsao_devolucao DATE    NOT NULL,
    dt_devolucao          DATE    NULL,
    fl_devolvido          BOOLEAN NOT NULL DEFAULT FALSE,
    -- Coluna auxiliar (RN05): vale 1 enquanto o empréstimo está em aberto e
    -- NULL depois de devolvido. Permite a UNIQUE abaixo bloquear, no próprio
    -- banco, dois empréstimos abertos do mesmo livro para o mesmo leitor.
    fl_aberto TINYINT GENERATED ALWAYS AS (IF(fl_devolvido, NULL, 1)) STORED
);

-- Autor
ALTER TABLE TB_SB_AUTOR
    ADD CONSTRAINT PRIMARY KEY (id_autor),
    MODIFY COLUMN id_autor INT NOT NULL AUTO_INCREMENT;

-- Livro
ALTER TABLE TB_SB_LIVRO
    ADD CONSTRAINT PRIMARY KEY (id_livro),
    MODIFY COLUMN id_livro INT NOT NULL AUTO_INCREMENT,
    -- FK oriunda do AUTOR (Autor 1:N Livro)
    ADD CONSTRAINT FK_AUTOR_LIVRO FOREIGN KEY (id_autor)
        REFERENCES TB_SB_AUTOR (id_autor),
    -- RN03: ISBN único
    ADD CONSTRAINT UN_ISBN_LIVRO UNIQUE (nr_isbn),
    -- RN01/RN02: o estoque nunca pode ficar negativo
    ADD CONSTRAINT CK_EXEMPLARES_LIVRO CHECK (qt_exemplares_disponiveis >= 0);

-- Leitor
ALTER TABLE TB_SB_LEITOR
    ADD CONSTRAINT PRIMARY KEY (id_leitor),
    MODIFY COLUMN id_leitor INT NOT NULL AUTO_INCREMENT,
    ADD CONSTRAINT UN_CPF_LEITOR UNIQUE (nr_cpf),
    ADD CONSTRAINT UN_EMAIL_LEITOR UNIQUE (ds_email);

-- Empréstimo
ALTER TABLE TB_SB_EMPRESTIMO
    ADD CONSTRAINT PRIMARY KEY (id_emprestimo),
    MODIFY COLUMN id_emprestimo INT NOT NULL AUTO_INCREMENT,
    -- FK oriunda do LIVRO (Livro 1:N Empréstimo)
    ADD CONSTRAINT FK_LIVRO_EMPRESTIMO FOREIGN KEY (id_livro)
        REFERENCES TB_SB_LIVRO (id_livro),
    -- FK oriunda do LEITOR (Leitor 1:N Empréstimo)
    ADD CONSTRAINT FK_LEITOR_EMPRESTIMO FOREIGN KEY (id_leitor)
        REFERENCES TB_SB_LEITOR (id_leitor),
    -- RN05: bloqueia empréstimo aberto duplicado (mesmo leitor + mesmo livro)
    ADD CONSTRAINT UN_EMPRESTIMO_ABERTO UNIQUE (id_livro, id_leitor, fl_aberto);

-- =====================================================================
-- Dados de exemplo (úteis para testar e apresentar o sistema)
-- =====================================================================
INSERT INTO TB_SB_AUTOR (nm_autor, ds_nacionalidade) VALUES
    ('Machado de Assis',          'Brasileira'),
    ('Clarice Lispector',         'Brasileira'),
    ('George Orwell',             'Britânica'),
    ('Gabriel García Márquez',    'Colombiana');

INSERT INTO TB_SB_LIVRO (id_autor, nm_titulo, nr_isbn, nr_ano_publicacao, qt_exemplares_disponiveis) VALUES
    (1, 'Dom Casmurro',                '9788508010011', 1899, 3),
    (1, 'Memórias Póstumas de Brás Cubas', '9788575420027', 1881, 2),
    (2, 'A Hora da Estrela',           '9788535910032', 1977, 1),
    (3, '1984',                        '9788535910049', 1949, 4),
    (4, 'Cem Anos de Solidão',         '9780321450050', 1967, 2);

INSERT INTO TB_SB_LEITOR (nm_leitor, nr_cpf, ds_email) VALUES
    ('Ana Souza',    '12345678909', 'ana.souza@email.com'),
    ('Bruno Lima',   '98765432100', 'bruno.lima@email.com'),
    ('Carla Dias',   '11144477735', 'carla.dias@email.com');

-- Um empréstimo já em atraso, para demonstrar o destaque em vermelho (RNF02)
INSERT INTO TB_SB_EMPRESTIMO (id_livro, id_leitor, dt_emprestimo, dt_previsao_devolucao)
    VALUES (3, 2, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 6 DAY));
UPDATE TB_SB_LIVRO SET qt_exemplares_disponiveis = qt_exemplares_disponiveis - 1 WHERE id_livro = 3;
