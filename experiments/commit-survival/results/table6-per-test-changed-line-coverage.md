# Table 6. Per-test changed-line coverage

A pair is one test method at one evaluated commit with at least one executable changed line, where the method ran (passing or failing). A pair touches when the method executes at least one of that commit's changed lines.

| Group | Union covered / executable | Pairs | Pairs touching | Mean coverage, all pairs | Mean coverage, touching pairs | Best single test, mean over commits | Methods with pairs, none touching | Methods without a pair |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 2154 / 2632 (81.84%) | 37526 | 12926 (34.4%) | 14.69% | 42.65% | 75.76% | 66 / 458 | 0 / 458 |
| Ouédraogo | 330 / 2632 (12.54%) | 64474 | 1084 (1.7%) | 0.55% | 32.81% | 19.12% | 754 / 1094 | 0 / 1094 |
| KTester | 1019 / 2632 (38.72%) | 195323 | 9394 (4.8%) | 1.02% | 21.23% | 47.82% | 1473 / 2507 | 0 / 2507 |
| TestPilot | 1457 / 2632 (55.36%) | 67256 | 6211 (9.2%) | 3.43% | 37.18% | 61.95% | 279 / 792 | 0 / 792 |

The union is line-weighted over all commits. The per-test means are pair-weighted. A method without a pair was not observed at any commit with executable changed lines (its group's coverage was unavailable there, or the method did not run): whether it touches changed lines is unknown.
