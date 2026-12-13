package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ConfigValue_getConfigSourceOrdinal_Test {

    /**
     * Provides a stream of arguments for {@link #testGetConfigSourceOrdinalVarious}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>description – used only for readability in the test method</li>
     *   <li>initialOrdinal – ordinal set on the original builder (may be {@code null} meaning “not set”)</li>
     *   <li>transformOrdinal – if non‑null, {@code withConfigSourceOrdinal} is invoked on the
     *       instance returned by {@code builder().build()} to produce a new instance.</li>
     *   <li>expected – the ordinal that {@code getConfigSourceOrdinal()} must return on the final instance.</li>
     *   <li>isOriginalUnchanged – whether the original instance must stay unchanged (immutability test).</li>
     * </ul>
     */
    private static Stream<Arguments> ordinalScenarios() {
        return Stream.of(// default (no explicit ordinal)
        Arguments.of("default ordinal when not set", null, null, 0, false), // explicit positive ordinal
        Arguments.of("explicit ordinal 100", 100, null, 100, false), // transform existing instance (original ordinal 50 -> 250)
        Arguments.of("transform existing (50 -> 250)", 50, 250, 250, true), // negative ordinal
        Arguments.of("negative ordinal -1", -1, null, -1, false), // explicit zero
        Arguments.of("explicit zero ordinal", 0, null, 0, false), // Integer.MAX_VALUE
        Arguments.of("max int ordinal", Integer.MAX_VALUE, null, Integer.MAX_VALUE, false), // Integer.MIN_VALUE
        Arguments.of("min int ordinal", Integer.MIN_VALUE, null, Integer.MIN_VALUE, false), // chained calls – last wins (10 then 20)
        Arguments.of("chained calls, last wins (10 -> 20)", 10, 20, 20, true), // immutability check (original 5, transformed to 15)
        Arguments.of("immutability check (5 -> 15)", 5, 15, 15, true), // other builder methods do not affect ordinal
        Arguments.of("ordinal 42 with other attributes", 42, null, 42, false), // after setting other attributes, transform to 99
        Arguments.of("ordinal 99 after other attributes", 55, 99, 99, true));
    }

    @Test
    void getConfigSourceOrdinal_defaultIsZero() {
        // When the builder does not specify an ordinal, the default should be 0
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        assertEquals(0, configValue.getConfigSourceOrdinal(), "Default config source ordinal should be 0");
    }

    @Test
    void getConfigSourceOrdinal_customValue() {
        // Verify that the ordinal supplied via the builder is returned correctly
        int expectedOrdinal = 1234;
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withConfigSourceOrdinal(expectedOrdinal).build();
        assertEquals(expectedOrdinal, configValue.getConfigSourceOrdinal(), "Config source ordinal should match the value set in the builder");
    }

    @Test
    void getSourceOrdinal_delegatesToGetConfigSourceOrdinal() {
        // The ConfigValue implementation of ConfigValue#getSourceOrdinal() delegates to getConfigSourceOrdinal()
        int expectedOrdinal = 5678;
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withConfigSourceOrdinal(expectedOrdinal).build();
        // The public API defined in org.eclipse.microprofile.config.ConfigValue
        // is getSourceOrdinal(), which should return the same value.
        assertEquals(expectedOrdinal, configValue.getSourceOrdinal(), "getSourceOrdinal() should delegate to getConfigSourceOrdinal()");
    }

    @Test
    void getConfigSourceOrdinal_multipleInstancesIndependent() {
        // Ensure that each ConfigValue instance maintains its own ordinal
        ConfigValue first = ConfigValue.builder().withName("first.prop").withConfigSourceOrdinal(100).build();
        ConfigValue second = ConfigValue.builder().withName("second.prop").withConfigSourceOrdinal(200).build();
        assertEquals(100, first.getConfigSourceOrdinal(), "First instance should retain its own ordinal");
        assertEquals(200, second.getConfigSourceOrdinal(), "Second instance should retain its own ordinal");
        assertNotEquals(first.getConfigSourceOrdinal(), second.getConfigSourceOrdinal(), "Ordinals of different instances should not be equal when set differently");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ordinalScenarios")
    void testGetConfigSourceOrdinalVarious(String description, Integer initialOrdinal, Integer transformOrdinal, int expected, boolean isOriginalUnchanged) {
        // Build the initial ConfigValue (if initialOrdinal is null we do not call withConfigSourceOrdinal)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("test.prop");
        if (initialOrdinal != null) {
            builder = builder.withConfigSourceOrdinal(initialOrdinal);
        }
        // Add some unrelated attributes for the relevant cases
        if (description.contains("other attributes")) {
            builder = builder.withValue("someValue").withProfile("dev").withExtendedExpressionHandler("handler");
        }
        ConfigValue original = builder.build();
        ConfigValue finalInstance = original;
        // Apply a transformation if required (e.g., chaining or immutability scenarios)
        if (transformOrdinal != null) {
            // For the "chained calls" case we need to call withConfigSourceOrdinal twice on the builder.
            if (description.contains("chained calls")) {
                finalInstance = ConfigValue.builder().withName("test.prop").withConfigSourceOrdinal(// first call
                initialOrdinal).withConfigSourceOrdinal(// second call, should win
                transformOrdinal).build();
            } else {
                finalInstance = original.withConfigSourceOrdinal(transformOrdinal);
            }
        }
        // Verify the expected ordinal on the final instance
        assertEquals(expected, finalInstance.getConfigSourceOrdinal(), () -> "Ordinal mismatch for scenario: " + description);
        // If we are testing immutability, ensure the original instance kept its original value
        if (isOriginalUnchanged && transformOrdinal != null) {
            int originalExpected = (initialOrdinal != null) ? initialOrdinal : 0;
            assertEquals(originalExpected, original.getConfigSourceOrdinal(), () -> "Original instance should remain unchanged for scenario: " + description);
        }
    }
}
