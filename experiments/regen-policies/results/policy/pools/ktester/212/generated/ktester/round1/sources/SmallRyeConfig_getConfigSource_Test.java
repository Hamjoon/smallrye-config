package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

class SmallRyeConfig_getConfigSource_Test {

    private SmallRyeConfig config;

    // the source we add in the builder
    private ConfigSource testSource;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a SmallRyeConfig with a single KeyValuesConfigSource.
         * The helper {@code config(String,String)} below creates a ConfigSource
         * that contains the supplied property. Its name is deterministic (the
         * class name), so we can retrieve it later via getName().
         */
        testSource = config("dummy.prop", "dummyValue");
        config = new SmallRyeConfigBuilder().withSources(testSource).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the config instance will be garbage‑collected.
        config = null;
        testSource = null;
    }

    /* --------------------------------------------------------------------- */
    private SmallRyeConfig createConfigWithSources(ConfigSource... sources) {
        return new SmallRyeConfigBuilder().withSources(sources).build();
    }

    /**
     * Creates a simple {@link ConfigSource} that contains a single key/value pair.
     *
     * @param key   the property name
     * @param value the property value
     * @return a ConfigSource exposing that single entry
     */
    private ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                // deterministic name – useful for look‑ups in the tests
                return SmallRyeConfig_getConfigSource_Test.class.getName() + "-testSource";
            }

            @Override
            public int getOrdinal() {
                // default ordinal
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(map.keySet());
            }
        };
    }

    @Test
    void getConfigSource_found() {
        // The name of the source added in setupBeforeEach()
        String sourceName = testSource.getName();
        Optional<ConfigSource> result = config.getConfigSource(sourceName);
        assertTrue(result.isPresent(), "ConfigSource should be present for existing name");
        assertEquals(testSource, result.get(), "Returned ConfigSource should be the one added to the builder");
    }

    @Test
    void getConfigSource_notFound() {
        Optional<ConfigSource> result = config.getConfigSource("non‑existent‑source");
        assertTrue(result.isEmpty(), "ConfigSource should be empty when name does not match any source");
    }

    @Test
    void getConfigSource_exactMatch() {
        ConfigSource src = Mockito.mock(ConfigSource.class);
        Mockito.when(src.getName()).thenReturn("app.config");
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource("app.config");
        assertTrue(result.isPresent());
        assertEquals(src, result.get());
    }

    @Test
    void getConfigSource_noMatch() {
        ConfigSource src = Mockito.mock(ConfigSource.class);
        Mockito.when(src.getName()).thenReturn("some.other");
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource("missing.config");
        assertTrue(result.isEmpty());
    }

    @Test
    void getConfigSource_skipNullName_thenMatch() {
        ConfigSource nullName = Mockito.mock(ConfigSource.class);
        Mockito.when(nullName.getName()).thenReturn(null);
        ConfigSource second = Mockito.mock(ConfigSource.class);
        Mockito.when(second.getName()).thenReturn("second.config");
        SmallRyeConfig cfg = createConfigWithSources(nullName, second);
        Optional<ConfigSource> result = cfg.getConfigSource("second.config");
        assertTrue(result.isPresent());
        assertEquals(second, result.get());
    }

    @Test
    void getConfigSource_emptyIterable() {
        // no sources at all
        SmallRyeConfig cfg = createConfigWithSources();
        Optional<ConfigSource> result = cfg.getConfigSource("any");
        assertTrue(result.isEmpty());
    }

    @Test
    void getConfigSource_firstMatchStopsScanning() {
        ConfigSource first = Mockito.mock(ConfigSource.class);
        Mockito.when(first.getName()).thenReturn("first.config");
        ConfigSource second = Mockito.mock(ConfigSource.class);
        // same name, later in list
        Mockito.when(second.getName()).thenReturn("first.config");
        SmallRyeConfig cfg = createConfigWithSources(first, second);
        Optional<ConfigSource> result = cfg.getConfigSource("first.config");
        assertTrue(result.isPresent());
        assertEquals(first, result.get(), "Should return the first matching ConfigSource");
    }

    @Test
    void getConfigSource_nullParameter_nonNullSourceNames() {
        ConfigSource src = Mockito.mock(ConfigSource.class);
        Mockito.when(src.getName()).thenReturn("some.name");
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource(null);
        assertTrue(result.isEmpty(), "Null parameter must never match a non‑null source name");
    }

    @Test
    void getConfigSource_nullParameter_allSourceNamesNull() {
        ConfigSource src = Mockito.mock(ConfigSource.class);
        Mockito.when(src.getName()).thenReturn(null);
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource(null);
        assertTrue(result.isEmpty(), "Null parameter must not match a source whose name is also null");
    }

    @Test
    void getConfigSource_duplicateNames_returnsFirst() {
        ConfigSource first = Mockito.mock(ConfigSource.class);
        ConfigSource second = Mockito.mock(ConfigSource.class);
        Mockito.when(first.getName()).thenReturn("duplicate.config");
        Mockito.when(second.getName()).thenReturn("duplicate.config");
        SmallRyeConfig cfg = createConfigWithSources(first, second);
        Optional<ConfigSource> result = cfg.getConfigSource("duplicate.config");
        assertTrue(result.isPresent());
        assertEquals(first, result.get(), "Should return the first occurrence when names are duplicated");
    }

    @Test
    void getConfigSource_caseSensitiveMismatch() {
        ConfigSource src = Mockito.mock(ConfigSource.class);
        // all lower‑case
        Mockito.when(src.getName()).thenReturn("casesensitive");
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource("CaseSensitive");
        assertTrue(result.isEmpty(), "Lookup is case‑sensitive; different case must not match");
    }

    @Test
    void getConfigSource_emptyStringName() {
        ConfigSource src = Mockito.mock(ConfigSource.class);
        Mockito.when(src.getName()).thenReturn("");
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource("");
        assertTrue(result.isPresent());
        assertEquals(src, result.get());
    }

    @Test
    void getConfigSource_whitespaceName() {
        String spaced = "   spaced   ";
        ConfigSource src = Mockito.mock(ConfigSource.class);
        Mockito.when(src.getName()).thenReturn(spaced);
        SmallRyeConfig cfg = createConfigWithSources(src);
        Optional<ConfigSource> result = cfg.getConfigSource(spaced);
        assertTrue(result.isPresent());
        assertEquals(src, result.get());
    }

    @Test
    void getConfigSource_allNamesNull() {
        ConfigSource a = Mockito.mock(ConfigSource.class);
        ConfigSource b = Mockito.mock(ConfigSource.class);
        Mockito.when(a.getName()).thenReturn(null);
        Mockito.when(b.getName()).thenReturn(null);
        SmallRyeConfig cfg = createConfigWithSources(a, b);
        Optional<ConfigSource> result = cfg.getConfigSource("any.config");
        assertTrue(result.isEmpty(), "When every ConfigSource name is null, lookup must return empty");
    }

    @Test
    void getConfigSource_getConfigSourcesReturnsNull_throwsNPE() {
        // Build a regular config and then spy it to return null from getConfigSources()
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doReturn(null).when(spy).getConfigSources();
        assertThrows(NullPointerException.class, () -> spy.getConfigSource("any"), "If getConfigSources() returns null the method should throw NPE");
    }

    @Test
    void getConfigSource_nullElementInIterable_throwsNPE() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(real);
        // Iterable containing a null element
        List<ConfigSource> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        Mockito.doReturn(listWithNull).when(spy).getConfigSources();
        assertThrows(NullPointerException.class, () -> spy.getConfigSource("any"), "Iterating over a null ConfigSource element must cause NPE");
    }

    @Test
    void getConfigSource_nameMethodThrowsException_propagates() {
        ConfigSource bad = Mockito.mock(ConfigSource.class);
        Mockito.when(bad.getName()).thenThrow(new IllegalStateException("boom"));
        SmallRyeConfig cfg = createConfigWithSources(bad);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getConfigSource("any"), "Exception from ConfigSource#getName() must propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }
}