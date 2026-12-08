export interface NovoUpload {
  codUser: number;
  codBanco: number;
  nomeArquivo: string;
  conteudo: Buffer;
}

export abstract class UploadRepository {
  abstract bancoExiste(codBanco: number): Promise<boolean>;
  abstract inserir(upload: NovoUpload): Promise<number>;
}
