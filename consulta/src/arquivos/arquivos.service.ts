import { BadRequestException, Injectable } from '@nestjs/common';
import {
  ArquivoResumo,
  ArquivosRepository,
  Pagina,
} from './arquivos.repository.js';
import { validarFiltro } from './filter-validator.js';

export interface Paginacao {
  pagina?: number;
  tamanho?: number;
}

const PAGINA_PADRAO = 1;
const TAMANHO_PADRAO = 20;
const TAMANHO_MAXIMO_PAGINA = 100;

@Injectable()
export class ArquivosService {
  constructor(private readonly repository: ArquivosRepository) {}

  async listar(
    codUser: number,
    paginacao: Paginacao = {},
  ): Promise<Pagina<ArquivoResumo>> {
    const pagina = paginacao.pagina ?? PAGINA_PADRAO;
    const tamanho = Math.min(
      paginacao.tamanho ?? TAMANHO_PADRAO,
      TAMANHO_MAXIMO_PAGINA,
    );

    const erros = validarFiltro({ pagina, tamanho });
    if (erros.length > 0) {
      throw new BadRequestException({ erros });
    }

    const { itens, total } = await this.repository.listar({
      codUser,
      pagina,
      tamanho,
    });
    return { itens, total, pagina, tamanho };
  }
}
