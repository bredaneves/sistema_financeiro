import { NovoUpload, UploadRepository } from './upload.repository.js';
export declare class UploadService {
    private readonly repository;
    constructor(repository: UploadRepository);
    registrar(upload: NovoUpload): Promise<{
        id: number;
    }>;
}
