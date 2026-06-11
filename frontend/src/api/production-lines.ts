import { http } from '@/lib/http';
import type { ProductionLine, ProductionLineRequest } from '@/types';

/** Typed client for /api/production-lines. Reads any authenticated; writes ADMIN. */
export const productionLinesApi = {
  async list(): Promise<ProductionLine[]> {
    const { data } = await http.get<ProductionLine[]>('/production-lines');
    return data;
  },

  async get(id: number): Promise<ProductionLine> {
    const { data } = await http.get<ProductionLine>(`/production-lines/${id}`);
    return data;
  },

  async create(request: ProductionLineRequest): Promise<ProductionLine> {
    const { data } = await http.post<ProductionLine>('/production-lines', request);
    return data;
  },

  async update(id: number, request: ProductionLineRequest): Promise<ProductionLine> {
    const { data } = await http.put<ProductionLine>(`/production-lines/${id}`, request);
    return data;
  },

  async remove(id: number): Promise<void> {
    await http.delete(`/production-lines/${id}`);
  },
};
