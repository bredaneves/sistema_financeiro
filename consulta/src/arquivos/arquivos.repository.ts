export interface FiltroArquivos {
  codUser: number;
  pagina: number;
  tamanho: number;
}

export interface ArquivoResumo {
  id: number;
  nomeArquivo: string;
  codBanco: number;
  dthrUpload: Date;
}

export interface Pagina<T> {
  itens: T[];
  total: number;
  pagina: number;
  tamanho: number;
}

export abstract class ArquivosRepository {
  abstract listar(
    filtro: FiltroArquivos,
  ): Promise<{ itens: ArquivoResumo[]; total: number }>;
}
