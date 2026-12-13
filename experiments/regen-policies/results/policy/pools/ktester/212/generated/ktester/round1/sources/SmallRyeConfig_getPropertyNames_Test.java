package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.*;
import io.smallrye.config.common.MapBackedConfigSource;
import java.util.Map.Entry;

class SmallRyeConfig_getPropertyNames_Test {

    /**
     * Simple concrete {@link ConfigSource} that delegates to a {@link Map}.
     */
    private static final class SimpleMapConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> map;

        private final int ordinal;

        SimpleMapConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = name;
            this.map = new HashMap<>(map);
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
         * {@inheritDoc}
         * <p>
         * The MicroProfile {@code ConfigSource} contract requires a method that returns all
         * property names known to the source.  For this simple map‑backed implementation we
         * simply return the key set of the underlying map.
         * </p>
         */
        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    /**
     * Helper that creates a {@link SmallRyeConfig} whose {@code interceptorChain}
     *  is replaced by a mock returning the supplied {@code iterator}.
     */
    private SmallRyeConfig createConfigWithIterator(Iterator<String> iterator) throws Exception {
        // Build a minimal config – the builder will create the internal ConfigSources.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Obtain the private ConfigSources field.
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        // instance of SmallRyeConfig.ConfigSources (private)
        Object cs = csField.get(config);
        // Replace the interceptorChain with a Mockito mock.
        Field icField = cs.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.iterateNames()).thenReturn(iterator);
        icField.set(cs, mockChain);
        // Ensure the internal PropertyNames cache is empty so that the first call
        // triggers {@code latest()}.
        Method getPropertyNamesMethod = cs.getClass().getDeclaredMethod("getPropertyNames");
        getPropertyNamesMethod.setAccessible(true);
        // instance of ConfigSources.PropertyNames (private)
        Object pn = getPropertyNamesMethod.invoke(cs);
        Field namesField = pn.getClass().getDeclaredField("names");
        namesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> namesSet = (Set<String>) namesField.get(pn);
        namesSet.clear();
        return config;
    }

    /**
     * Clears the internal {@code names} set of a {@link PropertyNames} instance.
     */
    private void clearNamesCache(SmallRyeConfig config) throws Exception {
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object cs = csField.get(config);
        Method getPropertyNamesMethod = cs.getClass().getDeclaredMethod("getPropertyNames");
        getPropertyNamesMethod.setAccessible(true);
        Object pn = getPropertyNamesMethod.invoke(cs);
        Field namesField = pn.getClass().getDeclaredField("names");
        namesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<?> set = (Set<?>) namesField.get(pn);
        set.clear();
    }

    /**
     * Retrieves the internal indexed map via reflection.
     */
    private Map<String, Map<Integer, String>> getIndexedMap(SmallRyeConfig config) throws Exception {
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object cs = csField.get(config);
        Method getPropertyNamesMethod = cs.getClass().getDeclaredMethod("getPropertyNames");
        getPropertyNamesMethod.setAccessible(true);
        Object pn = getPropertyNamesMethod.invoke(cs);
        Method indexedMethod = pn.getClass().getDeclaredMethod("indexed");
        indexedMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Map<Integer, String>> result = (Map<String, Map<Integer, String>>) indexedMethod.invoke(pn);
        return result;
    }

    // Helper method to create a simple ConfigSource for indexed tests
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new SimpleMapConfigSource("test", map, 100);
    }

    @Test
    void getPropertyNamesShouldReturnAllNamesExceptConfigOrdinal() {
        // A source that contains a regular property and the special CONFIG_ORDINAL property
        Map<String, String> map = new HashMap<>();
        map.put("my.prop", "value");
        // should be filtered out
        map.put(ConfigSource.CONFIG_ORDINAL, "100");
        ConfigSource source = new SimpleMapConfigSource("test-source", map, 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // Collect the names returned by the public API
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertTrue(names.contains("my.prop"), "Property 'my.prop' must be present");
        assertFalse(names.contains(ConfigSource.CONFIG_ORDINAL), "The special property name '" + ConfigSource.CONFIG_ORDINAL + "' must be filtered out");
    }

    @Test
    void getPropertyNamesShouldPopulateIndexedStructure() {
        // Indexed properties: list[0], list[1], list[2]
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list[0]", "a"), config("list[1]", "b"), config("list[2]", "c")).build();
        // Ensure the names are reported
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertTrue(names.containsAll(Arrays.asList("list[0]", "list[1]", "list[2]")));
        // The indexed helper methods rely on the internal indexed map that is filled
        // when getPropertyNames() is called. Verify the indexes are discovered.
        List<Integer> indexes = config.getIndexedPropertiesIndexes("list");
        assertNotNull(indexes, "Indexes list must not be null");
        assertEquals(3, indexes.size(), "There should be three indexes for 'list'");
        assertTrue(indexes.containsAll(Arrays.asList(0, 1, 2)), "Indexes should contain 0, 1 and 2");
    }

    @Test
    void initialPopulationOfPropertyNames_emptyCache() throws Exception {
        // iterator returns three distinct names
        Iterator<String> it = Arrays.asList("app.name", "app.servers[0]", "app.servers[1].host").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        // first call – should populate the cache
        Set<String> result = new HashSet<>();
        config.getPropertyNames().forEach(result::add);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList("app.name", "app.servers[0]", "app.servers[1].host")));
        // verify indexed map after the call
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(1, indexed.size());
        Map<Integer, String> inner = indexed.get("app.servers");
        assertNotNull(inner);
        assertEquals("app.servers[0]", inner.get(0));
        assertEquals("app.servers[1].host", inner.get(1));
    }

    @Test
    void nonNumericBracketHandling() throws Exception {
        Iterator<String> it = Collections.singletonList("service[abc].url").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("service[abc].url"), names);
        // indexed map must be empty because the bracket content is not numeric
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void numericIndexNotAtEndAndNotFollowedByDot() throws Exception {
        Iterator<String> it = Collections.singletonList("db[2]config").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("db[2]config"), names);
        // No entry should be recorded in the indexed map
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void removalOfConfigOrdinal() throws Exception {
        Iterator<String> it = Arrays.asList(ConfigSource.CONFIG_ORDINAL, "my.prop").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("my.prop"), names);
        assertFalse(names.contains(ConfigSource.CONFIG_ORDINAL));
    }

    @Test
    void indexedMapUpdateExistingShorterValueReplacedByLongerOne() throws Exception {
        // First iteration – only the short name
        Iterator<String> first = Collections.singletonList("list[0]").iterator();
        SmallRyeConfig config = createConfigWithIterator(first);
        // Populate cache with the first name
        Set<String> firstNames = new HashSet<>();
        config.getPropertyNames().forEach(firstNames::add);
        assertTrue(firstNames.contains("list[0]"));
        // Clear the cached names set via reflection to force recompute
        clearNamesCache(config);
        // Second iteration – longer name with same index
        Iterator<String> second = Collections.singletonList("list[0].sub").iterator();
        // Replace the interceptorChain mock with a new one returning the second iterator
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object cs = csField.get(config);
        Field icField = cs.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.iterateNames()).thenReturn(second);
        icField.set(cs, mockChain);
        // Second call – should update the indexed map
        Set<String> secondNames = new HashSet<>();
        config.getPropertyNames().forEach(secondNames::add);
        assertTrue(secondNames.contains("list[0].sub"));
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(1, indexed.size());
        Map<Integer, String> inner = indexed.get("list");
        assertNotNull(inner);
        assertEquals("list[0].sub", inner.get(0));
    }

    @Test
    void cacheBehaviourSubsequentGetDoesNotRecompute() throws Exception {
        // First iterator – normal name
        Iterator<String> first = Collections.singletonList("cached.prop").iterator();
        SmallRyeConfig config = createConfigWithIterator(first);
        // First call – populates cache
        Set<String> firstResult = new HashSet<>();
        config.getPropertyNames().forEach(firstResult::add);
        assertEquals(Collections.singleton("cached.prop"), firstResult);
        // Replace iterator with one that throws if accessed
        Iterator<String> exploding = mock(Iterator.class);
        when(exploding.hasNext()).thenThrow(new IllegalStateException("Should not be called"));
        // swap the mock chain
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object cs = csField.get(config);
        Field icField = cs.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.iterateNames()).thenReturn(exploding);
        icField.set(cs, mockChain);
        // Second call – must return cached result without touching iterator
        Set<String> secondResult = new HashSet<>();
        config.getPropertyNames().forEach(secondResult::add);
        assertEquals(Collections.singleton("cached.prop"), secondResult);
    }

    @Test
    void multipleNumericIndexesInSingleProperty() throws Exception {
        Iterator<String> it = Collections.singletonList("servers[0].ports[1]").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("servers[0].ports[1]"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(2, indexed.size());
        Map<Integer, String> servers = indexed.get("servers");
        assertNotNull(servers);
        assertEquals("servers[0].ports[1]", servers.get(0));
        Map<Integer, String> ports = indexed.get("servers[0].ports");
        assertNotNull(ports);
        assertEquals("servers[0].ports[1]", ports.get(1));
    }

    @Test
    void duplicatePropertyNames() throws Exception {
        Iterator<String> it = Arrays.asList("dup.prop", "dup.prop").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("dup.prop"), names);
        // indexed map must stay empty
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void emptyIteratorYieldsEmptyPropertySet() throws Exception {
        Iterator<String> it = Collections.emptyIterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertTrue(names.isEmpty());
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void onlyConfigOrdinalPresent() throws Exception {
        Iterator<String> it = Collections.singletonList(ConfigSource.CONFIG_ORDINAL).iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertTrue(names.isEmpty());
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void unmodifiableResultSet() throws Exception {
        Iterator<String> it = Collections.singletonList("some.prop").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Iterable<String> iterable = config.getPropertyNames();
        // The returned iterable is a view of an unmodifiable set – attempts to modify should fail
        assertThrows(UnsupportedOperationException.class, () -> {
            ((Collection<String>) iterable).add("new.prop");
        });
    }

    @Test
    void indexWithTrailingDotIgnored() throws Exception {
        Iterator<String> it = Collections.singletonList("prop[0].").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("prop[0]."), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void nestedIndexedMapVerification() throws Exception {
        Iterator<String> it = Collections.singletonList("list[0].sub[1].value").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertEquals(Collections.singleton("list[0].sub[1].value"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(2, indexed.size());
        Map<Integer, String> list = indexed.get("list");
        assertNotNull(list);
        assertEquals("list[0].sub[1].value", list.get(0));
        Map<Integer, String> sub = indexed.get("list[0].sub");
        assertNotNull(sub);
        assertEquals("list[0].sub[1].value", sub.get(1));
    }

    @Test
    void nullIteratorFromInterceptorChain() throws Exception {
        // Mock chain returns null iterator
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.iterateNames()).thenReturn(null);
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // inject the mock chain
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object cs = csField.get(config);
        Field icField = cs.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        icField.set(cs, mockChain);
        // clear cache to force latest()
        clearNamesCache(config);
        assertThrows(NullPointerException.class, () -> config.getPropertyNames().forEach(name -> {
        }));
    }

    @Test
    void nullPropertyNameElementInIterator() throws Exception {
        // Iterator yields a valid name then a null element
        Iterator<String> it = Arrays.asList("valid.name", null).iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        // The method will attempt to process the null element and throw NPE
        assertThrows(NullPointerException.class, () -> config.getPropertyNames().forEach(name -> {
        }));
    }

    @Test
    void missingClosingBracketInPropertyName() throws Exception {
        Iterator<String> it = Collections.singletonList("incomplete[1").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        // The code will call name.indexOf(']', i) which returns -1 and later
        // cause StringIndexOutOfBoundsException
        assertThrows(StringIndexOutOfBoundsException.class, () -> config.getPropertyNames().forEach(name -> {
        }));
    }

    @Test
    void emptyBracketsCauseNumberFormatException() throws Exception {
        Iterator<String> it = Collections.singletonList("list[]").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        // Integer.valueOf("") will throw NumberFormatException
        assertThrows(NumberFormatException.class, () -> config.getPropertyNames().forEach(name -> {
        }));
    }

    @Test
    void negativeIndexEndLeadsToIndexOutOfBoundsException() throws Exception {
        Iterator<String> it = Collections.singletonList("bad[2").iterator();
        SmallRyeConfig config = createConfigWithIterator(it);
        // name.indexOf(']', i) returns -1; subsequent charAt(-1) throws IOBE
        assertThrows(IndexOutOfBoundsException.class, () -> config.getPropertyNames().forEach(name -> {
        }));
    }
}
