// Phase 2: every function variation
// Anonymous function expression
var anon = function (x) { return x + 1; };
// Named function expression
var named = function fact(n) { return n <= 1 ? 1 : n * fact(n - 1); };
// IIFEs
(function () { var t = 1; })();
(function (x) { return x; })(42);
(() => { var t = 2; })();
// Higher-order functions
function applyTwice(f, v) { return f(f(v)); }
var inc = function (n) { return n + 1; };
var r1 = applyTwice(inc, 5);
var r2 = [1, 2, 3].map(function (n) { return n * 2; });
var r3 = [1, 2, 3].map(n => n * 2);
// Generators
function* gen() { yield 1; yield* gen2(); }
function* gen2() { yield 2; }
var it = gen();
// Async functions
async function fetchThing() { return await Promise.resolve(1); }
var af = async function () { await fetchThing(); };
async function* agen() { yield await fetchThing(); }
// Arrow variations
var s1 = x => x * x;
var s2 = (a, b) => a + b;
var s3 = () => ({ ok: true });
var s4 = (a = 1, ...rest) => rest.length + a;
var s5 = async x => await fetchThing() + x;
var s6 = async (a, b) => a + b;
// Methods, getters/setters, generator & async methods
var obj = {
    value: 0,
    get current() { return this.value; },
    set current(v) { this.value = v; },
    method() { return this.value; },
    *items() { yield this.value; },
    async load() { return await fetchThing(); }
};