const CONSULTA_URL = 'http://localhost:3001';

export interface ArquivoResumo {
  id: number;
  nomeArquivo: string;
  codBanco: number;
  dthrUpload: string; // chega como texto ISO, em UTC
}

export interface Pagina<T> {
  itens: T[];
  total: number;
  pagina: number;
  tamanho: number;
}

export async function listarArquivos(
  pagina: number,
  tamanho: number,
): Promise<Pagina<ArquivoResumo>> {
  const resposta = await fetch(
    `${CONSULTA_URL}/arquivos?pagina=${pagina}&tamanho=${tamanho}`,
  );
  if (!resposta.ok) {
    throw new Error('Não foi possível carregar os uploads.');
  }
  return resposta.json();
}


const RECEBER_URL = 'http://localhost:3000';

export class ErroDeEnvio extends Error {
  erros: string[];

  constructor(erros: string[]) {
    super(erros.join(' '));
    this.erros = erros;
  }
}

export async function enviarArquivo(
  arquivo: File,
  codBanco: number,
): Promise<{ id: number }> {
  const form = new FormData();
  form.append('arquivo', arquivo);
  form.append('codBanco', String(codBanco));

  const resposta = await fetch(`${RECEBER_URL}/upload`, {
    method: 'POST',
    body: form,
  });

  if (!resposta.ok) {
    const corpo = await resposta.json().catch(() => null);
    throw new ErroDeEnvio(corpo?.erros ?? ['Não foi possível enviar o arquivo.']);
  }
  return resposta.json();
}