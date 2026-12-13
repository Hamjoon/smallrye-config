package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_Test {

    /* ----------------------------------------------------------------------
     * Helper to create a simple ConfigSource containing a single property.
     * ---------------------------------------------------------------------- */
    private static ConfigSource config(String name, String value) {
        // ordinal 0 is fine for test sources; name is just for debugging.
        return new PropertiesConfigSource(Map.of(name, value), "test-" + name, 0);
    }

    @Test
    void getOptionalValue_simpleProperty_present() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "hello")).build();
        Optional<String> opt = config.getOptionalValue("my.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    @Test
    void getOptionalValue_simpleProperty_absent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String> opt = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    void getOptionalValue_array_commaSeparatedOnly() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list", "one,two,three")).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        assertArrayEquals(new String[] { "one", "two", "three" }, array);
    }

    @Test
    void getOptionalValue_array_indexedOverridesCommaSeparated() {
        // Indexed source has a higher ordinal (1000) than the comma‑separated source (default ~100)
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "alpha", "list[1]", "beta"), "indexed", 1000);
        ConfigSource comma = config("list", "one,two");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// lower ordinal
        comma).withSources(// higher ordinal – should win
        indexed).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        assertArrayEquals(new String[] { "alpha", "beta" }, array);
    }

    @Test
    void getOptionalValue_array_commaSeparatedWinsWhenHigherOrdinal() {
        // Indexed source has a lower ordinal (100) than the comma‑separated source (1000)
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "alpha", "list[1]", "beta"), "indexed", 100);
        ConfigSource comma = new PropertiesConfigSource(Map.of("list", "one,two"), "comma", 1000);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// lower ordinal
        indexed).withSources(// higher ordinal – should win
        comma).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        // Expect the comma‑separated values because its source has higher ordinal
        assertArrayEquals(new String[] { "one", "two" }, array);
    }

    @Test
    void getOptionalValue_array_emptyWhenNoValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty", "")).build();
        Optional<String[]> opt = config.getOptionalValue("empty", String[].class);
        // Empty string yields an empty array (length 0)
        assertTrue(opt.isPresent());
        assertEquals(0, opt.get().length);
    }

    @Test
    void getOptionalValue_array_missingPropertyReturnsEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String[]> opt = config.getOptionalValue("missing", String[].class);
        assertFalse(opt.isPresent());
    }

    @Test
    void getOptionalValue_withCustomConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.int", "42")).build();
        // Use the built‑in Integer converter
        Optional<Integer> opt = config.getOptionalValue("my.int", Integer.class);
        assertTrue(opt.isPresent());
        assertEquals(42, opt.get().intValue());
    }

    @Test
    void getOptionalValue_array_ofIntegers() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numbers", "1,2,3")).build();
        Optional<Integer[]> opt = config.getOptionalValue("numbers", Integer[].class);
        assertTrue(opt.isPresent());
        Integer[] array = opt.get();
        assertArrayEquals(new Integer[] { 1, 2, 3 }, array);
    }

    @Test
    void getOptionalValue_array_withMixedIndexedAndCommaSeparated() {
        // Indexed source has higher ordinal, so it should be used even if a comma‑separated value exists.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "first", "list[1]", "second"), "indexed", 2000);
        ConfigSource comma = config("list", "ignored,alsoIgnored");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(comma).withSources(indexed).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        assertArrayEquals(new String[] { "first", "second" }, array);
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_nonArrayProperty_delegatesToGetValue() {
        // property type is not an array – the method should call getValue(name, getOptionalConverter(...))
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "42")).build();
        Optional<Integer> opt = config.getOptionalValue("app.timeout", Integer.class);
        assertTrue(opt.isPresent(), "Optional should be present");
        assertEquals(42, opt.get().intValue(), "Converted integer value must match");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_array_indexedOnly_noCommaSeparated() {
        // Only indexed entries exist; there is no "list" property with a CSV value.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "alpha", "list[1]", "beta"), // any ordinal – comma source is absent
        "indexed", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent(), "Optional should be present when indexed entries exist");
        assertArrayEquals(new String[] { "alpha", "beta" }, opt.get(), "Array must be built from indexed properties");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_array_indexedMixedOrdinals_commaSeparatedLowerOrdinal() {
        // Two indexed entries come from different sources; the highest ordinal is 300.
        ConfigSource low = new PropertiesConfigSource(Map.of("mixedOrdinal[0]", "10"), "low", 100);
        ConfigSource high = new PropertiesConfigSource(Map.of("mixedOrdinal[1]", "20"), "high", 300);
        // Comma‑separated source has ordinal 250 (lower than the highest indexed ordinal)
        ConfigSource csv = new PropertiesConfigSource(Map.of("mixedOrdinal", "ignored"), "csv", 250);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(low).withSources(high).withSources(csv).build();
        Optional<Integer[]> opt = config.getOptionalValue("mixedOrdinal", Integer[].class);
        assertTrue(opt.isPresent(), "Indexed values should win because their highest ordinal (300) > CSV ordinal (250)");
        assertArrayEquals(new Integer[] { 10, 20 }, opt.get(), "Array must contain values from indexed properties respecting ordinals");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_array_higherPriorityEmptyCsvWinsOverIndexed() {
        // Indexed entries exist but a higher‑ordinal source provides an empty CSV string.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("emptyCsv[0]", "a", "emptyCsv[1]", "b"), "indexed", 100);
        ConfigSource emptyCsv = new PropertiesConfigSource(// empty string
        Map.of("emptyCsv", ""), // higher ordinal than indexed
        "emptyCsv", 900);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).withSources(emptyCsv).build();
        Optional<String[]> opt = config.getOptionalValue("emptyCsv", String[].class);
        assertTrue(opt.isPresent(), "Optional should be present even when CSV is empty");
        assertEquals(0, opt.get().length, "Resulting array must be empty because CSV value is empty");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_multiDimensionalArray_indexedProperties() {
        // Each indexed entry is a CSV that should be converted to a String[] (the component type).
        ConfigSource indexed = new PropertiesConfigSource(Map.of("matrix[0]", "a,b", "matrix[1]", "c,d"), "indexed", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        Optional<String[][]> opt = config.getOptionalValue("matrix", String[][].class);
        assertTrue(opt.isPresent(), "Optional should be present for multi‑dimensional array");
        String[][] expected = { { "a", "b" }, { "c", "d" } };
        assertArrayEquals(expected, opt.get(), "Two‑dimensional array must be built from indexed CSV values");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_nullName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValue(null, String.class), "Passing a null property name must result in NPE");
    }

    @Test
    void getOptionalValue_nullPropertyType_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Cast null to Class<String> to select the Class‑based overload and avoid ambiguity.
        assertThrows(NullPointerException.class, () -> config.getOptionalValue("app.name", (Class<String>) null), "Passing a null property type must result in NPE");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_missingNonArrayProperty_returnsEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<Long> opt = config.getOptionalValue("non.existent", Long.class);
        assertFalse(opt.isPresent(), "Missing non‑array property should yield Optional.empty()");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_missingArrayProperty_returnsEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String[]> opt = config.getOptionalValue("app.missingArray", String[].class);
        assertFalse(opt.isPresent(), "Missing array property without indexed or CSV values should be empty");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_indexedPropertyMissing_NullConfigValue_NPE() {
        // The indexed property name is reported by getIndexedProperties but the underlying
        // ConfigValue cannot be found (simulated by providing a source that does NOT contain it).
        ConfigSource source = new PropertiesConfigSource(// empty map – no indexed values
        Map.of(), "empty", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // Spy to fake the presence of an indexed property name.
        SmallRyeConfig spy = org.mockito.Mockito.spy(config);
        org.mockito.Mockito.doReturn(java.util.List.of("missingIndexed[0]")).when(spy).getIndexedProperties("missingIndexed");
        assertThrows(NullPointerException.class, () -> spy.getOptionalValue("missingIndexed", String[].class), "When an indexed name is present but the ConfigValue is null, NPE should be thrown");
    }
}
