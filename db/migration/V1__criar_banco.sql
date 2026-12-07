CREATE TABLE banco (
    cod_banco  integer PRIMARY KEY,
    nome_banco text NOT NULL
);

INSERT INTO banco (cod_banco, nome_banco) VALUES
    (341, 'Itaú'),
    (33,  'Santander');
