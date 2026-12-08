var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
var __metadata = (this && this.__metadata) || function (k, v) {
    if (typeof Reflect === "object" && typeof Reflect.metadata === "function") return Reflect.metadata(k, v);
};
import { BadRequestException, Injectable } from '@nestjs/common';
import { validarArquivo } from './upload-validator.js';
import { UploadRepository } from './upload.repository.js';
let UploadService = class UploadService {
    repository;
    constructor(repository) {
        this.repository = repository;
    }
    async registrar(upload) {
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
};
UploadService = __decorate([
    Injectable(),
    __metadata("design:paramtypes", [UploadRepository])
], UploadService);
export { UploadService };
//# sourceMappingURL=upload.service.js.map