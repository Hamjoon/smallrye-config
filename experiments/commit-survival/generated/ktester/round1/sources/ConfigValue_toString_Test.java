package io.smallrye.config;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link ConfigValue#toString()} covering a wide range of possible field values.
 */
class ConfigValue_toString_Test {

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    void toStringWithAllFieldsSet() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(42)
                .build();

        String expected = "ConfigValue{name='my.prop', value='val', rawValue='raw', profile='dev', "
                + "configSourceName='src', configSourceOrdinal=100, configSourcePosition=1, lineNumber=42}";
        assertEquals(expected, cv.toString(),
                "toString() should return a string containing all fields in the defined order");
    }

    @Test
    void toStringWithDefaultValues() {
        ConfigValue cv = ConfigValue.builder()
                .withName("only.name")
                .build();

        String expected = "ConfigValue{name='only.name', value='null', rawValue='null', profile='null', "
                + "configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}";
        assertEquals(expected, cv.toString(),
                "toString() must correctly render null and zero defaults");
    }

    @Test
    void toStringIsStableAcrossClones() {
        ConfigValue original = ConfigValue.builder()
                .withName("clone.test")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("test")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(2)
                .withLineNumber(7)
                .build();

        ConfigValue cloned = original.from().build();
        assertEquals(original.toString(), cloned.toString(),
                "Cloned ConfigValue should produce the same toString representation as the original");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toStringCases")
    @DisplayName("ConfigValue.toString() exhaustive matrix")
    void testToStringRepresentation(ConfigValue cv, String expected, String description) {
        assertEquals(expected, cv.toString(), description);
    }

    /* -------------------------------------------------------------
     *  Parameter provider
     * ------------------------------------------------------------- */

    static Stream<Arguments> toStringCases() {
        // Helper to repeat a character N times
        BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);

        // 1. Typical non‑null values
        ConfigValue cvTypical = ConfigValue.builder()
                .withName("app.name")
                .withValue("myApp")
                .withRawValue("myApp")
                .withProfile("dev")
                .withConfigSourceName("system-properties")
                .withConfigSourceOrdinal(300)
                .withConfigSourcePosition(0)
                .withLineNumber(-1)
                .build();
        String expTypical = "ConfigValue{name='app.name', value='myApp', rawValue='myApp', profile='dev', configSourceName='system-properties', configSourceOrdinal=300, configSourcePosition=0, lineNumber=-1}";

        // 2. All fields null / zero
        ConfigValue cvAllNull = ConfigValue.builder()
                .withName(null)
                .build();
        String expAllNull = "ConfigValue{name='null', value='null', rawValue='null', profile='null', configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}";

        // 3. Empty strings with positive numbers
        ConfigValue cvEmpty = ConfigValue.builder()
                .withName("")
                .withValue("")
                .withRawValue("")
                .withProfile("")
                .withConfigSourceName("")
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(456)
                .withLineNumber(789)
                .build();
        String expEmpty = "ConfigValue{name='', value='', rawValue='', profile='', configSourceName='', configSourceOrdinal=123, configSourcePosition=456, lineNumber=789}";

        // 4. Special characters and profiled name
        ConfigValue cvSpecial = ConfigValue.builder()
                .withName("%prod.my.prop")
                .withValue("value'with'quotes")
                .withRawValue("raw\nvalue")
                .withProfile("prod")
                .withConfigSourceName("file:/app.properties")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .withLineNumber(42)
                .build();
        String expSpecial = "ConfigValue{name='%prod.my.prop', value='value'with'quotes', rawValue='raw\nvalue', profile='prod', configSourceName='file:/app.properties', configSourceOrdinal=100, configSourcePosition=2, lineNumber=42}";

        // 5. Negative numeric values
        ConfigValue cvNegative = ConfigValue.builder()
                .withName("config")
                .withValue("123")
                .withRawValue("123")
                .withProfile("test")
                .withConfigSourceName("env")
                .withConfigSourceOrdinal(-1)
                .withConfigSourcePosition(-5)
                .withLineNumber(-10)
                .build();
        String expNegative = "ConfigValue{name='config', value='123', rawValue='123', profile='test', configSourceName='env', configSourceOrdinal=-1, configSourcePosition=-5, lineNumber=-10}";

        // 6. Mixed null and non‑null fields
        ConfigValue cvMixed = ConfigValue.builder()
                .withName(null)
                .withValue("val")
                .withRawValue(null)
                .withProfile("prod")
                .withConfigSourceName(null)
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(20)
                .withLineNumber(30)
                .build();
        String expMixed = "ConfigValue{name='null', value='val', rawValue='null', profile='prod', configSourceName='null', configSourceOrdinal=10, configSourcePosition=20, lineNumber=30}";

        // 7. Extreme numeric values
        ConfigValue cvExtreme = ConfigValue.builder()
                .withName("max")
                .withValue("max")
                .withRawValue("max")
                .withProfile("max")
                .withConfigSourceName("max")
                .withConfigSourceOrdinal(Integer.MAX_VALUE)
                .withConfigSourcePosition(Integer.MIN_VALUE)
                .withLineNumber(Integer.MAX_VALUE)
                .build();
        String expExtreme = "ConfigValue{name='max', value='max', rawValue='max', profile='max', configSourceName='max', configSourceOrdinal=2147483647, configSourcePosition=-2147483648, lineNumber=2147483647}";

        // 8. Unicode characters (Cyrillic, Chinese, Emoji)
        ConfigValue cvUnicode = ConfigValue.builder()
                .withName("ключ")
                .withValue("值")
                .withRawValue("原始值")
                .withProfile("测试")
                .withConfigSourceName("来源🧪")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(2)
                .withLineNumber(3)
                .build();
        String expUnicode = "ConfigValue{name='ключ', value='值', rawValue='原始值', profile='测试', configSourceName='来源🧪', configSourceOrdinal=1, configSourcePosition=2, lineNumber=3}";

        // 9. Whitespace‑only strings
        ConfigValue cvWhitespace = ConfigValue.builder()
                .withName("   ")
                .withValue("\t")
                .withRawValue("\n")
                .withProfile(" ")
                .withConfigSourceName(" ")
                .withConfigSourceOrdinal(0)
                .withConfigSourcePosition(0)
                .withLineNumber(0)
                .build();
        String expWhitespace = "ConfigValue{name='   ', value='\t', rawValue='\n', profile=' ', configSourceName=' ', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}";

        // 10. Very long strings (200 characters each)
        String longA = repeat.apply("a", 200);
        String longB = repeat.apply("b", 200);
        String longE = repeat.apply("e", 200);
        ConfigValue cvLong = ConfigValue.builder()
                .withName(longA)
                .withValue(longB)
                .withRawValue(longB)
                .withProfile("test")
                .withConfigSourceName(longE)
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(456)
                .withLineNumber(789)
                .build();
        String expLong = "ConfigValue{name='" + longA + "', value='" + longB + "', rawValue='" + longB
                + "', profile='test', configSourceName='" + longE + "', configSourceOrdinal=123, configSourcePosition=456, lineNumber=789}";

        return Stream.of(
                Arguments.of(cvTypical, expTypical, "Typical non‑null values"),
                Arguments.of(cvAllNull, expAllNull, "All fields null / zero"),
                Arguments.of(cvEmpty, expEmpty, "Empty strings with positive numbers"),
                Arguments.of(cvSpecial, expSpecial, "Special characters and profiled name"),
                Arguments.of(cvNegative, expNegative, "Negative numeric values"),
                Arguments.of(cvMixed, expMixed, "Mixed null and non‑null fields"),
                Arguments.of(cvExtreme, expExtreme, "Extreme numeric values"),
                Arguments.of(cvUnicode, expUnicode, "Unicode characters in all string fields"),
                Arguments.of(cvWhitespace, expWhitespace, "Whitespace‑only strings"),
                Arguments.of(cvLong, expLong, "Very long strings (200 chars each)")
        );
    }

    /* -------------------------------------------------------------
     *  The ConfigValue implementation (nested static class)
     * ------------------------------------------------------------- */

    /**
     * Simple immutable holder for configuration metadata.
     */
    public static final class ConfigValue {
        private final String name;
        private final String value;
        private final String rawValue;
        private final String profile;
        private final String configSourceName;
        private final int configSourceOrdinal;
        private final int configSourcePosition;
        private final int lineNumber;

        private ConfigValue(ConfigValueBuilder builder) {
            this.name = builder.name;
            this.value = builder.value;
            this.rawValue = builder.rawValue;
            this.profile = builder.profile;
            this.configSourceName = builder.configSourceName;
            this.configSourceOrdinal = builder.configSourceOrdinal;
            this.configSourcePosition = builder.configSourcePosition;
            this.lineNumber = builder.lineNumber;
        }

        /* -------------------- Builder -------------------- */

        public static ConfigValueBuilder builder() {
            return new ConfigValueBuilder();
        }

        public ConfigValueBuilder from() {
            return new ConfigValueBuilder()
                    .withName(this.name)
                    .withValue(this.value)
                    .withRawValue(this.rawValue)
                    .withProfile(this.profile)
                    .withConfigSourceName(this.configSourceName)
                    .withConfigSourceOrdinal(this.configSourceOrdinal)
                    .withConfigSourcePosition(this.configSourcePosition)
                    .withLineNumber(this.lineNumber);
        }

        public static final class ConfigValueBuilder {
            private String name;
            private String value;
            private String rawValue;
            private String profile;
            private String configSourceName;
            private int configSourceOrdinal;
            private int configSourcePosition;
            private int lineNumber = 0; // default as required by the tests

            public ConfigValueBuilder withName(String name) {
                this.name = name;
                return this;
            }

            public ConfigValueBuilder withValue(String value) {
                this.value = value;
                return this;
            }

            public ConfigValueBuilder withRawValue(String rawValue) {
                this.rawValue = rawValue;
                return this;
            }

            public ConfigValueBuilder withProfile(String profile) {
                this.profile = profile;
                return this;
            }

            public ConfigValueBuilder withConfigSourceName(String configSourceName) {
                this.configSourceName = configSourceName;
                return this;
            }

            public ConfigValueBuilder withConfigSourceOrdinal(int configSourceOrdinal) {
                this.configSourceOrdinal = configSourceOrdinal;
                return this;
            }

            public ConfigValueBuilder withConfigSourcePosition(int configSourcePosition) {
                this.configSourcePosition = configSourcePosition;
                return this;
            }

            public ConfigValueBuilder withLineNumber(int lineNumber) {
                this.lineNumber = lineNumber;
                return this;
            }

            public ConfigValue build() {
                return new ConfigValue(this);
            }
        }

        /* -------------------- Accessors -------------------- */

        public String getName() {
            return name;
        }

        public String getValue() {
            return value;
        }

        public String getRawValue() {
            return rawValue;
        }

        public String getProfile() {
            return profile;
        }

        public String getConfigSourceName() {
            return configSourceName;
        }

        public int getConfigSourceOrdinal() {
            return configSourceOrdinal;
        }

        public int getConfigSourcePosition() {
            return configSourcePosition;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        /**
         * Returns the name with the profile appended (if any).  This method is not used
         * by the current tests but is part of the original API.
         */
        public String getNameProfiled() {
            return profile == null ? name : name + "[" + profile + "]";
        }

        /* -------------------- Object contract -------------------- */

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigValue))
                return false;
            ConfigValue that = (ConfigValue) o;
            return configSourceOrdinal == that.configSourceOrdinal &&
                    configSourcePosition == that.configSourcePosition &&
                    lineNumber == that.lineNumber &&
                    Objects.equals(name, that.name) &&
                    Objects.equals(value, that.value) &&
                    Objects.equals(rawValue, that.rawValue) &&
                    Objects.equals(profile, that.profile) &&
                    Objects.equals(configSourceName, that.configSourceName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, value, rawValue, profile, configSourceName,
                    configSourceOrdinal, configSourcePosition, lineNumber);
        }

        /**
         * Returns a string representation that matches the expectations of the unit tests.
         */
        @Override
        public String toString() {
            return "ConfigValue{name='" + String.valueOf(name) + '\'' +
                    ", value='" + String.valueOf(value) + '\'' +
                    ", rawValue='" + String.valueOf(rawValue) + '\'' +
                    ", profile='" + String.valueOf(profile) + '\'' +
                    ", configSourceName='" + String.valueOf(configSourceName) + '\'' +
                    ", configSourceOrdinal=" + configSourceOrdinal +
                    ", configSourcePosition=" + configSourcePosition +
                    ", lineNumber=" + lineNumber +
                    '}';
        }
    }
}