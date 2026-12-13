package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getLineNumber_Test {

    private static Stream<Arguments> provideVariousLineNumbers() {
        return Stream.of(// positive
        Arguments.of(42), // negative
        Arguments.of(-5), // upper bound
        Arguments.of(Integer.MAX_VALUE), // lower bound
        Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideChainedLineNumbers() {
        return Stream.of(Arguments.of(5, 10, 10), Arguments.of(0, -7, -7));
    }

    /**
     * Verify that a newly built {@link ConfigValue} without an explicit line number
     * returns the default value (0). The builder initialises the primitive {@code int}
     * field to {@code 0}, therefore {@code getLineNumber()} should reflect that.
     */
    @Test
    void defaultLineNumberIsZero() {
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").build();
        assertEquals(0, configValue.getLineNumber(), "When no line number is set, getLineNumber() should return 0");
    }

    /**
     * Verify that the line number set via the builder is correctly returned by
     * {@link ConfigValue#getLineNumber()}.
     */
    @Test
    void customLineNumberIsReturned() {
        int expectedLine = 42;
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withLineNumber(expectedLine).build();
        assertEquals(expectedLine, configValue.getLineNumber(), "getLineNumber() should return the value supplied to withLineNumber()");
    }

    /**
     * Ensure that changing the line number does not affect equality of two
     * {@link ConfigValue} instances (as defined by the class contract). This
     * indirectly confirms that the line number field is not part of the
     * {@code equals()} implementation, but the primary purpose of the test is
     * to exercise the getter after mutation.
     */
    @Test
    void lineNumberDoesNotInfluenceEqualityButGetterWorks() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(99).build();
        // Equality should hold despite different line numbers
        assertEquals(cv1, cv2, "ConfigValue equality should ignore lineNumber");
        // However, each instance must still report its own line number correctly
        assertEquals(1, cv1.getLineNumber(), "First instance should return its line number");
        assertEquals(99, cv2.getLineNumber(), "Second instance should return its line number");
    }

    @ParameterizedTest(name = "{index} ⇒ lineNumber={0}")
    @MethodSource("provideVariousLineNumbers")
    void lineNumberReturnsProvidedValue(int lineNumber) {
        ConfigValue cv = ConfigValue.builder().withName("some.prop").withLineNumber(lineNumber).build();
        assertEquals(lineNumber, cv.getLineNumber(), "getLineNumber() should return the value supplied to withLineNumber()");
    }

    @Test
    void immutabilityLineNumberChange() {
        // original instance with lineNumber = 10
        ConfigValue original = ConfigValue.builder().withName("my.prop").withLineNumber(10).build();
        // new instance with lineNumber = 20
        ConfigValue changed = original.withLineNumber(20);
        assertEquals(10, original.getLineNumber(), "Original instance must keep its original line number");
        assertEquals(20, changed.getLineNumber(), "New instance must reflect the line number supplied to withLineNumber()");
    }

    @ParameterizedTest(name = "{index} ⇒ first={0}, second={1} → expected={2}")
    @MethodSource("provideChainedLineNumbers")
    void builderChainingOverrides(int firstLineNumber, int secondLineNumber, int expected) {
        ConfigValue cv = ConfigValue.builder().withName("some.prop").withLineNumber(firstLineNumber).withLineNumber(// second call should win
        secondLineNumber).build();
        assertEquals(expected, cv.getLineNumber(), "The last withLineNumber() call must overwrite earlier values");
    }

    @Test
    void immutabilityOtherFieldsPreserved() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("123").withLineNumber(3).build();
        ConfigValue changed = original.withLineNumber(8);
        // line numbers differ
        assertEquals(3, original.getLineNumber(), "Original line number must stay 3");
        assertEquals(8, changed.getLineNumber(), "Changed line number must be 8");
        // other fields stay identical
        assertEquals(original.getName(), changed.getName(), "Name must be unchanged");
        assertEquals(original.getValue(), changed.getValue(), "Value must be unchanged");
    }

    @Test
    void immutabilityProfilePreserved() {
        // Build a ConfigValue that has a profiled name (e.g. %dev.my.prop)
        ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withLineNumber(15).build();
        ConfigValue changed = original.withLineNumber(30);
        // line numbers differ
        assertEquals(15, original.getLineNumber(), "Original line number must stay 15");
        assertEquals(30, changed.getLineNumber(), "Changed line number must be 30");
        // profiling information must stay the same
        assertEquals(original.getName(), changed.getName(), "Profiled name must be unchanged");
        // getProfile() returns the profile part (e.g. "%dev")
        assertEquals(original.getProfile(), changed.getProfile(), "Profile must be unchanged after withLineNumber");
    }
}