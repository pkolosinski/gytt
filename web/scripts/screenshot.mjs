import { chromium } from "@playwright/test";
import { mkdirSync } from "node:fs";
import { dirname, resolve } from "node:path";

const url = process.env.WEB_URL ?? `http://localhost:${process.env.WEB_PORT ?? "5173"}`;
const outPath = resolve(process.argv[2] ?? "../screenshots/web.png");

mkdirSync(dirname(outPath), { recursive: true });

const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 1280, height: 800 } });
await page.goto(url, { waitUntil: "networkidle" });
await page.screenshot({ path: outPath, fullPage: true });
await browser.close();
console.log(`Saved screenshot to ${outPath}`);
