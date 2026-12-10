import js from "@eslint/js";
import boundaries from "eslint-plugin-boundaries";
import reactHooks from "eslint-plugin-react-hooks";
import tseslint from "typescript-eslint";

export default tseslint.config(
  {
    ignores: [
      "dist",
      "src/generated",
      "scripts",
      "node_modules",
      "playwright-report",
      "test-results",
    ],
  },
  js.configs.recommended,
  ...tseslint.configs.recommended,
  {
    files: ["src/**/*.{ts,tsx}"],
    plugins: {
      "react-hooks": reactHooks,
      boundaries,
    },
    settings: {
      "boundaries/include": ["src/**/*"],
      "boundaries/elements": [
        { type: "app", pattern: "src/{main.tsx,App.tsx}", partialMatch: false },
        { type: "shared", pattern: "src/shared/**/*", partialMatch: false },
        { type: "generated", pattern: "src/generated/**/*", partialMatch: false },
        {
          type: "module-entry",
          pattern: "src/modules/*/index.{ts,tsx}",
          capture: ["module"],
          partialMatch: false,
        },
        {
          type: "module-internal",
          pattern: "src/modules/*/**/*",
          capture: ["module"],
          partialMatch: false,
        },
      ],
    },
    rules: {
      ...reactHooks.configs.recommended.rules,
      "boundaries/dependencies": [
        "error",
        {
          default: "disallow",
          message:
            "Module boundary violation: import capability modules only via src/modules/<name>/index.ts (public entry point).",
          policies: [
            {
              from: { type: "app" },
              allow: [{ to: { type: "shared" } }, { to: { type: "module-entry" } }],
            },
            {
              from: { type: "shared" },
              allow: [{ to: { type: "shared" } }, { to: { type: "generated" } }],
            },
            {
              from: { type: "module-entry" },
              allow: [
                { to: { type: "shared" } },
                { to: { type: "module-internal", captured: { module: "{{from.captured.module}}" } } },
              ],
            },
            {
              from: { type: "module-internal" },
              allow: [
                { to: { type: "shared" } },
                { to: { type: "module-entry", captured: { module: "{{from.captured.module}}" } } },
                { to: { type: "module-internal", captured: { module: "{{from.captured.module}}" } } },
              ],
            },
          ],
        },
      ],
    },
  },
);
