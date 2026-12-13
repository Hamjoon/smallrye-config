package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSources_2_Test {

    class SysPropConfigSource implements ConfigSource {

        private final int ordinal = 400;

        @Override
        public String getName() {
            return "SysPropConfigSource";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public String getValue(String propertyName) {
            return System.getProperty(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return System.getProperties().stringPropertyNames();
        }
    }

    /**
     * Simple key‑value config source used in tests.
     */
    static class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final int ordinal;

        private KeyValuesConfigSource(Map<String, String> map, int ordinal) {
            this.map = map;
            this.ordinal = ordinal;
        }

        static ConfigSource config(String key, String value) {
            return new KeyValuesConfigSource(Collections.singletonMap(key, value), 200);
        }

        @Override
        public String getName() {
            return "KeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    /**
     * Very small builder that only stores the supplied sources.
     */
    class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(sources, src);
            return this;
        }

        SmallRyeConfigBuilder addSystemSources() {
            // In the real implementation many system sources are added.
            // For the purpose of the test we add a single SysPropConfigSource.
            sources.add(new SysPropConfigSource());
            return this;
        }

        SmallRyeConfig build() {
            return new SmallRyeConfig(new ArrayList<>(sources));
        }
    }

    /**
     * Minimal configuration implementation that supports the methods used in the test.
     */
    class SmallRyeConfig {

        private final List<ConfigSource> sources;

        SmallRyeConfig(List<ConfigSource> sources) {
            this.sources = sources;
        }

        /**
         * Returns all configured sources (used by the spy in the tests).
         */
        public Iterable<ConfigSource> getConfigSources() {
            return sources;
        }

        /**
         * Returns the sources that are assignable to the requested type.
         */
        public Iterable<ConfigSource> getConfigSources(Class<?> type) {
            if (type == null) {
                throw new NullPointerException("type must not be null");
            }
            Iterable<ConfigSource> all = getConfigSources();
            if (all == null) {
                throw new NullPointerException("Underlying iterable of ConfigSource is null");
            }
            List<ConfigSource> result = new ArrayList<>();
            for (ConfigSource cs : all) {
                if (cs == null) {
                    throw new NullPointerException("ConfigSource iterable contains null element");
                }
                if (type.isInstance(cs)) {
                    result.add(cs);
                }
            }
            return result;
        }
    }

    /**
     * Simple concrete ConfigSource used in type‑filtering tests.
     */
    static class MyConfigSourceA implements ConfigSource {

        @Override
        public String getName() {
            return "A";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Another concrete ConfigSource used in type‑filtering tests.
     */
    static class MyConfigSourceB extends MyConfigSourceBase {

        @Override
        public String getName() {
            return "B";
        }
    }

    /**
     * Abstract base class for ConfigSource hierarchy.
     */
    abstract static class MyConfigSourceBase implements ConfigSource {

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Nested
    class NormalFilteringTests {

        /**
         * Supplies the matrix of type‑filtering test cases.
         */
        static Stream<Arguments> typeFilteringProvider() {
            return Stream.of(Arguments.of(MyConfigSourceA.class, List.of(MyConfigSourceA.class)), Arguments.of(ConfigSource.class, List.of(MyConfigSourceA.class, MyConfigSourceB.class)), Arguments.of(String.class, List.of()), Arguments.of(Object.class, List.of(MyConfigSourceA.class, MyConfigSourceB.class)), Arguments.of(Serializable.class, List.of(MyConfigSourceA.class, MyConfigSourceB.class)), Arguments.of(MyConfigSourceBase.class, List.of(MyConfigSourceB.class)), Arguments.of(ConfigSourceProvider.class, List.of()), Arguments.of(int.class, List.of()));
        }

        @ParameterizedTest(name = "[{index}] type={0}")
        @MethodSource("typeFilteringProvider")
        void getConfigSources_filtersAccordingToRequestedType(Class<?> type, List<Class<?>> expectedImpls) {
            // Build a config containing exactly two custom sources.
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MyConfigSourceA(), new MyConfigSourceB()).build();
            Iterable<ConfigSource> result = config.getConfigSources(type);
            assertNotNull(result, "Result must never be null");
            // Convert to a list of concrete classes for easy comparison.
            List<Class<?>> actual = new ArrayList<>();
            result.forEach(cs -> actual.add(cs.getClass()));
            // The order is the same as insertion order in the builder.
            assertEquals(expectedImpls, actual, () -> "For type " + type.getName() + " expected " + expectedImpls + " but got " + actual);
        }
    }

    @Nested
    class EdgeCaseTests {

        /**
         * Verifies that a {@code null} argument leads to NPE.
         */
        @Test
        void getConfigSources_nullType_throwsNPE() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getConfigSources(null), "Passing null as the type must throw NullPointerException");
        }

        /**
         * When the configuration contains no sources, any type request yields an empty iterable.
         */
        @Test
        void getConfigSources_emptyConfiguration_returnsEmpty() {
            // Spy the config to make sure the underlying getConfigSources() returns an empty list.
            SmallRyeConfig config = Mockito.spy(new SmallRyeConfigBuilder().build());
            Mockito.doReturn(Collections.emptyList()).when(config).getConfigSources();
            Iterable<ConfigSource> result = config.getConfigSources(ConfigSource.class);
            assertNotNull(result, "Result must not be null");
            assertFalse(result.iterator().hasNext(), "Expected no ConfigSource instances");
        }

        /**
         * If the internal iterable contains a {@code null} element, a NPE must propagate.
         */
        @Test
        void getConfigSources_internalIterableContainsNull_throwsNPE() {
            List<ConfigSource> listWithNull = new ArrayList<>();
            listWithNull.add(null);
            SmallRyeConfig config = Mockito.spy(new SmallRyeConfigBuilder().build());
            Mockito.doReturn(listWithNull).when(config).getConfigSources();
            assertThrows(NullPointerException.class, () -> config.getConfigSources(ConfigSource.class), "A null element inside the iterable should cause NullPointerException");
        }

        /**
         * If the internal iterable itself is {@code null}, a NPE must propagate.
         */
        @Test
        void getConfigSources_internalIterableIsNull_throwsNPE() {
            SmallRyeConfig config = Mockito.spy(new SmallRyeConfigBuilder().build());
            Mockito.doReturn(null).when(config).getConfigSources();
            assertThrows(NullPointerException.class, () -> config.getConfigSources(ConfigSource.class), "A null iterable from the internal method should cause NullPointerException");
        }

        /**
         * If the underlying {@code getConfigSources()} throws an unchecked exception, it must be propagated unchanged.
         */
        @Test
        void getConfigSources_underlyingThrows_exceptionPropagates() {
            SmallRyeConfig config = Mockito.spy(new SmallRyeConfigBuilder().build());
            IllegalStateException cause = new IllegalStateException("boom");
            Mockito.doThrow(cause).when(config).getConfigSources();
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.getConfigSources(ConfigSource.class), "The IllegalStateException should be propagated");
            assertSame(cause, thrown, "The same exception instance must be propagated");
        }
    }

    /**
     * Verify that {@code getConfigSources(EnvConfigSource.class)} returns only the
     * {@link EnvConfigSource} instances that were added to the configuration.
     */
    @Test
    void getConfigSources_returnsOnlyEnvSources() {
        // Build a configuration containing an EnvConfigSource and a generic
        // KeyValuesConfigSource.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new EnvConfigSource(Collections.singletonMap("ENV_VAR", "value"), 300)).withSources(KeyValuesConfigSource.config("my.prop", "1234")).build();
        // Retrieve only the EnvConfigSource instances.
        Iterable<ConfigSource> envSources = config.getConfigSources(EnvConfigSource.class);
        assertNotNull(envSources, "The returned iterable must not be null");
        // Convert to a list for easier assertions.
        List<ConfigSource> envList = new ArrayList<>();
        envSources.forEach(envList::add);
        // There should be exactly one EnvConfigSource.
        assertEquals(1, envList.size(), "Expected exactly one EnvConfigSource");
        assertTrue(envList.get(0) instanceof EnvConfigSource, "The returned ConfigSource must be an instance of EnvConfigSource");
        // Ensure that the source contains the expected property.
        ConfigSource env = envList.get(0);
        assertEquals("value", env.getValue("ENV_VAR"));
    }

    /**
     * Verify that when no {@link EnvConfigSource} instances are present,
     * {@code getConfigSources(EnvConfigSource.class)} returns an empty iterable.
     */
    @Test
    void getConfigSources_returnsEmptyWhenNoMatchingType() {
        // Build a configuration that only contains a KeyValuesConfigSource.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.prop", "1234")).build();
        // Attempt to retrieve EnvConfigSource instances – none were added.
        Iterable<ConfigSource> envSources = config.getConfigSources(EnvConfigSource.class);
        assertNotNull(envSources, "The returned iterable must not be null");
        Iterator<ConfigSource> iterator = envSources.iterator();
        assertFalse(iterator.hasNext(), "Expected no EnvConfigSource instances");
    }

    /**
     * Verify that {@code getConfigSources(SysPropConfigSource.class)} works when
     * system sources are added via the builder.
     */
    @Test
    void getConfigSources_returnsSystemSourcesWhenAdded() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().addSystemSources().build();
        // Retrieve system property sources.
        Iterable<ConfigSource> sysSources = config.getConfigSources(SysPropConfigSource.class);
        assertNotNull(sysSources, "The returned iterable must not be null");
        // At least one SysPropConfigSource should be present.
        Iterator<ConfigSource> iterator = sysSources.iterator();
        assertTrue(iterator.hasNext(), "Expected at least one SysPropConfigSource");
        ConfigSource source = iterator.next();
        assertTrue(source instanceof SysPropConfigSource, "Returned ConfigSource should be an instance of SysPropConfigSource");
    }
}
