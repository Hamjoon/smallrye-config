# Table 5. Test outcomes

Always pass: passes at every evaluated commit. Recovered: did not pass at one or more evaluated commits and passes at the last one. Broken at end: does not pass at the last evaluated commit, split by its state there. Broken commits: evaluated commits where a method did not pass, over methods with at least one.

| Group | Methods | Always pass | Recovered | Broken at end | Compile failure | Run failure | Absent | Broken commits: median | min | max |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 458 | 355 (77.5%) | 0 (0.0%) | 103 (22.5%) | 99 | 4 | 0 | 166 | 68 | 217 |
| Ouédraogo | 1094 | 494 (45.2%) | 0 (0.0%) | 600 (54.8%) | 569 | 31 | 0 | 166 | 43 | 217 |
| KTester | 2507 | 1844 (73.6%) | 0 (0.0%) | 663 (26.4%) | 628 | 35 | 0 | 166 | 18 | 221 |
| TestPilot | 792 | 653 (82.4%) | 1 (0.1%) | 138 (17.4%) | 129 | 9 | 0 | 166 | 20 | 221 |
