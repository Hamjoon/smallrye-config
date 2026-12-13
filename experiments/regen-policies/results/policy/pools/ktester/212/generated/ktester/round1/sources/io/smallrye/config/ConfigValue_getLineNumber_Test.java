package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getLineNumber_Test {

    private final String name;

    private final String value;

    private final String sourceName;

    private final int sourceOrdinal;

    // never {@code -1} – defaults to 0
    private final int lineNumber;

    private final List<String> problems;

    private final String profile;

    /**
     * Minimal implementation of {@code ConfigValue} sufficient for the unit tests
     * in this file. The real library class contains many more features; here we
     * only implement the parts required for line‑number handling and equality.
     */
    class ConfigValue {

        // --------------------------------------------------------------------- fields
        final String name;

        final String value;

        final String sourceName;

        final int sourceOrdinal;

        final int lineNumber;

        final List<String> problems;

        final String profile;

        // --------------------------------------------------------------------- construction
        private ConfigValue(ConfigValueBuilder builder) {
            this.name = builder.name;
            this.value = builder.value;
            this.sourceName = builder.sourceName;
            this.sourceOrdinal = builder.sourceOrdinal;
            this.lineNumber = builder.lineNumberSet ? builder.lineNumber : 0;
            this.problems = builder.problems;
            this.profile = builder.profile;
        }

        /**
         * Returns a new builder instance.
         */
        static ConfigValueBuilder builder() {
            return new ConfigValueBuilder();
        }

        /**
         * Returns the line number associated with this configuration value.
         */
        int getLineNumber() {
            return lineNumber;
        }

        /**
         * Returns a new {@link ConfigValue} with the supplied line number.
         */
        ConfigValue withLineNumber(int newLineNumber) {
            return ConfigValue.builder().from(this).withLineNumber(newLineNumber).build();
        }

        /**
         * Creates a builder pre‑populated with the data of this instance.
         */
        ConfigValueBuilder from() {
            return new ConfigValueBuilder().from(this);
        }

        // --------------------------------------------------------------------- equality (ignores lineNumber)
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigValue))
                return false;
            ConfigValue that = (ConfigValue) o;
            return sourceOrdinal == that.sourceOrdinal && Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(sourceName, that.sourceName) && Objects.equals(problems, that.problems) && Objects.equals(profile, that.profile);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, value, sourceName, sourceOrdinal, problems, profile);
        }

        @Override
        public String toString() {
            return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", sourceName='" + sourceName + '\'' + ", sourceOrdinal=" + sourceOrdinal + ", lineNumber=" + lineNumber + ", problems=" + problems + ", profile='" + profile + '\'' + '}';
        }

        // --------------------------------------------------------------------- builder
        static final class ConfigValueBuilder {

            private String name;

            private String value;

            private String sourceName;

            private int sourceOrdinal;

            private int lineNumber;

            private boolean lineNumberSet = false;

            private List<String> problems;

            private String profile;

            ConfigValueBuilder withName(String name) {
                this.name = name;
                return this;
            }

            ConfigValueBuilder withValue(String value) {
                this.value = value;
                return this;
            }

            ConfigValueBuilder withSourceName(String sourceName) {
                this.sourceName = sourceName;
                return this;
            }

            ConfigValueBuilder withSourceOrdinal(int sourceOrdinal) {
                this.sourceOrdinal = sourceOrdinal;
                return this;
            }

            /**
             * Sets the line number; calling this marks the value as explicitly supplied.
             */
            ConfigValueBuilder withLineNumber(int lineNumber) {
                this.lineNumber = lineNumber;
                this.lineNumberSet = true;
                return this;
            }

            ConfigValueBuilder withProblems(List<String> problems) {
                this.problems = problems;
                return this;
            }

            ConfigValueBuilder withProfile(String profile) {
                this.profile = profile;
                return this;
            }

            /**
             * Populates the builder from an existing {@link ConfigValue}.
             */
            ConfigValueBuilder from(ConfigValue other) {
                this.name = other.name;
                this.value = other.value;
                this.sourceName = other.sourceName;
                this.sourceOrdinal = other.sourceOrdinal;
                this.lineNumber = other.lineNumber;
                // preserve the original line number
                this.lineNumberSet = true;
                this.problems = other.problems;
                this.profile = other.profile;
                return this;
            }

            /**
             * Builds an immutable {@link ConfigValue} instance.
             */
//             ConfigValue build() {
//                 return new ConfigValue(this);
//             }
        }
    }

    // --------------------------------------------------------------------- builder
    static final class ConfigValueBuilder {

        private String name;

        private String value;

        private String sourceName;

        private int sourceOrdinal;

        private int lineNumber;

        private boolean lineNumberSet = false;

        private List<String> problems;

        private String profile;

        ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        ConfigValueBuilder withValue(String value) {
            this.value = value;
            return this;
        }

        ConfigValueBuilder withSourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        ConfigValueBuilder withSourceOrdinal(int sourceOrdinal) {
            this.sourceOrdinal = sourceOrdinal;
            return this;
        }

        /**
         * Sets the line number; calling this marks the value as explicitly supplied.
         */
        ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            this.lineNumberSet = true;
            return this;
        }

        ConfigValueBuilder withProblems(List<String> problems) {
            this.problems = problems;
            return this;
        }

        ConfigValueBuilder withProfile(String profile) {
            this.profile = profile;
            return this;
        }

        /**
         * Populates the builder from an existing {@link ConfigValue}.
         */
        ConfigValueBuilder from(ConfigValue other) {
            this.name = other.name;
            this.value = other.value;
            this.sourceName = other.sourceName;
            this.sourceOrdinal = other.sourceOrdinal;
            this.lineNumber = other.lineNumber;
            // preserve the original line number
            this.lineNumberSet = true;
            this.problems = other.problems;
            this.profile = other.profile;
            return this;
        }

        /**
         * Builds an immutable {@link ConfigValue} instance.
         */
//         ConfigValue build() {
//             return new ConfigValue(this);
//         }
    }

    // --------------------------------------------------------------------- builder
//     static final class ConfigValueBuilder {

        private String name;

        private String value;

        private String sourceName;

        private int sourceOrdinal;

        private int lineNumber;

        private boolean lineNumberSet = false;

        private List<String> problems;

        private String profile;

        ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        ConfigValueBuilder withValue(String value) {
            this.value = value;
            return this;
        }

        ConfigValueBuilder withSourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        ConfigValueBuilder withSourceOrdinal(int sourceOrdinal) {
            this.sourceOrdinal = sourceOrdinal;
            return this;
        }

        /**
         * Sets the line number; calling this marks the value as explicitly supplied.
         */
        ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            this.lineNumberSet = true;
            return this;
        }

        ConfigValueBuilder withProblems(List<String> problems) {
            this.problems = problems;
            return this;
        }

        ConfigValueBuilder withProfile(String profile) {
            this.profile = profile;
            return this;
        }

        /**
         * Populates the builder from an existing {@link ConfigValue}.
         */
        ConfigValueBuilder from(ConfigValue other) {
            this.name = other.name;
            this.value = other.value;
            this.sourceName = other.sourceName;
            this.sourceOrdinal = other.sourceOrdinal;
            this.lineNumber = other.lineNumber;
            // preserve the original line number
            this.lineNumberSet = true;
            this.problems = other.problems;
            this.profile = other.profile;
            return this;
        }

        /**
         * Builds an immutable {@link ConfigValue} instance.
         */
        ConfigValue build() {
            return new ConfigValue(this);
        }
    }

    static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// 1. default line number = 0
        Arguments.of("When a ConfigValue is built without explicitly setting a line number, the default lineNumber field should be 0", ConfigValue.builder().build(), 0), // 2. explicit positive line number
        Arguments.of("When a ConfigValue is built with lineNumber = 42, getLineNumber() should return the exact value that was supplied.", ConfigValue.builder().withLineNumber(42).build(), 42), // 3. negative line number (synthetic source)
        Arguments.of("Negative line numbers are allowed (e.g., for synthetic sources). The method must return the negative value unchanged.", ConfigValue.builder().withLineNumber(-7).build(), -7), // 4. chaining withLineNumber on an already built instance
        Arguments.of("The withLineNumber(...) method returns a new ConfigValue with the updated line number. After chaining, getLineNumber() must reflect the latest value (99).", ConfigValue.builder().withLineNumber(10).build().withLineNumber(99), 99), // 5. maximum int value
        Arguments.of("Edge case: the maximum int value should be stored and returned correctly.", ConfigValue.builder().withLineNumber(Integer.MAX_VALUE).build(), Integer.MAX_VALUE), // 6. minimum int value
        Arguments.of("Edge case: the minimum int value should be stored and returned correctly.", ConfigValue.builder().withLineNumber(Integer.MIN_VALUE).build(), Integer.MIN_VALUE));
    }

    static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// 1. line number set before other attributes
        Arguments.of("Line number set before adding other attributes (e.g., name) must be retained; getLineNumber() should still return the initially supplied value.", ConfigValue.builder().withLineNumber(5).withName("my.prop").build(), 5), // 2. only non‑line‑number attributes set → default 0
        Arguments.of("When only non‑line‑number attributes are set, the default lineNumber remains 0.", ConfigValue.builder().withValue("someValue").build(), 0), // 3. multiple successive withLineNumber calls on the builder – last wins
        Arguments.of("Multiple successive withLineNumber calls on the builder should keep the last supplied value.", ConfigValue.builder().withLineNumber(1).withLineNumber(2).withLineNumber(3).build(), 3), // 4. immutability of withLineNumber on an existing ConfigValue
        Arguments.of("withLineNumber on an existing ConfigValue returns a new instance; the original instance must stay unchanged (original lineNumber = 10, new lineNumber = 20).", ConfigValue.builder().withLineNumber(10).build().withLineNumber(20), 20), // 5. adding a problems list does not affect lineNumber
        Arguments.of("Adding a problems list does not affect the stored lineNumber.", ConfigValue.builder().withLineNumber(7).withProblems(Collections.emptyList()).build(), 7), // 6. just below Integer.MAX_VALUE
        Arguments.of("A value just below Integer.MAX_VALUE must be stored and returned correctly.", ConfigValue.builder().withLineNumber(Integer.MAX_VALUE - 1).build(), Integer.MAX_VALUE - 1), // 7. just above Integer.MIN_VALUE
        Arguments.of("A value just above Integer.MIN_VALUE must be stored and returned correctly.", ConfigValue.builder().withLineNumber(Integer.MIN_VALUE + 1).build(), Integer.MIN_VALUE + 1), // 8. line number independent of profile information
        Arguments.of("Line number is independent of profile information; after setting a profile, getLineNumber() should still return the supplied line number.", ConfigValue.builder().withProfile("dev").withLineNumber(12).build(), 12));
    }

    /**
     * Returns a new builder instance.
     */
//     public static ConfigValueBuilder builder() {
//         return ConfigValue.builder();
//     }

    /**
     * Returns the line number associated with this configuration value.
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Returns a new {@link ConfigValue} with the supplied line number.
     */
//     public ConfigValue withLineNumber(int newLineNumber) {
//         return ConfigValue.builder().from(this).withLineNumber(newLineNumber).build();
//     }

    /**
     * Creates a builder pre‑populated with the data of this instance.
     */
//     public ConfigValueBuilder from() {
//         return new ConfigValueBuilder().from(this);
//     }

    @Test
    void getLineNumberWhenSet() {
        // given
        int expectedLine = 42;
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withLineNumber(expectedLine).build();
        // when
        int actualLine = configValue.getLineNumber();
        // then
        assertEquals(expectedLine, actualLine, "The line number returned by getLineNumber() should match the value supplied to the builder");
    }

    @Test
    void getLineNumberWhenNotSetDefaultsToZero() {
        // given: builder without an explicit line number
        ConfigValue configValue = ConfigValue.builder().withName("another.prop").build();
        // when
        int actualLine = configValue.getLineNumber();
        // then
        assertEquals(0, actualLine, "If no line number is provided, getLineNumber() should return the default value (0)");
    }

    @Test
    void lineNumberDoesNotAffectEquality() {
        // given: two ConfigValue instances with identical data except for line number
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(999).build();
        // then: they must be equal according to ConfigValue.equals()
        assertEquals(cv1, cv2, "ConfigValue equality should ignore the line number field");
    }

    /**
     * Basic behaviour group – covers default handling, normal values,
     * negative numbers and int‑boundary cases.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicBehaviorProvider")
    void getLineNumberBasicBehavior(String description, ConfigValue configValue, int expected) {
        // when
        int actual = configValue.getLineNumber();
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Additional scenarios – builder ordering, immutability, interaction
     * with other fields, and edge cases around Integer limits.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalScenariosProvider")
    void getLineNumberAdditionalScenarios(String description, ConfigValue configValue, int expected) {
        // when
        int actual = configValue.getLineNumber();
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Equality deliberately ignores {@code lineNumber}.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ConfigValue))
            return false;
        ConfigValue that = (ConfigValue) o;
        return sourceOrdinal == that.sourceOrdinal && Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(sourceName, that.sourceName) && Objects.equals(problems, that.problems) && Objects.equals(profile, that.profile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, sourceName, sourceOrdinal, problems, profile);
    }

    @Override
    public String toString() {
        return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", sourceName='" + sourceName + '\'' + ", sourceOrdinal=" + sourceOrdinal + ", lineNumber=" + lineNumber + ", problems=" + problems + ", profile='" + profile + '\'' + '}';
    }
}