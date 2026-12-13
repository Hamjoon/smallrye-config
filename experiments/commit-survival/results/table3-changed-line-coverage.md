# Table 3. Changed-line coverage

Coverage is the union over every group method executed at the index, passing or failing. "Passing only" restricts the union to methods passing at the index. Changed-line coordinates are the post-image added/modified lines. Build failures and missing coverage remain unavailable.

## All files

| Index | Subject | Executable lines | Dev covered | Ouédraogo covered | KTester covered | TestPilot covered | Dev passing only | Ouédraogo passing only | KTester passing only | TestPilot passing only | Dev broken | Ouédraogo broken | KTester broken | TestPilot broken |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 2 | Include mappings nested super types metadata (#1123) | 10 | 10 (100.0%) | 5 (50.0%) | 1 (10.0%) | 1 (10.0%) | 10 (100.0%) | 5 (50.0%) | 1 (10.0%) | 1 (10.0%) | 0 | 0 | 0 | 0 |
| 3 | Check for empty values in isPropertyPresent (#1124) | 3 | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 1 | 1 |
| 5 | Rename logging | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 6 | Re-introduce a no-args constructor for LoggingConfigSourceInterceptor so that loading the service as described on https://smallrye.io/smallrye-config/Main/extensions/logging/ is still/again possible (#1127) | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 7 | Improve relocates and fallbacks (#1130) | 21 | 20 (95.2%) | 14 (66.7%) | 19 (90.5%) | 17 (81.0%) | 19 (90.5%) | 10 (47.6%) | 16 (76.2%) | 12 (57.1%) | 2 | 25 | 10 | 2 |
| 11 | Fallback to inline Map conversion instead of being the primary option (#1132) | 3 | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 12 | Allow interceptors to interpose between "regular" sources and default sources (#1128) | 43 | 38 (88.4%) | 23 (53.5%) | 31 (72.1%) | 31 (72.1%) | 31 (72.1%) | 23 (53.5%) | 31 (72.1%) | 31 (72.1%) | 1 | 0 | 14 | 0 |
| 17 | Do not fail with inline map value in mapping (#1135) | 8 | 4 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 4 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 18 | Avoid memory leak when thread is reused (#1136) | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 22 | Support expression expansion with secret keys configuration values (#1143) | 22 | 19 (86.4%) | 0 (0.0%) | 8 (36.4%) | 9 (40.9%) | 19 (86.4%) | 0 (0.0%) | 8 (36.4%) | 9 (40.9%) | 0 | 129 | 116 | 6 |
| 26 | PropertyName do not match star with empty (#1147) | 9 | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 0 | 0 | 0 | 0 |
| 27 | Always include super properties of mappings (#1148) | 10 | 10 (100.0%) | 5 (50.0%) | 0 (0.0%) | 7 (70.0%) | 10 (100.0%) | 5 (50.0%) | 0 (0.0%) | 7 (70.0%) | 0 | 33 | 14 | 7 |
| 28 | Consistent collection type for profiles (#1149) | 8 | 8 (100.0%) | 1 (12.5%) | 8 (100.0%) | 5 (62.5%) | 8 (100.0%) | 1 (12.5%) | 8 (100.0%) | 5 (62.5%) | 0 | 48 | 34 | 2 |
| 30 | Generate mapping names and defaults (#1146) | 447 | 403 (90.2%) | 2 (0.4%) | 141 (31.5%) | 255 (57.0%) | 403 (90.2%) | 2 (0.4%) | 141 (31.5%) | 255 (57.0%) | 26 | 48 | 91 | 19 |
| 35 | Change getSuperTypes to public (#1154) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 36 | Override super members defaults (#1156) | 8 | 8 (100.0%) | 0 (0.0%) | 6 (75.0%) | 7 (87.5%) | 8 (100.0%) | 0 (0.0%) | 6 (75.0%) | 7 (87.5%) | 0 | 0 | 0 | 0 |
| 37 | Check invalid mapped properties (#1157) | 9 | 8 (88.9%) | 0 (0.0%) | 0 (0.0%) | 6 (66.7%) | 8 (88.9%) | 0 (0.0%) | 0 (0.0%) | 6 (66.7%) | 0 | 0 | 0 | 0 |
| 38 | Keep all mapping names (#1158) | 8 | 8 (100.0%) | 0 (0.0%) | 0 (0.0%) | 5 (62.5%) | 8 (100.0%) | 0 (0.0%) | 0 (0.0%) | 5 (62.5%) | 0 | 0 | 0 | 0 |
| 45 | Discover SecretKeyHandlers by default (#1165) | 7 | 7 (100.0%) | 0 (0.0%) | 0 (0.0%) | 7 (100.0%) | 7 (100.0%) | 0 (0.0%) | 0 (0.0%) | 7 (100.0%) | 0 | 0 | 0 | 0 |
| 46 | add method to exception (#1168) | 2 | 0 (0.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 58 | Improve message on mapping generation failure (#1175) | 3 | 1 (33.3%) | 0 (0.0%) | 3 (100.0%) | 1 (33.3%) | 1 (33.3%) | 0 (0.0%) | 1 (33.3%) | 1 (33.3%) | 0 | 0 | 1 | 0 |
| 62 | Env matching names before mappings (#1180) | 2 | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 66 | Do not transform properties names coming from .env to underscores (#1183) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 1 | 1 | 2 |
| 67 | Generate equals and hashcode for @ConfigMapping implementations (#1181) | 102 | 101 (99.0%) | 0 (0.0%) | 59 (57.8%) | 90 (88.2%) | 101 (99.0%) | 0 (0.0%) | 59 (57.8%) | 90 (88.2%) | 0 | 0 | 0 | 0 |
| 70 | Move ConfigValue Map views to ConfigValueConfigSource (#1185) | 78 | 24 (30.8%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 24 (30.8%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 25 | 84 | 161 | 51 |
| 72 | PropertiesConfigSource implement ConfigValueConfigSource (#1187) | 202 | 144 (71.3%) | 120 (59.4%) | 128 (63.4%) | 131 (64.9%) | 144 (71.3%) | 120 (59.4%) | 128 (63.4%) | 131 (64.9%) | 13 | 0 | 0 | 0 |
| 75 | Support application configuration file by default (#1190) | 45 | 32 (71.1%) | 0 (0.0%) | 32 (71.1%) | 34 (75.6%) | 32 (71.1%) | 0 (0.0%) | 32 (71.1%) | 34 (75.6%) | 0 | 0 | 11 | 0 |
| 76 | Support .env file by default (#1191) | 2 | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 86 | Search for indexed property names before flattened comma separated value name when loading Collections (#1202) | 14 | 9 (64.3%) | 0 (0.0%) | 4 (28.6%) | 5 (35.7%) | 9 (64.3%) | 0 (0.0%) | 4 (28.6%) | 5 (35.7%) | 1 | 0 | 3 | 0 |
| 91 | Keep a reference to the full interceptor chain to call restart (#1205) | 20 | 18 (90.0%) | 0 (0.0%) | 15 (75.0%) | 15 (75.0%) | 15 (75.0%) | 0 (0.0%) | 15 (75.0%) | 15 (75.0%) | 0 | 0 | 29 | 4 |
| 92 | ConfigValue name consistent with PropertiesConfigSource (#1209) | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 94 | Avoid using string concatenation to forge impl name (#1211) | 7 | 7 (100.0%) | 0 (0.0%) | 6 (85.7%) | 6 (85.7%) | 7 (100.0%) | 0 (0.0%) | 6 (85.7%) | 6 (85.7%) | 0 | 0 | 2 | 0 |
| 97 | Internal cleanup of AbstractLocationConfigSourceLoader (#1214) | 19 | 13 (68.4%) | 8 (42.1%) | 6 (31.6%) | 5 (26.3%) | 13 (68.4%) | 8 (42.1%) | 6 (31.6%) | 5 (26.3%) | 0 | 0 | 0 | 0 |
| 98 | Check if profile file resources are in the location ClassLoader (#1215) | 41 | 29 (70.7%) | 20 (48.8%) | 20 (48.8%) | 20 (48.8%) | 29 (70.7%) | 20 (48.8%) | 20 (48.8%) | 20 (48.8%) | 0 | 1 | 1 | 0 |
| 99 | Avoid expensive exception and log when getValues fails lookup for indexed properties and fallbacks to comma (#1216) | 6 | 5 (83.3%) | 0 (0.0%) | 5 (83.3%) | 5 (83.3%) | 5 (83.3%) | 0 (0.0%) | 5 (83.3%) | 5 (83.3%) | 0 | 0 | 0 | 0 |
| 100 | Cache profile prefixes (#1217) | 10 | 10 (100.0%) | 0 (0.0%) | 8 (80.0%) | 10 (100.0%) | 10 (100.0%) | 0 (0.0%) | 8 (80.0%) | 10 (100.0%) | 0 | 0 | 0 | 0 |
| 111 | Support a fixed list of Map keys statically @WithKeys (#1220) | 138 | 112 (81.2%) | 3 (2.2%) | 42 (30.4%) | 43 (31.2%) | 112 (81.2%) | 3 (2.2%) | 42 (30.4%) | 43 (31.2%) | 0 | 98 | 45 | 0 |
| 112 | Reduce allocations of iterateNames (#1213) | 31 | 31 (100.0%) | 13 (41.9%) | 26 (83.9%) | 30 (96.8%) | 31 (100.0%) | 13 (41.9%) | 26 (83.9%) | 30 (96.8%) | 0 | 1 | 0 | 1 |
| 113 | Make ConfigValue comparator public | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 114 | Move local classes to inner to reduce the number of classes in the main package (#1226) | 136 | 93 (68.4%) | 0 (0.0%) | 83 (61.0%) | 81 (59.6%) | 93 (68.4%) | 0 (0.0%) | 81 (59.6%) | 81 (59.6%) | 8 | 81 | 43 | 9 |
| 116 | Slight optimization when looking up System properties (#1231) | 4 | 2 (50.0%) | 2 (50.0%) | 4 (100.0%) | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 4 (100.0%) | 2 (50.0%) | 0 | 0 | 0 | 0 |
| 123 | Rename ConfigClassWithPrefix to ConfigClass and use it in SmallRyeConfigBuilder (#1236) | 21 | 17 (81.0%) | 1 (4.8%) | 2 (9.5%) | 13 (61.9%) | 17 (81.0%) | 1 (4.8%) | 2 (9.5%) | 13 (61.9%) | 12 | 11 | 9 | 9 |
| 124 | Fix NPE on ConfigValue#getSourceName | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 1 | 0 |
| 130 | Add @ConfigMapping beanStyleGetter to enable / disable bean style getter names matching with configuration names (#1239) | 39 | 34 (87.2%) | 1 (2.6%) | 7 (17.9%) | 34 (87.2%) | 34 (87.2%) | 1 (2.6%) | 6 (15.4%) | 34 (87.2%) | 0 | 0 | 8 | 2 |
| 139 | Reduce allocations when generating default names (#1250) | 13 | 12 (92.3%) | 0 (0.0%) | 1 (7.7%) | 10 (76.9%) | 12 (92.3%) | 0 (0.0%) | 1 (7.7%) | 10 (76.9%) | 0 | 0 | 0 | 0 |
| 140 | Validate mapping annotation only in SmallRyeConfigBuilder (#1251) | 6 | 4 (66.7%) | 0 (0.0%) | 0 (0.0%) | 4 (66.7%) | 4 (66.7%) | 0 (0.0%) | 0 (0.0%) | 4 (66.7%) | 0 | 0 | 0 | 2 |
| 146 | Use module-friendly logger methods (#1253) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 147 | Use module-friendly bundle methods (#1255) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 158 | Improve reportUnknown allocations (#1263) | 26 | 26 (100.0%) | 1 (3.8%) | 2 (7.7%) | 15 (57.7%) | 26 (100.0%) | 1 (3.8%) | 2 (7.7%) | 15 (57.7%) | 0 | 0 | 8 | 0 |
| 159 | Use config ordinal to determine which config style to use when populating list, between comma-separated and indexed (#1266) | 61 | 32 (52.5%) | 0 (0.0%) | 16 (26.2%) | 19 (31.1%) | 32 (52.5%) | 0 (0.0%) | 16 (26.2%) | 19 (31.1%) | 1 | 0 | 0 | 0 |
| 160 | Match most specific mapping prefix when matching environment variables (#1267) | 19 | 19 (100.0%) | 0 (0.0%) | 0 (0.0%) | 10 (52.6%) | 19 (100.0%) | 0 (0.0%) | 0 (0.0%) | 10 (52.6%) | 0 | 0 | 0 | 0 |
| 161 | Source names as constants (#1268) | 4 | 4 (100.0%) | 3 (75.0%) | 3 (75.0%) | 4 (100.0%) | 4 (100.0%) | 3 (75.0%) | 3 (75.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 163 | Generate properties names with defaults in mapping class (#1273) | 107 | 97 (90.7%) | 1 (0.9%) | 1 (0.9%) | 53 (49.5%) | 97 (90.7%) | 1 (0.9%) | 1 (0.9%) | 53 (49.5%) | 0 | 0 | 0 | 0 |
| 164 | Validate mappings on creation instead of on lookup (#1264) | 30 | 27 (90.0%) | 0 (0.0%) | 2 (6.7%) | 24 (80.0%) | 27 (90.0%) | 0 (0.0%) | 2 (6.7%) | 24 (80.0%) | 0 | 0 | 11 | 1 |
| 165 | Replace streams with for loop in customizers handling (#1274) | 5 | 2 (40.0%) | 0 (0.0%) | 5 (100.0%) | 4 (80.0%) | 2 (40.0%) | 0 (0.0%) | 5 (100.0%) | 4 (80.0%) | 0 | 0 | 0 | 0 |
| 166 | check duplicate keys (#1270) | 5 | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 0 | 0 | 0 | 0 |
| 167 | fix: avoid out of range error with long profile names (#1272) | 4 | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 168 | Use `invokeExact` when creating a ConfigMapping object (#1275) | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 169 | Use Map.forEach for iterating over values (#1280) | 12 | 11 (91.7%) | 12 (100.0%) | 12 (100.0%) | 11 (91.7%) | 11 (91.7%) | 12 (100.0%) | 12 (100.0%) | 11 (91.7%) | 0 | 0 | 0 | 1 |
| 170 | Avoid using lambda in PropertiesConfigSource (#1279) | 6 | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 0 | 0 | 0 | 0 |
| 171 | Cache hashCode of PropertyName (#1281) | 2 | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 4 | 0 |
| 172 | Cache the profile converter (#1282) | 4 | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 173 | Avoid new HashSet allocation if there are no secrets (#1283) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 174 | Add an equals by region to PropertyName (#1285) | 7 | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 0 | 0 | 1 | 0 |
| 178 | Use static method to create object for leaf properties (#1286) | 255 | 212 (83.1%) | 6 (2.4%) | 6 (2.4%) | 40 (15.7%) | 212 (83.1%) | 6 (2.4%) | 6 (2.4%) | 40 (15.7%) | 0 | 0 | 0 | 0 |
| 179 | Converters - Add some shortcuts for JDK classes (#1284) | 5 | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 0 | 0 | 0 | 0 |
| 183 | Proper priority comparator for SmallRyeConfigBuilderCustomizer (#1289) | 1 | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 188 | PropertyName equals match similar name if only first letter differs (#1298) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 1 | 0 | 0 |
| 189 | Propagate profiles in ConfigurableConfigSourceFactory (#1299) | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 190 | Avoid creating a copy of SystemProperties just to look for the `config_ordinal` (#1300) | 14 | 8 (57.1%) | 10 (71.4%) | 9 (64.3%) | 9 (64.3%) | 8 (57.1%) | 10 (71.4%) | 9 (64.3%) | 9 (64.3%) | 0 | 0 | 6 | 0 |
| 197 | Skip profile lookup if System, Env, Properties and Default sources do not contain a profile property name (#1303) | 13 | 13 (100.0%) | 10 (76.9%) | 10 (76.9%) | 11 (84.6%) | 13 (100.0%) | 10 (76.9%) | 10 (76.9%) | 11 (84.6%) | 0 | 0 | 0 | 0 |
| 199 | Ignore default methods inherited from super classes in mappings (#1304) | 15 | 14 (93.3%) | 0 (0.0%) | 1 (6.7%) | 5 (33.3%) | 14 (93.3%) | 0 (0.0%) | 1 (6.7%) | 5 (33.3%) | 0 | 0 | 0 | 0 |
| 200 | Add a way for ConfigClass to also carry and load defaults from a config mapping class (#1306) | 51 | 37 (72.5%) | 0 (0.0%) | 0 (0.0%) | 34 (66.7%) | 37 (72.5%) | 0 (0.0%) | 0 (0.0%) | 34 (66.7%) | 0 | 0 | 0 | 0 |
| 201 | Slight optimization when populating the DefaultValuesConfigSource (#1308) | 11 | 10 (90.9%) | 10 (90.9%) | 9 (81.8%) | 10 (90.9%) | 10 (90.9%) | 10 (90.9%) | 9 (81.8%) | 10 (90.9%) | 0 | 0 | 0 | 0 |
| 202 | Cache MethodHandles to construct and get defaults from the mapping implementation (#1309) | 24 | 16 (66.7%) | 0 (0.0%) | 0 (0.0%) | 16 (66.7%) | 16 (66.7%) | 0 (0.0%) | 0 (0.0%) | 16 (66.7%) | 12 | 0 | 0 | 1 |
| 203 | Add API in the builder to register a mapping instance (#1310) | 37 | 27 (73.0%) | 0 (0.0%) | 4 (10.8%) | 26 (70.3%) | 27 (73.0%) | 0 (0.0%) | 4 (10.8%) | 26 (70.3%) | 0 | 0 | 0 | 0 |
| 204 | Add new method isEnabled to ConfigSourceInterceptor (#1311) | 15 | 15 (100.0%) | 6 (40.0%) | 13 (86.7%) | 13 (86.7%) | 13 (86.7%) | 6 (40.0%) | 13 (86.7%) | 13 (86.7%) | 0 | 0 | 0 | 0 |
| 206 | Keep properties from ConfigMapping implementation (#1313) | 21 | 19 (90.5%) | 0 (0.0%) | 0 (0.0%) | 17 (81.0%) | 19 (90.5%) | 0 (0.0%) | 0 (0.0%) | 17 (81.0%) | 0 | 0 | 0 | 0 |
| 207 | Compute indexed properties when building the list of PropertyNames (#1314) | 28 | 28 (100.0%) | 0 (0.0%) | 27 (96.4%) | 27 (96.4%) | 28 (100.0%) | 0 (0.0%) | 27 (96.4%) | 27 (96.4%) | 0 | 0 | 1 | 0 |
| 209 | Revert "Add new method isEnabled to ConfigSourceInterceptor (#1311)" (#1316) | 3 | 3 (100.0%) | 1 (33.3%) | 2 (66.7%) | 2 (66.7%) | 2 (66.7%) | 1 (33.3%) | 2 (66.7%) | 2 (66.7%) | 0 | 0 | 0 | 0 |
| 215 | Correct check of ConfigValue having a value with indexed APIs (#1320) | 4 | 2 (50.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 2 (50.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 0 | 0 | 0 | 0 |
| 224 | Correctly match Env names when mapping contains empty names (#1331) | 1 | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 231 | Do not report as unmapped property names from ConfigMapping instances (#1336) | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 237 | Move mapping Env matching to ConfigSource initialization (#1346) | 89 | 89 (100.0%) | 0 (0.0%) | 72 (80.9%) | 68 (76.4%) | 89 (100.0%) | 0 (0.0%) | 72 (80.9%) | 68 (76.4%) | 0 | 12 | 11 | 1 |
| 253 | Reduce allocations of Environment variables matching (#1359) | 56 | 54 (96.4%) | 0 (0.0%) | 49 (87.5%) | 38 (67.9%) | 54 (96.4%) | 0 (0.0%) | 49 (87.5%) | 38 (67.9%) | 0 | 0 | 0 | 0 |
| 254 | Match Environment variables with uppercase Map keys (#1360) | 10 | 10 (100.0%) | 0 (0.0%) | 9 (90.0%) | 4 (40.0%) | 10 (100.0%) | 0 (0.0%) | 9 (90.0%) | 4 (40.0%) | 0 | 0 | 0 | 0 |
| 259 | Remove and Add after matching Environment Variables (#1365) | 3 | 3 (100.0%) | 0 (0.0%) | 2 (66.7%) | 1 (33.3%) | 3 (100.0%) | 0 (0.0%) | 2 (66.7%) | 1 (33.3%) | 0 | 0 | 0 | 0 |
| 263 | Warn when converting a boolean value that does not map to false or equivalent (#1368) | 15 | 15 (100.0%) | 1 (6.7%) | 15 (100.0%) | 6 (40.0%) | 15 (100.0%) | 1 (6.7%) | 15 (100.0%) | 6 (40.0%) | 0 | 0 | 0 | 0 |
| 269 | Sort matching properties with Env to prioritize specific names first (#1378) | 11 | 11 (100.0%) | 0 (0.0%) | 3 (27.3%) | 9 (81.8%) | 11 (100.0%) | 0 (0.0%) | 3 (27.3%) | 9 (81.8%) | 0 | 0 | 0 | 0 |
| 275 | Properly match Env indexed properties (#1382) | 25 | 25 (100.0%) | 17 (68.0%) | 15 (60.0%) | 14 (56.0%) | 25 (100.0%) | 17 (68.0%) | 15 (60.0%) | 3 (12.0%) | 0 | 0 | 0 | 1 |
| 276 | Make order of Config elements more deterministic | 9 | 7 (77.8%) | 0 (0.0%) | 3 (33.3%) | 7 (77.8%) | 7 (77.8%) | 0 (0.0%) | 3 (33.3%) | 7 (77.8%) | 0 | 0 | 0 | 0 |
| 277 | Reduce allocations when collecting properties from superTypes | 8 | 8 (100.0%) | 0 (0.0%) | 5 (62.5%) | 7 (87.5%) | 8 (100.0%) | 0 (0.0%) | 5 (62.5%) | 7 (87.5%) | 0 | 0 | 4 | 0 |
| 281 | Keep only a single array of properties for ConfigMappingInterface | 2 | 2 (100.0%) | 0 (0.0%) | 1 (50.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 1 (50.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 282 | Added javadocs to getValues for Collections | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 286 | Added javadocs to getMappings, getSources, getProfiles, getConfigValue | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 300 | Added Converters for DateTimeFormatter and CharSequence (#1395) | 31 | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 0 | 0 | 0 | 0 |
| Total | Common measured commits | 2632 | 2154 (81.8%) | 330 (12.5%) | 1019 (38.7%) | 1457 (55.4%) | 2140 (81.3%) | 325 (12.3%) | 1011 (38.4%) | 1441 (54.7%) | 101 | 573 | 641 | 122 |

## Scope files

| Index | Subject | Executable lines | Dev covered | Ouédraogo covered | KTester covered | TestPilot covered | Dev passing only | Ouédraogo passing only | KTester passing only | TestPilot passing only | Dev broken | Ouédraogo broken | KTester broken | TestPilot broken |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 2 | Include mappings nested super types metadata (#1123) | 10 | 10 (100.0%) | 5 (50.0%) | 1 (10.0%) | 1 (10.0%) | 10 (100.0%) | 5 (50.0%) | 1 (10.0%) | 1 (10.0%) | 0 | 0 | 0 | 0 |
| 3 | Check for empty values in isPropertyPresent (#1124) | 3 | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 1 | 1 |
| 6 | Re-introduce a no-args constructor for LoggingConfigSourceInterceptor so that loading the service as described on https://smallrye.io/smallrye-config/Main/extensions/logging/ is still/again possible (#1127) | 2 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 7 | Improve relocates and fallbacks (#1130) | 21 | 20 (95.2%) | 14 (66.7%) | 19 (90.5%) | 17 (81.0%) | 19 (90.5%) | 10 (47.6%) | 16 (76.2%) | 12 (57.1%) | 2 | 25 | 10 | 2 |
| 11 | Fallback to inline Map conversion instead of being the primary option (#1132) | 3 | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 12 | Allow interceptors to interpose between "regular" sources and default sources (#1128) | 43 | 38 (88.4%) | 23 (53.5%) | 31 (72.1%) | 31 (72.1%) | 31 (72.1%) | 23 (53.5%) | 31 (72.1%) | 31 (72.1%) | 1 | 0 | 14 | 0 |
| 17 | Do not fail with inline map value in mapping (#1135) | 8 | 4 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 4 (50.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 18 | Avoid memory leak when thread is reused (#1136) | 3 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 22 | Support expression expansion with secret keys configuration values (#1143) | 22 | 19 (86.4%) | 0 (0.0%) | 8 (36.4%) | 9 (40.9%) | 19 (86.4%) | 0 (0.0%) | 8 (36.4%) | 9 (40.9%) | 0 | 129 | 116 | 6 |
| 26 | PropertyName do not match star with empty (#1147) | 9 | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 4 (44.4%) | 0 | 0 | 0 | 0 |
| 27 | Always include super properties of mappings (#1148) | 10 | 10 (100.0%) | 5 (50.0%) | 0 (0.0%) | 7 (70.0%) | 10 (100.0%) | 5 (50.0%) | 0 (0.0%) | 7 (70.0%) | 0 | 33 | 14 | 7 |
| 28 | Consistent collection type for profiles (#1149) | 8 | 8 (100.0%) | 1 (12.5%) | 8 (100.0%) | 5 (62.5%) | 8 (100.0%) | 1 (12.5%) | 8 (100.0%) | 5 (62.5%) | 0 | 48 | 34 | 2 |
| 30 | Generate mapping names and defaults (#1146) | 447 | 403 (90.2%) | 2 (0.4%) | 141 (31.5%) | 255 (57.0%) | 403 (90.2%) | 2 (0.4%) | 141 (31.5%) | 255 (57.0%) | 26 | 48 | 91 | 19 |
| 35 | Change getSuperTypes to public (#1154) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 36 | Override super members defaults (#1156) | 8 | 8 (100.0%) | 0 (0.0%) | 6 (75.0%) | 7 (87.5%) | 8 (100.0%) | 0 (0.0%) | 6 (75.0%) | 7 (87.5%) | 0 | 0 | 0 | 0 |
| 37 | Check invalid mapped properties (#1157) | 9 | 8 (88.9%) | 0 (0.0%) | 0 (0.0%) | 6 (66.7%) | 8 (88.9%) | 0 (0.0%) | 0 (0.0%) | 6 (66.7%) | 0 | 0 | 0 | 0 |
| 38 | Keep all mapping names (#1158) | 8 | 8 (100.0%) | 0 (0.0%) | 0 (0.0%) | 5 (62.5%) | 8 (100.0%) | 0 (0.0%) | 0 (0.0%) | 5 (62.5%) | 0 | 0 | 0 | 0 |
| 46 | add method to exception (#1168) | 2 | 0 (0.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 58 | Improve message on mapping generation failure (#1175) | 3 | 1 (33.3%) | 0 (0.0%) | 3 (100.0%) | 1 (33.3%) | 1 (33.3%) | 0 (0.0%) | 1 (33.3%) | 1 (33.3%) | 0 | 0 | 1 | 0 |
| 62 | Env matching names before mappings (#1180) | 2 | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 66 | Do not transform properties names coming from .env to underscores (#1183) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 1 | 1 | 2 |
| 67 | Generate equals and hashcode for @ConfigMapping implementations (#1181) | 102 | 101 (99.0%) | 0 (0.0%) | 59 (57.8%) | 90 (88.2%) | 101 (99.0%) | 0 (0.0%) | 59 (57.8%) | 90 (88.2%) | 0 | 0 | 0 | 0 |
| 75 | Support application configuration file by default (#1190) | 29 | 19 (65.5%) | 0 (0.0%) | 19 (65.5%) | 19 (65.5%) | 19 (65.5%) | 0 (0.0%) | 19 (65.5%) | 19 (65.5%) | 0 | 0 | 11 | 0 |
| 76 | Support .env file by default (#1191) | 2 | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 86 | Search for indexed property names before flattened comma separated value name when loading Collections (#1202) | 14 | 9 (64.3%) | 0 (0.0%) | 4 (28.6%) | 5 (35.7%) | 9 (64.3%) | 0 (0.0%) | 4 (28.6%) | 5 (35.7%) | 1 | 0 | 3 | 0 |
| 91 | Keep a reference to the full interceptor chain to call restart (#1205) | 20 | 18 (90.0%) | 0 (0.0%) | 15 (75.0%) | 15 (75.0%) | 15 (75.0%) | 0 (0.0%) | 15 (75.0%) | 15 (75.0%) | 0 | 0 | 29 | 4 |
| 94 | Avoid using string concatenation to forge impl name (#1211) | 7 | 7 (100.0%) | 0 (0.0%) | 6 (85.7%) | 6 (85.7%) | 7 (100.0%) | 0 (0.0%) | 6 (85.7%) | 6 (85.7%) | 0 | 0 | 2 | 0 |
| 97 | Internal cleanup of AbstractLocationConfigSourceLoader (#1214) | 19 | 13 (68.4%) | 8 (42.1%) | 6 (31.6%) | 5 (26.3%) | 13 (68.4%) | 8 (42.1%) | 6 (31.6%) | 5 (26.3%) | 0 | 0 | 0 | 0 |
| 98 | Check if profile file resources are in the location ClassLoader (#1215) | 41 | 29 (70.7%) | 20 (48.8%) | 20 (48.8%) | 20 (48.8%) | 29 (70.7%) | 20 (48.8%) | 20 (48.8%) | 20 (48.8%) | 0 | 1 | 1 | 0 |
| 99 | Avoid expensive exception and log when getValues fails lookup for indexed properties and fallbacks to comma (#1216) | 6 | 5 (83.3%) | 0 (0.0%) | 5 (83.3%) | 5 (83.3%) | 5 (83.3%) | 0 (0.0%) | 5 (83.3%) | 5 (83.3%) | 0 | 0 | 0 | 0 |
| 100 | Cache profile prefixes (#1217) | 10 | 10 (100.0%) | 0 (0.0%) | 8 (80.0%) | 10 (100.0%) | 10 (100.0%) | 0 (0.0%) | 8 (80.0%) | 10 (100.0%) | 0 | 0 | 0 | 0 |
| 111 | Support a fixed list of Map keys statically @WithKeys (#1220) | 138 | 112 (81.2%) | 3 (2.2%) | 42 (30.4%) | 43 (31.2%) | 112 (81.2%) | 3 (2.2%) | 42 (30.4%) | 43 (31.2%) | 0 | 98 | 45 | 0 |
| 112 | Reduce allocations of iterateNames (#1213) | 31 | 31 (100.0%) | 13 (41.9%) | 26 (83.9%) | 30 (96.8%) | 31 (100.0%) | 13 (41.9%) | 26 (83.9%) | 30 (96.8%) | 0 | 1 | 0 | 1 |
| 113 | Make ConfigValue comparator public | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 114 | Move local classes to inner to reduce the number of classes in the main package (#1226) | 136 | 93 (68.4%) | 0 (0.0%) | 83 (61.0%) | 81 (59.6%) | 93 (68.4%) | 0 (0.0%) | 81 (59.6%) | 81 (59.6%) | 8 | 81 | 43 | 9 |
| 116 | Slight optimization when looking up System properties (#1231) | 4 | 2 (50.0%) | 2 (50.0%) | 4 (100.0%) | 2 (50.0%) | 2 (50.0%) | 2 (50.0%) | 4 (100.0%) | 2 (50.0%) | 0 | 0 | 0 | 0 |
| 123 | Rename ConfigClassWithPrefix to ConfigClass and use it in SmallRyeConfigBuilder (#1236) | 20 | 16 (80.0%) | 0 (0.0%) | 1 (5.0%) | 12 (60.0%) | 16 (80.0%) | 0 (0.0%) | 1 (5.0%) | 12 (60.0%) | 12 | 11 | 9 | 9 |
| 124 | Fix NPE on ConfigValue#getSourceName | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 1 | 0 |
| 130 | Add @ConfigMapping beanStyleGetter to enable / disable bean style getter names matching with configuration names (#1239) | 38 | 33 (86.8%) | 0 (0.0%) | 6 (15.8%) | 33 (86.8%) | 33 (86.8%) | 0 (0.0%) | 5 (13.2%) | 33 (86.8%) | 0 | 0 | 8 | 2 |
| 139 | Reduce allocations when generating default names (#1250) | 13 | 12 (92.3%) | 0 (0.0%) | 1 (7.7%) | 10 (76.9%) | 12 (92.3%) | 0 (0.0%) | 1 (7.7%) | 10 (76.9%) | 0 | 0 | 0 | 0 |
| 140 | Validate mapping annotation only in SmallRyeConfigBuilder (#1251) | 6 | 4 (66.7%) | 0 (0.0%) | 0 (0.0%) | 4 (66.7%) | 4 (66.7%) | 0 (0.0%) | 0 (0.0%) | 4 (66.7%) | 0 | 0 | 0 | 2 |
| 158 | Improve reportUnknown allocations (#1263) | 26 | 26 (100.0%) | 1 (3.8%) | 2 (7.7%) | 15 (57.7%) | 26 (100.0%) | 1 (3.8%) | 2 (7.7%) | 15 (57.7%) | 0 | 0 | 8 | 0 |
| 159 | Use config ordinal to determine which config style to use when populating list, between comma-separated and indexed (#1266) | 61 | 32 (52.5%) | 0 (0.0%) | 16 (26.2%) | 19 (31.1%) | 32 (52.5%) | 0 (0.0%) | 16 (26.2%) | 19 (31.1%) | 1 | 0 | 0 | 0 |
| 160 | Match most specific mapping prefix when matching environment variables (#1267) | 19 | 19 (100.0%) | 0 (0.0%) | 0 (0.0%) | 10 (52.6%) | 19 (100.0%) | 0 (0.0%) | 0 (0.0%) | 10 (52.6%) | 0 | 0 | 0 | 0 |
| 161 | Source names as constants (#1268) | 2 | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 163 | Generate properties names with defaults in mapping class (#1273) | 107 | 97 (90.7%) | 1 (0.9%) | 1 (0.9%) | 53 (49.5%) | 97 (90.7%) | 1 (0.9%) | 1 (0.9%) | 53 (49.5%) | 0 | 0 | 0 | 0 |
| 164 | Validate mappings on creation instead of on lookup (#1264) | 30 | 27 (90.0%) | 0 (0.0%) | 2 (6.7%) | 24 (80.0%) | 27 (90.0%) | 0 (0.0%) | 2 (6.7%) | 24 (80.0%) | 0 | 0 | 11 | 1 |
| 165 | Replace streams with for loop in customizers handling (#1274) | 5 | 2 (40.0%) | 0 (0.0%) | 5 (100.0%) | 4 (80.0%) | 2 (40.0%) | 0 (0.0%) | 5 (100.0%) | 4 (80.0%) | 0 | 0 | 0 | 0 |
| 167 | fix: avoid out of range error with long profile names (#1272) | 4 | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (75.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 168 | Use `invokeExact` when creating a ConfigMapping object (#1275) | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 169 | Use Map.forEach for iterating over values (#1280) | 12 | 11 (91.7%) | 12 (100.0%) | 12 (100.0%) | 11 (91.7%) | 11 (91.7%) | 12 (100.0%) | 12 (100.0%) | 11 (91.7%) | 0 | 0 | 0 | 1 |
| 171 | Cache hashCode of PropertyName (#1281) | 2 | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 2 (100.0%) | 0 | 0 | 4 | 0 |
| 172 | Cache the profile converter (#1282) | 4 | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 4 (100.0%) | 0 (0.0%) | 4 (100.0%) | 4 (100.0%) | 0 | 0 | 0 | 0 |
| 173 | Avoid new HashSet allocation if there are no secrets (#1283) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 174 | Add an equals by region to PropertyName (#1285) | 7 | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 5 (71.4%) | 0 | 0 | 1 | 0 |
| 178 | Use static method to create object for leaf properties (#1286) | 255 | 212 (83.1%) | 6 (2.4%) | 6 (2.4%) | 40 (15.7%) | 212 (83.1%) | 6 (2.4%) | 6 (2.4%) | 40 (15.7%) | 0 | 0 | 0 | 0 |
| 179 | Converters - Add some shortcuts for JDK classes (#1284) | 5 | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 5 (100.0%) | 0 | 0 | 0 | 0 |
| 183 | Proper priority comparator for SmallRyeConfigBuilderCustomizer (#1289) | 1 | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 188 | PropertyName equals match similar name if only first letter differs (#1298) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 1 | 0 | 0 |
| 190 | Avoid creating a copy of SystemProperties just to look for the `config_ordinal` (#1300) | 14 | 8 (57.1%) | 10 (71.4%) | 9 (64.3%) | 9 (64.3%) | 8 (57.1%) | 10 (71.4%) | 9 (64.3%) | 9 (64.3%) | 0 | 0 | 6 | 0 |
| 197 | Skip profile lookup if System, Env, Properties and Default sources do not contain a profile property name (#1303) | 13 | 13 (100.0%) | 10 (76.9%) | 10 (76.9%) | 11 (84.6%) | 13 (100.0%) | 10 (76.9%) | 10 (76.9%) | 11 (84.6%) | 0 | 0 | 0 | 0 |
| 199 | Ignore default methods inherited from super classes in mappings (#1304) | 15 | 14 (93.3%) | 0 (0.0%) | 1 (6.7%) | 5 (33.3%) | 14 (93.3%) | 0 (0.0%) | 1 (6.7%) | 5 (33.3%) | 0 | 0 | 0 | 0 |
| 200 | Add a way for ConfigClass to also carry and load defaults from a config mapping class (#1306) | 51 | 37 (72.5%) | 0 (0.0%) | 0 (0.0%) | 34 (66.7%) | 37 (72.5%) | 0 (0.0%) | 0 (0.0%) | 34 (66.7%) | 0 | 0 | 0 | 0 |
| 201 | Slight optimization when populating the DefaultValuesConfigSource (#1308) | 11 | 10 (90.9%) | 10 (90.9%) | 9 (81.8%) | 10 (90.9%) | 10 (90.9%) | 10 (90.9%) | 9 (81.8%) | 10 (90.9%) | 0 | 0 | 0 | 0 |
| 202 | Cache MethodHandles to construct and get defaults from the mapping implementation (#1309) | 24 | 16 (66.7%) | 0 (0.0%) | 0 (0.0%) | 16 (66.7%) | 16 (66.7%) | 0 (0.0%) | 0 (0.0%) | 16 (66.7%) | 12 | 0 | 0 | 1 |
| 203 | Add API in the builder to register a mapping instance (#1310) | 37 | 27 (73.0%) | 0 (0.0%) | 4 (10.8%) | 26 (70.3%) | 27 (73.0%) | 0 (0.0%) | 4 (10.8%) | 26 (70.3%) | 0 | 0 | 0 | 0 |
| 204 | Add new method isEnabled to ConfigSourceInterceptor (#1311) | 14 | 14 (100.0%) | 6 (42.9%) | 12 (85.7%) | 12 (85.7%) | 12 (85.7%) | 6 (42.9%) | 12 (85.7%) | 12 (85.7%) | 0 | 0 | 0 | 0 |
| 206 | Keep properties from ConfigMapping implementation (#1313) | 21 | 19 (90.5%) | 0 (0.0%) | 0 (0.0%) | 17 (81.0%) | 19 (90.5%) | 0 (0.0%) | 0 (0.0%) | 17 (81.0%) | 0 | 0 | 0 | 0 |
| 207 | Compute indexed properties when building the list of PropertyNames (#1314) | 28 | 28 (100.0%) | 0 (0.0%) | 27 (96.4%) | 27 (96.4%) | 28 (100.0%) | 0 (0.0%) | 27 (96.4%) | 27 (96.4%) | 0 | 0 | 1 | 0 |
| 209 | Revert "Add new method isEnabled to ConfigSourceInterceptor (#1311)" (#1316) | 3 | 3 (100.0%) | 1 (33.3%) | 2 (66.7%) | 2 (66.7%) | 2 (66.7%) | 1 (33.3%) | 2 (66.7%) | 2 (66.7%) | 0 | 0 | 0 | 0 |
| 215 | Correct check of ConfigValue having a value with indexed APIs (#1320) | 4 | 2 (50.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 2 (50.0%) | 0 (0.0%) | 1 (25.0%) | 1 (25.0%) | 0 | 0 | 0 | 0 |
| 224 | Correctly match Env names when mapping contains empty names (#1331) | 1 | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 1 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 231 | Do not report as unmapped property names from ConfigMapping instances (#1336) | 1 | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 237 | Move mapping Env matching to ConfigSource initialization (#1346) | 89 | 89 (100.0%) | 0 (0.0%) | 72 (80.9%) | 68 (76.4%) | 89 (100.0%) | 0 (0.0%) | 72 (80.9%) | 68 (76.4%) | 0 | 12 | 11 | 1 |
| 253 | Reduce allocations of Environment variables matching (#1359) | 56 | 54 (96.4%) | 0 (0.0%) | 49 (87.5%) | 38 (67.9%) | 54 (96.4%) | 0 (0.0%) | 49 (87.5%) | 38 (67.9%) | 0 | 0 | 0 | 0 |
| 254 | Match Environment variables with uppercase Map keys (#1360) | 10 | 10 (100.0%) | 0 (0.0%) | 9 (90.0%) | 4 (40.0%) | 10 (100.0%) | 0 (0.0%) | 9 (90.0%) | 4 (40.0%) | 0 | 0 | 0 | 0 |
| 259 | Remove and Add after matching Environment Variables (#1365) | 3 | 3 (100.0%) | 0 (0.0%) | 2 (66.7%) | 1 (33.3%) | 3 (100.0%) | 0 (0.0%) | 2 (66.7%) | 1 (33.3%) | 0 | 0 | 0 | 0 |
| 263 | Warn when converting a boolean value that does not map to false or equivalent (#1368) | 15 | 15 (100.0%) | 1 (6.7%) | 15 (100.0%) | 6 (40.0%) | 15 (100.0%) | 1 (6.7%) | 15 (100.0%) | 6 (40.0%) | 0 | 0 | 0 | 0 |
| 269 | Sort matching properties with Env to prioritize specific names first (#1378) | 11 | 11 (100.0%) | 0 (0.0%) | 3 (27.3%) | 9 (81.8%) | 11 (100.0%) | 0 (0.0%) | 3 (27.3%) | 9 (81.8%) | 0 | 0 | 0 | 0 |
| 275 | Properly match Env indexed properties (#1382) | 25 | 25 (100.0%) | 17 (68.0%) | 15 (60.0%) | 14 (56.0%) | 25 (100.0%) | 17 (68.0%) | 15 (60.0%) | 3 (12.0%) | 0 | 0 | 0 | 1 |
| 276 | Make order of Config elements more deterministic | 9 | 7 (77.8%) | 0 (0.0%) | 3 (33.3%) | 7 (77.8%) | 7 (77.8%) | 0 (0.0%) | 3 (33.3%) | 7 (77.8%) | 0 | 0 | 0 | 0 |
| 277 | Reduce allocations when collecting properties from superTypes | 8 | 8 (100.0%) | 0 (0.0%) | 5 (62.5%) | 7 (87.5%) | 8 (100.0%) | 0 (0.0%) | 5 (62.5%) | 7 (87.5%) | 0 | 0 | 4 | 0 |
| 281 | Keep only a single array of properties for ConfigMappingInterface | 2 | 2 (100.0%) | 0 (0.0%) | 1 (50.0%) | 2 (100.0%) | 2 (100.0%) | 0 (0.0%) | 1 (50.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 282 | Added javadocs to getValues for Collections | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 286 | Added javadocs to getMappings, getSources, getProfiles, getConfigValue | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 300 | Added Converters for DateTimeFormatter and CharSequence (#1395) | 31 | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 6 (19.4%) | 0 | 0 | 0 | 0 |
| Total | Common measured commits | 2304 | 1945 (84.4%) | 198 (8.6%) | 864 (37.5%) | 1286 (55.8%) | 1931 (83.8%) | 193 (8.4%) | 856 (37.2%) | 1270 (55.1%) | 63 | 489 | 480 | 71 |

## Other files

| Index | Subject | Executable lines | Dev covered | Ouédraogo covered | KTester covered | TestPilot covered | Dev passing only | Ouédraogo passing only | KTester passing only | TestPilot passing only | Dev broken | Ouédraogo broken | KTester broken | TestPilot broken |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 5 | Rename logging | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 45 | Discover SecretKeyHandlers by default (#1165) | 7 | 7 (100.0%) | 0 (0.0%) | 0 (0.0%) | 7 (100.0%) | 7 (100.0%) | 0 (0.0%) | 0 (0.0%) | 7 (100.0%) | 0 | 0 | 0 | 0 |
| 70 | Move ConfigValue Map views to ConfigValueConfigSource (#1185) | 78 | 24 (30.8%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 24 (30.8%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 25 | 84 | 161 | 51 |
| 72 | PropertiesConfigSource implement ConfigValueConfigSource (#1187) | 202 | 144 (71.3%) | 120 (59.4%) | 128 (63.4%) | 131 (64.9%) | 144 (71.3%) | 120 (59.4%) | 128 (63.4%) | 131 (64.9%) | 13 | 0 | 0 | 0 |
| 75 | Support application configuration file by default (#1190) | 16 | 13 (81.2%) | 0 (0.0%) | 13 (81.2%) | 15 (93.8%) | 13 (81.2%) | 0 (0.0%) | 13 (81.2%) | 15 (93.8%) | 0 | 0 | 11 | 0 |
| 92 | ConfigValue name consistent with PropertiesConfigSource (#1209) | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 | 0 | 0 | 0 |
| 123 | Rename ConfigClassWithPrefix to ConfigClass and use it in SmallRyeConfigBuilder (#1236) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 12 | 11 | 9 | 9 |
| 130 | Add @ConfigMapping beanStyleGetter to enable / disable bean style getter names matching with configuration names (#1239) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 8 | 2 |
| 146 | Use module-friendly logger methods (#1253) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 147 | Use module-friendly bundle methods (#1255) | 1 | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| 161 | Source names as constants (#1268) | 2 | 2 (100.0%) | 1 (50.0%) | 1 (50.0%) | 2 (100.0%) | 2 (100.0%) | 1 (50.0%) | 1 (50.0%) | 2 (100.0%) | 0 | 0 | 0 | 0 |
| 166 | check duplicate keys (#1270) | 5 | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 3 (60.0%) | 0 | 0 | 0 | 0 |
| 170 | Avoid using lambda in PropertiesConfigSource (#1279) | 6 | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 4 (66.7%) | 0 | 0 | 0 | 0 |
| 189 | Propagate profiles in ConfigurableConfigSourceFactory (#1299) | 3 | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 3 (100.0%) | 0 (0.0%) | 0 (0.0%) | 0 (0.0%) | 0 | 0 | 0 | 0 |
| 204 | Add new method isEnabled to ConfigSourceInterceptor (#1311) | 1 | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 1 (100.0%) | 0 (0.0%) | 1 (100.0%) | 1 (100.0%) | 0 | 0 | 0 | 0 |
| Total | Common measured commits | 328 | 209 (63.7%) | 132 (40.2%) | 155 (47.3%) | 171 (52.1%) | 209 (63.7%) | 132 (40.2%) | 155 (47.3%) | 171 (52.1%) | 50 | 95 | 189 | 62 |

Production-change commits: 115. Commits with zero executable changed lines: 19. Commits without an executable-line measurement: 0.
