import { describe, it, expect, vi, beforeEach } from 'vitest';
import { BadRequestException } from '@nestjs/common';
import { ArquivosService } from './arquivos.service.js';
import { ArquivosRepository } from './arquivos.repository.js';

describe('ArquivosService', () => {
  let repositorio: ArquivosRepository;
  let servico: ArquivosService;

  beforeEach(() => {
    repositorio = {
      listar: vi.fn().mockResolvedValue({ itens: [], total: 0 }),
    };
    servico = new ArquivosService(repositorio);
  });

  it('sempre filtra pelo usuário informado', async () => {
    await servico.listar(7, {});

    expect(repositorio.listar).toHaveBeenCalledWith(
      expect.objectContaining({ codUser: 7 }),
    );
  });

  it('usa página 1 e 20 itens por padrão', async () => {
    const resultado = await servico.listar(1, {});

    expect(repositorio.listar).toHaveBeenCalledWith(
      expect.objectContaining({ pagina: 1, tamanho: 20 }),
    );
    expect(resultado.pagina).toBe(1);
    expect(resultado.tamanho).toBe(20);
  });

  it('limita o tamanho da página a 100', async () => {
    await servico.listar(1, { tamanho: 5000 });

    expect(repositorio.listar).toHaveBeenCalledWith(
      expect.objectContaining({ tamanho: 100 }),
    );
  });

  it.each([0, -1, 1.5])('rejeita página inválida: %s', async (pagina) => {
    await expect(servico.listar(1, { pagina })).rejects.toThrow(
      BadRequestException,
    );
    expect(repositorio.listar).not.toHaveBeenCalled();
  });

  it.each([0, -1, 2.5, NaN])(
    'rejeita tamanho inválido: %s',
    async (tamanho) => {
      await expect(servico.listar(1, { tamanho })).rejects.toThrow(
        BadRequestException,
      );
      expect(repositorio.listar).not.toHaveBeenCalled();
    },
  );

  it('devolve os itens e o total do repositório com a paginação', async () => {
    vi.mocked(repositorio.listar).mockResolvedValue({
      itens: [
        {
          id: 1,
          nomeArquivo: 'a.csv',
          codBanco: 341,
          dthrUpload: new Date('2026-12-09T13:11:30Z'),
        },
      ],
      total: 1,
    });

    const resultado = await servico.listar(1, {});

    expect(resultado.total).toBe(1);
    expect(resultado.itens).toHaveLength(1);
  });
});
