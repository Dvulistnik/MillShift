import assert from "node:assert/strict";
import { test } from "node:test";
import "../build/millshift.js";

async function validate(grade, weight, thickness, moisture) {
  return JSON.parse(await globalThis.validateBatch(grade, weight, thickness, moisture));
}

test("publishes ABAP limits alongside each order", async () => {
  const orders = JSON.parse(await globalThis.getOrders());
  assert.equal(orders.length, 3);
  assert.deepEqual(orders.find(order => order.basisWeight === 80).specification, {
    minWeight: 77, maxWeight: 83, minThickness: 102, maxThickness: 110,
    minMoisture: 4.5, maxMoisture: 7
  });
});

for (const [grade, minWeight, maxWeight, minThickness, maxThickness] of [
  [65, 63, 67, 81, 89],
  [80, 77, 83, 102, 110],
  [120, 115, 125, 156, 168]
]) {
  test(`accepts both limits for grade ${grade}`, async () => {
    assert.deepEqual(await validate(grade, minWeight, minThickness, 4.5), []);
    assert.deepEqual(await validate(grade, maxWeight, maxThickness, 7), []);
  });
}

test("reports only the out-of-range measurement", async () => {
  assert.deepEqual(await validate(80, 81, 105, 7.8), ["MOISTURE"]);
  assert.deepEqual(await validate(80, 76.999, 105, 5), ["WEIGHT"]);
  assert.deepEqual(await validate(80, 81, 110.001, 5), ["THICKNESS"]);
});

test("collects all deviations at three decimal places", async () => {
  const issues = ["WEIGHT", "THICKNESS", "MOISTURE"];
  assert.deepEqual(await validate(80, 83.001, 101.999, 4.499), issues);
  assert.deepEqual(await validate(80, 76.999, 110.001, 7.001), issues);
});

test("rejects unknown grades before comparing measurements", async () => {
  assert.deepEqual(await validate(90, 90, 120, 6), ["UNKNOWN_GRADE"]);
});
