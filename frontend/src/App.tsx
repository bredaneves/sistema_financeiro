import { EnviarArquivo } from './EnviarArquivo';
import { useEffect, useState } from 'react';
import { listarArquivos, type ArquivoResumo, type Pagina } from './api';
import { NOMES_BANCO } from './bancos';
import './App.css';

const TAMANHO_PAGINA = 10;

function App() {
  const [pagina, setPagina] = useState(1);
  const [versao, setVersao] = useState(0); // muda a cada clique em "Atualizar"
  const [dados, setDados] = useState<Pagina<ArquivoResumo> | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [carregando, setCarregando] = useState(false);

  useEffect(() => {
    let cancelado = false;
    setCarregando(true);

    listarArquivos(pagina, TAMANHO_PAGINA)
      .then((resultado) => {
        if (!cancelado) {
          setDados(resultado);
          setErro(null);
        }
      })
      .catch((e: Error) => {
        if (!cancelado) setErro(e.message);
      })
      .finally(() => {
        if (!cancelado) setCarregando(false);
      });

    return () => {
      cancelado = true;
    };
  }, [pagina, versao]);

  const totalPaginas = dados
    ? Math.max(1, Math.ceil(dados.total / dados.tamanho))
    : 1;

  return (
    <main>
      <h1>Sistema Financeiro</h1>

      <section>
        <h2>Enviar extrato</h2>
        <EnviarArquivo
          onEnviado={() => {
            setPagina(1);
            setVersao((v) => v + 1);
          }}
        />
      </section>

      <section>
        <h2>Uploads</h2>
        <button onClick={() => setVersao((v) => v + 1)} disabled={carregando}>
          {carregando ? 'Carregando...' : 'Atualizar'}
        </button>

        {erro && <p className="erro">{erro}</p>}

        <table>
          <thead>
            <tr>
              <th>Id</th>
              <th>Arquivo</th>
              <th>Banco</th>
              <th>Enviado em</th>
            </tr>
          </thead>
          <tbody>
            {dados?.itens.map((item) => (
              <tr key={item.id}>
                <td>{item.id}</td>
                <td>{item.nomeArquivo}</td>
                <td>{NOMES_BANCO[item.codBanco] ?? item.codBanco}</td>
                <td>{new Date(item.dthrUpload).toLocaleString('pt-BR')}</td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="paginacao">
          <button onClick={() => setPagina((p) => p - 1)} disabled={pagina <= 1}>
            Anterior
          </button>
          <span>
            Página {pagina} de {totalPaginas}
          </span>
          <button
            onClick={() => setPagina((p) => p + 1)}
            disabled={pagina >= totalPaginas}
          >
            Próxima
          </button>
        </div>
      </section>
    </main>
  );
}

export default App;
