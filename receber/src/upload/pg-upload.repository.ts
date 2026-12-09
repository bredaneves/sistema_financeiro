import { Inject, Injectable } from '@nestjs/common';
import type { Pool } from 'pg';
import { PG_POOL } from '../database/database.module.js';
import { NovoUpload, UploadRepository } from './upload.repository.js';

@Injectable()
export class PgUploadRepository extends UploadRepository {
  constructor(@Inject(PG_POOL) private readonly pool: Pool) {
    super();
  }

  async bancoExiste(codBanco: number): Promise<boolean> {
    const { rowCount } = await this.pool.query(
      'select 1 from banco where cod_banco = $1',
      [codBanco],
    );
    return (rowCount ?? 0) > 0;
  }

  async inserir(upload: NovoUpload): Promise<number> {
    const { rows } = await this.pool.query(
      `insert into upload_extrato (cod_user, cod_banco, nome_arquivo, conteudo_arquivo)
       values ($1, $2, $3, $4)
       returning id`,
      [upload.codUser, upload.codBanco, upload.nomeArquivo.trim(), upload.conteudo],
    );
    return Number(rows[0].id);
  }
}
