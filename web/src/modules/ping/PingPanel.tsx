import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState, type FormEvent } from "react";
import { deletePing, fetchPings, upsertPing } from "./pingApi";

const PINGS_KEY = ["pings"] as const;

export function PingPanel() {
  const queryClient = useQueryClient();
  const [draft, setDraft] = useState("");

  const pingsQuery = useQuery({
    queryKey: PINGS_KEY,
    queryFn: fetchPings,
    retry: false,
  });

  const createMutation = useMutation({
    mutationFn: (message: string) => upsertPing(crypto.randomUUID(), message),
    onSuccess: () => {
      setDraft("");
      void queryClient.invalidateQueries({ queryKey: PINGS_KEY });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deletePing(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: PINGS_KEY });
    },
  });

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const trimmed = draft.trim();
    if (!trimmed) return;
    createMutation.mutate(trimmed);
  }

  return (
    <main style={{ maxWidth: 560, margin: "2rem auto", fontFamily: "system-ui, sans-serif" }}>
      <h1>GYST</h1>
      {pingsQuery.isError && (
        <p role="alert" style={{ color: "#b91c1c" }}>
          Disconnected from server — changes cannot be saved until connection is restored.
        </p>
      )}
      <form onSubmit={handleSubmit} style={{ display: "flex", gap: 8, marginBottom: 16 }}>
        <input
          aria-label="New ping"
          placeholder="New ping"
          value={draft}
          onChange={(e) => setDraft(e.target.value)}
          style={{ flex: 1, padding: "8px 10px" }}
        />
        <button type="submit" disabled={createMutation.isPending}>
          Add
        </button>
      </form>
      <ul style={{ listStyle: "none", padding: 0, display: "grid", gap: 8 }}>
        {(pingsQuery.data ?? []).map((ping) => (
          <li
            key={ping.id}
            style={{
              display: "flex",
              justifyContent: "space-between",
              alignItems: "center",
              padding: "8px 10px",
              border: "1px solid #e5e7eb",
              borderRadius: 6,
            }}
          >
            <span>{ping.message}</span>
            <button type="button" onClick={() => deleteMutation.mutate(ping.id)}>
              Delete
            </button>
          </li>
        ))}
      </ul>
    </main>
  );
}
