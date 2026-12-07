CREATE TABLE upload_extrato (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cod_user         bigint      NOT NULL,
    cod_banco        integer     NOT NULL REFERENCES banco (cod_banco),
    nome_arquivo     text        NOT NULL,
    conteudo_arquivo bytea       NOT NULL,
    dthr_upload      timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX ix_upload_extrato_user_dthr
    ON upload_extrato (cod_user, dthr_upload DESC);
