// Phase 2: statements, blocks, control flow, ASI, classes, destructuring
{ var b1 = 1; var b2 = 2; }
var s1 = 1; var s2 = 2; var s3 = s1 + s2;

if (s3 > 2) { s3 = 0; } else if (s3 === 2) { s3 = 1; } else { s3 = -1; }
var t = s1 > s2 ? "gt" : "le";

for (var i = 0; i < 3; i++) { s1 += i; }
var obj = { a: 1, b: 2 };
for (var k in obj) { s2 += k.length; }
for (var v of [1, 2, 3]) { s2 += v; }
var n = 0;
while (n < 3) { n++; }
do { n--; } while (n > 0);

switch (s3) {
    case 0: s1 = 10; break;
    case 1:
    case 2: s1 = 20; break;
    default: s1 = 30;
}

try { throw new Error("boom"); } catch (e) { s1 = e.message.length; } finally { s2 = 0; }

outer: for (var p = 0; p < 2; p++) {
    for (var q = 0; q < 2; q++) {
        if (q === 1) continue outer;
        if (p === 1) break outer;
    }
}

// ASI: no semicolons, newline-separated statements
var noSemi1 = 1
var noSemi2 = 2
var noSemiSum = noSemi1 +
    noSemi2
function earlyReturn() {
    return
    noSemi1
}

class Animal {
    constructor(name) { this.name = name; }
    speak() { return this.name; }
    static create(name) { return new Animal(name); }
}
class Dog extends Animal {
    speak() { return super.speak() + " barks"; }
}
var d = Dog.create("rex");

var { a: dv, b: db = 0 } = obj;
var [h1, , h2 = 9, ...tail] = [1, 2, 3, 4, 5];
var merged = { ...obj, extra: 1 };
var all = [...tail, h1];
function sum3(a, b, c) { return a + b + c; }
var total = sum3(...all);

var who = "world";
var greet = `hello ${who}, sum=${1 + 2}`;
function tag(strings, v) { return strings[0] + v; }
var tagged = tag`x=${40 + 2}`;

var maybe = obj?.a ?? 0;
var callMaybe = obj.toString?.();
var idxMaybe = all?.[0];

with (obj) { s1 = a; }
debugger;
;