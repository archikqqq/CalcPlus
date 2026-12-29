// Run from the repository root with node prototype/math.test.cjs
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");
const math = {};
vm.runInNewContext(fs.readFileSync(path.join(__dirname, "math.js"), "utf8"), math);

for (const [expression, expected] of [
  ["−2^2", -4], ["2^3^2", 512], ["10^−13", 1e-13], ["1÷10^−16", 1e16],
  ["(128,75+346,25)×(18−4)÷2+1250", 4575], ["2(3+4)", 14], ["√(81)+3!", 15],
  ["Ans×2", 14], ["50%", 0.5]
]) assert.equal(math.calculate(expression, true, 7), expected, expression);
assert.equal(math.format(math.calculate("sin(30)")), "0,5");
assert.equal(math.calculate("sin(π÷2)", false), 1);
assert.throws(() => math.calculate("125÷0"), /ноль/);
assert.throws(() => math.calculate("√(−1)"));
assert.equal(math.fractionText(math.fractionOp(["","1","-2","","1","3"],"+")), "-1/6");
assert.equal(math.fractionText(math.decimalFraction("0,375")), "3/8");
assert.equal(math.convert("Температура", "°C", "°F", "100"), 212);
assert.equal(math.convert("Длина", "м", "км", "1500"), 1.5);
console.log("CalcPlus · OK");
