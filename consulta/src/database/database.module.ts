import { Global, Logger, Module } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import pg from 'pg';

export const PG_POOL = Symbol('PG_POOL');

@Global()
@Module({
  providers: [
    {
      provide: PG_POOL,
      inject: [ConfigService],
      useFactory: async (config: ConfigService) => {
        const pool = new pg.Pool({
          host: config.get<string>('DB_HOST'),
          port: Number(config.get<string>('DB_PORT')),
          user: config.get<string>('DB_USER'),
          password: config.get<string>('DB_PASSWORD'),
          database: config.get<string>('DB_NAME'),
        });

        await pool.query('select 1'); // falha cedo se o banco estiver fora do ar
        new Logger('DatabaseModule').log('Conexão com o banco OK');

        return pool;
      },
    },
  ],
  exports: [PG_POOL],
})
export class DatabaseModule {}
