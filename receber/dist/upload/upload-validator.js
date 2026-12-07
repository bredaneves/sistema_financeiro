import { extname } from 'node:path';
const EXTENSOES_PERMITIDAS = ['.csv', '.txt'];
const TAMANHO_MAXIMO_BYTES = 1024 * 1024;
const NOME_VALIDO_REGEX = /^[\p{L}\p{N} ._()-]+$/u;
export function validarArquivo(arquivo) {
    const erros = [];
    const extensao = extname(arquivo.nomeArquivo).toLowerCase();
    if (!EXTENSOES_PERMITIDAS.includes(extensao)) {
        erros.push('Extensão não permitida. Use .csv ou .txt.');
    }
    if (arquivo.conteudo.length === 0) {
        erros.push('O arquivo está vazio.');
    }
    if (arquivo.conteudo.length > TAMANHO_MAXIMO_BYTES) {
        erros.push('O arquivo excede o tamanho máximo de 1 MB.');
    }
    if (!NOME_VALIDO_REGEX.test(arquivo.nomeArquivo.trim())) {
        erros.push('Nome de arquivo inválido.');
    }
    return erros;
}
//# sourceMappingURL=upload-validator.js.map