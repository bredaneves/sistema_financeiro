CREATE TABLE lancamento (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cod_user           bigint        NOT NULL,
    cod_banco          integer       NOT NULL REFERENCES banco (cod_banco),
    id_arquivo_extrato bigint        NOT NULL REFERENCES arquivo_extrato (id),
    dt_lancto          date          NOT NULL,
    desc_lancto        text          NOT NULL,
    val_lancto         numeric(15,2) NOT NULL,
    ocorrencia         integer       NOT NULL CHECK (ocorrencia >= 1),
    CONSTRAINT uq_lancamento UNIQUE
        (cod_user, cod_banco, dt_lancto, desc_lancto, val_lancto, ocorrencia)
);

CREATE INDEX ix_lancamento_user_data ON lancamento (cod_user, dt_lancto DESC);
