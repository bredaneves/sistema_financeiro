var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { Global, Logger, Module } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import pg from 'pg';
export const PG_POOL = Symbol('PG_POOL');
let DatabaseModule = class DatabaseModule {
};
DatabaseModule = __decorate([
    Global(),
    Module({
        providers: [
            {
                provide: PG_POOL,
                inject: [ConfigService],
                useFactory: async (config) => {
                    const pool = new pg.Pool({
                        host: config.get('DB_HOST'),
                        port: Number(config.get('DB_PORT')),
                        user: config.get('DB_USER'),
                        password: config.get('DB_PASSWORD'),
                        database: config.get('DB_NAME'),
                    });
                    await pool.query('select 1');
                    new Logger('DatabaseModule').log('Conexão com o banco OK');
                    return pool;
                },
            },
        ],
        exports: [PG_POOL],
    })
], DatabaseModule);
export { DatabaseModule };
//# sourceMappingURL=database.module.js.map