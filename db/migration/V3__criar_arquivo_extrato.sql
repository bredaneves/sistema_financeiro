CREATE TABLE arquivo_extrato (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_upload     bigint      NOT NULL UNIQUE REFERENCES upload_extrato (id),
    cod_user      bigint      NOT NULL,
    cod_banco     integer     NOT NULL REFERENCES banco (cod_banco),
    status        text        NOT NULL,
    mensagem_erro text,
    dthr_criacao  timestamptz NOT NULL DEFAULT now(),
    dthr_inicio   timestamptz,
    dthr_fim      timestamptz,
    CONSTRAINT ck_arquivo_extrato_status CHECK (status IN (
        'PROCESSAMENTO_PENDENTE',
        'PROCESSANDO',
        'PROCESSAMENTO_CONCLUIDO',
        'ERRO_PROCESSAMENTO'))
);

CREATE INDEX ix_arquivo_extrato_user ON arquivo_extrato (cod_user, dthr_criacao DESC);
