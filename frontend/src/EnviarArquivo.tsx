import { useState, type SyntheticEvent } from 'react';
import { enviarArquivo, ErroDeEnvio } from './api';
import { NOMES_BANCO } from './bancos';

interface Props {
  onEnviado: () => void;
}

export function EnviarArquivo({ onEnviado }: Props) {
  const [arquivo, setArquivo] = useState<File | null>(null);
  const [codBanco, setCodBanco] = useState(341);
  const [enviando, setEnviando] = useState(false);
  const [erros, setErros] = useState<string[]>([]);
  const [mensagem, setMensagem] = useState<string | null>(null);

  async function enviar(evento: SyntheticEvent<HTMLFormElement>) {
    evento.preventDefault();
    const formulario = evento.currentTarget;

    if (!arquivo) {
      setErros(['Escolha um arquivo.']);
      return;
    }

    setEnviando(true);
    setErros([]);
    setMensagem(null);
    try {
      const { id } = await enviarArquivo(arquivo, codBanco);
      setMensagem(`Arquivo recebido (nº ${id}).`);
      setArquivo(null);
      formulario.reset();
      onEnviado();
    } catch (e) {
      setErros(
        e instanceof ErroDeEnvio
          ? e.erros
          : ['Falha de comunicação com o servidor.'],
      );
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form onSubmit={enviar}>
      <label>
        Banco{' '}
        <select
          value={codBanco}
          onChange={(e) => setCodBanco(Number(e.target.value))}
        >
          {Object.entries(NOMES_BANCO).map(([codigo, nome]) => (
            <option key={codigo} value={codigo}>
              {nome}
            </option>
          ))}
        </select>
      </label>{' '}
      <input
        type="file"
        accept=".csv,.txt"
        onChange={(e) => setArquivo(e.target.files?.[0] ?? null)}
      />{' '}
      <button type="submit" disabled={enviando}>
        {enviando ? 'Enviando...' : 'Enviar'}
      </button>

      {mensagem && <p className="ok">{mensagem}</p>}
      {erros.length > 0 && (
        <ul className="erro">
          {erros.map((erro) => (
            <li key={erro}>{erro}</li>
          ))}
        </ul>
      )}
    </form>
  );
}
