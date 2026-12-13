export interface ValidaFiltro {
  pagina: number;
  tamanho: number;
}

// Uma regra devolve a mensagem de erro, ou null quando o filtro passa.
type Regra = (filtro: ValidaFiltro) => string | null;

const paginaValida: Regra = ({ pagina }) =>
  Number.isInteger(pagina) && pagina >= 1 ? null : 'Página inválida.';

const tamanhoValido: Regra = ({ tamanho }) =>
  Number.isInteger(tamanho) && tamanho >= 1 ? null : 'Tamanho de página inválido.';

const REGRAS: Regra[] = [paginaValida, tamanhoValido];

export function validarFiltro(filtro: ValidaFiltro): string[] {
  return REGRAS.map((regra) => regra(filtro)).filter(
    (erro): erro is string => erro !== null,
  );
}
