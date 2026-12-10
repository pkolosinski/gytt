import { expect, test } from "@playwright/test";

test("creates, persists across reload, and deletes a ping", async ({ page }) => {
  const message = `e2e-ping-${Date.now()}`;
  await page.goto("/");

  await page.getByLabel("New ping").fill(message);
  await page.getByRole("button", { name: "Add" }).click();

  const row = page.locator("li", { hasText: message });
  await expect(row).toBeVisible();

  await page.reload();
  await expect(row).toBeVisible();

  await row.getByRole("button", { name: "Delete" }).click();
  await expect(row).toHaveCount(0);
});
