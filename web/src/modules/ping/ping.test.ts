import { describe, expect, it } from "vitest";
import { PingPanel } from "./index";

describe("ping module public entry point", () => {
  it("exports PingPanel", () => {
    expect(typeof PingPanel).toBe("function");
  });
});
