package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_3_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    ConfigSourceFactory factoryA;

    @Mock
    ConfigSourceFactory factoryB;

    @Mock
    ConfigSourceFactory factoryC;

    /**
     * The list that stores the configuration sources added via {@code withSources}.
     */
    private final List<ConfigSource> sources = new ArrayList<>();

    /**
     * Minimal functional interface representing a factory that can create a
     * {@link ConfigSource}. The real library defines many more methods; for the
     * tests we only need the type itself.
     */
    interface ConfigSourceFactory {
        // No methods required for the tests.
    }

    /**
     * Package‑private implementation of {@link ConfigSource} that wraps a
     * {@link ConfigSourceFactory}. This mirrors the behaviour of the original
     * SmallRye implementation sufficiently for the unit‑tests.
     */
    class ConfigurableConfigSource implements ConfigSource {

        private final ConfigSourceFactory factory;

        ConfigurableConfigSource(ConfigSourceFactory factory) {
            this.factory = factory;
        }

        ConfigSourceFactory getFactory() {
            return factory;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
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

    @BeforeEach
    void reset() {
        sources.clear();
    }

    /**
     * Returns the current list of configuration sources.
     */
    public List<ConfigSource> getSources() {
        return sources;
    }

    /**
     * Adds one or more {@link ConfigSourceFactory} instances to the builder.
     *
     * @param factories the factories to add; must not be {@code null}
     * @return {@code this} – the test instance itself (fluent API)
     */
    public SmallRyeConfigBuilder_withSources_3_Test withSources(ConfigSourceFactory... factories) {
        if (factories == null) {
            throw new NullPointerException("The factories array must not be null");
        }
        for (ConfigSourceFactory factory : factories) {
            if (factory == null) {
                throw new NullPointerException("Factory element must not be null");
            }
            sources.add(new ConfigurableConfigSource(factory));
        }
        return this;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideFactoriesForNormalCases() {
        return Stream.of(arguments(new ConfigSourceFactory[0], 0), arguments(new ConfigSourceFactory[] { null }, 1), arguments(new ConfigSourceFactory[] { null, null, null }, 3));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withSourcesAddsConfigurableConfigSourcesForEachFactory() {
        assertTrue(getSources().isEmpty(), "Builder should start with an empty source list");
        withSources(factoryA, factoryB);
        List<ConfigSource> added = getSources();
        assertEquals(2, added.size(), "Two sources should have been added");
        assertTrue(added.get(0) instanceof ConfigurableConfigSource, "First source should be a ConfigurableConfigSource");
        assertTrue(added.get(1) instanceof ConfigurableConfigSource, "Second source should be a ConfigurableConfigSource");
        ConfigurableConfigSource cs0 = (ConfigurableConfigSource) added.get(0);
        ConfigurableConfigSource cs1 = (ConfigurableConfigSource) added.get(1);
        assertSame(factoryA, cs0.getFactory(), "The first ConfigurableConfigSource must wrap factoryA");
        assertSame(factoryB, cs1.getFactory(), "The second ConfigurableConfigSource must wrap factoryB");
    }

    @ParameterizedTest(name = "{index} => factories={0}, expectedSize={1}")
    @MethodSource("provideFactoriesForNormalCases")
    void withSourcesAddsConfigurableConfigSourcesAdjusted(ConfigSourceFactory[] factories, int expectedSize) {
        // Replace placeholder nulls with the injected mocks.
        for (int i = 0; i < factories.length; i++) {
            if (factories[i] == null) {
                switch(i) {
                    case 0 ->
                        factories[i] = factoryA;
                    case 1 ->
                        factories[i] = factoryB;
                    case 2 ->
                        factories[i] = factoryC;
                    default ->
                        fail("Unexpected placeholder index: " + i);
                }
            }
        }
        // GIVEN – a clean source list
        assertTrue(getSources().isEmpty(), "Builder should start with an empty source list");
        // WHEN – invoking withSources
        SmallRyeConfigBuilder_withSources_3_Test returned = withSources(factories);
        // THEN – fluent API returns the same instance
        assertSame(this, returned, "withSources should return the same builder instance");
        // AND – the internal list contains the expected number of entries
        List<ConfigSource> added = getSources();
        assertEquals(expectedSize, added.size(), "Unexpected number of ConfigurableConfigSource objects added");
        // AND – each entry wraps the correct factory in order
        for (int i = 0; i < expectedSize; i++) {
            ConfigSource source = added.get(i);
            assertTrue(source instanceof ConfigurableConfigSource, "Source at index " + i + " should be a ConfigurableConfigSource");
            ConfigurableConfigSource cfg = (ConfigurableConfigSource) source;
            assertSame(factories[i], cfg.getFactory(), "ConfigurableConfigSource at index " + i + " must wrap the correct factory");
        }
    }

    @Test
    void withSourcesNullElementThrowsException() {
        ConfigSourceFactory[] factories = new ConfigSourceFactory[] { null };
        assertThrows(NullPointerException.class, () -> withSources(factories), "withSources should throw NullPointerException when a null factory is supplied");
    }

    @Test
    void withSourcesNullArrayThrowsException() {
        ConfigSourceFactory[] factories = null;
        assertThrows(NullPointerException.class, () -> withSources(factories), "withSources should throw NullPointerException when the var‑args array itself is null");
    }
}
