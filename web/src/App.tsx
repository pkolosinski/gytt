import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { PingPanel } from "./modules/ping/index";

const queryClient = new QueryClient();

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <PingPanel />
    </QueryClientProvider>
  );
}
