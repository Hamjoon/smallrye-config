package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.ConfigValue;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
// <-- added
// <-- added
import java.util.Set;
// <-- added import
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getRawValue_Test {

    private SmallRyeConfig config;

    // real object built by the public builder
    private SmallRyeConfig realConfig;

    // spy on the real object – we stub getConfigValue
    private SmallRyeConfig spyConfig;

    @Nested
    @DisplayName("Parameterized tests for getRawValue")
    class ParameterizedGetRawValueTests {

        @ParameterizedTest(name = "[{index}] name=''{0}'' → expectedValue=''{1}'', expectedException=''{2}''")
        @MethodSource("io.smallrye.config.SmallRyeConfig_getRawValue_Test#provideScenarios")
        void testGetRawValue(String name, String expectedValue, Class<? extends Throwable> expectedException) {
            // Arrange – set up the stub for the current property name
            stubGetConfigValue(name);
            // Act & Assert
            if (expectedException != null) {
                // The method is expected to propagate the exception
                assertThrows(expectedException, () -> spyConfig.getRawValue(name), () -> "Expected exception " + expectedException.getSimpleName() + " for property '" + name + "'");
            } else {
                // Normal flow – should return the (possibly null or empty) raw value
                String actual = spyConfig.getRawValue(name);
                assertEquals(expectedValue, actual, () -> "Raw value mismatch for property '" + name + "'");
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a SmallRyeConfig instance with a single in‑memory ConfigSource.
         * The source contains two properties:
         *   - "existing.prop" with value "rawValue"
         *   - "another.prop" with value "1234"
         *
         * The builder is the public API used by the library, therefore we do not
         * need to mock any internal collaborators.
         */
        config = new SmallRyeConfigBuilder().withSources(config("existing.prop", "rawValue"), config("another.prop", "1234")).build();
        // a plain instance (no sources) – we will stub its getConfigValue method
        realConfig = new SmallRyeConfigBuilder().build();
        spyConfig = spy(realConfig);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC – not strictly required but keeps the pattern symmetrical
        config = null;
        realConfig = null;
        spyConfig = null;
    }

    /**
     * Provides all test scenarios described in the JSON specification.
     *
     * @return a stream of arguments: property name, expected raw value (may be null),
     *         expected exception type (null when no exception is expected)
     */
    private static Stream<Arguments> provideScenarios() {
        return Stream.of(// 1. ConfigValue present, non‑null value
        Arguments.of("existing.property", "someValue", null), // 2. ConfigValue present, value is null
        Arguments.of("existing.property.with.null", null, null), // 3. No ConfigValue found
        Arguments.of("missing.property", null, null), // 4. Null name – getConfigValue should throw NPE
        Arguments.of(null, null, NullPointerException.class), // 5. Empty string name – treated as absent, returns null
        Arguments.of("", null, null), // 6. Whitespace‑only name – treated as absent, returns null
        Arguments.of("   ", null, null), // 7. ConfigValue present, empty string value
        Arguments.of("empty.value.property", "", null), // 8. getConfigValue throws ConfigException
        Arguments.of("property.that.throws", null, ConfigException.class), // 9. ConfigValue present, its getValue() throws IllegalStateException
        Arguments.of("property.with.value.exception", null, IllegalStateException.class), // 10. Invalid property name – getConfigValue throws IllegalArgumentException
        Arguments.of("invalid@@name", null, IllegalArgumentException.class));
    }

    /**
     * Stubs {@code spyConfig#getConfigValue(name)} according to the supplied scenario.
     *
     * @param name the property name (may be {@code null})
     */
    private void stubGetConfigValue(String name) {
        // ----------------------------------------------------------------------
        // Normal return values
        // ----------------------------------------------------------------------
        if ("existing.property".equals(name)) {
            ConfigValue cv = mock(ConfigValue.class);
            when(cv.getValue()).thenReturn("someValue");
            doReturn(cv).when(spyConfig).getConfigValue(name);
            return;
        }
        if ("existing.property.with.null".equals(name)) {
            ConfigValue cv = mock(ConfigValue.class);
            when(cv.getValue()).thenReturn(null);
            doReturn(cv).when(spyConfig).getConfigValue(name);
            return;
        }
        if ("missing.property".equals(name) || "".equals(name) || "   ".equals(name)) {
            doReturn(null).when(spyConfig).getConfigValue(name);
            return;
        }
        if ("empty.value.property".equals(name)) {
            ConfigValue cv = mock(ConfigValue.class);
            when(cv.getValue()).thenReturn("");
            doReturn(cv).when(spyConfig).getConfigValue(name);
            return;
        }
        // ----------------------------------------------------------------------
        // Exceptional behaviours
        // ----------------------------------------------------------------------
        if (name == null) {
            // Simulate the implementation (or underlying source) throwing NPE for null name.
            doThrow(new NullPointerException("Property name is null")).when(spyConfig).getConfigValue(null);
            return;
        }
        if ("property.that.throws".equals(name)) {
            doThrow(new ConfigException("Simulated ConfigException")).when(spyConfig).getConfigValue(name);
            return;
        }
        if ("property.with.value.exception".equals(name)) {
            ConfigValue cv = mock(ConfigValue.class);
            when(cv.getValue()).thenThrow(new IllegalStateException("Value accessor failure"));
            doReturn(cv).when(spyConfig).getConfigValue(name);
            return;
        }
        if ("invalid@@name".equals(name)) {
            doThrow(new IllegalArgumentException("Invalid property name")).when(spyConfig).getConfigValue(name);
        }
    }

    /**
     * Helper that creates a minimal {@link ConfigSource} exposing a single key/value pair.
     *
     * @param key   the property name
     * @param value the property value
     * @return a {@code ConfigSource} containing exactly the supplied mapping
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source-" + key;
            }

            @Override
            public int getOrdinal() {
                // ordinal high enough to beat default sources but low enough for test predictability
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getRawValueWhenPropertyExists() {
        String value = config.getRawValue("existing.prop");
        assertNotNull(value);
        assertEquals("rawValue", value);
    }

    @Test
    void getRawValueWhenPropertyDoesNotExist() {
        String value = config.getRawValue("missing.prop");
        assertNull(value);
    }

    @Test
    void getRawValueIsIndependentFromConversion() {
        // The raw value should be the literal string, not the converted form.
        String raw = config.getRawValue("another.prop");
        assertEquals("1234", raw);
        // Verify that conversion works differently (as a sanity check).
        Integer converted = config.convert(raw, Integer.class);
        assertEquals(1234, converted);
    }

    @Test
    void getRawValueWithNullNameReturnsNull() {
        // According to the implementation, a null name results in a null ConfigValue,
        // which in turn yields null.
        String value = config.getRawValue(null);
        assertNull(value);
    }
}