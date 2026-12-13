import { Controller, Get, Query } from '@nestjs/common';
import { usuarioAtual } from '../auth/usuario-atual.js';
import { ArquivosService } from './arquivos.service.js';

const paraNumero = (valor?: string) =>
  valor === undefined ? undefined : Number(valor);

@Controller('arquivos')
export class ArquivosController {
  constructor(private readonly service: ArquivosService) {}

  @Get()
  listar(
    @Query('pagina') pagina?: string,
    @Query('tamanho') tamanho?: string,
  ) {
    return this.service.listar(usuarioAtual(), {
      pagina: paraNumero(pagina),
      tamanho: paraNumero(tamanho),
    });
  }
}
