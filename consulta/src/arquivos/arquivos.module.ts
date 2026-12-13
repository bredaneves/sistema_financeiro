import { Module } from '@nestjs/common';
import { ArquivosController } from './arquivos.controller.js';
import { ArquivosRepository } from './arquivos.repository.js';
import { ArquivosService } from './arquivos.service.js';
import { PgArquivosRepository } from './pg-arquivos.repository.js';

@Module({
  controllers: [ArquivosController],
  providers: [
    ArquivosService,
    { provide: ArquivosRepository, useClass: PgArquivosRepository },
  ],
})
export class ArquivosModule {}
