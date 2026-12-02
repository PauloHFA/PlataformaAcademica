-- =============================================================================
-- V1__init_schema.sql
-- Schema inicial versionado da Plataforma Acadêmica (PostgreSQL / H2 compatível)
-- =============================================================================

CREATE TABLE IF NOT EXISTS plataforma (
    id UUID NOT NULL,
    nome VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS usuario (
    id UUID NOT NULL,
    tipo_usuario VARCHAR(31) NOT NULL,
    nome VARCHAR(255) NOT NULL,
    sobrenome VARCHAR(255),
    email VARCHAR(255) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    data_nascimento DATE,
    telefone VARCHAR(255),
    descricao TEXT,
    biografia TEXT,
    instituicao VARCHAR(255),
    instituicao_ensino VARCHAR(255),
    cep VARCHAR(255),
    pais VARCHAR(255),
    cidade VARCHAR(255),
    site VARCHAR(255),
    foto_url VARCHAR(255),
    foto_perfil TEXT,
    avatar BYTEA,
    email_confirmado BOOLEAN,
    token_confirmacao_email VARCHAR(255),
    token_confirmacao_expira_em TIMESTAMP(6),
    pontos NUMERIC(19, 2),
    moedas NUMERIC(19, 2),
    nivel VARCHAR(255),
    data_cadastro TIMESTAMP(6) NOT NULL,
    ultimo_login TIMESTAMP(6),
    version BIGINT,
    plataforma_id UUID,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT fk_usuario_plataforma FOREIGN KEY (plataforma_id) REFERENCES plataforma (id)
);

CREATE TABLE IF NOT EXISTS usuario_papeis (
    usuario_id UUID NOT NULL,
    papel VARCHAR(50),
    CONSTRAINT fk_usuario_papeis_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_usuario_papeis_papel CHECK (papel IN ('ROLE_ADMIN', 'ROLE_ALUNO', 'ROLE_PROFESSOR'))
);

CREATE TABLE IF NOT EXISTS admins (
    id UUID NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_admins_usuario FOREIGN KEY (id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS professor (
    id UUID NOT NULL,
    matricula VARCHAR(8) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_professor_usuario FOREIGN KEY (id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS perfis (
    id UUID NOT NULL,
    curso VARCHAR(300),
    bio TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_perfis_usuario FOREIGN KEY (id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS sala_de_aula (
    id UUID NOT NULL,
    nome VARCHAR(255) NOT NULL,
    codigo VARCHAR(8) NOT NULL,
    codigo_sala VARCHAR(8) NOT NULL,
    criador_id UUID NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_sala_codigo UNIQUE (codigo),
    CONSTRAINT uk_sala_codigo_sala UNIQUE (codigo_sala),
    CONSTRAINT fk_sala_criador FOREIGN KEY (criador_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS sala_membro (
    id UUID NOT NULL,
    sala_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    papel VARCHAR(50) NOT NULL,
    data_entrada TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_sala_usuario UNIQUE (sala_id, usuario_id),
    CONSTRAINT fk_sala_membro_sala FOREIGN KEY (sala_id) REFERENCES sala_de_aula (id),
    CONSTRAINT ck_sala_membro_papel CHECK (papel IN ('ALUNO', 'DOCENTE'))
);

CREATE TABLE IF NOT EXISTS solicitacao_entrada (
    id UUID NOT NULL,
    sala_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    data_solicitacao TIMESTAMP(6) NOT NULL,
    data_resposta TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_solicitacao_sala FOREIGN KEY (sala_id) REFERENCES sala_de_aula (id),
    CONSTRAINT fk_solicitacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_solicitacao_status CHECK (status IN ('APROVADA', 'PENDENTE', 'REJEITADA'))
);

CREATE TABLE IF NOT EXISTS atividade (
    id UUID NOT NULL,
    titulo VARCHAR(255),
    descricao VARCHAR(255),
    documento_url VARCHAR(255),
    tipo_documento_submissao VARCHAR(255),
    data_entrega DATE,
    pontos DOUBLE PRECISION,
    autor_id UUID NOT NULL,
    sala_id UUID NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_atividade_autor FOREIGN KEY (autor_id) REFERENCES usuario (id),
    CONSTRAINT fk_atividade_sala FOREIGN KEY (sala_id) REFERENCES sala_de_aula (id)
);

CREATE TABLE IF NOT EXISTS submissaoatividade (
    id UUID NOT NULL,
    atividade_id UUID NOT NULL,
    aluno_id UUID NOT NULL,
    descricao TEXT,
    url_documento VARCHAR(255),
    data_submissao TIMESTAMP(6),
    nota DOUBLE PRECISION,
    feedback TEXT,
    data_correcao TIMESTAMP(6),
    recebida BOOLEAN,
    data_recebimento TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_submissao_atividade_aluno UNIQUE (atividade_id, aluno_id),
    CONSTRAINT fk_submissao_atividade FOREIGN KEY (atividade_id) REFERENCES atividade (id),
    CONSTRAINT fk_submissao_aluno FOREIGN KEY (aluno_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS frequencia (
    id UUID NOT NULL,
    aluno_id UUID NOT NULL,
    sala_id UUID NOT NULL,
    data DATE NOT NULL,
    presente BOOLEAN NOT NULL,
    justificativa TEXT,
    PRIMARY KEY (id),
    CONSTRAINT uk_frequencia_aluno_sala_data UNIQUE (aluno_id, sala_id, data),
    CONSTRAINT fk_frequencia_aluno FOREIGN KEY (aluno_id) REFERENCES usuario (id),
    CONSTRAINT fk_frequencia_sala FOREIGN KEY (sala_id) REFERENCES sala_de_aula (id)
);

CREATE TABLE IF NOT EXISTS postagem (
    id UUID NOT NULL,
    titulo VARCHAR(255),
    conteudo VARCHAR(255),
    imagem_url VARCHAR(255),
    curtidas INTEGER,
    usuario_id UUID,
    plataforma_id UUID,
    PRIMARY KEY (id),
    CONSTRAINT fk_postagem_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_postagem_plataforma FOREIGN KEY (plataforma_id) REFERENCES plataforma (id)
);

CREATE TABLE IF NOT EXISTS curtida (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    postagem_id UUID NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_curtida_usuario_postagem UNIQUE (usuario_id, postagem_id),
    CONSTRAINT fk_curtida_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_curtida_postagem FOREIGN KEY (postagem_id) REFERENCES postagem (id)
);

CREATE TABLE IF NOT EXISTS comentarios (
    id UUID NOT NULL,
    conteudo TEXT,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    tipo_destino VARCHAR(50) NOT NULL,
    autor_id UUID NOT NULL,
    sala_de_aula_id UUID,
    atividade_id UUID,
    postagem_id UUID,
    PRIMARY KEY (id),
    CONSTRAINT fk_comentario_autor FOREIGN KEY (autor_id) REFERENCES usuario (id),
    CONSTRAINT fk_comentario_sala FOREIGN KEY (sala_de_aula_id) REFERENCES sala_de_aula (id),
    CONSTRAINT fk_comentario_atividade FOREIGN KEY (atividade_id) REFERENCES atividade (id),
    CONSTRAINT fk_comentario_postagem FOREIGN KEY (postagem_id) REFERENCES postagem (id),
    CONSTRAINT ck_comentario_tipo_destino CHECK (tipo_destino IN ('ATIVIDADE', 'ATIVIDADES_GERAIS', 'POSTAGEM', 'SALADEAULA'))
);

CREATE TABLE IF NOT EXISTS amizades (
    id UUID NOT NULL,
    solicitante_id UUID NOT NULL,
    destinatario_id UUID NOT NULL,
    status VARCHAR(50),
    criado_em TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_amizade_solicitante_destinatario UNIQUE (solicitante_id, destinatario_id),
    CONSTRAINT fk_amizade_solicitante FOREIGN KEY (solicitante_id) REFERENCES usuario (id),
    CONSTRAINT fk_amizade_destinatario FOREIGN KEY (destinatario_id) REFERENCES usuario (id),
    CONSTRAINT ck_amizade_status CHECK (status IN ('ACEITO', 'PENDENTE', 'RECUSADO'))
);

CREATE TABLE IF NOT EXISTS conexao_amizade (
    id VARCHAR(255) NOT NULL,
    solicitante_id VARCHAR(255) NOT NULL,
    destinatario_id VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    data_solicitacao TIMESTAMP(6),
    data_resposta TIMESTAMP(6),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS mensagens (
    id UUID NOT NULL,
    remetente_id UUID NOT NULL,
    destinatario_id UUID NOT NULL,
    conteudo TEXT NOT NULL,
    criado_em TIMESTAMP(6) NOT NULL,
    lida BOOLEAN NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS notificacao (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    mensagem VARCHAR(255),
    tipo VARCHAR(255),
    referencia_id UUID,
    lida BOOLEAN,
    data_criacao TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notificacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS artigo (
    id UUID NOT NULL,
    titulo VARCHAR(255),
    conteudo TEXT,
    autor_id UUID NOT NULL,
    criado_em TIMESTAMP(6),
    atualizado_em TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_artigo_autor FOREIGN KEY (autor_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS comunidades (
    id UUID NOT NULL,
    nome VARCHAR(255),
    descricao VARCHAR(255),
    dono_id UUID,
    criado_em TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_comunidade_dono FOREIGN KEY (dono_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS membros_comunidade (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    comunidade_id UUID NOT NULL,
    papel VARCHAR(255),
    entrou_em TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_membro_comunidade UNIQUE (usuario_id, comunidade_id),
    CONSTRAINT fk_membro_comunidade_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_membro_comunidade_comunidade FOREIGN KEY (comunidade_id) REFERENCES comunidades (id)
);

CREATE TABLE IF NOT EXISTS chat_tempo_real_usuarios (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    sala_chat VARCHAR(255) NOT NULL,
    conectado_em TIMESTAMP(6),
    ativo BOOLEAN,
    PRIMARY KEY (id),
    CONSTRAINT fk_chat_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS conteudo_mercado (
    id UUID NOT NULL,
    autor_id UUID NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    descricao VARCHAR(1000),
    categoria VARCHAR(255),
    tags VARCHAR(500),
    tipo_conteudo VARCHAR(50) NOT NULL,
    nivel_dificuldade VARCHAR(50),
    preco NUMERIC(38, 2) NOT NULL,
    caminho_arquivo VARCHAR(255),
    thumbnail_url VARCHAR(255),
    url_download VARCHAR(255),
    downloads INTEGER NOT NULL,
    avaliacao DOUBLE PRECISION NOT NULL,
    total_avaliacoes INTEGER,
    ativo BOOLEAN NOT NULL,
    data_criacao TIMESTAMP(6),
    data_atualizacao TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_conteudo_mercado_autor FOREIGN KEY (autor_id) REFERENCES usuario (id),
    CONSTRAINT ck_conteudo_tipo CHECK (tipo_conteudo IN ('APOSTILA', 'CURSO_VIDEO', 'EXERCICIO_RESOLVIDO', 'GUIA_ESTUDO', 'MATERIAL_DIDATICO', 'TEMPLATE_PROJETO')),
    CONSTRAINT ck_conteudo_nivel CHECK (nivel_dificuldade IN ('AVANCADO', 'INICIANTE', 'INTERMEDIARIO'))
);

CREATE TABLE IF NOT EXISTS compra_conteudo (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    conteudo_mercado_id UUID NOT NULL,
    valor_pago DOUBLE PRECISION,
    pago BOOLEAN,
    data_compra TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_compra_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_compra_conteudo FOREIGN KEY (conteudo_mercado_id) REFERENCES conteudo_mercado (id)
);

CREATE TABLE IF NOT EXISTS interacao_usuario (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    tipo_interacao VARCHAR(50) NOT NULL,
    entidade_id UUID,
    entidade_tipo VARCHAR(255),
    tags VARCHAR(255),
    peso_interacao DOUBLE PRECISION NOT NULL,
    data_interacao TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_interacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_interacao_tipo CHECK (tipo_interacao IN (
        'ACEITACAO_AMIZADE', 'COMENTARIO', 'COMPARTILHAMENTO', 'CURTIDA',
        'ENTRADA_COMUNIDADE', 'ENVIO_SOLICITACAO_AMIZADE', 'PARTICIPACAO_ATIVIDADE', 'VISUALIZACAO'
    ))
);

CREATE TABLE IF NOT EXISTS recomendacao_usuario (
    id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    usuario_recomendado_id UUID NOT NULL,
    tipo_recomendacao VARCHAR(50),
    motivo_recomendacao VARCHAR(255),
    score_similaridade DOUBLE PRECISION NOT NULL,
    ativo BOOLEAN,
    data_criacao TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_recomendacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_recomendacao_recomendado FOREIGN KEY (usuario_recomendado_id) REFERENCES usuario (id),
    CONSTRAINT ck_recomendacao_tipo CHECK (tipo_recomendacao IN ('AMIZADE', 'COLABORACAO_PROJETO', 'ESTUDO_GRUPO', 'MENTORIA'))
);

-- Índices de performance para consultas frequentes
CREATE INDEX IF NOT EXISTS idx_usuario_token_confirmacao ON usuario (token_confirmacao_email);
CREATE INDEX IF NOT EXISTS idx_postagem_usuario ON postagem (usuario_id);
CREATE INDEX IF NOT EXISTS idx_postagem_curtidas ON postagem (curtidas DESC);
CREATE INDEX IF NOT EXISTS idx_atividade_sala ON atividade (sala_id);
CREATE INDEX IF NOT EXISTS idx_notificacao_usuario_lida ON notificacao (usuario_id, lida);
CREATE INDEX IF NOT EXISTS idx_mensagens_participantes ON mensagens (remetente_id, destinatario_id, criado_em);
CREATE INDEX IF NOT EXISTS idx_comentarios_postagem ON comentarios (postagem_id);
CREATE INDEX IF NOT EXISTS idx_comentarios_sala ON comentarios (sala_de_aula_id);
CREATE INDEX IF NOT EXISTS idx_comentarios_atividade ON comentarios (atividade_id);
