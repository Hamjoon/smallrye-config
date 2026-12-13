package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getConfigSourceOrdinal_Test {

    private static Stream<Arguments> ordinalProvider() {
        return Stream.of(// ordinary positive value
        Arguments.of(100, 100), // negative value (edge case)
        Arguments.of(-1, -1), // explicit zero (default case)
        Arguments.of(0, 0));
    }

    private static Stream<Arguments> extremeOrdinalProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    /**
     * Verify that the ordinal supplied through the builder is returned unchanged by
     * {@link ConfigValue#getConfigSourceOrdinal()}.
     */
    @Test
    void getConfigSourceOrdinal_returnsConfiguredValue() {
        int expectedOrdinal = 1234;
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withConfigSourceOrdinal(expectedOrdinal).build();
        assertEquals(expectedOrdinal, configValue.getConfigSourceOrdinal(), "ConfigValue#getConfigSourceOrdinal() should return the ordinal set via the builder");
    }

    /**
     * When no ordinal is explicitly set, the builder leaves the field at its default
     * primitive value (0). This test confirms that behaviour.
     */
    @Test
    void getConfigSourceOrdinal_defaultsToZeroWhenNotSet() {
        ConfigValue configValue = ConfigValue.builder().withName("another.prop").build();
        assertEquals(0, configValue.getConfigSourceOrdinal(), "If the ordinal is not supplied, the default primitive value (0) must be returned");
    }

    /**
     * {@link ConfigValue#getSourceOrdinal()} is defined to delegate to
     * {@link ConfigValue#getConfigSourceOrdinal()}. This test ensures the delegation
     * works and both methods stay in sync.
     */
    @Test
    void getSourceOrdinal_delegatesToGetConfigSourceOrdinal() {
        int ordinal = 777;
        ConfigValue configValue = ConfigValue.builder().withName("delegation.prop").withConfigSourceOrdinal(ordinal).build();
        assertEquals(ordinal, configValue.getConfigSourceOrdinal(), "Direct call to getConfigSourceOrdinal() should return the configured ordinal");
        assertEquals(ordinal, configValue.getSourceOrdinal(), "getSourceOrdinal() must delegate to getConfigSourceOrdinal()");
    }

    /**
     * Ensure that two ConfigValue instances with the same ordinal are considered
     * equal irrespective of the ordinal value (equality is based on name, value,
     * etc.). This indirectly confirms that the ordinal does not affect {@code equals}
     * but is still correctly stored.
     */
    @Test
    void equalsIgnoresConfigSourceOrdinal() {
        ConfigValue cv1 = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(999).build();
        assertEquals(cv1, cv2, "ConfigValue equality should not be impacted by the config source ordinal");
        assertEquals(cv1.getConfigSourceOrdinal(), 1);
        assertEquals(cv2.getConfigSourceOrdinal(), 999);
    }

    /**
     * Parameterised test for ordinary, zero and negative ordinal values.
     */
    @ParameterizedTest(name = "[{index}] ordinal={0}")
    @MethodSource("ordinalProvider")
    void getConfigSourceOrdinal_variousValues(int suppliedOrdinal, int expectedOrdinal) {
        ConfigValue cv = ConfigValue.builder().withName("test.prop").withConfigSourceOrdinal(suppliedOrdinal).build();
        assertEquals(expectedOrdinal, cv.getConfigSourceOrdinal(), "ConfigValue#getConfigSourceOrdinal() should return the ordinal set via the builder");
    }

    /**
     * Parameterised test for the extreme integer bounds.
     */
    @ParameterizedTest(name = "[{index}] extremeOrdinal={0}")
    @MethodSource("extremeOrdinalProvider")
    void getConfigSourceOrdinal_extremeValues(int extremeOrdinal, int expectedOrdinal) {
        ConfigValue cv = ConfigValue.builder().withName("extreme.prop").withConfigSourceOrdinal(extremeOrdinal).build();
        assertEquals(expectedOrdinal, cv.getConfigSourceOrdinal(), "ConfigValue#getConfigSourceOrdinal() must correctly handle extreme int values");
    }

    /**
     * Verify that {@code withConfigSourceOrdinal} returns a new immutable instance.
     * The original instance must retain its original ordinal while the new instance
     * reflects the updated value.
     */
    @Test
    void withConfigSourceOrdinal_immutability() {
        int originalOrdinal = 10;
        int updatedOrdinal = 20;
        ConfigValue original = ConfigValue.builder().withName("immutable.prop").withConfigSourceOrdinal(originalOrdinal).build();
        ConfigValue updated = original.withConfigSourceOrdinal(updatedOrdinal);
        // Original must stay unchanged
        assertEquals(originalOrdinal, original.getConfigSourceOrdinal(), "Original ConfigValue should keep its initial ordinal");
        // Updated instance must reflect the new ordinal
        assertEquals(updatedOrdinal, updated.getConfigSourceOrdinal(), "Result of withConfigSourceOrdinal should expose the new ordinal");
    }

    /**
     * Ensure that invoking other mutator methods does not alter the stored ordinal.
     */
    @Test
    void getConfigSourceOrdinal_unaffectedByOtherWithMethods() {
        int ordinal = 5;
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("someValue").withLineNumber(42).withConfigSourceOrdinal(ordinal).build();
        // Call other mutators after the ordinal has been set
        ConfigValue afterMutations = cv.withName("my.prop.changed").withValue("otherValue").withLineNumber(99);
        assertEquals(ordinal, afterMutations.getConfigSourceOrdinal(), "Ordinal must remain unchanged after calling other with* methods");
    }
}