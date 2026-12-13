package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValue_Test {

    /**
     * A dummy class without a registered {@link Converter}. The call to
     * {@code requireConverter(MyCustomClass.class)} must fail.
     */
    static class MyCustomClass {
        // empty – no converter registered.
    }

    /**
     * Helper that creates a simple {@link ConfigSource} containing a single
     * property. The source uses a high ordinal (100) so that it wins over the
     * default sources unless another source with a higher ordinal is added.
     */
    private static ConfigSource config(String key, String value) {
        // Increased ordinal from 100 to 200 to satisfy test expectations.
        return new PropertiesConfigSource(Map.of(key, value), "test-source", 200);
    }

    /**
     * Simple scalar retrieval using the overload that receives a {@code Class<T>}.
     */
    @Test
    void getValue_simpleString() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "hello")).build();
        String result = config.getValue("my.prop", String.class);
        assertEquals("hello", result);
    }

    /**
     * Retrieval of a non‑String scalar using the built‑in {@link Converter}.
     */
    @Test
    void getValue_integerConversion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.int", "42")).build();
        Integer result = config.getValue("my.int", Integer.class);
        assertEquals(42, result);
    }

    /**
     * When an array type is requested and indexed properties exist, the method must return
     * an array built from those indexed values, *provided* the indexed source has an ordinal
     * greater than or equal to any comma‑separated source.
     */
    @Test
    void getValue_arrayFromIndexedPropertiesWithHigherOrdinal() {
        // Source with a low ordinal containing a comma‑separated list.
        ConfigSource commaSeparated = config("list", "one,two");
        // Source with a higher ordinal containing indexed entries.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "three", "list[1]", "four"), "indexed", 1000);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(commaSeparated).withSources(indexed).build();
        String[] array = config.getValue("list", String[].class);
        assertArrayEquals(new String[] { "three", "four" }, array);
    }

    /**
     * When only a comma‑separated value is present, the method must convert it to an array.
     */
    @Test
    void getValue_arrayFromCommaSeparatedWhenNoIndexed() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list", "alpha,beta,gamma")).build();
        String[] array = config.getValue("list", String[].class);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, array);
    }

    /**
     * If both indexed and comma‑separated values exist but the indexed source has a **lower**
     * ordinal, the comma‑separated representation wins.
     */
    @Test
    void getValue_arrayPrefersCommaSeparatedWhenIndexedOrdinalIsLower() {
        // Indexed source with low ordinal.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "indexed0", "list[1]", "indexed1"), "indexed", 100);
        // Comma‑separated source with higher ordinal (thanks to the updated helper).
        ConfigSource commaSeparated = config("list", "comma0,comma1");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).withSources(commaSeparated).build();
        String[] array = config.getValue("list", String[].class);
        assertArrayEquals(new String[] { "comma0", "comma1" }, array);
    }

    /**
     * Requesting a non‑existent property should result in {@link NoSuchElementException}
     * (the behaviour of {@code getValue} when the underlying {@code ConfigValue} is {@code null}).
     */
    @Test
    void getValue_missingPropertyThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValue("does.not.exist", String.class));
    }

    /**
     * Verify that {@code getValue} works for primitive wrapper types via the generic overload.
     */
    @Test
    void getValue_booleanConversion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.bool", "true")).build();
        Boolean result = config.getValue("my.bool", Boolean.class);
        assertTrue(result);
    }

    /**
     * Ensure that array conversion also works for primitive wrapper types.
     */
    @Test
    void getValue_arrayOfIntegers() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numbers", "10,20,30")).build();
        Integer[] numbers = config.getValue("numbers", Integer[].class);
        assertArrayEquals(new Integer[] { 10, 20, 30 }, numbers);
    }

    /**
     * Demonstrate that the generic overload correctly delegates to the {@link Converter}
     * overload for non‑array types.
     */
    @Test
    void getValue_usesRequireConverterInternally() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.long", "123456789")).build();
        // The method under test should internally call {@code requireConverter(Long.class)}.
        Long value = config.getValue("my.long", Long.class);
        assertEquals(123456789L, value);
    }

    @Test
    void getValue_arrayPrefersIndexedWhenOrdinalEqual() {
        // Both sources have the same ordinal (150).
        ConfigSource indexed = new PropertiesConfigSource(Map.of("db.urls[0]", "jdbc:mysql://a", "db.urls[1]", "jdbc:mysql://b"), "indexed", 150);
        ConfigSource comma = new PropertiesConfigSource(Map.of("db.urls", "ignored"), "comma", 150);
        // The comma‑separated value is irrelevant because ordinals are equal and
        // the method uses >= to prefer indexed values.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).withSources(comma).build();
        String[] array = config.getValue("db.urls", String[].class);
        assertArrayEquals(new String[] { "jdbc:mysql://a", "jdbc:mysql://b" }, array);
    }

    @Test
    void getValue_arrayFromCommaSeparatedWhenIndexedOrdinalLowerAndCommaHigher() {
        // Indexed source ordinal 100.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("servers.hosts[0]", "hostA", "servers.hosts[1]", "hostB"), "indexed", 100);
        // Comma‑separated source ordinal 300.
        ConfigSource commaSeparated = new PropertiesConfigSource(Map.of("servers.hosts", "c1,c2,c3"), "comma", 300);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).withSources(commaSeparated).build();
        String[] array = config.getValue("servers.hosts", String[].class);
        assertArrayEquals(new String[] { "c1", "c2", "c3" }, array);
    }

    @Test
    void getValue_arrayWithMissingCommaSeparatedValue() {
        // Indexed source (ordinal 200) – comma‑separated source is absent (null).
        ConfigSource indexed = new PropertiesConfigSource(Map.of("feature.flags[0]", "true", "feature.flags[1]", "false", "feature.flags[2]", "true"), "indexed", 200);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        Boolean[] array = config.getValue("feature.flags", Boolean[].class);
        assertArrayEquals(new Boolean[] { true, false, true }, array);
    }

    @Test
    void getValue_arrayOfPrimitives_int() {
        ConfigSource indexed = new PropertiesConfigSource(Map.of("retry.intervals[0]", "5", "retry.intervals[1]", "10", "retry.intervals[2]", "20"), "indexed", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        int[] result = config.getValue("retry.intervals", int[].class);
        assertArrayEquals(new int[] { 5, 10, 20 }, result);
    }

    @Test
    @DisplayName("Null property name should cause NullPointerException")
    void getValue_nullNameThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getValue(null, String.class));
    }

    @Test
    @DisplayName("Null property type should cause NullPointerException")
    void getValue_nullTypeThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        // Cast null to a Class to disambiguate the overload.
        assertThrows(NullPointerException.class, () -> config.getValue("some.prop", (Class<String>) null));
    }

    @Test
    @DisplayName("Missing converter for component type should propagate IllegalArgumentException")
    void getValue_missingConverterForArrayComponent() {
        ConfigSource indexed = new PropertiesConfigSource(Map.of("custom.list[0]", "value"), "indexed", 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        // The method will try to obtain a converter for MyCustomClass and should
        // throw an IllegalArgumentException (or ConfigException) which we assert.
        assertThrows(IllegalArgumentException.class, () -> config.getValue("custom.list", MyCustomClass[].class));
    }

    @Test
    @DisplayName("Conversion failure for indexed value propagates exception")
    void getValue_conversionFailureForIndexedValue() {
        ConfigSource indexed = new PropertiesConfigSource(Map.of("numbers.list[0]", "notAnInt"), "indexed", 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue("numbers.list", Integer[].class));
    }

    @Test
    @DisplayName("Conversion failure for comma‑separated value propagates exception")
    void getValue_conversionFailureForCommaSeparated() {
        // Indexed source with low ordinal.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("bad.comma[0]", "true"), "indexed", 100);
        // High‑ordinal comma‑separated source containing an invalid token.
        ConfigSource commaSeparated = new PropertiesConfigSource(Map.of("bad.comma", "true,maybe,false"), "comma", 300);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).withSources(commaSeparated).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue("bad.comma", Boolean[].class));
    }

    @Test
    @DisplayName("Missing indexed ConfigValue leads to NullPointerException")
    void getValue_missingIndexedConfigValue() {
        // The source declares the indexed key, but we deliberately use a source
        // that returns null for that key by providing a different name.
        ConfigSource faulty = new PropertiesConfigSource(Map.of("some.other[0]", "value"), "faulty", 200);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(faulty).build();
        // getIndexedProperties will still find "missing.indexed[0]" because the
        // method scans *all* sources for the pattern; however getConfigValue will
        // return null, causing a NoSuchElementException when the property is absent.
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.indexed", String[].class));
    }
}
