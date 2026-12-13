package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Map;
import java.util.Collections;

class SmallRyeConfig_isPropertyPresent_Test {

    /**
     * Simple {@link ConfigSource} implementation that holds a single key/value pair.
     */
    private static final class SimpleConfigSource implements ConfigSource {

        private final String key;

        private final String value;

        SimpleConfigSource(String key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap(key, value);
        }

        @Override
        public String getValue(String propertyName) {
            return key.equals(propertyName) ? value : null;
        }

        @Override
        public String getName() {
            return "SimpleConfigSource[" + key + "]";
        }

        @Override
        public int getOrdinal() {
            // Default ordinal for test sources
            return 100;
        }
    }

    private static Stream<Arguments> basicValueHandling() {
        return Stream.of(// non‑empty value → true
        Arguments.of("app.timeout", true), // empty string → false
        Arguments.of("app.empty", false), // missing property → false
        Arguments.of("app.missing", false), // literal "0" → true
        Arguments.of("app.zero", true), // literal "null" → true
        Arguments.of("app.literalNull", true), // expression placeholder (no expansion) → true
        Arguments.of("app.expr", true), // empty expression placeholder → true
        Arguments.of("app.expr.empty", true), // whitespace‑only value → true
        Arguments.of("app.whitespace", true));
    }

    /**
     * Shortcut for {@link KeyValuesConfigSource#config(String, String)} used
     * throughout the test class.
     */
//     private static KeyValuesConfigSource config(String key, String value) {
//         return new SimpleConfigSource(key, value);
//     }

    @Test
    void propertyPresentWithNonEmptyValue() {
        // given – a config containing a property with a non‑empty value
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "someValue")).build();
        // when
        boolean present = config.isPropertyPresent("my.prop");
        // then
        assertTrue(present, "Property with a non‑empty value should be reported as present");
    }

    @Test
    void propertyPresentWithEmptyValue() {
        // given – a config containing a property whose value is the empty string
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.prop", "")).build();
        // when
        boolean present = config.isPropertyPresent("empty.prop");
        // then
        assertFalse(present, "Property with an empty value should be reported as not present");
    }

    @Test
    void propertyNotPresent() {
        // given – a config that does not contain the queried property at all
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        // when
        boolean present = config.isPropertyPresent("missing.prop");
        // then
        assertFalse(present, "Missing property should be reported as not present");
    }

    @ParameterizedTest(name = "[{index}] name={0} → expected={1}")
    @MethodSource("basicValueHandling")
    void isPropertyPresent_basic(String propertyName, boolean expected) {
        // given – a config containing the property with the appropriate value
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// non‑empty value
        config("app.timeout", "30s"), // empty value
        config("app.empty", ""), // literal zero
        config("app.zero", "0"), // literal string "null"
        config("app.literalNull", "null"), // expression placeholder
        config("app.expr", "${app.timeout}"), // empty expression placeholder
        config("app.expr.empty", "${}"), // whitespace‑only value
        config("app.whitespace", "   ")).build();
        boolean present = config.isPropertyPresent(propertyName);
        assertEquals(expected, present, () -> "Property '" + propertyName + "' expected to be " + (expected ? "present" : "absent"));
    }

    @Test
    void isPropertyPresent_nullName_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.isPropertyPresent(null), "Calling isPropertyPresent(null) must throw IllegalArgumentException");
    }

    @Test
    void isPropertyPresent_emptyName_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.isPropertyPresent(""), "Calling isPropertyPresent(\"\") must throw IllegalArgumentException");
    }

    @Test
    void isPropertyPresent_blankName_returnsFalse() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("   ", "someValue")).build();
        // The name we query is a blank string (no characters after trimming)
        boolean present = config.isPropertyPresent("   ");
        assertFalse(present, "A blank property name should not be considered present");
    }

    @Test
    void isPropertyPresent_nameWithSpacesNotTrimmed_returnsFalse() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30s")).build();
        // The exact key " app.timeout " (with leading/trailing spaces) does not exist
        boolean present = config.isPropertyPresent(" app.timeout ");
        assertFalse(present, "Leading/trailing spaces are not trimmed; property should be absent");
    }

    @Test
    void isPropertyPresent_getConfigValueReturnsNull_throwsNullPointerException() {
        // Build a normal config and then spy it to force getConfigValue(name) → null
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        SmallRyeConfig spyConfig = Mockito.spy(realConfig);
        Mockito.doReturn(null).when(spyConfig).getConfigValue(Mockito.anyString());
        assertThrows(NullPointerException.class, () -> spyConfig.isPropertyPresent("nullConfig"), "If getConfigValue returns null, the lambda should throw NPE");
    }
}