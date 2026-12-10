import {
  BadRequestException,
  Body,
  Controller,
  Post,
  UploadedFile,
  UseInterceptors,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import { usuarioAtual } from '../auth/usuario-atual.js';
import { UploadService } from './upload.service.js';

interface ArquivoRecebido {
  originalname: string;
  buffer: Buffer;
}

const OPCOES_UPLOAD = {
  limits: { fileSize: 2 * 1024 * 1024 },
  defParamCharset: 'utf8', // nomes de arquivo com acento chegam em UTF-8
};

@Controller('upload')
export class UploadController {
  constructor(private readonly service: UploadService) {}

  @Post()
  @UseInterceptors(
    FileInterceptor('arquivo', OPCOES_UPLOAD))
  async enviar(
    @UploadedFile() arquivo: ArquivoRecebido | undefined,
    @Body('codBanco') codBancoTexto: string,
  ) {
    if (!arquivo) {
      throw new BadRequestException({ erros: ['Arquivo não enviado.'] });
    }
    const codBanco = Number(codBancoTexto);
    if (!Number.isInteger(codBanco)) {
      throw new BadRequestException({ erros: ['Código do banco inválido.'] });
    }

    return this.service.registrar({
      codUser: usuarioAtual(),
      codBanco,
      nomeArquivo: arquivo.originalname,
      conteudo: arquivo.buffer,
    });
  }
}
