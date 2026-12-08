import { BadRequestException, Injectable } from '@nestjs/common';
import { validarArquivo } from './upload-validator.js';
import { NovoUpload, UploadRepository } from './upload.repository.js';

@Injectable()
export class UploadService {
  constructor(private readonly repository: UploadRepository) {}

  async registrar(upload: NovoUpload) {
    const erros = validarArquivo(upload);
    if (erros.length > 0) {
      throw new BadRequestException({ erros });
    }

    if (!(await this.repository.bancoExiste(upload.codBanco))) {
      throw new BadRequestException({ erros: ['Banco não cadastrado.'] });
    }

    const id = await this.repository.inserir(upload);
    return { id };
  }
}
