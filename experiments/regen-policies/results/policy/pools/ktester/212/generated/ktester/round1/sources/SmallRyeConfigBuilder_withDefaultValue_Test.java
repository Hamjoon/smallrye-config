package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Map;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_withDefaultValue_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    private static Stream<Arguments> singleCallProvider() {
        String longString = "x".repeat(10_000);
        return Stream.of(// normal non‑null pair
        Arguments.of("app.timeout", "30s", 1, "Adds a normal non‑null key/value pair"), // null key
        Arguments.of(null, "default", 1, "Adds a default value with a null key"), // null value
        Arguments.of("null.value.key", null, 1, "Adds a default value with a null value"), // both null
        Arguments.of(null, null, 1, "Adds a default value where both key and value are null"), // empty key
        Arguments.of("", "nonEmpty", 1, "Adds a default value whose key is an empty string"), // empty value
        Arguments.of("nonEmpty", "", 1, "Adds a default value whose value is an empty string"), // both empty
        Arguments.of("", "", 1, "Adds a default value where both key and value are empty strings"), // whitespace key/value
        Arguments.of("   spacedKey   ", "   spacedValue   ", 1, "Adds a default value with leading/trailing whitespace"), // Unicode characters
        Arguments.of("ключ", "значение", 1, "Adds a default value containing Unicode characters"), // Escape sequences (newline & tab)
        Arguments.of("key\nnewLine", "value\tTab", 1, "Adds a default value with escape sequences in key and value"), // Very long value
        Arguments.of("longKey", longString, 1, "Adds a default value with a very long (10,000‑character) string"));
    }

    @Test
    void withDefaultValueAddsEntryAndReturnsSameBuilder() {
        // given
        String name = "my.prop";
        String value = "myValue";
        // when
        SmallRyeConfigBuilder returned = builder.withDefaultValue(name, value);
        // then
        assertSame(builder, returned, "withDefaultValue should return the same builder instance");
        assertTrue(builder.getDefaultValues().containsKey(name), "Default values map should contain the supplied key");
        assertEquals(value, builder.getDefaultValues().get(name), "Default values map should contain the correct value for the key");
    }

    @Test
    void withDefaultValueOverridesExistingKey() {
        // given
        String name = "override.prop";
        String firstValue = "first";
        String secondValue = "second";
        builder.withDefaultValue(name, firstValue);
        assertEquals(firstValue, builder.getDefaultValues().get(name));
        // when
        builder.withDefaultValue(name, secondValue);
        // then
        assertEquals(1, builder.getDefaultValues().size(), "Map should still contain only one entry after overriding");
        assertEquals(secondValue, builder.getDefaultValues().get(name), "The value should be overwritten by the second call");
    }

    @Test
    void withDefaultValueAddsMultipleDistinctEntries() {
        // given
        String name1 = "prop.one";
        String value1 = "one";
        String name2 = "prop.two";
        String value2 = "two";
        // when
        builder.withDefaultValue(name1, value1).withDefaultValue(name2, value2);
        // then
        assertEquals(2, builder.getDefaultValues().size(), "Map should contain two distinct entries");
        assertEquals(value1, builder.getDefaultValues().get(name1));
        assertEquals(value2, builder.getDefaultValues().get(name2));
    }

    @ParameterizedTest(name = "[{index}] name={0}, value={1}")
    @MethodSource("singleCallProvider")
    void withDefaultValueSingleCall(String name, String value, int expectedSize, String description) {
        // when
        SmallRyeConfigBuilder returned = builder.withDefaultValue(name, value);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        Map<String, String> map = builder.getDefaultValues();
        assertEquals(expectedSize, map.size(), "Map size should be " + expectedSize + " – " + description);
        assertEquals(value, map.get(name), "Map should contain the exact value for the provided key – " + description);
    }

    @Test
    void withDefaultValueNullKeyOverwritesPreviousValue() {
        // first insertion
        builder.withDefaultValue(null, "first");
        assertEquals("first", builder.getDefaultValues().get(null));
        assertEquals(1, builder.getDefaultValues().size());
        // second insertion with same null key, different value
        builder.withDefaultValue(null, "second");
        Map<String, String> map = builder.getDefaultValues();
        assertEquals(1, map.size(), "Map size should remain 1 after overwriting null key");
        assertEquals("second", map.get(null), "Value for null key should be overwritten");
    }

    @Test
    void withDefaultValueDuplicateKeyMultipleOverwrites() {
        // three successive calls with the same key
        builder.withDefaultValue("duplicateKey", "first");
        builder.withDefaultValue("duplicateKey", "second");
        builder.withDefaultValue("duplicateKey", "third");
        Map<String, String> map = builder.getDefaultValues();
        assertEquals(1, map.size(), "Map size should be 1 after multiple overwrites");
        assertEquals("third", map.get("duplicateKey"), "The final value should be the last one supplied ('third')");
    }
}
