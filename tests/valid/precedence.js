// Phase 2: precedence & associativity probes (expected grouping in comments)
var a1 = 1 + 2 * 3;              // 1 + (2 * 3)
var a2 = 2 ** 3 ** 2;            // 2 ** (3 ** 2) = 512
var a3 = 8 / 4 / 2;              // (8 / 4) / 2 = 1
var a4 = 10 - 4 - 3;             // (10 - 4) - 3 = 3
var a5 = p ? 1 : q ? 2 : 3;      // p ? 1 : (q ? 2 : 3)
var a6 = x = y = 3;              // x = (y = 3)
var a7 = u && v && w;            // (u && v) && w
var a8 = u && !v;                // u && (!v)
var a9 = a.b[0](1).c;            // (((a.b)[0])(1)).c
var a10 = i++;                   // postfix
var a11 = typeof x === "string"; // (typeof x) === "string"
var a12 = 2 ** -3;               // 2 ** (-3)
var a13 = -2 ** 2;               // (-2) ** 2  (table behavior; real JS rejects this)
var a14 = u || v && w;           // u || (v && w)
var a15 = u == v < w;            // u == (v < w)