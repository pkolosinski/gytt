import { defineConfig } from "@playwright/test";

const baseURL = process.env.WEB_URL ?? `http://localhost:${process.env.WEB_PORT ?? "5173"}`;

export default defineConfig({
  testDir: "./e2e",
  timeout: 30_000,
  use: {
    baseURL,
    headless: true,
  },
});
