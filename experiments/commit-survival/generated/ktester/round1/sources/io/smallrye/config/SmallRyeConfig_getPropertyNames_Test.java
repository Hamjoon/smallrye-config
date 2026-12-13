package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Iterator;
import org.junit.jupiter.api.Nested;
import java.util.List;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getPropertyNames_Test {

    // instance under test
    private SmallRyeConfig config;

    // the private ConfigSources object
    private Object configSources;

    // mock for the interceptor chain
    private ConfigSourceInterceptorContext interceptorChainMock;

    // spy for the private PropertyNames class
    private Object propertyNamesSpy;

    /**
     * Minimal {@link ConfigSource} backed by a {@link Map}.
     */
    private static final class MapBackedConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final String name;

        private final int ordinal;

        MapBackedConfigSource(Map<String, String> map, String name, int ordinal) {
            this.map = new HashMap<>(map);
            this.name = name;
            this.ordinal = ordinal;
        }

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
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        /**
         * The {@link ConfigSource} interface in the version used by this project
         * declares {@code getPropertyNames()} as an abstract method returning a {@code Set<String>}.
         * For the purpose of the tests we simply return the set of keys contained in the
         * backing map.
         */
        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(map.keySet());
        }
    }

    /**
     * Helper to create a {@link ConfigSource} from an even number of key/value strings.
     */
    private static final class KeyValuesConfigSource {

        static ConfigSource config(String... keyValues) {
            if (keyValues.length % 2 != 0) {
                throw new IllegalArgumentException("Key/value arguments must be in pairs");
            }
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < keyValues.length; i += 2) {
                map.put(keyValues[i], keyValues[i + 1]);
            }
            return new MapBackedConfigSource(map, "kv-source", 100);
        }
    }

    /**
     * Builds a minimal {@link SmallRyeConfig} (with an empty source) and then
     * injects a mocked {@code ConfigSourceInterceptorContext} and a spy on the
     * private {@code PropertyNames} implementation.
     */
    @BeforeEach
    void initConfig() throws Exception {
        // a completely empty source – we will control everything via mocks
        ConfigSource emptySource = new MapBackedConfigSource(Collections.emptyMap(), "empty", 100);
        config = new SmallRyeConfigBuilder().withSources(emptySource).addDefaultInterceptors().build();
        // -----------------------------------------------------------------
        // 1️⃣  Obtain the private ConfigSources instance via reflection
        // -----------------------------------------------------------------
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        // type is SmallRyeConfig.ConfigSources (private)
        configSources = csField.get(config);
        // -----------------------------------------------------------------
        // 2️⃣  Replace the interceptor chain with a Mockito mock
        // -----------------------------------------------------------------
        Field icField = configSources.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        interceptorChainMock = mock(ConfigSourceInterceptorContext.class);
        icField.set(configSources, interceptorChainMock);
        // -----------------------------------------------------------------
        // 3️⃣  Obtain the original PropertyNames instance and wrap it in a spy
        // -----------------------------------------------------------------
        Field pnField = configSources.getClass().getDeclaredField("propertyNames");
        pnField.setAccessible(true);
        Object originalPropertyNames = pnField.get(configSources);
        propertyNamesSpy = spy(originalPropertyNames);
        pnField.set(configSources, propertyNamesSpy);
    }

    /**
     * Helper that converts an {@link Iterable} to a {@link Set}.
     */
    private static Set<String> toSet(Iterable<String> iterable) {
        return StreamSupport.stream(iterable.spliterator(), false).collect(Collectors.toSet());
    }

    @Test
    void getPropertyNamesReturnsAllKeysFromSources() {
        // Build a config with a deterministic source containing three distinct keys
        ConfigSource source = KeyValuesConfigSource.config("first", "1", "second", "2", "third.nested", "3");
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(source).addDefaultInterceptors().build();
        Set<String> names = toSet(cfg.getPropertyNames());
        assertEquals(Set.of("first", "second", "third.nested"), names, "The property names should match exactly the keys supplied by the source");
    }

    @Test
    void getPropertyNamesIsEmptyWhenNoPropertiesProvided() {
        // An empty source – no keys at all
        ConfigSource emptySource = new MapBackedConfigSource(Collections.emptyMap(), "empty", 100);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(emptySource).addDefaultInterceptors().build();
        Set<String> names = toSet(cfg.getPropertyNames());
        assertTrue(names.isEmpty(), "When the configuration contains no properties the iterable should be empty");
    }

    @Test
    void getPropertyNamesIsConsistentAcrossMultipleCalls() {
        ConfigSource source = KeyValuesConfigSource.config("alpha", "A", "beta", "B");
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(source).addDefaultInterceptors().build();
        // First call – populates the internal cache
        Set<String> first = toSet(cfg.getPropertyNames());
        // Second call – should return the same (cached) set without recomputation errors
        Set<String> second = toSet(cfg.getPropertyNames());
        assertEquals(first, second, "Subsequent calls to getPropertyNames() must return the same set of names");
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣ Initial fetch – cache is empty, latest = true
     * --------------------------------------------------------------------- */
    @Test
    void initialFetchUsesInterceptorChain() {
        // iterator that yields two property names
        Iterator<String> iterator = List.of("prop.one", "prop.two").iterator();
        when(interceptorChainMock.iterateNames()).thenReturn(iterator);
        Set<String> names = toSet(config.getPropertyNames());
        assertEquals(Set.of("prop.one", "prop.two"), names, "First call should collect names from the interceptor chain");
        // verify that get(true) was indeed invoked (i.e. iterateNames called once)
        verify(interceptorChainMock, times(1)).iterateNames();
    }

    /* --------------------------------------------------------------------- *
     * 2️⃣ Cached reuse – after first call the internal set is populated
     * --------------------------------------------------------------------- */
    @Test
    void cachedNamesAreReusedWithoutCallingInterceptorAgain() {
        // first call returns two names
        when(interceptorChainMock.iterateNames()).thenReturn(List.of("cached.one", "cached.two").iterator());
        Set<String> first = toSet(config.getPropertyNames());
        assertEquals(Set.of("cached.one", "cached.two"), first);
        // second call – interceptor should NOT be consulted again
        Set<String> second = toSet(config.getPropertyNames());
        assertEquals(first, second, "Cached set must be returned unchanged");
        // exactly one interaction with the interceptor chain
        verify(interceptorChainMock, times(1)).iterateNames();
    }

    /* --------------------------------------------------------------------- *
     * 3️⃣ Empty iterator from interceptor chain
     * --------------------------------------------------------------------- */
    @Test
    void emptyIteratorResultsInEmptySet() {
        when(interceptorChainMock.iterateNames()).thenReturn(Collections.emptyIterator());
        Set<String> names = toSet(config.getPropertyNames());
        assertTrue(names.isEmpty(), "Empty iterator should yield an empty set");
    }

    /* --------------------------------------------------------------------- *
     * 4️⃣ Result must be unmodifiable
     * --------------------------------------------------------------------- */
    @Test
    void returnedIterableIsUnmodifiable() {
        when(interceptorChainMock.iterateNames()).thenReturn(List.of("a", "b").iterator());
        Iterable<String> iterable = config.getPropertyNames();
        assertTrue(iterable instanceof Set, "Implementation returns a Set");
        Set<String> resultSet = (Set<String>) iterable;
        assertThrows(UnsupportedOperationException.class, () -> resultSet.add("c"), "Adding to the returned set must throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------------- *
     * 5️⃣ Force refresh via getLatestPropertyNames()
     * --------------------------------------------------------------------- */
    @Test
    void latestPropertyNamesForcesRefresh() {
        // first call – returns first set
        when(interceptorChainMock.iterateNames()).thenReturn(List.of("first.one", "first.two").iterator());
        Set<String> first = toSet(config.getPropertyNames());
        assertEquals(Set.of("first.one", "first.two"), first);
        // change iterator to return a different set for the refresh
        when(interceptorChainMock.iterateNames()).thenReturn(List.of("second.one", "second.two").iterator());
        Set<String> refreshed = toSet(config.getLatestPropertyNames());
        assertEquals(Set.of("second.one", "second.two"), refreshed, "getLatestPropertyNames should replace the cached set");
        // subsequent normal call must return the refreshed set without another iteration
        Set<String> afterRefresh = toSet(config.getPropertyNames());
        assertEquals(refreshed, afterRefresh);
        // once for first, once for refresh
        verify(interceptorChainMock, times(2)).iterateNames();
    }

    /* --------------------------------------------------------------------- *
     * 6️⃣ Duplicate names are deduplicated by the internal HashSet
     * --------------------------------------------------------------------- */
    @Test
    void duplicateNamesAreDeduplicated() {
        Iterator<String> dupIter = List.of("dup.prop", "dup.prop", "unique.prop").iterator();
        when(interceptorChainMock.iterateNames()).thenReturn(dupIter);
        Set<String> names = toSet(config.getPropertyNames());
        assertEquals(Set.of("dup.prop", "unique.prop"), names, "Duplicate entries must be collapsed to a unique set");
    }

    /* --------------------------------------------------------------------- *
     * 7️⃣ Null iterator from interceptor chain → NPE
     * --------------------------------------------------------------------- */
    @Test
    void nullIteratorThrowsNullPointerException() {
        when(interceptorChainMock.iterateNames()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> config.getPropertyNames(), "A null iterator should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     * 8️⃣ Empty cache refreshed with latest flag (still empty)
     * --------------------------------------------------------------------- */
    @Test
    void emptyCacheRefreshViaLatestReturnsEmptySet() {
        when(interceptorChainMock.iterateNames()).thenReturn(Collections.emptyIterator());
        Set<String> refreshed = toSet(config.getLatestPropertyNames());
        assertTrue(refreshed.isEmpty(), "Refreshing an already empty cache must still return an empty set");
    }

    /* --------------------------------------------------------------------- *
     * 9️⃣ Interceptor throws ConfigException
     * --------------------------------------------------------------------- */
    @Test
    void interceptorThrowsConfigExceptionPropagates() {
        when(interceptorChainMock.iterateNames()).thenThrow(new ConfigException("boom"));
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getPropertyNames(), "ConfigException must propagate out of getPropertyNames");
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣0️⃣ Interceptor throws generic RuntimeException
     * --------------------------------------------------------------------- */
    @Test
    void interceptorThrowsRuntimeExceptionPropagates() {
        when(interceptorChainMock.iterateNames()).thenThrow(new RuntimeException("runtime boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getPropertyNames(), "RuntimeException must propagate out of getPropertyNames");
        assertEquals("runtime boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣1️⃣ ConfigSources returns null PropertyNames → NPE
     * --------------------------------------------------------------------- */
    @Test
    void nullPropertyNamesFromConfigSourcesThrowsNPE() throws Exception {
        // Directly set the private 'propertyNames' field to null to simulate the situation
        Field pnField = configSources.getClass().getDeclaredField("propertyNames");
        pnField.setAccessible(true);
        pnField.set(configSources, null);
        assertThrows(NullPointerException.class, () -> config.getPropertyNames(), "Null PropertyNames should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣2️⃣ Iterator remove operation unsupported
     * --------------------------------------------------------------------- */
    @Test
    void iteratorRemoveIsUnsupported() {
        when(interceptorChainMock.iterateNames()).thenReturn(List.of("x", "y").iterator());
        Iterable<String> iterable = config.getPropertyNames();
        Iterator<String> it = iterable.iterator();
        assertTrue(it.hasNext());
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }
}