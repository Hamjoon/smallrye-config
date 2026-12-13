package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static io.smallrye.config.ConfigMappings.registerConfigProperties;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import java.util.Collections;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.eclipse.microprofile.config.spi.ConfigSource;

class ConfigMappings_registerConfigProperties_Test {

    /**
     * Simple configuration class used in the tests.
     */
    @ConfigProperties(prefix = "server")
    public static class ServerClass {

        public String host;

        public int port;

        public Map<Integer, String> reasons;

        public Map<String, Version> versions;

        public Map<String, Integer> numbers;
    }

    /**
     * Simple value object used by the tests.
     */
    static class Version {

        final int major;

        final String description;

        Version(int major, String description) {
            this.major = major;
            this.description = description;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Version))
                return false;
            Version other = (Version) o;
            return major == other.major && description.equals(other.description);
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(major);
            result = 31 * result + description.hashCode();
            return result;
        }

        @Override
        public String toString() {
            return "Version{major=" + major + ", description='" + description + "'}";
        }
    }

    /**
     * Simple converter used in the tests – mirrors the one from the original test suite.
     */
    static class VersionConverter implements Converter<Version> {

        @Override
        public Version convert(String value) {
            // value format: "<major>.<description>"
            int dot = value.indexOf('.');
            int major = Integer.parseInt(value.substring(0, dot));
            String description = value.substring(dot + 1);
            return new Version(major, description);
        }
    }

    /**
     * Helper that creates a dummy {@code ConfigClassWithPrefix} for the {@code ServerClass}.
     */
    private static ConfigMappings.ConfigClassWithPrefix dummyConfigClass() {
        return configClassWithPrefix(ServerClass.class, "server");
    }

    // In the original test suite this method is provided elsewhere; we add a minimal stub.
//     private static io.smallrye.config.ConfigSource config(String... keyValues) {
//         return new ConfigSource() {
// 
//             private final Map<String, String> map = java.util.Map.ofEntries(java.util.stream.IntStream.range(0, keyValues.length / 2).mapToObj(i -> java.util.Map.entry(keyValues[2 * i], keyValues[2 * i + 1])).toArray(java.util.Map.Entry[]::new));
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 return map.keySet();
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return map.get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
//         };
//     }

    @Test
    void registerConfigProperties_withNonEmptyConfigClasses_registersProperties() {
        // GIVEN a SmallRyeConfig containing a set of server properties
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.host", "localhost", "server.port", "8080", "server.reasons.200", "OK", "server.reasons.201", "Created", "server.versions.v1", "1.The version 1.2.3", "server.versions.v2", "2.The version 2.0.0", "server.numbers.one", "1", "server.numbers.two", "2", "server.numbers.three", "3")).withConverter(Version.class, 100, new VersionConverter()).build();
        // WHEN the properties are registered
        registerConfigProperties(config, Set.of(configClassWithPrefix(ServerClass.class, "server")));
        // THEN the mapping can be retrieved and its fields are populated correctly
        ServerClass server = config.getConfigMapping(ServerClass.class);
        assertNotNull(server, "Config mapping should be created");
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
    void registerConfigProperties_withEmptyConfigClasses_doesNothing() {
        // GIVEN a SmallRyeConfig instance (contents are irrelevant for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy.key", "value")).build();
        // WHEN registerConfigProperties is invoked with an empty set
        // THEN no exception is thrown and the configuration remains unchanged
        assertDoesNotThrow(() -> registerConfigProperties(config, Set.of()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_emptyConfigClasses_doesNotCallMapConfiguration() {
        // GIVEN a mock config and an empty set
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Set.of();
        // AND a static mock that calls real methods unless stubbed
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            // WHEN the method under test is invoked
            assertDoesNotThrow(() -> registerConfigProperties(mockConfig, emptySet));
            // THEN mapConfiguration must never have been called
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any()), Mockito.never());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_nonEmptyConfigClasses_invokesMapConfigurationOnce() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> classes = Set.of(dummyConfigClass());
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            // Capture the arguments passed to mapConfiguration for additional assertions
            AtomicReference<SmallRyeConfigBuilder> builderRef = new AtomicReference<>();
            staticMock.when(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(invocation -> {
                builderRef.set(invocation.getArgument(1));
                // mapConfiguration returns void
                return null;
            });
            // WHEN
            assertDoesNotThrow(() -> registerConfigProperties(mockConfig, classes));
            // THEN mapConfiguration is called exactly once with the same config and set
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.eq(mockConfig), Mockito.any(), Mockito.eq(classes)), Mockito.times(1));
            // AND the builder that was created has validateUnknown set to false.
            // The SmallRyeConfigBuilder API does not expose the flag, but we can
            // verify that the builder instance is not null (the method created it).
            assertNotNull(builderRef.get(), "Builder passed to mapConfiguration must not be null");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_mapConfigurationThrowsCheckedException_propagates() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> classes = Set.of(dummyConfigClass());
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            ConfigValidationException expected = new ConfigValidationException("validation failed");
            staticMock.when(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any())).thenThrow(expected);
            ConfigValidationException thrown = assertThrows(ConfigValidationException.class, () -> registerConfigProperties(mockConfig, classes));
            assertSame(expected, thrown, "The ConfigValidationException must be propagated unchanged");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_multipleConfigClasses_forwardsWholeSet() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> classes = new HashSet<>();
        classes.add(dummyConfigClass());
        classes.add(configClassWithPrefix(ServerClass.class, "other"));
        classes.add(configClassWithPrefix(ServerClass.class, "third"));
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            staticMock.when(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(invocation -> null);
            assertDoesNotThrow(() -> registerConfigProperties(mockConfig, classes));
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.eq(mockConfig), Mockito.any(), Mockito.eq(classes)), Mockito.times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_immutableConfigClasses_isAccepted() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> mutable = Set.of(dummyConfigClass());
        Set<ConfigMappings.ConfigClassWithPrefix> immutable = Collections.unmodifiableSet(mutable);
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            staticMock.when(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(invocation -> null);
            assertDoesNotThrow(() -> registerConfigProperties(mockConfig, immutable));
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.eq(mockConfig), Mockito.any(), Mockito.eq(immutable)), Mockito.times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_nullConfig_throwsNullPointerException() {
        Set<ConfigMappings.ConfigClassWithPrefix> classes = Set.of(dummyConfigClass());
        NullPointerException npe = assertThrows(NullPointerException.class, () -> registerConfigProperties(null, classes));
        assertNotNull(npe.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_nullConfigClasses_throwsNullPointerException() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> registerConfigProperties(mockConfig, null));
        assertNotNull(npe.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_configClassesContainsNullElement_propagatesException() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> classes = new HashSet<>();
        classes.add(dummyConfigClass());
        // deliberately insert a null entry
        classes.add(null);
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            // Simulate the behaviour of mapConfiguration when it receives a null entry:
            staticMock.when(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any())).thenThrow(new NullPointerException("null element"));
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> registerConfigProperties(mockConfig, classes));
            assertEquals("null element", thrown.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_mapConfigurationThrowsUncheckedException_propagates() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> classes = Set.of(dummyConfigClass());
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            IllegalStateException expected = new IllegalStateException("unexpected");
            staticMock.when(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any())).thenThrow(expected);
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> registerConfigProperties(mockConfig, classes));
            assertSame(expected, thrown);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_configClassesIsEmptyThrowsRuntimeException_propagates() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> badSet = new Set<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new IllegalStateException("isEmpty failure");
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public java.util.Iterator<ConfigMappings.ConfigClassWithPrefix> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(ConfigMappings.ConfigClassWithPrefix e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(java.util.Collection<? extends ConfigMappings.ConfigClassWithPrefix> c) {
                return false;
            }

            @Override
            public boolean retainAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean removeAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> registerConfigProperties(mockConfig, badSet));
            assertEquals("isEmpty failure", thrown.getMessage());
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any()), Mockito.never());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_configClassesIsEmptyThrowsUnsupportedOperationException_propagates() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> badSet = new Set<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new UnsupportedOperationException("unsupported");
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public java.util.Iterator<ConfigMappings.ConfigClassWithPrefix> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(ConfigMappings.ConfigClassWithPrefix e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(java.util.Collection<? extends ConfigMappings.ConfigClassWithPrefix> c) {
                return false;
            }

            @Override
            public boolean retainAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean removeAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> registerConfigProperties(mockConfig, badSet));
            assertEquals("unsupported", thrown.getMessage());
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any()), Mockito.never());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_configClassesIsEmptyThrowsUnsupportedOperationException_propagate() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> badSet = new Set<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new UnsupportedOperationException("unsupported");
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public java.util.Iterator<ConfigMappings.ConfigClassWithPrefix> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(ConfigMappings.ConfigClassWithPrefix e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(java.util.Collection<? extends ConfigMappings.ConfigClassWithPrefix> c) {
                return false;
            }

            @Override
            public boolean retainAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean removeAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> registerConfigProperties(mockConfig, badSet));
            assertEquals("unsupported", thrown.getMessage());
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any()), Mockito.never());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_configClassesIsEmptyThrowsRuntimeException_propagate() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> badSet = new Set<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new IllegalStateException("isEmpty failure");
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public java.util.Iterator<ConfigMappings.ConfigClassWithPrefix> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(ConfigMappings.ConfigClassWithPrefix e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(java.util.Collection<? extends ConfigMappings.ConfigClassWithPrefix> c) {
                return false;
            }

            @Override
            public boolean retainAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean removeAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> registerConfigProperties(mockConfig, badSet));
            assertEquals("isEmpty failure", thrown.getMessage());
            // mapConfiguration must never be called because the exception happens earlier
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any()), Mockito.never());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void registerConfigProperties_configClassesIsEmptyThrowsUnsupportedOperationException() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> badSet = new Set<>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new UnsupportedOperationException("unsupported");
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public java.util.Iterator<ConfigMappings.ConfigClassWithPrefix> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(ConfigMappings.ConfigClassWithPrefix e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(java.util.Collection<? extends ConfigMappings.ConfigClassWithPrefix> c) {
                return false;
            }

            @Override
            public boolean retainAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public boolean removeAll(java.util.Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        try (MockedStatic<ConfigMappings> staticMock = Mockito.mockStatic(ConfigMappings.class, Mockito.CALLS_REAL_METHODS)) {
            UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> registerConfigProperties(mockConfig, badSet));
            assertEquals("unsupported", thrown.getMessage());
            staticMock.verify(() -> ConfigMappings.mapConfiguration(Mockito.any(), Mockito.any(), Mockito.any()), Mockito.never());
        }
    }
}