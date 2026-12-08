export interface NovoUpload {
    codUser: number;
    codBanco: number;
    nomeArquivo: string;
    conteudo: Buffer;
}
export declare abstract class UploadRepository {
    abstract bancoExiste(codBanco: number): Promise<boolean>;
    abstract inserir(upload: NovoUpload): Promise<number>;
}
