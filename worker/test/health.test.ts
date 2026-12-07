import { expect, it } from "vitest";
import worker from "../src/index";

it("GET /health returns 200", async () => {
  const res = await worker.fetch(new Request("https://x.test/health"));
  expect(res.status).toBe(200);
});
