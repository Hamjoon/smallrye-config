package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.Map;

class SmallRyeConfig_isPropertyPresent_Test {

    private static Stream<Arguments> basicPresenceProvider() {
        return Stream.of(Arguments.of("present", true, "Property exists with a non‑empty value; should be true."), Arguments.of("empty", false, "Property exists but its value is empty; should be false."), Arguments.of("missing", false, "Property does not exist; should be false."));
    }

    private static Stream<Arguments> valueContentProvider() {
        return Stream.of(Arguments.of("spacesOnly", true, "Value contains only spaces – non‑null and non‑empty → true"), Arguments.of("expression", true, "Value is an expression placeholder → true"), Arguments.of("nullValueProp", false, "ConfigValue#getValue() returns null → false"));
    }

    private static Stream<Arguments> nameEdgeCaseProvider() {
        return Stream.of(Arguments.of("", false, "Empty string as property name → false"), Arguments.of(" present ", false, "Name with leading/trailing whitespace → false"), Arguments.of("\u043F\u0440\u0438\u0432\u0435\u0442", false, "Unicode name not defined → false"), Arguments.of("\n", false, "Newline character as name → false"));
    }

    /* ---------------------------------------------------------------------- */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-config-source-" + name;
            }

            @Override
            public int getOrdinal() {
                // a high ordinal to make sure it wins over any default sources
                return 500;
            }
        };
    }

    /**
     * Simple sanity check that a property with a non‑empty value is reported as present.
     */
    @Test
    void propertyWithNonEmptyValueIsPresent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "someValue")).build();
        assertTrue(config.isPropertyPresent("my.prop"), "Expected property 'my.prop' with a non‑empty value to be reported as present");
    }

    /**
     * An empty string should be treated as “not present” according to the contract of
     * {@code isPropertyPresent}.
     */
    @Test
    void propertyWithEmptyValueIsNotPresent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.empty", "")).build();
        assertFalse(config.isPropertyPresent("my.empty"), "Expected property 'my.empty' with an empty value to be reported as not present");
    }

    /**
     * When the property does not exist at all, {@code isPropertyPresent} must return {@code false}.
     */
    @Test
    void missingPropertyIsNotPresent() {
        SmallRyeConfig config = // No sources added – the configuration is empty
        new SmallRyeConfigBuilder().build();
        assertFalse(config.isPropertyPresent("non.existing"), "Expected missing property to be reported as not present");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicPresenceProvider")
    void basicPresenceChecks(String name, boolean expected, String _description) {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("present", "someValue"), config("empty", "")).build();
        assertEquals(expected, config.isPropertyPresent(name), () -> "Unexpected result for property '" + name + "'");
    }

    @Test
    void nullNameThrowsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.isPropertyPresent(null), "Calling isPropertyPresent with null should throw NullPointerException");
    }

    @Test
    void whitespaceNameIsNotPresent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        assertFalse(config.isPropertyPresent("   "), "A name consisting only of whitespace must be reported as not present");
    }

    @Test
    void repeatedCallDoesNotCacheResult() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("present", "value")).build();
        // first call
        assertTrue(config.isPropertyPresent("present"));
        // second call – same property, should still be true
        assertTrue(config.isPropertyPresent("present"));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("valueContentProvider")
    void valueContentVariations(String name, boolean expected, String _description) {
        // Build a config with the two normal entries
        SmallRyeConfig baseConfig = new SmallRyeConfigBuilder().withSources(config("spacesOnly", "   "), config("expression", "${some.other}")).build();
        // For the "nullValueProp" case we need a ConfigValue whose value is null.
        // We achieve this by spying the config and stubbing getConfigValue().
        SmallRyeConfig config = Mockito.spy(baseConfig);
        if ("nullValueProp".equals(name)) {
            io.smallrye.config.ConfigValue nullValue = Mockito.mock(io.smallrye.config.ConfigValue.class);
            Mockito.when(nullValue.getValue()).thenReturn(null);
            Mockito.when(config.getConfigValue("nullValueProp")).thenReturn(nullValue);
        }
        assertEquals(expected, config.isPropertyPresent(name), () -> "Unexpected result for property '" + name + "'");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nameEdgeCaseProvider")
    void nameEdgeCases(String name, boolean expected, String _description) {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("present", "value"), config("empty", "")).build();
        assertEquals(expected, config.isPropertyPresent(name), () -> "Unexpected result for property name '" + name + "'");
    }

    @Test
    void repeatedCallsWithDifferentOutcomes() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("present", "value"), config("empty", "")).build();
        // 1st call – present property
        assertTrue(config.isPropertyPresent("present"), "First call should return true for 'present'");
        // 2nd call – empty value property
        assertFalse(config.isPropertyPresent("empty"), "Second call should return false for 'empty'");
        // 3rd call – missing property
        assertFalse(config.isPropertyPresent("missing"), "Third call should return false for 'missing'");
    }
}
