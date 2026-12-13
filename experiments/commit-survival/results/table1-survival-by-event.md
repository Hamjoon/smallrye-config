# Table 1. Survival by event

Cells show methods passing at the index. Rows are t, the last index and every index where a count changed.

| Index | Date | Subject | Dev | Ouédraogo | KTester | TestPilot |
|---:|---|---|---:|---:|---:|---:|
| 0 | 2024-02-28 | t = 3.6.0 | 458 (100.0%) | 1094 (100.0%) | 2507 (100.0%) | 792 (100.0%) |
| 3 | 2024-03-01 | Check for empty values in isPropertyPresent (#1124) | 458 (100.0%) | 1094 (100.0%) | 2506 (100.0%) | 791 (99.9%) |
| 7 | 2024-03-09 | Improve relocates and fallbacks (#1130) | 456 (99.6%) | 1069 (97.7%) | 2496 (99.6%) | 789 (99.6%) |
| 12 | 2024-03-12 | Allow interceptors to interpose between "regular" sources and default sources (#1128) | 455 (99.3%) | 1069 (97.7%) | 2482 (99.0%) | 789 (99.6%) |
| 22 | 2024-04-03 | Support expression expansion with secret keys configuration values (#1143) | 455 (99.3%) | 940 (85.9%) | 2366 (94.4%) | 783 (98.9%) |
| 27 | 2024-04-19 | Always include super properties of mappings (#1148) | 455 (99.3%) | 907 (82.9%) | 2352 (93.8%) | 776 (98.0%) |
| 28 | 2024-04-19 | Consistent collection type for profiles (#1149) | 455 (99.3%) | 859 (78.5%) | 2318 (92.5%) | 774 (97.7%) |
| 30 | 2024-04-22 | Generate mapping names and defaults (#1146) | 429 (93.7%) | 811 (74.1%) | 2227 (88.8%) | 755 (95.3%) |
| 58 | 2024-06-13 | Improve message on mapping generation failure (#1175) | 429 (93.7%) | 811 (74.1%) | 2226 (88.8%) | 755 (95.3%) |
| 66 | 2024-06-27 | Do not transform properties names coming from .env to underscores (#1183) | 429 (93.7%) | 810 (74.0%) | 2225 (88.8%) | 753 (95.1%) |
| 70 | 2024-06-28 | Move ConfigValue Map views to ConfigValueConfigSource (#1185) | 404 (88.2%) | 726 (66.4%) | 2064 (82.3%) | 702 (88.6%) |
| 71 | 2024-07-01 | Remove KeyMapBackedConfigSource (#1186) | 402 (87.8%) | 726 (66.4%) | 2064 (82.3%) | 702 (88.6%) |
| 72 | 2024-07-01 | PropertiesConfigSource implement ConfigValueConfigSource (#1187) | 389 (84.9%) | 726 (66.4%) | 2064 (82.3%) | 702 (88.6%) |
| 75 | 2024-07-04 | Support application configuration file by default (#1190) | 389 (84.9%) | 726 (66.4%) | 2053 (81.9%) | 702 (88.6%) |
| 86 | 2024-07-30 | Search for indexed property names before flattened comma separated value name when loading Collections (#1202) | 388 (84.7%) | 726 (66.4%) | 2050 (81.8%) | 702 (88.6%) |
| 91 | 2024-07-31 | Keep a reference to the full interceptor chain to call restart (#1205) | 388 (84.7%) | 726 (66.4%) | 2021 (80.6%) | 698 (88.1%) |
| 94 | 2024-08-26 | Avoid using string concatenation to forge impl name (#1211) | 388 (84.7%) | 726 (66.4%) | 2019 (80.5%) | 698 (88.1%) |
| 98 | 2024-08-28 | Check if profile file resources are in the location ClassLoader (#1215) | 388 (84.7%) | 725 (66.3%) | 2018 (80.5%) | 698 (88.1%) |
| 111 | 2024-09-19 | Support a fixed list of Map keys statically @WithKeys (#1220) | 388 (84.7%) | 627 (57.3%) | 1973 (78.7%) | 698 (88.1%) |
| 112 | 2024-09-19 | Reduce allocations of iterateNames (#1213) | 388 (84.7%) | 626 (57.2%) | 1973 (78.7%) | 697 (88.0%) |
| 114 | 2024-09-23 | Move local classes to inner to reduce the number of classes in the main package (#1226) | 380 (83.0%) | 545 (49.8%) | 1930 (77.0%) | 688 (86.9%) |
| 123 | 2024-10-04 | Rename ConfigClassWithPrefix to ConfigClass and use it in SmallRyeConfigBuilder (#1236) | 368 (80.3%) | 534 (48.8%) | 1921 (76.6%) | 679 (85.7%) |
| 124 | 2024-10-15 | Fix NPE on ConfigValue#getSourceName | 368 (80.3%) | 534 (48.8%) | 1920 (76.6%) | 679 (85.7%) |
| 130 | 2024-10-15 | Add @ConfigMapping beanStyleGetter to enable / disable bean style getter names matching with configuration names (#1239) | 368 (80.3%) | 534 (48.8%) | 1912 (76.3%) | 677 (85.5%) |
| 140 | 2024-11-12 | Validate mapping annotation only in SmallRyeConfigBuilder (#1251) | 368 (80.3%) | 534 (48.8%) | 1912 (76.3%) | 675 (85.2%) |
| 156 | 2024-12-03 | Remove deprecated providers (#1261) | 368 (80.3%) | 507 (46.3%) | 1890 (75.4%) | 658 (83.1%) |
| 158 | 2024-12-03 | Improve reportUnknown allocations (#1263) | 368 (80.3%) | 507 (46.3%) | 1882 (75.1%) | 658 (83.1%) |
| 159 | 2024-12-06 | Use config ordinal to determine which config style to use when populating list, between comma-separated and indexed (#1266) | 367 (80.1%) | 507 (46.3%) | 1882 (75.1%) | 658 (83.1%) |
| 164 | 2024-12-19 | Validate mappings on creation instead of on lookup (#1264) | 367 (80.1%) | 507 (46.3%) | 1871 (74.6%) | 657 (83.0%) |
| 169 | 2025-01-05 | Use Map.forEach for iterating over values (#1280) | 367 (80.1%) | 507 (46.3%) | 1871 (74.6%) | 656 (82.8%) |
| 171 | 2025-01-07 | Cache hashCode of PropertyName (#1281) | 367 (80.1%) | 507 (46.3%) | 1867 (74.5%) | 656 (82.8%) |
| 174 | 2025-01-08 | Add an equals by region to PropertyName (#1285) | 367 (80.1%) | 507 (46.3%) | 1866 (74.4%) | 656 (82.8%) |
| 188 | 2025-01-31 | PropertyName equals match similar name if only first letter differs (#1298) | 367 (80.1%) | 506 (46.3%) | 1866 (74.4%) | 656 (82.8%) |
| 190 | 2025-02-01 | Avoid creating a copy of SystemProperties just to look for the `config_ordinal` (#1300) | 367 (80.1%) | 506 (46.3%) | 1860 (74.2%) | 656 (82.8%) |
| 202 | 2025-02-08 | Cache MethodHandles to construct and get defaults from the mapping implementation (#1309) | 355 (77.5%) | 506 (46.3%) | 1860 (74.2%) | 655 (82.7%) |
| 207 | 2025-02-13 | Compute indexed properties when building the list of PropertyNames (#1314) | 355 (77.5%) | 506 (46.3%) | 1859 (74.2%) | 655 (82.7%) |
| 237 | 2025-04-17 | Move mapping Env matching to ConfigSource initialization (#1346) | 355 (77.5%) | 494 (45.2%) | 1848 (73.7%) | 654 (82.6%) |
| 275 | 2025-07-22 | Properly match Env indexed properties (#1382) | 355 (77.5%) | 494 (45.2%) | 1848 (73.7%) | 653 (82.4%) |
| 277 | 2025-07-22 | Reduce allocations when collecting properties from superTypes | 355 (77.5%) | 494 (45.2%) | 1844 (73.6%) | 653 (82.4%) |
| 281 | 2025-07-23 | Keep only a single array of properties for ConfigMappingInterface | 355 (77.5%) | 494 (45.2%) | 1844 (73.6%) | 654 (82.6%) |
| 300 | 2025-08-21 | Added Converters for DateTimeFormatter and CharSequence (#1395) | 355 (77.5%) | 494 (45.2%) | 1844 (73.6%) | 654 (82.6%) |
