# Regeneration plan

Baseline (read-only): `/opt/experiment/experiment-projects/smallrye-config/experiments/commit-survival`

| Group | Trigger | Tag | Requested index | Evaluable index | Baseline alive / denominator | Missing scope classes |
|---|---|---|---:|---:|---:|---|
| dev | release | 3.9.0 | 80 | 80 | 389 / 458 | io.smallrye.config.ConfigMappingProvider, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| dev | release | 3.12.0 | 212 | 212 | 355 / 458 | io.smallrye.config.ConfigMappingNames, io.smallrye.config.SmallRyeConfigSourceInterceptorContext, io.smallrye.config.ConfigMappingProvider, io.smallrye.config.PropertiesConfigSourceProvider, io.smallrye.config.ConfigMappingClass, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.ImplicitConverters, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| ouedraogo | release | 3.9.0 | 80 | 80 | 726 / 1094 | io.smallrye.config.ConfigMappingProvider, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| ouedraogo | release | 3.12.0 | 212 | 212 | 506 / 1094 | io.smallrye.config.ConfigMappingNames, io.smallrye.config.SmallRyeConfigSourceInterceptorContext, io.smallrye.config.ConfigMappingProvider, io.smallrye.config.PropertiesConfigSourceProvider, io.smallrye.config.ConfigMappingClass, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.ImplicitConverters, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| ouedraogo | threshold |  | 114 | 114 | 545 / 1094 | io.smallrye.config.SmallRyeConfigSourceInterceptorContext, io.smallrye.config.ConfigMappingProvider, io.smallrye.config.ConfigMappingClass, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.ImplicitConverters, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| ktester | release | 3.9.0 | 80 | 80 | 2053 / 2507 | io.smallrye.config.ConfigMappingProvider, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| ktester | release | 3.12.0 | 212 | 212 | 1859 / 2507 | io.smallrye.config.ConfigMappingNames, io.smallrye.config.SmallRyeConfigSourceInterceptorContext, io.smallrye.config.ConfigMappingProvider, io.smallrye.config.PropertiesConfigSourceProvider, io.smallrye.config.ConfigMappingClass, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.ImplicitConverters, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| testpilot | release | 3.9.0 | 80 | 80 | 702 / 792 | io.smallrye.config.ConfigMappingProvider, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |
| testpilot | release | 3.12.0 | 212 | 212 | 655 / 792 | io.smallrye.config.ConfigMappingNames, io.smallrye.config.SmallRyeConfigSourceInterceptorContext, io.smallrye.config.ConfigMappingProvider, io.smallrye.config.PropertiesConfigSourceProvider, io.smallrye.config.ConfigMappingClass, io.smallrye.config.ConfigValueMapStringView, io.smallrye.config.ConfigValueMapView, io.smallrye.config.ImplicitConverters, io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor |

dev: threshold never reached (or triggers disabled).

ktester: threshold never reached (or triggers disabled).

testpilot: threshold never reached (or triggers disabled).

## Distinct pools

- `dev/80` at `730e4d33eab20680d3884db845018082bd967177`
- `dev/212` at `c3a40e415e5d7d8cff78476937a0e4a74e474945`
- `ktester/80` at `730e4d33eab20680d3884db845018082bd967177`
- `ktester/212` at `c3a40e415e5d7d8cff78476937a0e4a74e474945`
- `ouedraogo/80` at `730e4d33eab20680d3884db845018082bd967177`
- `ouedraogo/114` at `3bb973af5d2f535ec80f0dd8df27006f6bda08e4`
- `ouedraogo/212` at `c3a40e415e5d7d8cff78476937a0e4a74e474945`
- `testpilot/80` at `730e4d33eab20680d3884db845018082bd967177`
- `testpilot/212` at `c3a40e415e5d7d8cff78476937a0e4a74e474945`
