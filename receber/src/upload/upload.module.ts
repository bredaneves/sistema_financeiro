import { Module } from '@nestjs/common';
import { PgUploadRepository } from './pg-upload.repository.js';
import { UploadController } from './upload.controller.js';
import { UploadRepository } from './upload.repository.js';
import { UploadService } from './upload.service.js';

@Module({
  controllers: [UploadController],
  providers: [
    UploadService,
    { provide: UploadRepository, useClass: PgUploadRepository },
  ],
})
export class UploadModule {}
