import { describe, it, expect, vi, beforeEach } from 'vitest';
import { BadRequestException } from '@nestjs/common';
import { UploadService } from './upload.service.js';
import { UploadRepository } from './upload.repository.js';

describe('UploadService', () => {
  let repositorio: UploadRepository;
  let servico: UploadService;

  const entradaValida = {
    codUser: 1,
    codBanco: 341,
    nomeArquivo: 'extrato.csv',
    conteudo: Buffer.from('data;descricao;valor\n01/01/2026;PIX;10,00'),
  };

  beforeEach(() => {
    repositorio = {
      bancoExiste: vi.fn().mockResolvedValue(true),
      inserir: vi.fn().mockResolvedValue(42),
    };
    servico = new UploadService(repositorio);
  });

  it('grava o upload e devolve o id quando tudo é válido', async () => {
    const resultado = await servico.registrar(entradaValida);

    expect(resultado).toEqual({ id: 42 });
    expect(repositorio.inserir).toHaveBeenCalledWith(entradaValida);
  });

  it('não grava quando o arquivo é inválido', async () => {
    await expect(
      servico.registrar({ ...entradaValida, nomeArquivo: 'extrato.pdf' }),
    ).rejects.toThrow(BadRequestException);

    expect(repositorio.inserir).not.toHaveBeenCalled();
  });

  it('rejeita banco não cadastrado', async () => {
    vi.mocked(repositorio.bancoExiste).mockResolvedValue(false);

    await expect(servico.registrar(entradaValida)).rejects.toThrow(
      BadRequestException,
    );
    expect(repositorio.inserir).not.toHaveBeenCalled();
  });
});
