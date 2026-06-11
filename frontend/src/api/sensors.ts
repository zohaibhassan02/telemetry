import { http } from '@/lib/http';
import type { Sensor, SensorRequest } from '@/types';

/**
 * Typed client for /api/sensors. Reads are available to any authenticated user;
 * writes (create/update/delete) require ADMIN — the backend enforces this with
 * @PreAuthorize and returns 403 otherwise.
 */
export const sensorsApi = {
  async list(): Promise<Sensor[]> {
    const { data } = await http.get<Sensor[]>('/sensors');
    return data;
  },

  async get(id: number): Promise<Sensor> {
    const { data } = await http.get<Sensor>(`/sensors/${id}`);
    return data;
  },

  async create(request: SensorRequest): Promise<Sensor> {
    const { data } = await http.post<Sensor>('/sensors', request);
    return data;
  },

  async update(id: number, request: SensorRequest): Promise<Sensor> {
    const { data } = await http.put<Sensor>(`/sensors/${id}`, request);
    return data;
  },

  async remove(id: number): Promise<void> {
    await http.delete(`/sensors/${id}`);
  },
};
