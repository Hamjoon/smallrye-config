package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.Set;
// import org.eclipse.microprofile.config.spi.ConfigValue;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_isPropertyPresent_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Build a config instance that contains a single known property.
        // The instance will later be wrapped in a Mockito spy so we can
        // stub {@code getConfigValue}.
        config = new SmallRyeConfigBuilder().withSources(config("my.prop", "someValue")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the config instance will be garbage‑collected
        config = null;
    }

    /**
     * Provides arguments for the “Property presence detection” group.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>property name</li>
     *   <li>value returned by the stubbed {@code ConfigValue#getValue()}</li>
     *   <li>expected boolean result</li>
     * </ul>
     */
    private static Stream<Arguments> presenceDetectionProvider() {
        return Stream.of(Arguments.of("existing.property", "someNonNullValue", true), Arguments.of("missing.property", null, false), Arguments.of("null.value.property", null, false));
    }

    /**
     * Provides arguments for the “Additional property presence scenarios” group.
     *
     * The third element is either a Boolean (expected result) or a Class
     * representing the exception that must be thrown.
     */
    private static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// expression placeholder – no expansion, still present
        Arguments.of("${expression.property}", "valueFromExpression", true), // empty string value – still non‑null → present
        Arguments.of("empty.string.property", "", true), // whitespace‑only value – non‑null → present
        Arguments.of("blank.space.property", "   ", true), // empty property name – illegal, expect IllegalArgumentException
        Arguments.of("", null, IllegalArgumentException.class), // name consisting only of whitespace – illegal
        Arguments.of("   ", null, IllegalArgumentException.class), // very long (1 000‑char) name – present
        Arguments.of(longString(1000), "longValue", true));
    }

    /**
     * Provides arguments for the “Exception handling / edge cases” group.
     *
     * The expectation is the exception class that must be propagated.
     */
    private static Stream<Arguments> exceptionHandlingProvider() {
        return Stream.of(// null name – underlying getConfigValue throws IllegalArgumentException
        Arguments.of(null, IllegalArgumentException.class), // getConfigValue throws NoSuchElementException for a specific name
        Arguments.of("exception.property", NoSuchElementException.class));
    }

    /* --------------------------------------------------------------------- */
    private static String longString(int length) {
        return "x".repeat(length);
    }

    /**
     * Simple {@link ConfigSource} that contains exactly one property.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-source-" + name;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    @Test
    void propertyIsPresent() {
        assertTrue(config.isPropertyPresent("my.prop"), "Existing property should be reported as present");
    }

    @Test
    void propertyIsAbsent() {
        assertFalse(config.isPropertyPresent("missing.prop"), "Non‑existing property should be reported as absent");
    }

    @Test
    void emptyPropertyNamePresent() {
        // Build a config that contains an empty key (as demonstrated in other tests)
        SmallRyeConfig emptyKeyConfig = new SmallRyeConfigBuilder().withSources(config("", "emptyKeyValue")).build();
        assertTrue(emptyKeyConfig.isPropertyPresent(""), "Empty property name should be reported as present when defined");
    }

    @Test
    void nullPropertyNameThrowsNPE() {
        assertThrows(NullPointerException.class, () -> config.isPropertyPresent(null), "Calling isPropertyPresent with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] isPropertyPresent(''{0}'') → {2}")
    @MethodSource("presenceDetectionProvider")
    void propertyPresenceDetection(String name, String configValue, boolean expected) {
        // -------------------------------------------------------------
        // Arrange – spy the real config and stub getConfigValue(name)
        // -------------------------------------------------------------
        SmallRyeConfig spy = spy(config);
        ConfigValue mockValue = mock(ConfigValue.class);
        when(mockValue.getValue()).thenReturn(configValue);
        // When the stubbed name is queried, return the mock ConfigValue.
        // For any other name we let the real method run (which will return null).
        when(spy.getConfigValue(name)).thenReturn(mockValue);
        // -------------------------------------------------------------
        // Act
        // -------------------------------------------------------------
        boolean result = spy.isPropertyPresent(name);
        // -------------------------------------------------------------
        // Assert
        // -------------------------------------------------------------
        assertEquals(expected, result, () -> "isPropertyPresent should return " + expected + " for property '" + name + "'");
    }

    @ParameterizedTest(name = "[{index}] isPropertyPresent(''{0}'')")
    @MethodSource("additionalScenariosProvider")
    void additionalPropertyPresenceScenarios(String name, String configValue, Object expectation) {
        SmallRyeConfig spy = spy(config);
        // -----------------------------------------------------------------
        // Stub getConfigValue according to the test case
        // -----------------------------------------------------------------
        if (expectation instanceof Class) {
            // The stub should throw the expected exception when the method is called.
            when(spy.getConfigValue(name)).thenThrow((Class<? extends RuntimeException>) expectation);
        } else {
            ConfigValue mockValue = mock(ConfigValue.class);
            when(mockValue.getValue()).thenReturn(configValue);
            when(spy.getConfigValue(name)).thenReturn(mockValue);
        }
        // -----------------------------------------------------------------
        // Execute & verify
        // -----------------------------------------------------------------
        if (expectation instanceof Class) {
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectation;
            assertThrows(exClass, () -> spy.isPropertyPresent(name), () -> "Calling isPropertyPresent with name '" + name + "' should throw " + exClass.getSimpleName());
        } else {
            boolean expected = (Boolean) expectation;
            boolean result = spy.isPropertyPresent(name);
            assertEquals(expected, result, () -> "isPropertyPresent should return " + expected + " for property '" + name + "'");
        }
    }

    @ParameterizedTest(name = "[{index}] isPropertyPresent('{0}') throws {1}")
    @MethodSource("exceptionHandlingProvider")
    void exceptionHandlingEdgeCases(String name, Class<? extends Throwable> expectedException) {
        SmallRyeConfig spy = spy(config);
        // Stub the behaviour of getConfigValue for the supplied name
        if (name == null) {
            // Simulate the contract that a null name leads to IllegalArgumentException
            when(spy.getConfigValue(null)).thenThrow(IllegalArgumentException.class);
        } else {
            when(spy.getConfigValue(name)).thenThrow(expectedException);
        }
        assertThrows(expectedException, () -> spy.isPropertyPresent(name), () -> "isPropertyPresent should propagate " + expectedException.getSimpleName() + " for name '" + name + "'");
    }
}