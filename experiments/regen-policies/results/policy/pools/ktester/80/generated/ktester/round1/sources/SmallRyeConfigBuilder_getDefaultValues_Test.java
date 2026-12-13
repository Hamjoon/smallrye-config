package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

class SmallRyeConfigBuilder_getDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void getDefaultValues_ShouldReturnEmptyMapInitially() {
        Map<String, String> defaults = builder.getDefaultValues();
        assertNotNull(defaults, "The default values map must never be null");
        assertTrue(defaults.isEmpty(), "The default values map should be empty for a fresh builder");
    }

    @Test
    void withDefaultValue_ShouldPopulateMap() {
        builder.withDefaultValue("my.prop", "myValue");
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(1, defaults.size(), "Exactly one entry should be present");
        assertEquals("myValue", defaults.get("my.prop"), "The stored value must match the supplied one");
    }

    @Test
    void withDefaultValues_ShouldAddAllEntries() {
        Map<String, String> supplied = new HashMap<>();
        supplied.put("first", "1");
        supplied.put("second", "2");
        builder.withDefaultValues(supplied);
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(2, defaults.size(), "Two entries should be present after adding a map of size two");
        assertEquals("1", defaults.get("first"));
        assertEquals("2", defaults.get("second"));
    }

    @Test
    void getDefaultValues_ShouldReturnLiveMapReference() {
        Map<String, String> defaults = builder.getDefaultValues();
        defaults.put("live.key", "liveValue");
        // The builder should now reflect the change because the map is the actual internal map.
        Map<String, String> after = builder.getDefaultValues();
        assertEquals("liveValue", after.get("live.key"), "Modifying the returned map must affect the builder's internal state");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDefaultValues_ShouldReturnLiveMapReference_OnPut() {
        Map<String, String> defaults = builder.getDefaultValues();
        defaults.put("live.key", "liveValue");
        // The builder should now reflect the change because the map is the actual internal map.
        Map<String, String> after = builder.getDefaultValues();
        assertEquals("liveValue", after.get("live.key"), "Modifying the returned map must affect the builder's internal state");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDefaultValues_ShouldReturnLiveMapReference_OnRemove() {
        builder.withDefaultValue("x", "y");
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("y", defaults.get("x"));
        defaults.remove("x");
        assertTrue(builder.getDefaultValues().isEmpty(), "Removing an entry via the returned map must remove it from the builder's internal state");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValue_NullKey_ShouldThrowNPEAndLeaveMapUnchanged() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValue(null, "some"));
        assertNotNull(npe);
        assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
    }

    @Test
    void withDefaultValue_NullValue_ShouldThrowNPEAndLeaveMapUnchanged() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValue("some.prop", null));
        assertNotNull(npe);
        assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValue_ShouldOverwriteExistingEntry() {
        builder.withDefaultValue("my.prop", "firstValue").withDefaultValue("my.prop", "secondValue");
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(1, defaults.size(), "Map should contain only one entry after overwrite");
        assertEquals("secondValue", defaults.get("my.prop"), "The value must be the one supplied by the last call");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValuesThenWithDefaultValue_ShouldCombineEntries() {
        Map<String, String> bulk = Map.of("a", "1", "b", "2");
        builder.withDefaultValues(bulk).withDefaultValue("c", "3");
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(3, defaults.size(), "All three entries must be present");
        assertEquals("1", defaults.get("a"));
        assertEquals("2", defaults.get("b"));
        assertEquals("3", defaults.get("c"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValues_EmptyMap_ShouldLeaveMapEmpty() {
        builder.withDefaultValues(Collections.emptyMap());
        assertTrue(builder.getDefaultValues().isEmpty(), "Passing an empty map must not add any entries");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValues_NullMap_ShouldThrowNPEAndLeaveMapUnchanged() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null));
        assertNotNull(npe);
        assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValues_MapContainingNullKey_ShouldThrowNPE() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "v");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValues(map));
        assertNotNull(npe);
        assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValues_MapContainingNullValue_ShouldThrowNPE() {
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValues(map));
        assertNotNull(npe);
        assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValue_EmptyKey_ShouldBeAccepted() {
        builder.withDefaultValue("", "emptyKey");
        assertEquals("emptyKey", builder.getDefaultValues().get(""), "Empty string key must be stored as‑is");
    }

    @Test
    void withDefaultValue_EmptyValue_ShouldBeAccepted() {
        builder.withDefaultValue("emptyValue", "");
        assertEquals("", builder.getDefaultValues().get("emptyValue"), "Empty string value must be stored as‑is");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withDefaultValue_WhitespaceKey_ShouldBeStoredExactly() {
        builder.withDefaultValue("   ", "trimmed");
        assertEquals("trimmed", builder.getDefaultValues().get("   "), "Whitespace‑only key must be stored unchanged");
    }

    @Test
    void withDefaultValue_WhitespaceValue_ShouldBeStoredExactly() {
        builder.withDefaultValue("whitespaceValue", "   ");
        assertEquals("   ", builder.getDefaultValues().get("whitespaceValue"), "Whitespace‑only value must be stored unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDefaultValues_ShouldReturnSameInstanceOnRepeatedCalls() {
        Map<String, String> first = builder.getDefaultValues();
        Map<String, String> second = builder.getDefaultValues();
        assertSame(first, second, "Multiple invocations must return the same map instance");
    }
}
