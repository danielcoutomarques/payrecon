/** Corpo de erro no formato ProblemDetail (RFC 9457). */
export interface Problema {
  title: string;
  status: number;
  detail: string;
}
