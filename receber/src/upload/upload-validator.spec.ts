import { describe, it, expect } from 'vitest';
import { validarArquivo } from './upload-validator.js';

describe('validarArquivo', () => {
  it('aceita um arquivo csv válido', () => {
    const erros = validarArquivo({
      nomeArquivo: 'extrato_itau_2026.csv',
      conteudo: Buffer.from('data;descricao;valor\n01/01/2026;PIX;10,00'),
    });

    expect(erros).toEqual([]);
  });

  it('rejeita extensão diferente de .csv ou .txt', () => {
    const erros = validarArquivo({
      nomeArquivo: 'extrato.pdf',
      conteudo: Buffer.from('conteudo qualquer'),
    });

    expect(erros).toContain('Extensão não permitida. Use .csv ou .txt.');
  });

  it('rejeita arquivo vazio', () => {
    const erros = validarArquivo({
      nomeArquivo: 'extrato.csv',
      conteudo: Buffer.alloc(0),
    });

    expect(erros).toContain('O arquivo está vazio.');
  });

  it('rejeita arquivo maior que 1 MB', () => {
    const erros = validarArquivo({
      nomeArquivo: 'extrato.csv',
      conteudo: Buffer.alloc(1024 * 1024 + 1),
    });

    expect(erros).toContain('O arquivo excede o tamanho máximo de 1 MB.');
  });

  it.each(['', '   ', '..\\..\\segredo.csv', 'a/b.csv', 'extrato<1>.csv'])(
    'rejeita nome de arquivo inválido: "%s"',
    (nomeArquivo) => {
      const erros = validarArquivo({
        nomeArquivo,
        conteudo: Buffer.from('x'),
      });

      expect(erros).toContain('Nome de arquivo inválido.');
    },
  );

   it('aceita arquivo com exatamente 1 MB', () => {
    const erros = validarArquivo({
      nomeArquivo: 'extrato.csv',
      conteudo: Buffer.alloc(1024 * 1024),
    });

    expect(erros).toEqual([]);
  });

  it('acumula vários erros ao mesmo tempo', () => {
    const erros = validarArquivo({
      nomeArquivo: 'a/b.pdf',
      conteudo: Buffer.alloc(0),
    });

    expect(erros).toHaveLength(3);
    expect(erros).toContain('Extensão não permitida. Use .csv ou .txt.');
    expect(erros).toContain('O arquivo está vazio.');
    expect(erros).toContain('Nome de arquivo inválido.');
  });

});
