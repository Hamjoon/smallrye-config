package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

class ConfigValue_withValue_Test {

    private ConfigValue original;

    @BeforeEach
    void setupBeforeEach() {
        // Build a baseline ConfigValue that contains a variety of fields.
        original = ConfigValue.builder().withName("my.prop").withValue("oldValue").withRawValue("oldRaw").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(5).withLineNumber(42).withExtendedExpressionHandler("handler").noProblems().build();
    }

    /**
     * Supplies the data for {@link #withValueNormal(ConfigValue, String)}.
     * The case mirrors the JSON description:
     * <pre>
     *   original = ConfigValue.builder()
     *               .withName("app.timeout")
     *               .withValue("30")
     *               .withRawValue("30raw")
     *               .withProfile("prod")
     *               .withConfigSourceName("source")
     *               .withConfigSourceOrdinal(100)
     *               .withConfigSourcePosition(1)
     *               .withLineNumber(10)
     *               .withExtendedExpressionHandler("handler")
     *               .noProblems()
     *               .build();
     *   newValue = "60";
     * </pre>
     */
    private static Stream<Arguments> provideWithValueNormalCases() {
        ConfigValue base = ConfigValue.builder().withName("app.timeout").withValue("30").withRawValue("30raw").withProfile("prod").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(10).withExtendedExpressionHandler("handler").noProblems().build();
        return Stream.of(Arguments.of(base, "60"));
    }

    @Test
    void withValueCreatesNewInstanceWithNewValue() {
        ConfigValue newValue = original.withValue("newValue");
        // A new instance must be returned
        assertNotSame(original, newValue);
        // The name and other metadata must stay identical
        assertEquals(original.getName(), newValue.getName());
        assertEquals(original.getRawValue(), newValue.getRawValue());
        assertEquals(original.getProfile(), newValue.getProfile());
        assertEquals(original.getSourceName(), newValue.getSourceName());
        assertEquals(original.getSourceOrdinal(), newValue.getSourceOrdinal());
        // The value must be replaced with the supplied one
        assertEquals("newValue", newValue.getValue());
        // Original instance must remain unchanged
        assertEquals("oldValue", original.getValue());
    }

    @Test
    void withValuePreservesAllOtherFields() {
        ConfigValue mutated = original.withValue("anotherValue");
        assertEquals("my.prop", mutated.getName());
        assertEquals("oldRaw", mutated.getRawValue());
        assertEquals("dev", mutated.getProfile());
        assertEquals("mySource", mutated.getSourceName());
        assertEquals(123, mutated.getSourceOrdinal());
        assertEquals(5, mutated.getConfigSourcePosition());
        assertEquals(42, mutated.getLineNumber());
        assertEquals("handler", mutated.getExtendedExpressionHandler());
    }

    @Test
    void withValueKeepsValueNullWhenProblemsExist() {
        // Create a ConfigValue that contains a problem (using a mock Problem instance)
        ConfigValidationException.Problem mockProblem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problems = Collections.singletonList(mockProblem);
        ConfigValue withProblem = ConfigValue.builder().withName("my.prop").withValue("initial").withProblems(// registers a problem list
        problems).build();
        // Because a problem is present, the builder will nullify the value during build()
        assertNull(withProblem.getValue());
        // Calling withValue must not magically clear the problems; the resulting value should still be null
        ConfigValue afterWithValue = withProblem.withValue("newValue");
        assertNull(afterWithValue.getValue());
        // The original instance must stay unchanged (still null)
        assertNull(withProblem.getValue());
    }

    /**
     * Parameterised test that implements the JSON test case {@code withValue_normal}.
     * It verifies that a normal, non‑null value can be replaced while all other
     * attributes stay exactly the same and the original instance is left untouched.
     */
    @ParameterizedTest(name = "{index}: replace value of ''{0}.getName()''")
    @MethodSource("provideWithValueNormalCases")
    void withValueNormal(ConfigValue base, String newValue) {
        // Act
        ConfigValue result = base.withValue(newValue);
        // Assert a new instance is created
        assertNotSame(base, result, "withValue should return a new ConfigValue instance");
        // Core contract: name unchanged, value replaced
        assertEquals(base.getName(), result.getName(), "Name must be preserved");
        assertEquals(newValue, result.getValue(), "Value must be replaced with the supplied one");
        // All other metadata must be identical
        assertEquals(base.getRawValue(), result.getRawValue(), "Raw value must be preserved");
        assertEquals(base.getProfile(), result.getProfile(), "Profile must be preserved");
        assertEquals(base.getSourceName(), result.getSourceName(), "Source name must be preserved");
        assertEquals(base.getSourceOrdinal(), result.getSourceOrdinal(), "Source ordinal must be preserved");
        assertEquals(base.getConfigSourcePosition(), result.getConfigSourcePosition(), "Source position must be preserved");
        assertEquals(base.getLineNumber(), result.getLineNumber(), "Line number must be preserved");
        assertEquals(base.getExtendedExpressionHandler(), result.getExtendedExpressionHandler(), "Extended expression handler must be preserved");
        // Original instance must remain unchanged
        assertEquals("30", base.getValue(), "Original ConfigValue must keep its original value");
    }
}
