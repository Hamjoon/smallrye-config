# Consistency checks

```json
{
  "transition_identity": true,
  "alive_within_denominator": true,
  "never_failed_at_most_alive": true,
  "never_failed_nonincreasing": true,
  "index_zero_equals_denominators": true,
  "raw_records": 1200,
  "expected_raw_records": 1200,
  "raw_count_matches": true,
  "missing_records": [],
  "build_fail_indices": [],
  "measured_raw_records": 1200,
  "derived_raw_records": 0,
  "expected_measured_raw_records": 1200,
  "expected_derived_raw_records": 0,
  "skipped_indices": [
    8,
    14,
    19,
    32,
    40,
    43,
    44,
    47,
    52,
    53,
    59,
    63,
    77,
    79,
    82,
    83,
    84,
    85,
    87,
    89,
    90,
    93,
    101,
    102,
    103,
    108,
    109,
    110,
    115,
    118,
    119,
    120,
    125,
    126,
    132,
    137,
    142,
    149,
    150,
    152,
    177,
    180,
    184,
    191,
    192,
    193,
    208,
    210,
    211,
    216,
    220,
    223,
    225,
    227,
    228,
    232,
    238,
    239,
    240,
    241,
    242,
    245,
    247,
    250,
    255,
    258,
    260,
    264,
    265,
    271,
    272,
    278,
    293,
    295,
    296,
    297,
    298
  ]
}
```

dev: excluded after control at t: 5; denominator used: 458
ouedraogo: excluded after control at t: 0; denominator used: 1094
ktester: excluded after control at t: 2; denominator used: 2507
testpilot: excluded after control at t: 2; denominator used: 792

Coverage: identical executable line sets across all 4 groups at 157 indices. Required indices: 157. Missing measurements: 0 (enumerated in coverage-consistency.json).

## Four-group checks

| Check | Dev | Ouédraogo | KTester | TestPilot |
|---|---:|---:|---:|---:|
| Fixed denominator | 458 | 1094 | 2507 | 792 |
| Passing at the last index | 355 | 494 | 1844 | 654 |
| Survival records | 300 | 300 | 300 | 300 |
| Coverage records | 224 | 224 | 224 | 224 |
| Matching executable universes | 157 | 157 | 157 | 157 |
