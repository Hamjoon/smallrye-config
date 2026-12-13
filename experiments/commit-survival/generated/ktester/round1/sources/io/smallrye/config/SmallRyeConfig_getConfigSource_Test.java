package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSource_Test {

    private SmallRyeConfig config;

    /**
     * Simple {@link ConfigSource} that returns values from a supplied map.
     * The source name matches the one that the original test expected
     * ("KeyValuesConfigSource").
     */
//     private static class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final String name;

        private final int ordinal;

        SimpleMapConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = name;
            this.map = map;
            this.ordinal = ordinal;
        }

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
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        /**
         * Required by {@link ConfigSource}. Returns the set of property names
         * present in the underlying map.
         */
//         @Override
//         public Iterable<String> getPropertyNames() {
//             return map.keySet();
//         }
    }

    /**
     * Create a fresh {@link SmallRyeConfig} instance before each test.
     * The configuration contains a single {@link KeyValuesConfigSource}
     * which is named {@code KeyValuesConfigSource} (the default name used by
     * {@link KeyValuesConfigSource}).
     */
    @BeforeEach
    void setupBeforeEach() {
        // a dummy property – the actual value is irrelevant for this test
        ConfigSource source = new SimpleMapConfigSource("KeyValuesConfigSource", Map.of("my.prop", "1234"), 100);
        config = new SmallRyeConfigBuilder().withSources(source).build();
    }

    /**
     * Clean up after each test. The config instance is cleared to help the
     * garbage collector and to avoid accidental reuse.
     */
    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    @Test
    void getExistingConfigSource_returnsOptionalWithSource() {
        // The default name of the source created by SimpleMapConfigSource is "KeyValuesConfigSource"
        Optional<ConfigSource> maybeSource = config.getConfigSource("KeyValuesConfigSource");
        assertTrue(maybeSource.isPresent(), "Config source should be present");
        ConfigSource source = maybeSource.get();
        assertEquals("KeyValuesConfigSource", source.getName(), "Returned config source should have the expected name");
        // Verify that the source can retrieve the property we defined
        assertEquals("1234", source.getValue("my.prop"));
    }

    @Test
    void getNonExistingConfigSource_returnsEmptyOptional() {
        Optional<ConfigSource> maybeSource = config.getConfigSource("NonExistingSource");
        assertFalse(maybeSource.isPresent(), "Config source should not be present for an unknown name");
    }

    @Test
    void getConfigSource_nullName_returnsEmptyOptional() {
        // Passing null should safely return an empty Optional rather than throwing NPE
        Optional<ConfigSource> maybeSource = config.getConfigSource(null);
        assertFalse(maybeSource.isPresent(), "Config source should be empty when name is null");
    }

    @Test
    void matchingConfigSource_isFound() {
        // Arrange: a single ConfigSource whose name matches the search term
        ConfigSource source = mock(ConfigSource.class);
        when(source.getName()).thenReturn("my-config");
        when(source.getOrdinal()).thenReturn(100);
        when(source.getProperties()).thenReturn(Collections.emptyMap());
        when(source.getValue(anyString())).thenReturn(null);
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(source));
        // Act
        Optional<ConfigSource> result = spy.getConfigSource("my-config");
        // Assert
        assertTrue(result.isPresent(), "Expected a matching ConfigSource");
        assertEquals(source, result.get(), "Returned ConfigSource should be the one we supplied");
    }

    @Test
    void nullConfigSourceName_isSkipped() {
        // Arrange: first source returns null for getName(), second has a different name
        ConfigSource nullNameSource = mock(ConfigSource.class);
        when(nullNameSource.getName()).thenReturn(null);
        ConfigSource otherSource = mock(ConfigSource.class);
        when(otherSource.getName()).thenReturn("other");
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(nullNameSource, otherSource));
        // Act
        Optional<ConfigSource> result = spy.getConfigSource("any-name");
        // Assert
        assertFalse(result.isPresent(), "No source matches the supplied name, even though one has a null name");
    }

    @Test
    void noMatchingConfigSource_returnsEmpty() {
        ConfigSource a = mock(ConfigSource.class);
        when(a.getName()).thenReturn("a");
        ConfigSource b = mock(ConfigSource.class);
        when(b.getName()).thenReturn("b");
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(a, b));
        Optional<ConfigSource> result = spy.getConfigSource("missing");
        assertFalse(result.isPresent(), "Expected empty Optional when no source matches");
    }

    @Test
    void multipleConfigSourcesWithSameName_returnsFirst() {
        ConfigSource first = mock(ConfigSource.class);
        when(first.getName()).thenReturn("duplicate");
        ConfigSource second = mock(ConfigSource.class);
        when(second.getName()).thenReturn("duplicate");
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(first, second));
        Optional<ConfigSource> result = spy.getConfigSource("duplicate");
        assertTrue(result.isPresent(), "Expected a ConfigSource");
        assertEquals(first, result.get(), "The first matching source should be returned");
    }

    @Test
    void emptyConfigSourcesIterable_returnsEmpty() {
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(Collections.emptyList());
        Optional<ConfigSource> result = spy.getConfigSource("any-name");
        assertFalse(result.isPresent(), "Empty iterable should lead to empty Optional");
    }

    @Test
    void nullNameParameter_returnsEmpty() {
        // The method guards against a null name argument – it should simply return empty
        Optional<ConfigSource> result = config.getConfigSource(null);
        assertFalse(result.isPresent(), "Null name argument must yield empty Optional");
    }

    @Test
    void emptyStringNameMatch_returnsSource() {
        ConfigSource emptyName = mock(ConfigSource.class);
        when(emptyName.getName()).thenReturn("");
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(emptyName));
        Optional<ConfigSource> result = spy.getConfigSource("");
        assertTrue(result.isPresent(), "Empty string name should match the source with empty name");
        assertEquals(emptyName, result.get());
    }

    @Test
    void caseSensitivityCheck_noMatchWhenCaseDiffers() {
        ConfigSource lower = mock(ConfigSource.class);
        when(lower.getName()).thenReturn("my-config");
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(lower));
        Optional<ConfigSource> result = spy.getConfigSource("My-Config");
        assertFalse(result.isPresent(), "Search should be case‑sensitive");
    }

    @Test
    void nullConfigSourceNameFollowedByMatchingSource_returnsMatching() {
        ConfigSource nullName = mock(ConfigSource.class);
        when(nullName.getName()).thenReturn(null);
        ConfigSource target = mock(ConfigSource.class);
        when(target.getName()).thenReturn("target");
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(nullName, target));
        Optional<ConfigSource> result = spy.getConfigSource("target");
        assertTrue(result.isPresent(), "Should find the second source after skipping null name");
        assertEquals(target, result.get());
    }

    @Test
    void nullConfigSourcesIterable_throwsNullPointerException() {
        SmallRyeConfig spy = spy(config);
        // Stub getConfigSources() to return null
        when(spy.getConfigSources()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> spy.getConfigSource("any"), "When getConfigSources() returns null a NPE should be thrown");
    }

    @Test
    void nullConfigSourceElement_throwsNullPointerException() {
        // Iterable contains a null element
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of((ConfigSource) null));
        assertThrows(NullPointerException.class, () -> spy.getConfigSource("any"), "Iterating over a null element must cause NPE");
    }

    @Test
    void configSourceNameThrowsException_propagates() {
        ConfigSource bad = mock(ConfigSource.class);
        when(bad.getName()).thenThrow(new IllegalStateException("boom"));
        SmallRyeConfig spy = spy(config);
        when(spy.getConfigSources()).thenReturn(List.of(bad));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.getConfigSource("target"), "Exception from getName() must propagate");
        assertEquals("boom", ex.getMessage());
    }
}