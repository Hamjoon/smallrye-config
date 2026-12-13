package io.smallrye.config;

import static java.util.stream.Collectors.toSet;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.mockito.Mockito;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;

class SmallRyeConfig_getLatestPropertyNames_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a SmallRyeConfig instance with a few explicit properties,
         * including indexed ones. The builder automatically creates the
         * interceptor chain that the {@code getLatestPropertyNames()} method
         * relies on.
         */
        config = new SmallRyeConfigBuilder().withSources(config("my.prop", "value"), config("list[0]", "a"), config("list[1]", "b")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required
        config = null;
    }

    /**
     * Converts an {@link Iterable} of names to a {@link Set} for easier assertions.
     */
//     private Set<String> toSet(Iterable<String> iterable) {
//         return StreamSupport.stream(iterable.spliterator(), false).collect(toSet());
//     }

    /**
     * Retrieves the {@code PropertyNames} instance from a {@code SmallRyeConfig}
     * via reflection.
     */
    private Object getPropertyNamesInstance(SmallRyeConfig cfg) throws Exception {
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object configSources = csField.get(cfg);
        Method getPropNames = configSources.getClass().getDeclaredMethod("getPropertyNames");
        getPropNames.setAccessible(true);
        return getPropNames.invoke(configSources);
    }

    /**
     * Replaces the {@code interceptorChain} field inside a {@code PropertyNames}
     * instance with a mock that provides a custom iterator.
     */
    private void setInterceptorChain(Object propertyNames, Object mockedChain) throws Exception {
        Field chainField = propertyNames.getClass().getDeclaredField("interceptorChain");
        chainField.setAccessible(true);
        chainField.set(propertyNames, mockedChain);
    }

    /**
     * Helper that creates a simple {@link ConfigSource} containing a single
     * property.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            private final Map<String, String> props = Collections.singletonMap(key, value);

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-" + key;
            }

            @Override
            public int getOrdinal() {
                // a high enough ordinal to be considered
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };
    }

    /**
     * Converts an {@link Iterable} of names to a {@link Set} for easier
     * assertions.
     */
//     private Set<String> iterableToSet(Iterable<String> iterable) {
//         return StreamSupport.stream(iterable.spliterator(), false).collect(toSet());
//     }

//     @Test
//     void testGetLatestPropertyNames_containsDefinedKeysAndExcludesOrdinal() {
//         Iterable<String> namesIterable = config.getLatestPropertyNames();
//         // Convert the Iterable to a Set for easy assertions
//         Set<String> names = StreamSupport.stream(namesIterable.spliterator(), false).collect(toSet());
//         // Expected property names
//         assertTrue(names.contains("my.prop"), "Should contain simple property name");
//         assertTrue(names.contains("list[0]"), "Should contain indexed property name list[0]");
//         assertTrue(names.contains("list[1]"), "Should contain indexed property name list[1]");
//         // The special CONFIG_ORDINAL key must never be exposed
//         assertFalse(names.contains(ConfigSource.CONFIG_ORDINAL), "CONFIG_ORDINAL must be filtered out");
//     }

    /**
     * Helper that extracts the {@code indexed} map from the private
     * {@code PropertyNames} instance inside {@code SmallRyeConfig}.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Map<Integer, String>> getIndexedMap(SmallRyeConfig cfg) throws Exception {
        // Access the private field {@code configSources}
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object configSources = csField.get(cfg);
        // Call the package‑private method {@code getPropertyNames()}
        Method getPropNames = configSources.getClass().getDeclaredMethod("getPropertyNames");
        getPropNames.setAccessible(true);
        Object propertyNames = getPropNames.invoke(configSources);
        // Call the {@code indexed()} method (public inside the inner class)
        Method indexedMethod = propertyNames.getClass().getDeclaredMethod("indexed");
        indexedMethod.setAccessible(true);
        return (Map<String, Map<Integer, String>>) indexedMethod.invoke(propertyNames);
    }

    @Test
    void testEmptyPropertyNames() throws Exception {
        // no sources
        config = new SmallRyeConfigBuilder().withSources(new ConfigSource[0]).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertTrue(names.isEmpty(), "Expected no property names");
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty(), "Indexed map should be empty");
    }

    @Test
    void testSimpleProperties() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("app.name", "demo"), config("app.version", "1.0")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("app.name", "app.version"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty(), "No indexed entries expected");
    }

    @Test
    void testSingleIndexedProperty() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("servers[0]", "localhost")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("servers[0]"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(Map.of("servers", Map.of(0, "servers[0]")), indexed);
    }

    @Test
    void testIndexedPropertyFollowedByDot() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("datasource[1].url", "jdbc:h2")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("datasource[1].url"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(Map.of("datasource", Map.of(1, "datasource[1].url")), indexed);
    }

    @Test
    void testNonNumericIndexIgnored() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("list[abc]", "value")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("list[abc]"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty(), "Non‑numeric index must not be stored");
    }

    @Test
    void testMultipleIndexesInSingleProperty() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("list[2].item[0]", "x")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("list[2].item[0]"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        Map<String, Map<Integer, String>> expected = new HashMap<>();
        expected.put("list", Map.of(2, "list[2].item[0]"));
        expected.put("list[2].item", Map.of(0, "list[2].item[0]"));
        assertEquals(expected, indexed);
    }

    @Test
    void testIndexAtEndFollowedByNonDotIgnored() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("feature[3]X", "on")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("feature[3]X"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty(), "Index not followed by dot must be ignored");
    }

    @Test
    void testRemovalOfConfigOrdinal() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config(ConfigSource.CONFIG_ORDINAL, "123"), config("custom.prop", "c"), config("another.prop", "a")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("custom.prop", "another.prop"), names);
        assertFalse(names.contains(ConfigSource.CONFIG_ORDINAL), "CONFIG_ORDINAL must be filtered out");
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void testDuplicatePropertyNamesSetUniqueness() throws Exception {
        // Two sources both exposing the same property name.
        config = new SmallRyeConfigBuilder().withSources(config("app.name", "demo1"), config("app.name", "demo2"), config("app.version", "1.0")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("app.name", "app.version"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertTrue(indexed.isEmpty());
    }

    @Test
    void testDuplicateIndexEntryEarlierRetained() throws Exception {
        // First entry ends at the index, second is a dotted variant.
        config = new SmallRyeConfigBuilder().withSources(config("servers[0]", "a"), config("servers[0].url", "http")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("servers[0]", "servers[0].url"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        // The first occurrence ends at the index, therefore it is kept.
        assertEquals(Map.of("servers", Map.of(0, "servers[0]")), indexed);
    }

    @Test
    void testMixedNumericAndNonNumericIndexes() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("list[2].item[abc]", "x")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("list[2].item[abc]"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        assertEquals(Map.of("list", Map.of(2, "list[2].item[abc]")), indexed);
    }

    @Test
    void testNestedBracketsWithoutDot() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("matrix[0][1]", "v")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("matrix[0][1]"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        // First index not followed by dot → ignored, second index stored with parent "matrix[0]"
        assertEquals(Map.of("matrix[0]", Map.of(1, "matrix[0][1]")), indexed);
    }

    @Test
    void testLaterPropertyOverridesEarlierForSameParentIndex() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(config("config[5].list[2]", "first"), config("config[5].list[2].value", "second")).build();
        Set<String> names = iterableToSet(config.getLatestPropertyNames());
        assertEquals(Set.of("config[5].list[2]", "config[5].list[2].value"), names);
        Map<String, Map<Integer, String>> indexed = getIndexedMap(config);
        Map<String, Map<Integer, String>> expected = new HashMap<>();
        // The later entry ends with the index for parent "config", therefore it replaces the earlier.
        expected.put("config", Map.of(5, "config[5].list[2].value"));
        // For parent "config[5].list" the first occurrence ends at the index, so it stays.
        expected.put("config[5].list", Map.of(2, "config[5].list[2]"));
        assertEquals(expected, indexed);
    }

    @Test
    void testUnmatchedBracketThrowsException() throws Exception {
        // Build a normal config to obtain a real PropertyNames instance
        config = new SmallRyeConfigBuilder().withSources(new ConfigSource[0]).build();
        Object propertyNames = getPropertyNamesInstance(config);
        // Mock the interceptor chain to return a name with an opening '[' but no closing ']'
        Object mockedChain = Mockito.mock(Class.forName("io.smallrye.config.ConfigSourceInterceptorContext"));
        Mockito.when(((ConfigSourceInterceptorContext) mockedChain).iterateNames()).thenReturn(Collections.singletonList("bad[").iterator());
        setInterceptorChain(propertyNames, mockedChain);
        // Invoke the private latest() method and expect StringIndexOutOfBoundsException
        Method latest = propertyNames.getClass().getDeclaredMethod("latest");
        latest.setAccessible(true);
        assertThrows(StringIndexOutOfBoundsException.class, () -> latest.invoke(propertyNames));
    }

    @Test
    void testNullPropertyNameThrowsException() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(new ConfigSource[0]).build();
        Object propertyNames = getPropertyNamesInstance(config);
        Object mockedChain = Mockito.mock(Class.forName("io.smallrye.config.ConfigSourceInterceptorContext"));
        Mockito.when(((ConfigSourceInterceptorContext) mockedChain).iterateNames()).thenReturn(Collections.<String>singletonList(null).iterator());
        setInterceptorChain(propertyNames, mockedChain);
        Method latest = propertyNames.getClass().getDeclaredMethod("latest");
        latest.setAccessible(true);
        assertThrows(NullPointerException.class, () -> latest.invoke(propertyNames));
    }

    @Test
    void testNumericIndexOverflowThrowsException() throws Exception {
        config = new SmallRyeConfigBuilder().withSources(new ConfigSource[0]).build();
        Object propertyNames = getPropertyNamesInstance(config);
        Object mockedChain = Mockito.mock(Class.forName("io.smallrye.config.ConfigSourceInterceptorContext"));
        Mockito.when(((ConfigSourceInterceptorContext) mockedChain).iterateNames()).thenReturn(Collections.singletonList("biglist[2147483648]").iterator());
        setInterceptorChain(propertyNames, mockedChain);
        Method latest = propertyNames.getClass().getDeclaredMethod("latest");
        latest.setAccessible(true);
        assertThrows(NumberFormatException.class, () -> latest.invoke(propertyNames));
    }
}