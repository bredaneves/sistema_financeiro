import { extname } from 'node:path';
const EXTENSOES_PERMITIDAS = ['.csv', '.txt'];
const TAMANHO_MAXIMO_BYTES = 1024 * 1024;
const NOME_VALIDO_REGEX = /^[\p{L}\p{N} ._()-]+$/u;
const extensaoPermitida = ({ nomeArquivo }) => EXTENSOES_PERMITIDAS.includes(extname(nomeArquivo).toLowerCase())
    ? null
    : 'Extensão não permitida. Use .csv ou .txt.';
const arquivoNaoVazio = ({ conteudo }) => conteudo.length > 0 ? null : 'O arquivo está vazio.';
const tamanhoDentroDoLimite = ({ conteudo }) => conteudo.length <= TAMANHO_MAXIMO_BYTES
    ? null
    : 'O arquivo excede o tamanho máximo de 1 MB.';
const nomeValido = ({ nomeArquivo }) => NOME_VALIDO_REGEX.test(nomeArquivo.trim())
    ? null
    : 'Nome de arquivo inválido.';
const REGRAS = [
    extensaoPermitida,
    arquivoNaoVazio,
    tamanhoDentroDoLimite,
    nomeValido,
];
export function validarArquivo(arquivo) {
    return REGRAS.map((regra) => regra(arquivo)).filter((erro) => erro !== null);
}
//# sourceMappingURL=upload-validator.js.map