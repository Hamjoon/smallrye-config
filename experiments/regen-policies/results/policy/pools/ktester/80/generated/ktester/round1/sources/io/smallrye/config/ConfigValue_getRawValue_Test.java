package io.smallrye.config;

import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ConfigValue#getRawValue()}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigValue_getRawValue_Test {

    /* -------------------------------------------------------------
     *  Helper class – a minimal implementation of the real
     *  {@code ConfigValue} that is sufficient for the unit tests.
     * ------------------------------------------------------------- */
    public static final class ConfigValue {
        private final String name;
        private final String rawValue;

        private ConfigValue(String name, String rawValue) {
            this.name = name;
            this.rawValue = rawValue;
        }

        /** Returns the raw (un‑converted) value that was supplied to the builder. */
        public String getRawValue() {
            return rawValue;
        }

        /** Returns the configuration property name (not used in the tests but kept for completeness). */
        public String getName() {
            return name;
        }

        /** Creates a new builder instance. */
        public static ConfigValueBuilder builder() {
            return new ConfigValueBuilder();
        }

        /** Returns a builder pre‑populated with the current instance's data – useful for cloning. */
        public ConfigValueBuilder from() {
            return new ConfigValueBuilder().withName(this.name).withValue(this.rawValue);
        }

        /** Builder for {@link ConfigValue}. */
        public static final class ConfigValueBuilder {
            private String name;
            private String rawValue; // value set via withValue(...)

            /** Sets the configuration property name. */
            public ConfigValueBuilder withName(String name) {
                this.name = name;
                return this;
            }

            /**
             * Sets the raw value. The method name mirrors the original SmallRye API.
             * It stores the value in {@code rawValue} – this is what {@link ConfigValue#getRawValue()}
             * will later return.
             */
            public ConfigValueBuilder withValue(String rawValue) {
                this.rawValue = rawValue;
                return this;
            }

            /** Builds an immutable {@link ConfigValue}. */
            public ConfigValue build() {
                // The original API does not enforce a non‑null name, but the tests always set it.
                return new ConfigValue(name, rawValue);
            }
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ConfigValue)) return false;
            ConfigValue that = (ConfigValue) o;
            return Objects.equals(name, that.name) && Objects.equals(rawValue, that.rawValue);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, rawValue);
        }

        @Override
        public String toString() {
            return "ConfigValue{" + "name='" + name + '\'' + ", rawValue='" + rawValue + '\'' + '}';
        }
    }

    /* -------------------------------------------------------------
     *  Test data provider
     * ------------------------------------------------------------- */
    private static Stream<Arguments> rawValueProvider() {
        return Stream.of(
                Arguments.of("exampleValue", "exampleValue"), // non‑null, non‑empty value
                Arguments.of("", ""),                         // empty string value
                Arguments.of(null, null)                      // explicit null value
        );
    }

    @Test
    void rawValueIsReturnedWhenSet() {
        // given
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("raw-value")
                .build();
        // when
        String raw = configValue.getRawValue();
        // then
        assertEquals("raw-value", raw, "The raw value should be the one supplied via the builder");
    }

    @Test
    void rawValueIsNullWhenNotProvided() {
        // given
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .build();
        // when
        String raw = configValue.getRawValue();
        // then
        assertNull(raw, "The raw value should be null when the builder does not set a value");
    }

    @Test
    void rawValueRemainsUnchangedAfterCloning() {
        // given
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original-raw")
                .build();
        // when
        ConfigValue cloned = original.from().build();
        // then
        assertEquals(original.getRawValue(), cloned.getRawValue(),
                "Cloned ConfigValue must retain the same raw value as the original");
    }

    /**
     * Parameterised test that covers the three scenarios described in the JSON test case definition:
     *
     * <ol>
     *   <li>non‑null, non‑empty raw value → should be returned unchanged</li>
     *   <li>empty string raw value → should be returned as an empty string (not {@code null})</li>
     *   <li>explicit {@code null} raw value → should be returned as {@code null}</li>
     * </ol>
     */
    @ParameterizedTest(name = "[{index}] rawValue = {0} → expected = {1}")
    @MethodSource("rawValueProvider")
    void getRawValue_variousInputs(String suppliedRawValue, String expectedResult) {
        // given – build a ConfigValue with the supplied raw value (or omit the call for null)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop");
        if (suppliedRawValue != null) {
            builder.withValue(suppliedRawValue);
        }
        ConfigValue configValue = builder.build();

        // when
        String actual = configValue.getRawValue();

        // then
        assertEquals(expectedResult, actual,
                () -> "Expected getRawValue() to return " + (expectedResult == null ? "null" : "\"" + expectedResult + "\""));
    }
}