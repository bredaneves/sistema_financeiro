import { Inject, Injectable } from '@nestjs/common';
import type { Pool } from 'pg';
import { PG_POOL } from '../database/database.module.js';
import {
  ArquivoResumo,
  ArquivosRepository,
  FiltroArquivos,
} from './arquivos.repository.js';

@Injectable()
export class PgArquivosRepository extends ArquivosRepository {
  constructor(@Inject(PG_POOL) private readonly pool: Pool) {
    super();
  }

  async listar(
    filtro: FiltroArquivos,
  ): Promise<{ itens: ArquivoResumo[]; total: number }> {
    const deslocamento = (filtro.pagina - 1) * filtro.tamanho;

    const lista = await this.pool.query(
      `select id, nome_arquivo, cod_banco, dthr_upload
         from upload_extrato
        where cod_user = $1
        order by dthr_upload desc, id desc
        limit $2 offset $3`,
      [filtro.codUser, filtro.tamanho, deslocamento],
    );
    const contagem = await this.pool.query(
      'select count(*) as total from upload_extrato where cod_user = $1',
      [filtro.codUser],
    );

    return {
      itens: lista.rows.map((linha) => ({
        id: Number(linha.id),
        nomeArquivo: linha.nome_arquivo,
        codBanco: linha.cod_banco,
        dthrUpload: linha.dthr_upload,
      })),
      total: Number(contagem.rows[0].total),
    };
  }
}
