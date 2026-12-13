# Table 2. Breaking and recovering commits

Broken: methods that passed at the previous evaluated commit and do not pass here, with their failure kinds. Recovered: methods that did not pass at the previous evaluated commit and pass here.

| Index | Dev broken | Dev recovered | Ouédraogo broken | Ouédraogo recovered | KTester broken | KTester recovered | TestPilot broken | TestPilot recovered |
|---:|---|---:|---|---:|---|---:|---|---:|
| 3 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 |
| 7 | 2 (fail: 2) | 0 | 25 (fail: 25) | 0 | 10 (fail: 10) | 0 | 2 (fail: 2) | 0 |
| 12 | 1 (fail: 1) | 0 | 0 | 0 | 14 (compile-fail: 14) | 0 | 0 | 0 |
| 22 | 0 | 0 | 129 (compile-fail: 129) | 0 | 116 (compile-fail: 116) | 0 | 6 (compile-fail: 6) | 0 |
| 27 | 0 | 0 | 33 (compile-fail: 33) | 0 | 14 (compile-fail: 14) | 0 | 7 (compile-fail: 6, fail: 1) | 0 |
| 28 | 0 | 0 | 48 (compile-fail: 48) | 0 | 34 (compile-fail: 34) | 0 | 2 (compile-fail: 2) | 0 |
| 30 | 26 (compile-fail: 26) | 0 | 48 (compile-fail: 47, fail: 1) | 0 | 91 (compile-fail: 88, fail: 3) | 0 | 19 (compile-fail: 19) | 0 |
| 58 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 66 | 0 | 0 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 | 2 (fail: 2) | 0 |
| 70 | 25 (compile-fail: 25) | 0 | 84 (compile-fail: 84) | 0 | 161 (compile-fail: 161) | 0 | 51 (compile-fail: 51) | 0 |
| 71 | 2 (compile-fail: 2) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 72 | 13 (compile-fail: 12, fail: 1) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 75 | 0 | 0 | 0 | 0 | 11 (compile-fail: 11) | 0 | 0 | 0 |
| 86 | 1 (fail: 1) | 0 | 0 | 0 | 3 (fail: 3) | 0 | 0 | 0 |
| 91 | 0 | 0 | 0 | 0 | 29 (compile-fail: 29) | 0 | 4 (compile-fail: 4) | 0 |
| 94 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 98 | 0 | 0 | 1 (fail: 1) | 0 | 1 (compile-fail: 1) | 0 | 0 | 0 |
| 111 | 0 | 0 | 98 (compile-fail: 98) | 0 | 45 (compile-fail: 44, fail: 1) | 0 | 0 | 0 |
| 112 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 114 | 8 (compile-fail: 8) | 0 | 81 (compile-fail: 81) | 0 | 43 (compile-fail: 43) | 0 | 9 (compile-fail: 9) | 0 |
| 123 | 12 (compile-fail: 12) | 0 | 11 (compile-fail: 11) | 0 | 9 (compile-fail: 9) | 0 | 9 (compile-fail: 9) | 0 |
| 124 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 130 | 0 | 0 | 0 | 0 | 8 (compile-fail: 8) | 0 | 2 (compile-fail: 2) | 0 |
| 140 | 0 | 0 | 0 | 0 | 0 | 0 | 2 (compile-fail: 1, fail: 1) | 0 |
| 156 | 0 | 0 | 27 (compile-fail: 27) | 0 | 22 (compile-fail: 22) | 0 | 17 (compile-fail: 17) | 0 |
| 158 | 0 | 0 | 0 | 0 | 8 (compile-fail: 8) | 0 | 0 | 0 |
| 159 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 164 | 0 | 0 | 0 | 0 | 11 (compile-fail: 11) | 0 | 1 (compile-fail: 1) | 0 |
| 169 | 0 | 0 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 171 | 0 | 0 | 0 | 0 | 4 (fail: 4) | 0 | 0 | 0 |
| 174 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 188 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 190 | 0 | 0 | 0 | 0 | 6 (fail: 6) | 0 | 0 | 0 |
| 202 | 12 (compile-fail: 12) | 0 | 0 | 0 | 0 | 0 | 1 (compile-fail: 1) | 0 |
| 207 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 237 | 0 | 0 | 12 (compile-fail: 11, fail: 1) | 0 | 11 (compile-fail: 11) | 0 | 1 (compile-fail: 1) | 0 |
| 275 | 0 | 0 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 277 | 0 | 0 | 0 | 0 | 4 (fail: 4) | 0 | 0 | 0 |
| 281 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 |
