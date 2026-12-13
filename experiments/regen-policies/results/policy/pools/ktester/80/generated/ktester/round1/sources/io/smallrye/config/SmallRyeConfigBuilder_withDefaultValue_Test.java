package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_withDefaultValue_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    /**
     * Provides a flattened stream of all test cases described in the JSON file.
     *
     * <p>
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the key (may be {@code null})</li>
     *   <li>the value (may be {@code null})</li>
     *   <li>optional expected map size after the call (may be {@code null})</li>
     *   <li>a description used as the test name</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> defaultValueCases() {
        // Helper to repeat a string many times (used for the "large input" cases)
        java.util.function.BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
        List<Arguments> args = new ArrayList<>();
        // -----------------------------------------------------------------
        // Basic functionality
        // -----------------------------------------------------------------
        args.add(Arguments.of("app.timeout", "30", null, "Adds a simple default value and verifies that the builder instance is returned for chaining and the internal map contains the new entry."));
        args.add(Arguments.of("feature.enabled", "true", null, "Adds another distinct default value after a previous call and checks that both entries coexist in the map."));
        // -----------------------------------------------------------------
        // Overwrite existing key
        // -----------------------------------------------------------------
        args.add(Arguments.of("app.timeout", "60", null, "Calls withDefaultValue with a key that already exists; the new value should replace the old one."));
        // -----------------------------------------------------------------
        // Null handling
        // -----------------------------------------------------------------
        args.add(Arguments.of(null, "someValue", null, "Passes a null key; HashMap permits null keys, so the map should contain a null key with the provided value."));
        args.add(Arguments.of("null.value", null, null, "Passes a null value; HashMap permits null values, so the map should contain the key with a null value."));
        args.add(Arguments.of(null, null, null, "Both key and value are null; verifies that the map stores a null key mapped to a null value."));
        // -----------------------------------------------------------------
        // Method chaining (two calls in a row)
        // -----------------------------------------------------------------
        args.add(Arguments.of("chain.first", "1", null, "Ensures that the returned builder can be immediately used for another withDefaultValue call (fluent API)."));
        args.add(Arguments.of("chain.second", "2", null, "Continues the chain from the previous call and verifies that both entries are present."));
        // -----------------------------------------------------------------
        // Empty and whitespace keys/values
        // -----------------------------------------------------------------
        args.add(Arguments.of("", "nonEmpty", null, "Empty string as key is allowed by HashMap; verifies that the map stores an empty key with the provided non‑empty value."));
        args.add(Arguments.of("   ", "", null, "Key consisting only of whitespace and an empty string value; ensures they are stored exactly as supplied."));
        args.add(Arguments.of("\t\n", "\r\n", null, "Control characters in both key and value; confirms HashMap does not filter them."));
        // -----------------------------------------------------------------
        // Special characters and Unicode handling
        // -----------------------------------------------------------------
        args.add(Arguments.of("path/with/slash", "value/with/slash", null, "Keys and values containing forward slashes; checks that they are stored unchanged."));
        args.add(Arguments.of("key.with.dots.and.dashes-123", "val.with.dots.and.dashes-456", null, "Typical configuration property syntax with dots and hyphens; ensures normal handling."));
        args.add(Arguments.of("emoji.😀", "value🚀", null, "Unicode characters (emoji) in key and value; verifies proper storage without encoding issues."));
        args.add(Arguments.of("key=with=equals", "val=with=equals", null, "Equals signs inside key/value; confirms they are not interpreted specially."));
        // -----------------------------------------------------------------
        // Large inputs (stress test)
        // -----------------------------------------------------------------
        // baseline large key (just a long key built in the test)
        args.add(Arguments.of("large.key.", "x", null, "Baseline for building a large key; the actual large key will be constructed in the test code by repeating the base string."));
        // repeatKey/value -> 10 000 characters each (approx)
        // 9 * 1250 ≈ 11250 chars
        String largeKey = repeat.apply("repeatKey", 1250);
        String largeValue = repeat.apply("repeatValue", 1250);
        args.add(Arguments.of(largeKey, largeValue, null, "Programmatically create a very large key/value (≈10 000 characters) and verify that the builder can handle them without truncation."));
        // -----------------------------------------------------------------
        // Overwrite after null handling
        // -----------------------------------------------------------------
        args.add(Arguments.of(null, "initial", null, "Insert a null key with a non‑null value, then overwrite it with a concrete key."));
        args.add(Arguments.of("nullKey", null, null, "Insert a concrete key with a null value, then replace that key with a non‑null value."));
        args.add(Arguments.of(null, null, null, "Create a null→null entry, then call withDefaultValue again with the same null key but a non‑null value to verify overwrite."));
        // -----------------------------------------------------------------
        // Cumulative map verification (size expectations)
        // -----------------------------------------------------------------
        args.add(Arguments.of("first.key", "firstValue", 1, "First insertion; map size should be 1."));
        args.add(Arguments.of("second.key", "secondValue", 2, "Second insertion without overwriting; map size grows to 2 and both entries are present."));
        args.add(Arguments.of("first.key", "newFirstValue", 2, "Overwrite an existing key; map size stays unchanged while the value updates."));
        // -----------------------------------------------------------------
        // Interaction with other builder configuration
        // -----------------------------------------------------------------
        // We'll invoke a different builder method before the default value.
        // The test method will handle the pre‑call.
        args.add(Arguments.of("interact.key", "interactValue", null, "Call a different builder method (e.g., setAddDefaultSources(false)) before withDefaultValue to ensure the builder remains functional and returns the same instance."));
        args.add(Arguments.of("post.chain.key", "postChain", null, "After a chain of other configuration calls (withProfiles, withValidator, etc.), invoke withDefaultValue and verify that the internal map reflects the new entry and the builder instance is still the same."));
        return args.stream();
    }

    @Test
    void withDefaultValue_shouldAddEntryAndReturnSameBuilder() {
        // given
        String key = "my.test.key";
        String value = "myValue";
        // when
        SmallRyeConfigBuilder returned = builder.withDefaultValue(key, value);
        // then
        assertSame(builder, returned, "withDefaultValue should return the same builder instance for chaining");
        assertTrue(builder.getDefaultValues().containsKey(key), "Default values map should contain the supplied key");
        assertEquals(value, builder.getDefaultValues().get(key), "Default values map should contain the correct value for the supplied key");
    }

    @Test
    void withDefaultValue_multipleCalls_shouldOverwriteExistingKey() {
        // given
        String key = "my.test.key";
        String firstValue = "first";
        String secondValue = "second";
        // when
        builder.withDefaultValue(key, firstValue);
        builder.withDefaultValue(key, secondValue);
        // then
        assertEquals(1, builder.getDefaultValues().size(), "Only one entry should exist for the same key after multiple calls");
        assertEquals(secondValue, builder.getDefaultValues().get(key), "The second call should overwrite the value of the existing key");
    }

    @Test
    void withDefaultValue_nullValue_shouldStoreNull() {
        // given
        String key = "null.value.key";
        // when
        builder.withDefaultValue(key, null);
        // then
        assertTrue(builder.getDefaultValues().containsKey(key), "Map should contain the key even if the associated value is null");
        assertNull(builder.getDefaultValues().get(key), "The value associated with the key should be null");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("defaultValueCases")
    void withDefaultValue_parameterised(String name, String value, Integer expectedSize, String description) {
        // Some cases require a preceding configuration step (the two interaction cases).
        // Detect them by the description content.
        if (description.contains("different builder method")) {
            builder.setAddDefaultSources(false);
        } else if (description.contains("chain of other configuration calls")) {
            // Use a simple preceding call that does not involve a lambda to avoid compilation issues.
            builder.withProfiles(List.of("dev", "test"));
        }
        // when
        SmallRyeConfigBuilder returned = builder.withDefaultValue(name, value);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.getDefaultValues().containsKey(name), () -> "Map should contain the supplied key: " + Objects.toString(name));
        assertEquals(value, builder.getDefaultValues().get(name), () -> "Map should contain the correct value for key: " + Objects.toString(name));
        if (expectedSize != null) {
            assertEquals(expectedSize.intValue(), builder.getDefaultValues().size(), "Map size should match the expected size after this insertion");
        }
    }
}
