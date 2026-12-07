export interface ArquivoEnviado {
    nomeArquivo: string;
    conteudo: Buffer;
}
export declare function validarArquivo(arquivo: ArquivoEnviado): string[];
