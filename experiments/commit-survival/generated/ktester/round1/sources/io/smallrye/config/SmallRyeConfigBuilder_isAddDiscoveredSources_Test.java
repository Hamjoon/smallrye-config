package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredSources_Test {

    private SmallRyeConfigBuilder builder;

    /* --------------------------------------------------------------------- *
     *  Helper data structure used by the parameterised tests
     * --------------------------------------------------------------------- */
    private static final class Step {

        // name of the method to invoke
        final String parameter;

        // argument (null when not applicable)
        final Boolean value;

        Step(String parameter, Boolean value) {
            this.parameter = parameter;
            this.value = value;
        }

        @Override
        public String toString() {
            return parameter + (value != null ? "(" + value + ")" : "()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required)
        builder = null;
    }

    /* --------------------------------------------------------------------- *
     *  Group 1 – AddDiscoveredSourcesFlag
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> provideAddDiscoveredSourcesFlag() {
        return Stream.of(// default – no actions
        Arguments.of(Collections.emptyList(), false, "default flag should be false"), // set true
        Arguments.of(List.of(new Step("setAddDiscoveredSources", true)), true, "setAddDiscoveredSources(true) → true"), // set true then false
        Arguments.of(List.of(new Step("setAddDiscoveredSources", true), new Step("setAddDiscoveredSources", false)), false, "set true → set false → false"));
    }

    /* --------------------------------------------------------------------- *
     *  Group 2 – AddDiscoveredSourcesMethodInvocation
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> provideAddDiscoveredSourcesMethodInvocation() {
        return Stream.of(// calling addDiscoveredSources() alone
        Arguments.of(List.of(new Step("addDiscoveredSources", null)), true, "addDiscoveredSources() → true"), // addDiscoveredSources() then set false
        Arguments.of(List.of(new Step("addDiscoveredSources", null), new Step("setAddDiscoveredSources", false)), false, "addDiscoveredSources() → setAddDiscoveredSources(false) → false"));
    }

    /* --------------------------------------------------------------------- *
     *  Group 3 – ToggleMultipleTimes
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> provideToggleMultipleTimes() {
        return Stream.of(Arguments.of(List.of(new Step("setAddDiscoveredSources", true), new Step("setAddDiscoveredSources", false), new Step("setAddDiscoveredSources", true)), true, "true → false → true → true"));
    }

    /* --------------------------------------------------------------------- *
     *  Group 4 – IdempotentSetCalls
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> provideIdempotentSetCalls() {
        return Stream.of(// false twice
        Arguments.of(List.of(new Step("setAddDiscoveredSources", false), new Step("setAddDiscoveredSources", false)), false, "false → false → false"), // true twice
        Arguments.of(List.of(new Step("setAddDiscoveredSources", true), new Step("setAddDiscoveredSources", true)), true, "true → true → true"));
    }

    /* --------------------------------------------------------------------- *
     *  Group 5 – ExplicitFalseAfterDefault
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> provideExplicitFalseAfterDefault() {
        return Stream.of(Arguments.of(List.of(new Step("setAddDiscoveredSources", false)), false, "explicit set false on a fresh builder → false"));
    }

    /* --------------------------------------------------------------------- *
     *  Utility method that interprets a list of {@link Step}s and performs
     *  the corresponding calls on the builder under test.
     * --------------------------------------------------------------------- */
    private void executeSteps(List<Step> steps) {
        for (Step step : steps) {
            switch(step.parameter) {
                case "setAddDiscoveredSources":
                    // value is never null for this parameter
                    builder.setAddDiscoveredSources(step.value);
                    break;
                case "addDiscoveredSources":
                    // the method returns the builder; we ignore the return value
                    builder.addDiscoveredSources();
                    break;
                default:
                    fail("Unsupported step parameter: " + step.parameter);
            }
        }
    }

    @Test
    void defaultIsAddDiscoveredSourcesShouldBeFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When checking the flag
        boolean result = builder.isAddDiscoveredSources();
        // Then it should be false by default
        assertFalse(result, "addDiscoveredSources should be false by default");
    }

    @Test
    void setAddDiscoveredSourcesTrueShouldBeReflected() {
        // Given a builder
        builder.setAddDiscoveredSources(true);
        // When checking the flag
        boolean result = builder.isAddDiscoveredSources();
        // Then it should be true
        assertTrue(result, "addDiscoveredSources should be true after setting it to true");
    }

    @Test
    void setAddDiscoveredSourcesFalseAfterTrueShouldReturnFalse() {
        // Given a builder where the flag was set to true
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "pre‑condition failed: flag should be true");
        // When the flag is set back to false
        builder.setAddDiscoveredSources(false);
        boolean result = builder.isAddDiscoveredSources();
        // Then it should be false
        assertFalse(result, "addDiscoveredSources should be false after setting it to false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideAddDiscoveredSourcesFlag")
    void testAddDiscoveredSourcesFlag(List<Step> steps, boolean expected, String _ignore) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredSources(), "Unexpected flag state after steps: " + steps);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideAddDiscoveredSourcesMethodInvocation")
    void testAddDiscoveredSourcesMethodInvocation(List<Step> steps, boolean expected, String _ignore) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredSources(), "Unexpected flag state after steps: " + steps);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideToggleMultipleTimes")
    void testToggleMultipleTimes(List<Step> steps, boolean expected, String _ignore) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredSources(), "Unexpected flag state after steps: " + steps);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideIdempotentSetCalls")
    void testIdempotentSetCalls(List<Step> steps, boolean expected, String _ignore) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredSources(), "Unexpected flag state after steps: " + steps);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExplicitFalseAfterDefault")
    void testExplicitFalseAfterDefault(List<Step> steps, boolean expected, String _ignore) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredSources(), "Unexpected flag state after steps: " + steps);
    }
}
