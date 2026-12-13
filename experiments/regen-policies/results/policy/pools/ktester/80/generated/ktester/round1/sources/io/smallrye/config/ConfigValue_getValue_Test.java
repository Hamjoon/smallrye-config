package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ConfigValue_getValue_Test {

    private ConfigValue.ConfigValueBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Obtain a fresh builder for each test to avoid cross‑test contamination
        builder = ConfigValue.builder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the garbage collector in long test suites
        builder = null;
    }

    /**
     * Supplies a variety of strings that represent edge cases for {@code getValue()}.
     * Each argument consists of the string to set via the builder and a short description
     * (used only for readability in the test name).
     */
    private static Stream<Arguments> edgeCaseValues() {
        return Stream.of(Arguments.of("", "empty string"), Arguments.of("   ", "whitespace‑only string"), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "large 100‑character string"), Arguments.of("!@#$%^&*()_+-=[]{}|;':\\\",./<>?", "string with many special characters"), Arguments.of("こんにちは世界", "Unicode Japanese characters"));
    }

    @Test
    void getValueReturnsConfiguredValue() {
        // given
        final String expected = "myValue";
        final ConfigValue configValue = builder.withName("some.prop").withValue(expected).build();
        // when
        final String actual = configValue.getValue();
        // then
        assertEquals(expected, actual, "ConfigValue#getValue() should return the value set via the builder");
    }

    @Test
    void getValueReturnsNullWhenNotSet() {
        // given – builder without a call to withValue(...)
        final ConfigValue configValue = builder.withName("another.prop").build();
        // when
        final String actual = configValue.getValue();
        // then
        assertNull(actual, "ConfigValue#getValue() should return null when no value was supplied");
    }

    @Test
    void getValueIsIndependentFromOtherFields() {
        // given – set many other fields but keep value distinct
        final ConfigValue configValue = builder.withName("complex.prop").withValue("value123").withConfigSourceName("mySource").withConfigSourceOrdinal(500).withConfigSourcePosition(2).withLineNumber(42).withProfile("dev").build();
        // when
        final String actual = configValue.getValue();
        // then
        assertEquals("value123", actual, "The value returned must match the one supplied, regardless of other metadata");
    }

    @ParameterizedTest(name = "getValue returns the exact string for {1}")
    @MethodSource("edgeCaseValues")
    void getValueReturnsExactEdgeCaseString(String valueToSet, String description) {
        // given
        final ConfigValue configValue = builder.withName("edge.case.prop").withValue(valueToSet).build();
        // when
        final String actual = configValue.getValue();
        // then
        assertEquals(valueToSet, actual, () -> "ConfigValue#getValue() should return the exact " + description + " that was supplied");
    }

    @Test
    void withValueDoesNotMutateOriginalInstance() {
        // given – original ConfigValue with a known value
        final ConfigValue original = builder.withName("immutable.prop").withValue("original").build();
        // when – create a new instance with a different value
        final ConfigValue mutated = original.withValue("new");
        // then – original must stay unchanged
        assertEquals("original", original.getValue(), "Original ConfigValue must retain its original value after withValue() is called");
        // and – the new instance must contain the new value
        assertEquals("new", mutated.getValue(), "ConfigValue returned by withValue() should contain the new value");
        // also – they must be distinct objects
        assertNotSame(original, mutated, "withValue() should return a new ConfigValue instance, not modify the existing one");
    }

    @Test
    void withValueReturnsInstanceHavingCorrectValue() {
        // given – start from a ConfigValue without a value
        final ConfigValue base = builder.withName("base.prop").build();
        // when – set a value using the immutable withValue() method
        final ConfigValue withNewValue = base.withValue("new");
        // then – the returned instance reports the new value
        assertEquals("new", withNewValue.getValue(), "The ConfigValue produced by withValue(\"new\") must return \"new\" from getValue()");
    }
}
