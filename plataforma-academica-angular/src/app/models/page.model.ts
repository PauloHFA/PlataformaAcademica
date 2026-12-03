/**
 * Contrato genérico compatível com {@code org.springframework.data.domain.Page<T>}.
 */
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
