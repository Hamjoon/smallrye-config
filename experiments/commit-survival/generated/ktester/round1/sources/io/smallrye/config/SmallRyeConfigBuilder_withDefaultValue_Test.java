package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.stream.IntStream;
import java.util.Map;

class SmallRyeConfigBuilder_withDefaultValue_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        builder = null;
    }

    private static Stream<Arguments> nullKeyProvider() {
        return Stream.of(Arguments.of(null, "someValue"));
    }

    private static Stream<Arguments> nullValueProvider() {
        return Stream.of(Arguments.of("optional.prop", null));
    }

    private static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of("", ""));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   ", "   "));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("prop!@#%&*()", "val$%^&*()"));
    }

    @Test
    void withDefaultValueAddsEntryAndReturnsSelf() {
        // given
        String key = "my.prop";
        String value = "myValue";
        // when
        SmallRyeConfigBuilder result = builder.withDefaultValue(key, value);
        // then
        assertSame(builder, result, "withDefaultValue should return the same builder instance");
        assertTrue(builder.getDefaultValues().containsKey(key), "Default values map should contain the supplied key");
        assertEquals(value, builder.getDefaultValues().get(key), "Default values map should contain the correct value for the key");
    }

    @Test
    void withDefaultValueCanBeChainedForMultipleEntries() {
        // given
        String key1 = "prop.one";
        String val1 = "one";
        String key2 = "prop.two";
        String val2 = "two";
        // when
        builder.withDefaultValue(key1, val1).withDefaultValue(key2, val2);
        // then
        assertEquals(2, builder.getDefaultValues().size(), "Two entries should be present in the default values map");
        assertEquals(val1, builder.getDefaultValues().get(key1));
        assertEquals(val2, builder.getDefaultValues().get(key2));
    }

    @Test
    void withDefaultValueOverridesExistingKey() {
        // given
        String key = "duplicate.prop";
        String first = "first";
        String second = "second";
        builder.withDefaultValue(key, first);
        // when
        builder.withDefaultValue(key, second);
        // then
        assertEquals(1, builder.getDefaultValues().size(), "Overriding an existing key should not increase map size");
        assertEquals(second, builder.getDefaultValues().get(key), "The value associated with the key should be the most recent one");
    }

    @Test
    void withDefaultValueInitialMapIsEmpty() {
        // No calls to withDefaultValue have been made yet
        assertTrue(builder.getDefaultValues().isEmpty(), "A newly created builder must start with an empty defaultValues map");
    }

    @ParameterizedTest(name = "{index} => name={0}, value={1}")
    @MethodSource("nullKeyProvider")
    void withDefaultValueNullKeyHandling(String name, String value) {
        // when
        SmallRyeConfigBuilder result = builder.withDefaultValue(name, value);
        // then
        assertSame(builder, result, "Method should return the builder itself");
        assertTrue(builder.getDefaultValues().containsKey(null), "Map must contain a null key");
        assertEquals(value, builder.getDefaultValues().get(null), "Value associated with null key should match the supplied value");
    }

    @ParameterizedTest(name = "{index} => name={0}, value={1}")
    @MethodSource("nullValueProvider")
    void withDefaultValueNullValueHandling(String name, String value) {
        // when
        SmallRyeConfigBuilder result = builder.withDefaultValue(name, value);
        // then
        assertSame(builder, result);
        assertTrue(builder.getDefaultValues().containsKey(name), "Map must contain the provided key");
        assertNull(builder.getDefaultValues().get(name), "The stored value should be null");
    }

    @ParameterizedTest(name = "{index} => name=\"{0}\", value=\"{1}\"")
    @MethodSource("emptyStringProvider")
    void withDefaultValueEmptyStrings(String name, String value) {
        builder.withDefaultValue(name, value);
        assertEquals(1, builder.getDefaultValues().size(), "Map should contain exactly one entry");
        assertEquals("", builder.getDefaultValues().get(""), "Empty key should map to empty value");
    }

    @ParameterizedTest(name = "{index} => whitespace key/value")
    @MethodSource("whitespaceProvider")
    void withDefaultValueWhitespaceKeyAndValue(String name, String value) {
        builder.withDefaultValue(name, value);
        assertEquals(1, builder.getDefaultValues().size(), "Map should contain exactly one entry");
        assertEquals("   ", builder.getDefaultValues().get("   "), "Whitespace key must map to the exact whitespace value");
    }

    @ParameterizedTest(name = "{index} => special characters")
    @MethodSource("specialCharactersProvider")
    void withDefaultValueSpecialCharacters(String name, String value) {
        builder.withDefaultValue(name, value);
        assertEquals(1, builder.getDefaultValues().size(), "Map should contain exactly one entry");
        assertEquals(value, builder.getDefaultValues().get(name), "Special characters must be preserved unchanged");
    }

    @Test
    void withDefaultValueOverridingWithNullValue() {
        // first insertion with a non‑null value
        builder.withDefaultValue("override.test", "initial");
        assertEquals("initial", builder.getDefaultValues().get("override.test"));
        // second insertion with the same key but a null value
        SmallRyeConfigBuilder result = builder.withDefaultValue("override.test", null);
        assertSame(builder, result);
        assertEquals(1, builder.getDefaultValues().size(), "Map size must stay 1 after overriding");
        assertNull(builder.getDefaultValues().get("override.test"), "The value should now be null after overriding with null");
    }

    @Test
    void withDefaultValueDuplicateNullKeyOverride() {
        // first entry with null key
        builder.withDefaultValue(null, "first");
        assertEquals("first", builder.getDefaultValues().get(null));
        // second entry with same null key but different value
        SmallRyeConfigBuilder result = builder.withDefaultValue(null, "second");
        assertSame(builder, result);
        assertEquals(1, builder.getDefaultValues().size(), "Map size must stay 1 when overriding a null key");
        assertEquals("second", builder.getDefaultValues().get(null), "The null key should now map to the second value");
    }

    @Test
    void withDefaultValueLargeNumberOfDistinctEntries() {
        // add 100 distinct entries
        IntStream.range(0, 100).forEach(i -> builder.withDefaultValue("key" + i, "value" + i));
        assertEquals(100, builder.getDefaultValues().size(), "Map should contain 100 distinct entries");
        assertEquals("value42", builder.getDefaultValues().get("key42"), "Sample entry key42 must map to value42");
    }
}
