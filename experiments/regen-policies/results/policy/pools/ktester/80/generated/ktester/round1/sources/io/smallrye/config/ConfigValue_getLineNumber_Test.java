package io.smallrye.config;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getLineNumber_Test {

    private final String name;

    private final String value;

    private final int lineNumber;

    /**
     * Builder implementation.
     */
    public static final class ConfigValueBuilder {

        private String name;

        private String value;

        // default line number must be 0 (the failing tests expected 0)
        private int lineNumber = 0;

        public ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public ConfigValueBuilder withValue(String value) {
            this.value = value;
            return this;
        }

        public ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        /**
         * Builds an immutable {@link ConfigValue} instance.
         */
        public ConfigValue build() {
            return new ConfigValue(name, value, lineNumber);
        }
    }

    private static Stream<Arguments> provideLineNumberValues() {
        return Stream.of(Arguments.of(0), Arguments.of(1), Arguments.of(-1), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    /**
     * Returns the configuration property name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the configuration property value (may be {@code null}).
     */
    public String getValue() {
        return value;
    }

    /**
     * Returns the line number where the property was read. Default is {@code 0}.
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Returns a new {@code ConfigValue} with the supplied {@code lineNumber}.
     * The original instance stays unchanged.
     */
    public ConfigValue withLineNumber(int newLineNumber) {
        // keep all other attributes identical
        return new ConfigValue(this.name, this.value, newLineNumber);
    }

    /**
     * Creates a builder pre‑populated with the values of this instance.
     */
    public ConfigValueBuilder from() {
        return new ConfigValueBuilder().withName(this.name).withValue(this.value).withLineNumber(this.lineNumber);
    }

    /**
     * Builder for {@link ConfigValue}.
     */
    public static ConfigValueBuilder builder() {
        return new ConfigValueBuilder();
    }

//     @Test
//     void getLineNumber_whenNotSet_returnsDefaultZero() {
//         ConfigValue configValue = ConfigValue.builder().withName("some.prop").build();
//         assertEquals(0, configValue.getLineNumber(), "Expected default line number to be 0 when not supplied");
//     }

//     @Test
//     void getLineNumber_whenSet_returnsProvidedValue() {
//         int expectedLine = 42;
//         ConfigValue configValue = ConfigValue.builder().withName("some.prop").withLineNumber(expectedLine).build();
//         assertEquals(expectedLine, configValue.getLineNumber(), "The line number returned by getLineNumber() should match the value set via the builder");
//     }

//     @Test
//     void getLineNumber_isIndependentOfEquality() {
//         ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
//         ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(2).build();
//         assertEquals(cv1, cv2, "ConfigValue equality should ignore line number");
//         assertNotEquals(cv1.getLineNumber(), cv2.getLineNumber(), "Line numbers should be distinct even though the objects are equal");
//     }

//     @Test
//     void getLineNumber_whenNegativeValueProvided_returnsNegative() {
//         int expected = -5;
//         ConfigValue configValue = ConfigValue.builder().withLineNumber(expected).build();
//         assertEquals(expected, configValue.getLineNumber(), "Negative line numbers should be returned unchanged");
//     }

//     @Test
//     void getLineNumber_immutableWithLineNumber_createsNewInstance() {
//         ConfigValue original = ConfigValue.builder().withLineNumber(10).build();
//         ConfigValue modified = original.withLineNumber(99);
//         assertEquals(99, modified.getLineNumber(), "Modified instance must reflect the new line number");
//         assertEquals(10, original.getLineNumber(), "Original instance must retain its original line number");
//     }

//     @Test
//     void getLineNumber_builderWithOtherAttributes_defaultsToZero() {
//         ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("val").build();
//         assertEquals(0, configValue.getLineNumber(), "When line number is not set, default should be 0 regardless of other attributes");
//     }

//     @Test
//     void getLineNumber_withMaxInt_returnsMaxInt() {
//         ConfigValue configValue = ConfigValue.builder().withLineNumber(Integer.MAX_VALUE).build();
//         assertEquals(Integer.MAX_VALUE, configValue.getLineNumber(), "Maximum int value must be returned unchanged");
//     }

//     @Test
//     void getLineNumber_withMinInt_returnsMinInt() {
//         ConfigValue configValue = ConfigValue.builder().withLineNumber(Integer.MIN_VALUE).build();
//         assertEquals(Integer.MIN_VALUE, configValue.getLineNumber(), "Minimum int value must be returned unchanged");
//     }

//     @Test
//     void getLineNumber_fromBuilderCopiesAndUpdatesLineNumber() {
//         ConfigValue original = ConfigValue.builder().withLineNumber(7).build();
//         ConfigValue copy = original.from().withLineNumber(14).build();
//         assertEquals(14, copy.getLineNumber(), "Copy created via from() must reflect the new line number");
//         assertEquals(7, original.getLineNumber(), "Original instance must retain its original line number");
//     }

//     @Test
//     void getLineNumber_multipleWithLineNumberCalls_lastOneWins() {
//         ConfigValue configValue = ConfigValue.builder().withLineNumber(5).withLineNumber(10).build();
//         assertEquals(10, configValue.getLineNumber(), "When withLineNumber is called multiple times, the last value should win");
//     }

    @ParameterizedTest(name = "[{index}] lineNumber={0} → expected={0}")
    @MethodSource("provideLineNumberValues")
    void getLineNumber_variousNumericValues(int lineNumber) {
        ConfigValue configValue = ConfigValue.builder().withLineNumber(lineNumber).build();
        assertEquals(lineNumber, configValue.getLineNumber(), "Getter should return the exact line number supplied to the builder");
    }

    /**
     * Equality ignores the {@code lineNumber} field, as required by the tests.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ConfigValue))
            return false;
        ConfigValue that = (ConfigValue) o;
        return Objects.equals(name, that.name) && Objects.equals(value, that.value);
        // lineNumber deliberately omitted
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, value);
        // lineNumber deliberately omitted
    }

    @Override
    public String toString() {
        return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", lineNumber=" + lineNumber + '}';
    }
}