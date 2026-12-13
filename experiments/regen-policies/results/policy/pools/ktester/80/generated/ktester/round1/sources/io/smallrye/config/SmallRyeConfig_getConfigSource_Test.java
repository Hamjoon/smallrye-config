package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSource_Test {

    /**
     * Test implementation of {@link SmallRyeConfig} that allows us to inject
     * a custom {@code Iterable<ConfigSource>} for the purpose of the tests.
     */
    private static class TestConfig extends SmallRyeConfig {

        private final Iterable<ConfigSource> sources;

        TestConfig(Iterable<ConfigSource> sources) {
            // SmallRyeConfig does not have a no‑arg constructor; it expects a
            // SmallRyeConfigBuilder.  We can safely pass an empty builder because
            // we override {@code getConfigSources()} anyway.
            super(new SmallRyeConfigBuilder());
            this.sources = sources;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources() {
            return sources;
        }
    }

    /**
     * Simple {@link ConfigSource} used in place of the missing {@code KeyValuesConfigSource}.
     */
    private static ConfigSource keyValuesConfigSource(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public String getName() {
                return "KeyValuesConfigSource";
            }

            @Override
            public int getOrdinal() {
                // The ordinal is not important for these tests; any positive value works.
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Required by the ConfigSource contract.
                return getProperties().keySet();
            }
        };
    }

    @Test
    void shouldReturnOptionalWithExistingConfigSource() {
        // given a SmallRyeConfig containing a single KeyValuesConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(keyValuesConfigSource("my.prop", "value")).build();
        // when we ask for the config source by its exact name
        Optional<ConfigSource> maybeSource = config.getConfigSource("KeyValuesConfigSource");
        // then the optional is present and the source name matches
        assertTrue(maybeSource.isPresent(), "ConfigSource should be present");
        ConfigSource source = maybeSource.get();
        assertEquals("KeyValuesConfigSource", source.getName(), "Returned ConfigSource should have the expected name");
    }

    @Test
    void shouldReturnEmptyOptionalWhenConfigSourceDoesNotExist() {
        // given a SmallRyeConfig with a known source
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(keyValuesConfigSource("my.prop", "value")).build();
        // when we request a non‑existent source name
        Optional<ConfigSource> maybeSource = config.getConfigSource("NonExistingSource");
        // then the result is empty
        assertTrue(maybeSource.isEmpty(), "ConfigSource should not be found");
    }

    @Test
    void shouldReturnEmptyOptionalWhenNameIsNull() {
        // given a SmallRyeConfig with at least one source
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(keyValuesConfigSource("my.prop", "value")).build();
        // when we call getConfigSource with null
        Optional<ConfigSource> maybeSource = config.getConfigSource(null);
        // then the method safely returns an empty Optional (no NPE)
        assertTrue(maybeSource.isEmpty(), "ConfigSource should be empty for null name");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldIgnoreConfigSourceWithNullName() {
        ConfigSource nullNameSource = mock(ConfigSource.class);
        when(nullNameSource.getName()).thenReturn(null);
        SmallRyeConfig config = new TestConfig(List.of(nullNameSource));
        Optional<ConfigSource> maybeSource = config.getConfigSource("any-name");
        assertTrue(maybeSource.isEmpty(), "ConfigSource with null name must be ignored");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldReturnFirstMatchingConfigSourceWhenDuplicatesExist() {
        ConfigSource first = mock(ConfigSource.class);
        ConfigSource second = mock(ConfigSource.class);
        when(first.getName()).thenReturn("duplicate");
        when(second.getName()).thenReturn("duplicate");
        SmallRyeConfig config = new TestConfig(List.of(first, second));
        Optional<ConfigSource> maybeSource = config.getConfigSource("duplicate");
        assertTrue(maybeSource.isPresent(), "Optional should contain a ConfigSource");
        assertSame(first, maybeSource.get(), "The first matching ConfigSource should be returned");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldReturnEmptyOptionalWhenConfigSourcesIsEmpty() {
        SmallRyeConfig config = new TestConfig(Collections.emptyList());
        Optional<ConfigSource> maybeSource = config.getConfigSource("any");
        assertTrue(maybeSource.isEmpty(), "Empty iterable must yield empty Optional");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenConfigSourcesIterableIsNull() {
        // getConfigSources() will return null
        SmallRyeConfig config = new TestConfig(null);
        assertThrows(NullPointerException.class, () -> config.getConfigSource("any"), "Iterating over a null iterable should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenIterableContainsNullElement() {
        // List with a null element
        SmallRyeConfig config = new TestConfig(Arrays.asList((ConfigSource) null));
        assertThrows(NullPointerException.class, () -> config.getConfigSource("any"), "Calling getName() on a null ConfigSource should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateExceptionFromConfigSourceGetName() {
        ConfigSource badSource = mock(ConfigSource.class);
        when(badSource.getName()).thenThrow(new RuntimeException("boom"));
        SmallRyeConfig config = new TestConfig(List.of(badSource));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.getConfigSource("trigger"), "Exception from getName() should propagate");
        assertEquals("boom", thrown.getMessage(), "Exception message should be preserved");
    }
}
