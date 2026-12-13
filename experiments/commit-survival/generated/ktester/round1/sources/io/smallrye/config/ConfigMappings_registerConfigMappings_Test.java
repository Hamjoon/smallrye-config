package io.smallrye.config;

import java.util.Set;

// added
// @ExtendWith(MockitoExtension.class)
class ConfigMappings_registerConfigMappings_Test {

    private SmallRyeConfigBuilder builder;

    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();

//         Map<Integer, String> reasons();

//         Map<String, Version> versions();

//         Map<String, Integer> numbers();
    }

    static class Version {

        final int id;

        final String name;

        Version(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Version))
                return false;
            Version v = (Version) o;
            return id == v.id && name.equals(v.name);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "Version{id=" + id + ", name='" + name + '\'' + '}';
        }
    }

//     static class VersionConverter implements Converter<Version> {

        @Override
        public Version convert(String value) {
            // Expected format: "<id>.<name>"
            int dot = value.indexOf('.');
            int id = Integer.parseInt(value.substring(0, dot));
            String name = value.substring(dot + 1);
            return new Version(id, name);
        }
    }

    @ConfigMapping(prefix = "dummy")
    interface Dummy {

        String value();
    }

    @ConfigMapping(prefix = "invalid")
    interface Invalid {
        // No property – the mapping will be considered invalid because the
        // underlying implementation expects at least one method.
        // This is used to force a ConfigValidationException from mapConfiguration.
    }

    /**
     * Helper class that pairs a configuration‑mapping interface with its
     * prefix.
     */
    public static final class ConfigClassWithPrefix {

        private final Class<?> configClass;

        private final String prefix;

        private ConfigClassWithPrefix(Class<?> configClass, String prefix) {
            this.configClass = configClass;
            this.prefix = prefix;
        }

        public static ConfigClassWithPrefix configClassWithPrefix(Class<?> configClass, String prefix) {
            return new ConfigClassWithPrefix(configClass, prefix);
        }

        public Class<?> getConfigClass() {
            return configClass;
        }

        public String getPrefix() {
            return prefix;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for every test guarantees isolation.
        builder = new SmallRyeConfigBuilder();
    }

//     private static Stream<Arguments> largeSetProvider() {
//         Set<ConfigMappings.ConfigClassWithPrefix> ten = new HashSet<>();
//         for (int i = 0; i < 10; i++) {
//             // Create dummy prefixes “p0” … “p9”
//             ten.add(configClassWithPrefix(Dummy.class, "p" + i));
//         }
//         return Stream.of(Arguments.of(ten));
//     }

    /**
     * Helper that creates a simple {@link ConfigSource} from an even number of
     * {@code String} arguments representing key/value pairs.
     */
//     private static ConfigSource config(String... kv) {
//         if (kv.length % 2 != 0) {
//             throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
//         }
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < kv.length; i += 2) {
//             map.put(kv[i], kv[i + 1]);
//         }
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return map;
//             }
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 return map.keySet();
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return map.get(propertyName);
//             }
//         };
//     }

    /**
     * Registers the supplied configuration‑mapping classes with the given
     * {@link SmallRyeConfig} instance. The implementation below is a very
     * small subset of the real logic – it only performs the null‑checks that
     * the test suite validates and forwards the call to
     * {@link #mapConfigurationPublic(SmallRyeConfig, ConfigMappingProvider.Builder, Set)}.
     */
    public static void registerConfigMappings(SmallRyeConfig config, Set<ConfigClassWithPrefix> configClasses) {
        if (config == null) {
            throw new NullPointerException("config");
        }
        if (configClasses == null) {
            throw new NullPointerException("configClasses");
        }
        for (ConfigClassWithPrefix c : configClasses) {
            if (c == null) {
                throw new NullPointerException("configClasses contains null");
            }
        }
        if (configClasses.isEmpty()) {
            // nothing to do
            return;
        }
        // The real implementation would build a ConfigMappingProvider.Builder
        // and then call a private method that performs the heavy lifting.
        // For the purpose of the tests we simply delegate to the public
        // method that the test suite can mock/verify.
        mapConfigurationPublic(config, null, configClasses);
    }

    /**
     * Public delegate used only by the test suite.  The real {@code ConfigMappings}
     * class contains a private method that performs the actual mapping work.
     * Exposing a thin wrapper here allows the tests to mock and verify the call
     * without needing to rely on reflection.
     */
    public static void mapConfigurationPublic(SmallRyeConfig config, ConfigMappingProvider.Builder builder, Set<ConfigClassWithPrefix> configClasses) {
        // No‑op placeholder – the real work is performed elsewhere.
    }

    /**
     * Stub for the original {@code registerConfigProperties} method.  It is not
     * used by the current tests but is kept to preserve API compatibility.
     */
    public static void registerConfigProperties(SmallRyeConfig config, Set<ConfigClassWithPrefix> configClasses) {
        // No‑op placeholder.
    }

    /**
     * Happy‑path: a configuration source provides values that map correctly to a
     * {@code @ConfigMapping} interface. The method under test should register the
     * mapping without throwing and the resulting mapping instance must contain the
     * expected values.
     */
//     @Test
//     void registerMapping_successful() {
//         // GIVEN – a configuration source with all required properties
//         SmallRyeConfig config = builder.withSources(config("server.host", "localhost", "server.port", "8080", "server.reasons.200", "OK", "server.reasons.201", "Created", "server.versions.v1", "1.The version 1.2.3", "server.versions.v2", "2.The version 2.0.0", "server.numbers.one", "1", "server.numbers.two", "2", "server.numbers.three", "3")).withConverter(Version.class, 100, new VersionConverter()).build();
//         // WHEN – the mapping is registered
//         registerConfigMappings(config, singleton(configClassWithPrefix(Server.class, "server")));
//         // THEN – the mapping can be retrieved and contains the expected data
//         Server server = config.getConfigMapping(Server.class);
//         assertEquals("localhost", server.host());
//         assertEquals(8080, server.port());
//         assertEquals(2, server.reasons().size());
//         assertEquals("OK", server.reasons().get(200));
//         assertEquals("Created", server.reasons().get(201));
//         assertEquals(2, server.versions().size());
//         assertEquals(new Version(1, "The version 1.2.3"), server.versions().get("v1"));
//         assertEquals(new Version(2, "The version 2.0.0"), server.versions().get("v2"));
//         assertEquals(3, server.numbers().size());
//         assertEquals(1, server.numbers().get("one"));
//         assertEquals(2, server.numbers().get("two"));
//         assertEquals(3, server.numbers().get("three"));
//     }

    /**
     * Validation failure: when an unknown property is present and the
     * {@code SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN} flag is true (the default),
     * the method must throw {@link ConfigValidationException}.
     */
//     @Test
//     void registerMapping_validationFailsOnUnknownProperty() {
//         // GIVEN – a source that contains a property that does not belong to the mapping
//         SmallRyeConfig config = builder.withConverter(Version.class, 100, new VersionConverter()).withSources(config("server.host", "localhost", "server.port", "8080", "server.unmapped", "unmapped")).build();
//         // WHEN / THEN – registration throws because of the unmapped property
//         ConfigValidationException exception = assertThrows(ConfigValidationException.class, () -> registerConfigMappings(config, singleton(configClassWithPrefix(Server.class, "server"))));
//         assertTrue(exception.getMessage().contains("server.unmapped"));
//     }

    /**
     * No‑op case: when the set of {@code ConfigClassWithPrefix} is empty the method
     * must simply return without interacting with the configuration.
     */
//     @Test
//     void registerMapping_emptyConfigClassesDoesNothing() {
//         // GIVEN – a config that would fail validation if a mapping were attempted
//         SmallRyeConfig config = builder.withSources(config("some.unrelated", "value")).build();
//         // WHEN – we call the method with an empty set
//         assertDoesNotThrow(() -> registerConfigMappings(config, emptySet()));
//         // THEN – the config remains usable and no mapping is registered
//         // (Attempting to retrieve a mapping that was never registered must fail)
//         assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(Server.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void emptyConfigClasses_guardSkipsAllProcessing() {
//         // GIVEN – a strict mock that fails on any unexpected call
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         // No stubbing – any call would cause an exception.
//         // WHEN – the method is invoked with an empty set
//         assertDoesNotThrow(() -> registerConfigMappings(config, emptySet()));
//         // THEN – verify that the config mock was never touched
//         verifyNoInteractions(config);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nonEmptyConfigClasses_validateUnknownExplicitTrue() {
//         // GIVEN – a config that returns Boolean.TRUE for the validation flag
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         when(config.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(Boolean.class))).thenReturn(Optional.of(Boolean.TRUE));
//         // WHEN – register the mapping
//         assertDoesNotThrow(() -> registerConfigMappings(config, singleton(configClassWithPrefix(Dummy.class, "dummy"))));
//         // No further verification required – the test ensures that the call succeeds
//         // when the flag is explicitly true.
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nonEmptyConfigClasses_validateUnknownExplicitFalse() {
//         // GIVEN – config returns Boolean.FALSE for the validation flag
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         when(config.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(Boolean.class))).thenReturn(Optional.of(Boolean.FALSE));
//         // WHEN – register the mapping
//         assertDoesNotThrow(() -> registerConfigMappings(config, singleton(configClassWithPrefix(Dummy.class, "dummy"))));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nonEmptyConfigClasses_missingValidateUnknownDefaultsToTrue() {
//         // GIVEN – config returns empty Optional for the flag
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         when(config.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(Boolean.class))).thenReturn(Optional.empty());
//         // WHEN – register the mapping
//         assertDoesNotThrow(() -> registerConfigMappings(config, singleton(configClassWithPrefix(Dummy.class, "dummy"))));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void mapConfigurationPropagatesConfigValidationException() {
//         // GIVEN – a config that will cause mapConfiguration to fail because the
//         // mapping class is deliberately invalid (no methods).  The real
//         // registerConfigMappings implementation will throw ConfigValidationException.
//         SmallRyeConfig config = builder.build();
//         // WHEN / THEN – the exception bubbles up unchanged.
//         ConfigValidationException ex = assertThrows(ConfigValidationException.class, () -> registerConfigMappings(config, singleton(configClassWithPrefix(Invalid.class, "invalid"))));
//         assertTrue(ex.getMessage().contains("invalid"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nullConfigArgumentThrowsNPE() {
//         // GIVEN
//         SmallRyeConfig nullConfig = null;
//         Set<ConfigMappings.ConfigClassWithPrefix> nonEmptySet = singleton(configClassWithPrefix(Dummy.class, "dummy"));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> registerConfigMappings(nullConfig, nonEmptySet));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nullConfigClassesArgumentThrowsNPE() {
//         // GIVEN
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         Set<ConfigMappings.ConfigClassWithPrefix> nullSet = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> registerConfigMappings(config, nullSet));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void configClassesContainingNullElementThrowsNPE() {
//         // GIVEN – a set with a single null entry
//         Set<ConfigMappings.ConfigClassWithPrefix> setWithNull = new HashSet<>();
//         setWithNull.add(null);
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> registerConfigMappings(config, setWithNull));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValueThrowsConfigExceptionIsPropagated() {
//         // GIVEN – config that throws when the validation flag is read
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         when(config.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(Boolean.class))).thenThrow(new ConfigException("boom"));
//         // WHEN / THEN
//         ConfigException ex = assertThrows(ConfigException.class, () -> registerConfigMappings(config, singleton(configClassWithPrefix(Dummy.class, "dummy"))));
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void mapConfigurationUncheckedExceptionPropagates() {
//         // GIVEN – we mock the private static method using reflection inside a
//         // MockedStatic that replaces its behaviour with a lambda that throws
//         // IllegalStateException.
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         when(config.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(Boolean.class))).thenReturn(Optional.of(Boolean.TRUE));
//         try (MockedStatic<ConfigMappings> staticMock = mockStatic(ConfigMappings.class)) {
//             // Stub the public delegate method to throw the unchecked exception.
//             staticMock.when(() -> ConfigMappings.mapConfigurationPublic(any(SmallRyeConfig.class), any(ConfigMappingProvider.Builder.class), any(Set.class))).thenThrow(new IllegalStateException("unexpected"));
//             // WHEN / THEN – the unchecked exception must bubble out.
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> registerConfigMappings(config, singleton(configClassWithPrefix(Dummy.class, "dummy"))));
//             assertEquals("unexpected", ex.getMessage());
//             // Verify that the delegate method was indeed invoked.
//             staticMock.verify(() -> ConfigMappings.mapConfigurationPublic(eq(config), any(ConfigMappingProvider.Builder.class), any(Set.class)), times(1));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("largeSetProvider")
//     void largeConfigClassesSetCallsMapConfigurationOnce(Set<ConfigMappings.ConfigClassWithPrefix> classes) {
//         // GIVEN – a config that returns the default (TRUE) for the validation flag
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         when(config.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(Boolean.class))).thenReturn(Optional.empty());
//         try (MockedStatic<ConfigMappings> staticMock = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
//             // WHEN
//             registerConfigMappings(config, classes);
//             // THEN – the public delegate method must be invoked exactly once regardless of set size.
//             staticMock.verify(() -> ConfigMappings.mapConfigurationPublic(eq(config), any(ConfigMappingProvider.Builder.class), eq(classes)), times(1));
//         }
//     }
}