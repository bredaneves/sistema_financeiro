import { extname } from 'node:path';

export interface ArquivoEnviado {
  nomeArquivo: string;
  conteudo: Buffer;
}

// Uma regra devolve a mensagem de erro, ou null quando o arquivo passa.
type Regra = (arquivo: ArquivoEnviado) => string | null;

const EXTENSOES_PERMITIDAS = ['.csv', '.txt'];
const TAMANHO_MAXIMO_BYTES = 1024 * 1024; // 1 MB
const NOME_VALIDO_REGEX = /^[\p{L}\p{N} ._()-]+$/u;

const extensaoPermitida: Regra = ({ nomeArquivo }) =>
  EXTENSOES_PERMITIDAS.includes(extname(nomeArquivo).toLowerCase())
    ? null
    : 'Extensão não permitida. Use .csv ou .txt.';

const arquivoNaoVazio: Regra = ({ conteudo }) =>
  conteudo.length > 0 ? null : 'O arquivo está vazio.';

const tamanhoDentroDoLimite: Regra = ({ conteudo }) =>
  conteudo.length <= TAMANHO_MAXIMO_BYTES
    ? null
    : 'O arquivo excede o tamanho máximo de 1 MB.';

const nomeValido: Regra = ({ nomeArquivo }) =>
  NOME_VALIDO_REGEX.test(nomeArquivo.trim())
    ? null
    : 'Nome de arquivo inválido.';

const REGRAS: Regra[] = [
  extensaoPermitida,
  arquivoNaoVazio,
  tamanhoDentroDoLimite,
  nomeValido,
];

export function validarArquivo(arquivo: ArquivoEnviado): string[] {
  return REGRAS.map((regra) => regra(arquivo)).filter(
    (erro): erro is string => erro !== null,
  );
}