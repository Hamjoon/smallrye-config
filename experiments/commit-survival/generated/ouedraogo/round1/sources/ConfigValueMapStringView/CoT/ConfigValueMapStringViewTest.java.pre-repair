package io.smallrye.config;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigValueMapStringViewTest {

    // --------------------------------------------------------------------
    // 1. Public methods extracted from ConfigValueMapStringView
    // --------------------------------------------------------------------
    // public ConfigValueMapStringView(final Map<String, String> delegate,
    //                                 final String configSourceName,
    //                                 final int configSourceOrdinal)
    // public int size()
    // public boolean isEmpty()
    // public boolean containsKey(final Object key)
    // public boolean containsValue(final Object value)
    // public ConfigValue get(final Object key)
    // public Set<String> keySet()
    // public Set<Map.Entry<String, ConfigValue>> entrySet()
    // public Collection<ConfigValue> values()

    // --------------------------------------------------------------------
    // Helper to create a ConfigValueMapStringView instance
    // --------------------------------------------------------------------
    private ConfigValueMapStringView createView(Map<String, String> map,
                                                String sourceName,
                                                int sourceOrdinal) {
        return new ConfigValueMapStringView(map, sourceName, sourceOrdinal);
    }

    // --------------------------------------------------------------------
    // 2. Basic functionality tests
    // --------------------------------------------------------------------
    @Test
    public void testSizeAndIsEmpty_OnEmptyMap() {
        ConfigValueMapStringView view = createView(Collections.emptyMap(),
                "testSource", 100);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty_OnNonEmptyMap() {
        Map<String, String> data = new HashMap<>();
        data.put("key1", "value1");
        data.put("key2", "value2");
        ConfigValueMapStringView view = createView(data, "src", 200);
        assertEquals(2, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void testContainsKey() {
        Map<String, String> data = new HashMap<>();
        data.put("alpha", "a");
        ConfigValueMapStringView view = createView(data, "src", 1);
        assertTrue(view.containsKey("alpha"));
        assertFalse(view.containsKey("beta"));
    }

    @Test
    public void testContainsValue_WithMatchingConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", "v1");
        ConfigValueMapStringView view = createView(data, "src", 10);
        ConfigValue cv = ConfigValue.builder()
                .withName("any")
                .withValue("v1")
                .withRawValue("v1")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .build();
        assertTrue(view.containsValue(cv));
    }

    @Test
    public void testContainsValue_WithNonMatchingConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", "v1");
        ConfigValueMapStringView view = createView(data, "src", 10);
        ConfigValue cv = ConfigValue.builder()
                .withName("any")
                .withValue("different")
                .withRawValue("different")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .build();
        assertFalse(view.containsValue(cv));
    }

    @Test
    public void testContainsValue_WithNullConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", null); // explicit null value
        ConfigValueMapStringView view = createView(data, "src", 5);
        assertTrue(view.containsValue(null));
    }

    @Test
    public void testContainsValue_WithConfigValueHavingNullInnerValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", null);
        ConfigValueMapStringView view = createView(data, "src", 5);
        ConfigValue cv = ConfigValue.builder()
                .withName("k1")
                .withValue(null) // value is null
                .withRawValue(null)
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(5)
                .build();
        assertTrue(view.containsValue(cv));
    }

    @Test
    public void testGet_ExistingKey() {
        Map<String, String> data = new HashMap<>();
        data.put("myKey", "myVal");
        ConfigValueMapStringView view = createView(data, "mySource", 42);
        ConfigValue cv = view.get("myKey");
        assertNotNull(cv);
        assertEquals("myKey", cv.getName());
        assertEquals("myVal", cv.getValue());
        assertEquals("myVal", cv.getRawValue());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(42, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testGet_NonExistingKeyReturnsNull() {
        ConfigValueMapStringView view = createView(Collections.emptyMap(),
                "src", 1);
        assertNull(view.get("missing"));
    }

    @Test
    public void testKeySet() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("a", "1");
        data.put("b", "2");
        ConfigValueMapStringView view = createView(data, "src", 1);
        Set<String> keys = view.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b")), keys);
    }

    @Test
    public void testEntrySet_IteratesAllEntriesIncludingNullValues() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("x", "10");
        data.put("y", null);
        ConfigValueMapStringView view = createView(data, "src", 99);

        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        assertEquals(2, entries.size());

        // Convert to a map for easier assertions
        Map<String, ConfigValue> map = new HashMap<>();
        for (Map.Entry<String, ConfigValue> e : entries) {
            map.put(e.getKey(), e.getValue());
        }

        ConfigValue cvX = map.get("x");
        assertNotNull(cvX);
        assertEquals("10", cvX.getValue());
        assertEquals("src", cvX.getConfigSourceName());

        assertTrue(map.containsKey("y"));
        assertNull(map.get("y"));
    }

    @Test
    public void testEntrySet_IsCached() {
        ConfigValueMapStringView view = createView(Collections.emptyMap(),
                "src", 1);
        Set<Map.Entry<String, ConfigValue>> first = view.entrySet();
        Set<Map.Entry<String, ConfigValue>> second = view.entrySet();
        assertSame(first, second);
    }

    @Test
    public void testValues_CollectionMatchesEntrySetValues() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("k1", "v1");
        data.put("k2", null);
        ConfigValueMapStringView view = createView(data, "src", 10);

        Collection<ConfigValue> values = view.values();
        assertEquals(2, values.size());

        // Build a set of expected ConfigValue objects (null allowed)
        Set<ConfigValue> expected = new HashSet<>();
        expected.add(ConfigValue.builder()
                .withName("k1")
                .withValue("v1")
                .withRawValue("v1")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .build());
        expected.add(null); // value for key "k2"

        // Verify each element
        for (ConfigValue cv : values) {
            assertTrue(expected.contains(cv));
        }
    }

    @Test
    public void testValues_IsCached() {
        ConfigValueMapStringView view = createView(Collections.emptyMap(),
                "src", 1);
        Collection<ConfigValue> first = view.values();
        Collection<ConfigValue> second = view.values();
        assertSame(first, second);
    }

    // --------------------------------------------------------------------
    // 3. Edge‑case tests (null arguments, empty strings, etc.)
    // --------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullDelegateThrowsNPE() {
        // The constructor does not explicitly check for null, but
        // Collections.unmodifiableMap(null) throws NPE.
        new ConfigValueMapStringView(null, "src", 0);
    }

    @Test
    public void testContainsKey_NullKey() {
        Map<String, String> data = new HashMap<>();
        data.put(null, "nullKeyValue");
        ConfigValueMapStringView view = createView(data, "src", 0);
        assertTrue(view.containsKey(null));
        assertEquals("nullKeyValue", view.get(null).getValue());
    }

    @Test
    public void testGet_NullKeyWhenDelegateHasNullKey() {
        Map<String, String> data = new HashMap<>();
        data.put(null, "valueForNullKey");
        ConfigValueMapStringView view = createView(data, "src", 0);
        ConfigValue cv = view.get(null);
        assertNotNull(cv);
        assertEquals("valueForNullKey", cv.getValue());
    }

    @Test
    public void testContainsValue_NullValueInDelegate() {
        Map<String, String> data = new HashMap<>();
        data.put("k", null);
        ConfigValueMapStringView view = createView(data, "src", 0);
        // Passing a non‑null ConfigValue whose inner value is null should match
        ConfigValue cv = ConfigValue.builder()
                .withName("k")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(0)
                .build();
        assertTrue(view.containsValue(cv));
    }

    @Test
    public void testEntrySet_IteratorDoesNotAllowModification() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        ConfigValueMapStringView view = createView(data, "src", 0);
        Iterator<Map.Entry<String, ConfigValue>> it = view.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, ConfigValue> entry = it.next();
        // The entry returned is a SimpleImmutableEntry – attempts to modify should throw
        try {
            entry.setValue(ConfigValue.builder()
                    .withName("a")
                    .withValue("changed")
                    .withRawValue("changed")
                    .withConfigSourceName("src")
                    .withConfigSourceOrdinal(0)
                    .build());
            fail("Expected UnsupportedOperationException from SimpleImmutableEntry.setValue");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // --------------------------------------------------------------------
    // 4. Verification of toConfigValue fields via public API
    // --------------------------------------------------------------------
    @Test
    public void testConfigValueFieldsMatchConstructorParameters() {
        Map<String, String> data = Collections.singletonMap("p", "q");
        String sourceName = "myConfigSource";
        int sourceOrdinal = 123;
        ConfigValueMapStringView view = createView(data, sourceName, sourceOrdinal);
        ConfigValue cv = view.get("p");
        assertEquals("p", cv.getName());
        assertEquals("q", cv.getValue());
        assertEquals("q", cv.getRawValue());
        assertEquals(sourceName, cv.getConfigSourceName());
        assertEquals(sourceOrdinal, cv.getConfigSourceOrdinal());
    }
}
