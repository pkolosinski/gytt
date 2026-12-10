import { apiClient } from "../../shared/apiClient";

export interface PingItem {
  id: string;
  message: string;
  updatedAt: number;
}

export async function fetchPings(): Promise<PingItem[]> {
  const { data, error } = await apiClient.GET("/api/pings");
  if (error || !data) {
    throw new Error("Server unreachable");
  }
  return data;
}

export async function upsertPing(id: string, message: string): Promise<PingItem> {
  const { data, error } = await apiClient.PUT("/api/pings/{id}", {
    params: { path: { id } },
    body: { message, updatedAt: Date.now() },
  });
  if (error || !data) {
    throw new Error("Failed to save ping");
  }
  return data;
}

export async function deletePing(id: string): Promise<void> {
  const { error } = await apiClient.DELETE("/api/pings/{id}", {
    params: { path: { id } },
  });
  if (error) {
    throw new Error("Failed to delete ping");
  }
}
