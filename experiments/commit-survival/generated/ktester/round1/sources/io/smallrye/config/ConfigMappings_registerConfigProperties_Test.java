package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.registerConfigProperties;
import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static java.util.Collections.singleton;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
// @PrepareForTest({ ConfigMappings.class, ConfigMappingProvider.class })
class ConfigMappings_registerConfigProperties_Test {

    // Simple value object used in the mapping
    static class Version {

        final int id;

        final String name;

        Version(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            final Version version = (Version) o;
            return id == version.id && name.equals(version.name);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "Version{id=" + id + ", name='" + name + "'}";
        }
    }

    // Converter required for the {@code Version} type
    static class VersionConverter implements Converter<Version> {

        @Override
        public Version convert(final String value) {
            // value format: "<id>.<name>"
            int dot = value.indexOf('.');
            int id = Integer.parseInt(value.substring(0, dot));
            String name = value.substring(dot + 1);
            return new Version(id, name);
        }
    }

    // -------------------------------------------------------------------------
//     @ConfigProperties(prefix = "server")
    public static class ServerClass {

        public String host;

        public int port;

        public java.util.Map<Integer, String> reasons;

        public java.util.Map<String, Version> versions;

        public java.util.Map<String, Integer> numbers;
    }

    // Helper method to create a simple config source for the tests.
    private static org.eclipse.microprofile.config.spi.ConfigSource config(String... keyValues) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };
    }

    @Test
    void registerConfigProperties_mapsFieldsCorrectly() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.host", "localhost", "server.port", "8080", "server.reasons.200", "OK", "server.reasons.201", "Created", "server.versions.v1", "1.The version 1.2.3", "server.versions.v2", "2.The version 2.0.0", "server.numbers.one", "1", "server.numbers.two", "2", "server.numbers.three", "3")).withConverter(Version.class, 100, new VersionConverter()).build();
        // exercise the focal method
        registerConfigProperties(config, singleton(configClassWithPrefix(ServerClass.class, "server")));
        // retrieve the generated mapping and verify the values
        ServerClass server = config.getConfigMapping(ServerClass.class);
        assertEquals("localhost", server.host);
        assertEquals(8080, server.port);
        assertEquals(2, server.reasons.size());
        assertEquals("OK", server.reasons.get(200));
        assertEquals("Created", server.reasons.get(201));
        assertEquals(2, server.versions.size());
        assertEquals(new Version(1, "The version 1.2.3"), server.versions.get("v1"));
        assertEquals(new Version(2, "The version 2.0.0"), server.versions.get("v2"));
        assertEquals(3, server.numbers.size());
        assertEquals(1, server.numbers.get("one"));
        assertEquals(2, server.numbers.get("two"));
        assertEquals(3, server.numbers.get("three"));
    }

    @Test
    void registerConfigProperties_ignoresUnknownPropertiesWhenValidateUnknownIsFalse() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.host", "localhost", "server.port", "8080", "server.unmapped", "value")).build();
        // No exception should be thrown – unknown properties are ignored because
        // registerConfigProperties uses a builder with validateUnknown(false)
        assertDoesNotThrow(() -> registerConfigProperties(config, singleton(configClassWithPrefix(ServerClass.class, "server"))));
    }

    @Test
    void registerConfigProperties_withEmptyConfigClassSetDoesNothing() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.key", "anyValue")).build();
        // An empty set must not trigger any mapping logic nor throw an exception
        assertDoesNotThrow(() -> registerConfigProperties(config, Set.of()));
    }

    /**
     * When the supplied {@code configClasses} set is empty the method must return
     * immediately without invoking any mapping logic.
     */
    @Test
    void registerConfigProperties_emptyConfigClasses_shortCircuits() throws Exception {
        // Use Mockito to ensure that the private static method is never invoked.
        try (MockedStatic<ConfigMappings> mocked = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            assertDoesNotThrow(() -> registerConfigProperties(config, Set.of()));
            // No invocation of mapConfiguration should have happened.
            mocked.verifyNoInteractions();
        }
    }

    /**
     * When {@code configClasses} is non‑empty the method must call the private
     * {@code mapConfiguration} exactly once with a builder whose
     * {@code validateUnknown} flag is set to {@code false}.
     */
    @Test
    void registerConfigProperties_nonEmptyConfigClasses_delegatesToMapConfiguration() throws Exception {
        // Mock the builder returned by ConfigMappingProvider.builder()
        ConfigMappingProvider.Builder mockBuilder = mock(ConfigMappingProvider.Builder.class);
        when(mockBuilder.validateUnknown(anyBoolean())).thenReturn(mockBuilder);
        try (MockedStatic<ConfigMappingProvider> mockedProvider = mockStatic(ConfigMappingProvider.class);
            MockedStatic<ConfigMappings> mockedMappings = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
            mockedProvider.when(ConfigMappingProvider::builder).thenReturn(mockBuilder);
            // Stub the private static method so that it does nothing.
            mockedMappings.when(() -> ConfigMappings.mapConfiguration(any(SmallRyeConfig.class), any(ConfigMappingProvider.Builder.class), any(Set.class))).thenAnswer(invocation -> null);
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClassWithPrefix ccp = configClassWithPrefix(ServerClass.class, "server");
            Set<ConfigMappings.ConfigClassWithPrefix> set = singleton(ccp);
            // exercise
            registerConfigProperties(config, set);
            // verify that the builder was obtained and that validateUnknown(false) was called
            mockedProvider.verify(ConfigMappingProvider::builder, times(1));
            verify(mockBuilder, times(1)).validateUnknown(false);
            // verify that the private method was invoked exactly once with the same set
            mockedMappings.verify(() -> ConfigMappings.mapConfiguration(eq(config), eq(mockBuilder), eq(set)), times(1));
        }
    }

    /**
     * The method must forward the whole {@code configClasses} set unchanged – it
     * must not iterate over the collection itself.
     */
    @Test
    void registerConfigProperties_multipleConfigClasses_forwardsWholeSet() throws Exception {
        ConfigMappingProvider.Builder mockBuilder = mock(ConfigMappingProvider.Builder.class);
        when(mockBuilder.validateUnknown(anyBoolean())).thenReturn(mockBuilder);
        try (MockedStatic<ConfigMappingProvider> mockedProvider = mockStatic(ConfigMappingProvider.class);
            MockedStatic<ConfigMappings> mockedMappings = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
            mockedProvider.when(ConfigMappingProvider::builder).thenReturn(mockBuilder);
            mockedMappings.when(() -> ConfigMappings.mapConfiguration(any(SmallRyeConfig.class), any(ConfigMappingProvider.Builder.class), any(Set.class))).thenAnswer(invocation -> null);
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClassWithPrefix c1 = configClassWithPrefix(ServerClass.class, "server");
            ConfigMappings.ConfigClassWithPrefix c2 = configClassWithPrefix(ServerClass.class, "server2");
            ConfigMappings.ConfigClassWithPrefix c3 = configClassWithPrefix(ServerClass.class, "server3");
            Set<ConfigMappings.ConfigClassWithPrefix> set = Set.of(c1, c2, c3);
            registerConfigProperties(config, set);
            // verify that the whole set was passed unchanged
            mockedMappings.verify(() -> ConfigMappings.mapConfiguration(eq(config), eq(mockBuilder), eq(set)), times(1));
        }
    }

    /**
     * If the private {@code mapConfiguration} throws a {@link ConfigValidationException},
     * the exception must be propagated unchanged.
     */
    @Test
    void registerConfigProperties_mapConfigurationThrowsCheckedException_propagates() throws Exception {
        ConfigMappingProvider.Builder mockBuilder = mock(ConfigMappingProvider.Builder.class);
        when(mockBuilder.validateUnknown(anyBoolean())).thenReturn(mockBuilder);
        try (MockedStatic<ConfigMappingProvider> mockedProvider = mockStatic(ConfigMappingProvider.class);
            MockedStatic<ConfigMappings> mockedMappings = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
            mockedProvider.when(ConfigMappingProvider::builder).thenReturn(mockBuilder);
            ConfigValidationException expected = new ConfigValidationException("validation failed");
            mockedMappings.when(() -> ConfigMappings.mapConfiguration(any(SmallRyeConfig.class), any(ConfigMappingProvider.Builder.class), any(Set.class))).thenThrow(expected);
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClassWithPrefix ccp = configClassWithPrefix(ServerClass.class, "server");
            Set<ConfigMappings.ConfigClassWithPrefix> set = singleton(ccp);
            ConfigValidationException actual = assertThrows(ConfigValidationException.class, () -> registerConfigProperties(config, set));
            assertSame(expected, actual);
        }
    }

    /**
     * Passing {@code null} as the {@code config} argument must result in a
     * {@link NullPointerException}.
     */
    @Test
    void registerConfigProperties_nullConfig_throwsNPE() {
        ConfigMappings.ConfigClassWithPrefix ccp = configClassWithPrefix(ServerClass.class, "server");
        Set<ConfigMappings.ConfigClassWithPrefix> set = singleton(ccp);
        assertThrows(NullPointerException.class, () -> registerConfigProperties(null, set));
    }

    /**
     * Passing {@code null} as the {@code configClasses} argument must result in a
     * {@link NullPointerException}.
     */
    @Test
    void registerConfigProperties_nullConfigClasses_throwsNPE() {
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        assertThrows(NullPointerException.class, () -> registerConfigProperties(config, null));
    }

    /**
     * If the {@code configClasses} set contains a {@code null} element, the method
     * must forward the set unchanged – any {@code NullPointerException} should be
     * thrown by the downstream {@code mapConfiguration} call, not by
     * {@code registerConfigProperties} itself.
     */
    @Test
    void registerConfigProperties_configClassesContainsNullElement_forwardsSet() throws Exception {
        ConfigMappingProvider.Builder mockBuilder = mock(ConfigMappingProvider.Builder.class);
        when(mockBuilder.validateUnknown(anyBoolean())).thenReturn(mockBuilder);
        try (MockedStatic<ConfigMappingProvider> mockedProvider = mockStatic(ConfigMappingProvider.class);
            MockedStatic<ConfigMappings> mockedMappings = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
            mockedProvider.when(ConfigMappingProvider::builder).thenReturn(mockBuilder);
            // make the private method throw a NPE when it receives a set containing null
            mockedMappings.when(() -> ConfigMappings.mapConfiguration(any(SmallRyeConfig.class), any(ConfigMappingProvider.Builder.class), any(Set.class))).thenAnswer(invocation -> {
                Set<?> argSet = invocation.getArgument(2);
                if (argSet.contains(null)) {
                    throw new NullPointerException("null element");
                }
                return null;
            });
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            Set<ConfigMappings.ConfigClassWithPrefix> set = Set.of((ConfigMappings.ConfigClassWithPrefix) null);
            NullPointerException npe = assertThrows(NullPointerException.class, () -> registerConfigProperties(config, set));
            assertEquals("null element", npe.getMessage());
            // verify that the set passed to the private method is exactly the original set
            mockedMappings.verify(() -> ConfigMappings.mapConfiguration(eq(config), eq(mockBuilder), eq(set)), times(1));
        }
    }

    /**
     * If {@code configClasses.isEmpty()} throws a runtime exception, it must be
     * propagated unchanged.
     */
    @Test
    void registerConfigProperties_configClassesIsEmptyThrowsRuntimeException_propagates() {
        // Create a mock Set whose isEmpty() throws an IllegalStateException
        @SuppressWarnings("unchecked")
        Set<ConfigMappings.ConfigClassWithPrefix> mockSet = mock(Set.class);
        when(mockSet.isEmpty()).thenThrow(new IllegalStateException("isEmpty failure"));
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> registerConfigProperties(config, mockSet));
        assertEquals("isEmpty failure", ise.getMessage());
    }

    /**
     * If {@code ConfigMappingProvider.builder().validateUnknown(false)} throws a
     * runtime exception, it must be propagated unchanged.
     */
    @Test
    void registerConfigProperties_builderThrowsRuntimeException_propagates() {
        // Mock the static builder method to throw an exception
        try (MockedStatic<ConfigMappingProvider> mockedProvider = mockStatic(ConfigMappingProvider.class)) {
            mockedProvider.when(ConfigMappingProvider::builder).thenThrow(new IllegalStateException("builder failure"));
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClassWithPrefix ccp = configClassWithPrefix(ServerClass.class, "server");
            Set<ConfigMappings.ConfigClassWithPrefix> set = singleton(ccp);
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> registerConfigProperties(config, set));
            assertEquals("builder failure", ise.getMessage());
        }
    }

    /**
     * If the private {@code mapConfiguration} throws an unchecked exception, it must be
     * propagated unchanged.
     */
    @Test
    void registerConfigProperties_mapConfigurationThrowsUncheckedException_propagates() throws Exception {
        ConfigMappingProvider.Builder mockBuilder = mock(ConfigMappingProvider.Builder.class);
        when(mockBuilder.validateUnknown(anyBoolean())).thenReturn(mockBuilder);
        try (MockedStatic<ConfigMappingProvider> mockedProvider = mockStatic(ConfigMappingProvider.class);
            MockedStatic<ConfigMappings> mockedMappings = mockStatic(ConfigMappings.class, CALLS_REAL_METHODS)) {
            mockedProvider.when(ConfigMappingProvider::builder).thenReturn(mockBuilder);
            IllegalArgumentException expected = new IllegalArgumentException("illegal argument");
            mockedMappings.when(() -> ConfigMappings.mapConfiguration(any(SmallRyeConfig.class), any(ConfigMappingProvider.Builder.class), any(Set.class))).thenThrow(expected);
            SmallRyeConfig config = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClassWithPrefix ccp = configClassWithPrefix(ServerClass.class, "server");
            Set<ConfigMappings.ConfigClassWithPrefix> set = singleton(ccp);
            IllegalArgumentException actual = assertThrows(IllegalArgumentException.class, () -> registerConfigProperties(config, set));
            assertSame(expected, actual);
        }
    }
}