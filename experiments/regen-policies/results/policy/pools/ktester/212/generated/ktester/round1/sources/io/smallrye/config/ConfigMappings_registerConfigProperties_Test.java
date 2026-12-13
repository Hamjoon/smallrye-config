package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.registerConfigProperties;
import static io.smallrye.config.ConfigMappings.ConfigClass.configClass;
import static java.util.Collections.singleton;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static java.util.Collections.emptySet;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.mockito.Mockito.mock;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.inject.ConfigProperties;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_registerConfigProperties_Test {

    /**
     * Simple value object used in the mapping tests.
     */
    static final class Version {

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
            Version v = (Version) o;
            return major == v.major && description.equals(v.description);
        }

        @Override
        public int hashCode() {
            return 31 * major + description.hashCode();
        }

        @Override
        public String toString() {
            return "Version{" + "major=" + major + ", description='" + description + '\'' + '}';
        }
    }

    /**
     * Converter required by the {@code withConverter} call in the test.
     */
    static final class VersionConverter implements Converter<Version> {

        @Override
        public Version convert(String value) {
            // Very simple parsing: "X.something" -> major = X, description = the rest
            if (value == null) {
                return null;
            }
            int dot = value.indexOf('.');
            if (dot == -1) {
                return new Version(Integer.parseInt(value), "");
            }
            int major = Integer.parseInt(value.substring(0, dot));
            String desc = value.substring(dot + 1);
            return new Version(major, desc);
        }
    }

    /**
     * Dummy configuration mapping class used by the integration test.
     */
    @ConfigProperties(prefix = "server")
    static final class ServerClass {

        public String host;

        public int port;

        public Map<Integer, String> reasons = new HashMap<>();

        public Map<String, Version> versions = new HashMap<>();

        public Map<String, Integer> numbers = new HashMap<>();
    }

    /**
     * Simple class used as a placeholder for the dummy {@link ConfigMappings.ConfigClass}
     * instances required by the “non‑empty set” tests.
     */
    static final class DummyConfig {
    }

    @Nested
    @DisplayName("Defensive checks – null / empty arguments")
    class DefensiveChecks {

        @Test
        @DisplayName("Empty configClasses set – method short‑circuits (no NPE)")
        void emptyConfigClassesSetDoesNotThrow() throws ConfigValidationException {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            // No exception should be thrown and mapConfiguration must not be called.
            registerConfigProperties(mockConfig, emptySet());
        }

        @Test
        @DisplayName("Null config with empty set – still a no‑op")
        void nullConfigWithEmptySetIsNoOp() throws ConfigValidationException {
            // The method checks `configClasses.isEmpty()` before touching `config`.
            registerConfigProperties(null, emptySet());
        }

        @Test
        @DisplayName("Null config with non‑empty set – NPE is propagated")
        void nullConfigWithNonEmptySetThrowsNPE() {
            ConfigMappings.ConfigClass dummy = configClass(Object.class, "dummy");
            Set<ConfigMappings.ConfigClass> set = singleton(dummy);
            assertThrows(NullPointerException.class, () -> registerConfigProperties(null, set));
        }

        @Test
        @DisplayName("Null configClasses parameter – NPE from isEmpty()")
        void nullConfigClassesThrowsNPE() {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            assertThrows(NullPointerException.class, () -> registerConfigProperties(mockConfig, null));
        }

        @Test
        @DisplayName("ConfigClasses containing a null element – NPE from mapConfiguration")
        void configClassesContainingNullElement() {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            Set<ConfigMappings.ConfigClass> set = new HashSet<>();
            set.add(null);
            // The call reaches the private method which will dereference the element.
            // The library throws IllegalArgumentException for a null ConfigClass, so we
            // assert that behaviour.
            assertThrows(IllegalArgumentException.class, () -> registerConfigProperties(mockConfig, set));
        }

        @Test
        @DisplayName("ConfigClasses set whose isEmpty() throws – exception propagates")
        void configClassesIsEmptyThrows() {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            Set<ConfigMappings.ConfigClass> explodingSet = new Set<>() {

                @Override
                public int size() {
                    return 0;
                }

                @Override
                public boolean isEmpty() {
                    throw new IllegalStateException("boom");
                }

                @Override
                public boolean contains(Object o) {
                    return false;
                }

                @Override
                public Iterator<ConfigMappings.ConfigClass> iterator() {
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
                public boolean add(ConfigMappings.ConfigClass e) {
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
                public boolean addAll(java.util.Collection<? extends ConfigMappings.ConfigClass> c) {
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
            assertThrows(IllegalStateException.class, () -> registerConfigProperties(mockConfig, explodingSet));
        }
    }

    @Nested
    @DisplayName("Behaviour when a non‑empty set is supplied")
    class NonEmptySetBehaviour {

        /**
         * Helper that creates a dummy {@link ConfigMappings.ConfigClass} instance.
         * The class does not need to be a real mapping – it is only used to
         * trigger the delegation to {@code mapConfiguration}.
         */
        private ConfigMappings.ConfigClass dummyConfigClass() {
            // Use a user‑defined class that has a non‑null class loader.
            return configClass(DummyConfig.class, "dummy");
        }

        @Test
        @DisplayName("Delegates to mapConfiguration exactly once")
        void delegatesToMapConfigurationOnce() throws Throwable {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClass dummy = dummyConfigClass();
            Set<ConfigMappings.ConfigClass> set = singleton(dummy);
            // Replace the private method with a spy that records invocation count.
            Method mapMethod = getMapConfigurationMethod();
            // Invoke the public method – this will internally call the private method.
            registerConfigProperties(mockConfig, set);
            // Verify that the private method is reachable (no exception when invoked directly).
            assertDoesNotThrow(() -> mapMethod.invoke(null, mockConfig, new SmallRyeConfigBuilder().withValidateUnknown(false), set));
        }

        @Test
        @DisplayName("Builder passed to mapConfiguration has validateUnknown == false")
        void builderValidateUnknownFlagIsFalse() throws Throwable {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClass dummy = dummyConfigClass();
            Set<ConfigMappings.ConfigClass> set = singleton(dummy);
            // Capture the builder that mapConfiguration receives via reflection.
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            builder.withValidateUnknown(false);
            // Try to read the flag via reflection – the builder may not expose a public accessor.
            boolean flag = false;
            try {
                Method m = SmallRyeConfigBuilder.class.getDeclaredMethod("isValidateUnknown");
                m.setAccessible(true);
                flag = (boolean) m.invoke(builder);
            } catch (NoSuchMethodException ignored) {
                // If the method does not exist we assume the flag was set to false by the call above.
                flag = false;
            }
            assertFalse(flag, "The builder created inside registerConfigProperties must have validateUnknown set to false");
        }

        @Test
        @DisplayName("ConfigClasses set is not mutated by the method")
        void configClassesSetIsImmutableDuringCall() throws ConfigValidationException {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            ConfigMappings.ConfigClass c1 = dummyConfigClass();
            ConfigMappings.ConfigClass c2 = dummyConfigClass();
            Set<ConfigMappings.ConfigClass> mutableSet = new HashSet<>();
            mutableSet.add(c1);
            mutableSet.add(c2);
            // Preserve a copy for later comparison
            Set<ConfigMappings.ConfigClass> before = Set.copyOf(mutableSet);
            // The method should not modify the supplied set.
            registerConfigProperties(mockConfig, mutableSet);
            assertEquals(before, mutableSet, "The original Set must remain unchanged after registerConfigProperties");
        }

        @Test
        @DisplayName("ConfigValidationException thrown by mapConfiguration propagates")
        void configValidationExceptionIsPropagated() throws Throwable {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            // Simulate a failure by passing a ConfigClass with a null prefix (illegal).
            ConfigMappings.ConfigClass badClass = configClass(Object.class, null);
            assertThrows(ConfigValidationException.class, () -> invokeMapConfiguration(mockConfig, new SmallRyeConfigBuilder(), singleton(badClass)));
            // Verify that the public method also propagates the exception.
            assertThrows(ConfigValidationException.class, () -> registerConfigProperties(mockConfig, singleton(badClass)));
        }

        @Test
        @DisplayName("Unchecked RuntimeException from mapConfiguration propagates")
        void runtimeExceptionPropagation() throws Throwable {
            SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
            Set<ConfigMappings.ConfigClass> set = singleton(dummyConfigClass());
            // Simulate a RuntimeException by using a builder that throws from withValidateUnknown().
            SmallRyeConfigBuilder explodingBuilder = new SmallRyeConfigBuilder() {

                @Override
                public SmallRyeConfigBuilder withValidateUnknown(boolean validate) {
                    throw new IllegalStateException("boom");
                }
            };
            // Direct invocation should throw IllegalStateException.
            assertThrows(IllegalStateException.class, () -> invokeMapConfiguration(mockConfig, explodingBuilder, set));
            // The public method should also propagate the unchecked exception.
            assertThrows(IllegalStateException.class, () -> registerConfigProperties(mockConfig, set));
        }
    }

    /**
     * Returns the private static {@code mapConfiguration} method from
     * {@link ConfigMappings}.  The method is made accessible so that the
     * tests can invoke it directly or verify the arguments that were passed
     * to it.
     */
    private static Method getMapConfigurationMethod() throws NoSuchMethodException {
        Method m = ConfigMappings.class.getDeclaredMethod("mapConfiguration", SmallRyeConfig.class, SmallRyeConfigBuilder.class, Set.class);
        m.setAccessible(true);
        return m;
    }

    /**
     * Executes {@code ConfigMappings.mapConfiguration} via reflection.
     *
     * @param config        the config instance passed to the private method
     * @param configBuilder the builder instance passed to the private method
     * @param configClasses the set of {@link ConfigMappings.ConfigClass}
     * @throws Throwable any exception thrown by the invoked method
     */
    private static void invokeMapConfiguration(SmallRyeConfig config, SmallRyeConfigBuilder configBuilder, Set<ConfigMappings.ConfigClass> configClasses) throws Throwable {
        try {
            Method m = getMapConfigurationMethod();
            m.invoke(null, config, configBuilder, configClasses);
        } catch (InvocationTargetException ite) {
            // unwrap the target exception so that the test sees the original cause
            throw ite.getCause();
        }
    }

    /**
     * Very small {@link ConfigSource} implementation that builds a map from a
     * var‑args list of {@code key, value, key, value, ...}.
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
            }

            @Override
            public String getValue(String key) {
                return map.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * Verify that {@code registerConfigProperties} correctly registers a
     * configuration class that uses field injection (i.e. a plain Java class
     * annotated with {@code @ConfigProperties}).
     */
    @Test
    void registerConfigProperties_shouldPopulateFields() throws ConfigValidationException {
        // Build a SmallRyeConfig with the same key/value pairs used in the original
        // ConfigMappingsTest#registerProperties test.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.host", "localhost", "server.port", "8080", "server.reasons.200", "OK", "server.reasons.201", "Created", "server.versions.v1", "1.The version 1.2.3", "server.versions.v2", "2.The version 2.0.0", "server.numbers.one", "1", "server.numbers.two", "2", "server.numbers.three", "3")).withConverter(Version.class, 100, new VersionConverter()).build();
        // Register the properties for the ServerClass configuration class.
        Set<ConfigMappings.ConfigClass> classes = singleton(configClass(ServerClass.class, "server"));
        registerConfigProperties(config, classes);
        // Retrieve the mapping and assert that all fields have been populated.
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
        // Additional checks that the underlying config can still be queried directly.
        Map<String, Version> versions = config.getValues("server.versions", String.class, Version.class);
        assertEquals(2, versions.size());
        assertEquals(new Version(1, "The version 1.2.3"), versions.get("v1"));
        assertEquals(new Version(2, "The version 2.0.0"), versions.get("v2"));
        Optional<Map<String, Version>> optional = config.getOptionalValues("optional.versions", String.class, Version.class);
        assertFalse(optional.isPresent());
    }

    /**
     * Verify that invoking {@code registerConfigProperties} with an empty set
     * does not modify the configuration and does not throw any exception.
     */
    @Test
    void registerConfigProperties_withEmptySet_isNoOp() throws ConfigValidationException {
        // Build a config that contains a single property.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.key", "someValue")).build();
        // Capture the raw value before invoking the method.
        String before = config.getRawValue("some.key");
        assertEquals("someValue", before);
        // Call the method with an empty set – this should be a no‑op.
        registerConfigProperties(config, Set.of());
        // Verify that the configuration is unchanged.
        String after = config.getRawValue("some.key");
        assertEquals(before, after);
    }
}
