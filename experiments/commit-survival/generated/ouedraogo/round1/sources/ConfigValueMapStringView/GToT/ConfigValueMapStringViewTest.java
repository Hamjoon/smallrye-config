package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConfigValueMapStringViewTest {

    private static final String SOURCE_NAME = "my-source";
    private static final int SOURCE_ORDINAL = 100;

    private ConfigValueMapStringView createView(Map<String, String> map) {
        return new ConfigValueMapStringView(map, SOURCE_NAME, SOURCE_ORDINAL);
    }

    @Test
    public void testSizeAndIsEmpty() {
        Map<String, String> empty = new HashMap<>();
        ConfigValueMapStringView viewEmpty = createView(empty);
        assertEquals(0, viewEmpty.size());
        assertTrue(viewEmpty.isEmpty());

        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        data.put("b", "2");
        ConfigValueMapStringView view = createView(data);
        assertEquals(2, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void testContainsKey() {
        Map<String, String> data = new HashMap<>();
        data.put("key1", "value1");
        ConfigValueMapStringView view = createView(data);
        assertTrue(view.containsKey("key1"));
        assertFalse(view.containsKey("missing"));
    }

    @Test
    public void testContainsValueWithMatchingConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", "v1");
        ConfigValueMapStringView view = createView(data);

        ConfigValue cv = ConfigValue.builder()
                .withName("k1")
                .withValue("v1")
                .withRawValue("v1")
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();

        assertTrue(view.containsValue(cv));
    }

    @Test
    public void testContainsValueWithNullConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("nullKey", null);
        ConfigValueMapStringView view = createView(data);

        // Passing a ConfigValue whose getValue() is null should trigger delegate.containsValue(null)
        ConfigValue cv = ConfigValue.builder()
                .withName("nullKey")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();

        assertTrue(view.containsValue(cv));
    }

    @Test
    public void testContainsValueWithNullArgument() {
        Map<String, String> data = new HashMap<>();
        data.put("k", null);
        ConfigValueMapStringView view = createView(data);
        assertTrue(view.containsValue(null));
    }

    @Test
    public void testGetExistingKey() {
        Map<String, String> data = new HashMap<>();
        data.put("myKey", "myValue");
        ConfigValueMapStringView view = createView(data);

        ConfigValue cv = view.get("myKey");
        assertNotNull(cv);
        assertEquals("myKey", cv.getName());
        assertEquals("myValue", cv.getValue());
        assertEquals("myValue", cv.getRawValue());
        assertEquals(SOURCE_NAME, cv.getConfigSourceName());
        assertEquals(SOURCE_ORDINAL, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testGetNonExistingKey() {
        ConfigValueMapStringView view = createView(Collections.emptyMap());
        assertNull(view.get("doesNotExist"));
    }

    @Test
    public void testGetKeyWithNullValue() {
        Map<String, String> data = new HashMap<>();
        data.put("nullVal", null);
        ConfigValueMapStringView view = createView(data);
        assertNull(view.get("nullVal"));
    }

    @Test
    public void testKeySet() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        data.put("b", "2");
        ConfigValueMapStringView view = createView(data);
        Set<String> keys = view.keySet();
        assertEquals(2, keys.size());
        assertThat(keys, containsInAnyOrder("a", "b"));
    }

    @Test
    public void testEntrySetIterationAndContent() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("x", "10");
        data.put("y", null);
        ConfigValueMapStringView view = createView(data);

        Set<Map.Entry<String, ConfigValue>> entrySet = view.entrySet();
        assertEquals(2, entrySet.size());

        Iterator<Map.Entry<String, ConfigValue>> it = entrySet.iterator();

        Map.Entry<String, ConfigValue> e1 = it.next();
        assertEquals("x", e1.getKey());
        ConfigValue cv1 = e1.getValue();
        assertNotNull(cv1);
        assertEquals("x", cv1.getName());
        assertEquals("10", cv1.getValue());

        Map.Entry<String, ConfigValue> e2 = it.next();
        assertEquals("y", e2.getKey());
        assertNull(e2.getValue());

        assertFalse(it.hasNext());
    }

    @Test
    public void testEntrySetCaching() {
        ConfigValueMapStringView view = createView(Collections.singletonMap("k", "v"));
        Set<Map.Entry<String, ConfigValue>> first = view.entrySet();
        Set<Map.Entry<String, ConfigValue>> second = view.entrySet();
        assertSame(first, second);
    }

    @Test
    public void testValuesIterationAndContent() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("p", "val");
        data.put("q", null);
        ConfigValueMapStringView view = createView(data);

        Collection<ConfigValue> values = view.values();
        assertEquals(2, values.size());

        Iterator<ConfigValue> it = values.iterator();

        ConfigValue v1 = it.next();
        assertNotNull(v1);
        assertEquals("val", v1.getValue());

        ConfigValue v2 = it.next();
        assertNull(v2);

        assertFalse(it.hasNext());
    }

    @Test
    public void testValuesCaching() {
        ConfigValueMapStringView view = createView(Collections.singletonMap("k", "v"));
        Collection<ConfigValue> first = view.values();
        Collection<ConfigValue> second = view.values();
        assertSame(first, second);
    }
}
