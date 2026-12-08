DROP DATABASE IF EXISTS sistema_biblioteca;


-- Sistema de Biblioteca
CREATE DATABASE sistema_biblioteca
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE sistema_biblioteca;

-- Tabelas independentes
CREATE TABLE TB_SB_AUTOR (
  id_autor        INT          NOT NULL AUTO_INCREMENT,
  nm_autor        VARCHAR(150) NOT NULL,
  nm_nacionalidade VARCHAR(80),
  PRIMARY KEY (id_autor)
);

CREATE TABLE TB_SB_TEMA (
  id_tema  INT          NOT NULL AUTO_INCREMENT,
  nm_tema  VARCHAR(100) NOT NULL,
  ds_tema  VARCHAR(255),
  PRIMARY KEY (id_tema)
);

CREATE TABLE TB_SB_PERMISSAO (
  id_permissao  INT          NOT NULL AUTO_INCREMENT,
  nm_permissao  VARCHAR(100) NOT NULL,
  ds_permissao  VARCHAR(255),
  PRIMARY KEY (id_permissao)
);

CREATE TABLE TB_SB_LEITOR (
  id_leitor  INT          NOT NULL AUTO_INCREMENT,
  nm_leitor  VARCHAR(150) NOT NULL,
  nr_cpf     VARCHAR(14),
  ds_email   VARCHAR(150),
  ds_login   VARCHAR(100),
  ds_senha   VARCHAR(255) NOT NULL,
  vl_score   INT,
  PRIMARY KEY (id_leitor)
);

-- Usuários internos
CREATE TABLE TB_SB_ATENDENTE (
  id_pessoa     INT          NOT NULL AUTO_INCREMENT,
  nm_pessoa     VARCHAR(150) NOT NULL,
  ds_login      VARCHAR(100),
  ds_senha      VARCHAR(255) NOT NULL,
  id_permissao  INT,
  PRIMARY KEY (id_pessoa),
  CONSTRAINT fk_atendente_permissao
    FOREIGN KEY (id_permissao) REFERENCES TB_SB_PERMISSAO (id_permissao)
);

CREATE TABLE TB_SB_COORDENACAO (
  id_coordenacao  INT          NOT NULL AUTO_INCREMENT,
  nm_coordenacao  VARCHAR(150) NOT NULL,
  ds_login        VARCHAR(100),
  ds_senha        VARCHAR(255) NOT NULL,
  id_permissao    INT,
  PRIMARY KEY (id_coordenacao),
  CONSTRAINT fk_coordenacao_permissao
    FOREIGN KEY (id_permissao) REFERENCES TB_SB_PERMISSAO (id_permissao)
);

-- Livros e reservas
CREATE TABLE TB_SB_LIVRO (
  id_livro                INT          NOT NULL AUTO_INCREMENT,
  id_tema1                INT,
  id_pessoa               INT          NOT NULL,
  ds_titulo               VARCHAR(200) NOT NULL,
  nr_isbn                 VARCHAR(20)  NOT NULL,
  nr_ano_publicacao       INT          NOT NULL,
  qt_exemplares_disponiveis INT,
  ds_editora              VARCHAR(50),
  id_autor                INT,
  PRIMARY KEY (id_livro),
  CONSTRAINT fk_livro_tema
    FOREIGN KEY (id_tema1) REFERENCES TB_SB_TEMA (id_tema),
  CONSTRAINT fk_livro_atendente
    FOREIGN KEY (id_pessoa) REFERENCES TB_SB_ATENDENTE (id_pessoa),
  CONSTRAINT fk_livro_autor
    FOREIGN KEY (id_autor) REFERENCES TB_SB_AUTOR (id_autor)
);

CREATE TABLE TB_SB_RESERVA (
  id_reserva        INT         NOT NULL AUTO_INCREMENT,
  id_leitor         INT         NOT NULL,
  id_exemplar       INT         NOT NULL,
  dt_reserva        DATE        NOT NULL,
  dt_limite_resgate DATE        NOT NULL,
  st_reserva        VARCHAR(30),
  PRIMARY KEY (id_reserva),
  CONSTRAINT fk_reserva_leitor
    FOREIGN KEY (id_leitor) REFERENCES TB_SB_LEITOR (id_leitor)
);

-- Tabela associativa (N:N entre livro e reserva)
CREATE TABLE TB_A_LIVRO_RESERVA (
  id_livro    INT NOT NULL,
  id_reserva  INT NOT NULL,
  PRIMARY KEY (id_livro, id_reserva),
  CONSTRAINT fk_lr_livro
    FOREIGN KEY (id_livro) REFERENCES TB_SB_LIVRO (id_livro),
  CONSTRAINT fk_lr_reserva
    FOREIGN KEY (id_reserva) REFERENCES TB_SB_RESERVA (id_reserva)
);

-- Empréstimos, renovações e penalidades
CREATE TABLE TB_SB_EMPRESTIMO (
  id_emprestimo         INT     NOT NULL AUTO_INCREMENT,
  dt_emprestimo         DATE    NOT NULL,
  dt_previsao_devolucao DATE    NOT NULL,
  st_devolvido          CHAR(1) NOT NULL,
  id_livro              INT,
  id_leitor             INT,
  PRIMARY KEY (id_emprestimo),
  CONSTRAINT fk_emprestimo_livro
    FOREIGN KEY (id_livro) REFERENCES TB_SB_LIVRO (id_livro),
  CONSTRAINT fk_emprestimo_leitor
    FOREIGN KEY (id_leitor) REFERENCES TB_SB_LEITOR (id_leitor)
);

CREATE TABLE TB_SB_RENOVACAO (
  id_renovacao      INT  NOT NULL AUTO_INCREMENT,
  id_emprestimo     INT  NOT NULL,
  dt_renovacao      DATE NOT NULL,
  dt_nova_devolucao DATE NOT NULL,
  nr_renovacao      INT  NOT NULL,
  PRIMARY KEY (id_renovacao),
  CONSTRAINT fk_renovacao_emprestimo
    FOREIGN KEY (id_emprestimo) REFERENCES TB_SB_EMPRESTIMO (id_emprestimo)
);

CREATE TABLE TB_SB_PENALIDADE (
  id_penalidade    INT           NOT NULL AUTO_INCREMENT,
  id_emprestimo    INT           NOT NULL,
  id_leitor        INT           NOT NULL,
  id_atendente     INT           NOT NULL,
  id_coordenacao   INT           NOT NULL,
  tp_penalidade    VARCHAR(30),
  vl_penalidade    DECIMAL(5,2),
  ds_justificativa VARCHAR(255)  NOT NULL,
  st_penalidade    VARCHAR(30),
  PRIMARY KEY (id_penalidade),
  CONSTRAINT fk_penalidade_emprestimo
    FOREIGN KEY (id_emprestimo) REFERENCES TB_SB_EMPRESTIMO (id_emprestimo),
  CONSTRAINT fk_penalidade_leitor
    FOREIGN KEY (id_leitor) REFERENCES TB_SB_LEITOR (id_leitor),
  CONSTRAINT fk_penalidade_atendente
    FOREIGN KEY (id_atendente) REFERENCES TB_SB_ATENDENTE (id_pessoa),
  CONSTRAINT fk_penalidade_coordenacao
    FOREIGN KEY (id_coordenacao) REFERENCES TB_SB_COORDENACAO (id_coordenacao)
);