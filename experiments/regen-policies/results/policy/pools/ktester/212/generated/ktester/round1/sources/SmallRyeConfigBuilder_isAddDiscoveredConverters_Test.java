package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    /* --------------------------------------------------------------------- *
     * Helper class to model an action (method call) in a test scenario      *
     * --------------------------------------------------------------------- */
    private static class Action {

        // "addDiscoveredConverters" or "setAddDiscoveredConverters"
        final String method;

        // null for addDiscoveredConverters (no argument)
        final Boolean value;

        Action(String method, Boolean value) {
            this.method = method;
            this.value = value;
        }

        @Override
        public String toString() {
            return method + (value != null ? "(" + value + ")" : "()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the builder reference
        builder = null;
    }

    private static Stream<Arguments> provideInteractionBetweenSetterAndAdd() {
        return Stream.of(// Calling addDiscoveredConverters() (sets true) followed by setAddDiscoveredConverters(false) should result in false.
        Arguments.of(List.of(new Action("addDiscoveredConverters", null), new Action("setAddDiscoveredConverters", false)), false), // Calling setAddDiscoveredConverters(true) followed by addDiscoveredConverters() should keep the flag true.
        Arguments.of(List.of(new Action("setAddDiscoveredConverters", true), new Action("addDiscoveredConverters", null)), true));
    }

    private static Stream<Arguments> provideRepeatedSetFalse() {
        return Stream.of(Arguments.of(List.of(new Action("setAddDiscoveredConverters", false), new Action("setAddDiscoveredConverters", false)), false));
    }

    private static Stream<Arguments> provideRepeatedSetTrue() {
        return Stream.of(Arguments.of(List.of(new Action("setAddDiscoveredConverters", true), new Action("setAddDiscoveredConverters", true)), true));
    }

    /* --------------------------------------------------------------------- *
     * Utility method to apply an Action to the builder                      *
     * --------------------------------------------------------------------- */
    private void apply(Action action) {
        switch(action.method) {
            case "addDiscoveredConverters":
                builder.addDiscoveredConverters();
                break;
            case "setAddDiscoveredConverters":
                // action.value is never null for this method
                builder.setAddDiscoveredConverters(action.value);
                break;
            default:
                throw new IllegalArgumentException("Unsupported action method: " + action.method);
        }
    }

    @Test
    void defaultValueShouldBeFalse() {
        // Given a newly created builder
        // When we query the flag
        boolean result = builder.isAddDiscoveredConverters();
        // Then it should be false by default
        assertFalse(result, "addDiscoveredConverters should be false by default");
    }

    @Test
    void setterShouldChangeValue() {
        // Given a builder with the flag set to true via the setter
        builder.setAddDiscoveredConverters(true);
        // When we query the flag
        boolean result = builder.isAddDiscoveredConverters();
        // Then it should reflect the change
        assertTrue(result, "addDiscoveredConverters should be true after setter");
    }

    @Test
    void addDiscoveredConvertersMethodShouldEnableFlag() {
        // Given a builder where we invoke the convenience method
        builder.addDiscoveredConverters();
        // When we query the flag
        boolean result = builder.isAddDiscoveredConverters();
        // Then it should be true
        assertTrue(result, "addDiscoveredConverters() should set the flag to true");
    }

    @Test
    void resettingFlagBackToFalseWorks() {
        // Given a builder where the flag was set to true
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Precondition failed: flag should be true");
        // When we set it back to false
        builder.setAddDiscoveredConverters(false);
        // Then the getter should return false again
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should be false after resetting with setter");
    }

    /* --------------------------------------------------------------------- *
     * Group 1: Interaction between setter and addDiscoveredConverters()   *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInteractionBetweenSetterAndAdd")
    void interactionBetweenSetterAndAddDiscoveredConverters(List<Action> actions, boolean expected) {
        actions.forEach(this::apply);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Final flag value after actions " + actions + " should be " + expected);
    }

    /* --------------------------------------------------------------------- *
     * Group 2: Default state without any configuration                      *
     * --------------------------------------------------------------------- */
    @Test
    void defaultStateWithoutAnyConfiguration() {
        // No actions performed; just check the default.
        assertFalse(builder.isAddDiscoveredConverters(), "A newly created SmallRyeConfigBuilder should have addDiscoveredConverters flag set to false.");
    }

    /* --------------------------------------------------------------------- *
     * Group 3: Single call to addDiscoveredConverters()                     *
     * --------------------------------------------------------------------- */
    @Test
    void singleCallToAddDiscoveredConverters() {
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Calling addDiscoveredConverters() once should set the flag to true.");
    }

    /* --------------------------------------------------------------------- *
     * Group 4: Multiple calls to addDiscoveredConverters()                 *
     * --------------------------------------------------------------------- */
    @Test
    void multipleCallsToAddDiscoveredConverters() {
        builder.addDiscoveredConverters();
        // second call should have no adverse effect
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Calling addDiscoveredConverters() multiple times must keep the flag true.");
    }

    /* --------------------------------------------------------------------- *
     * Group 5: Repeated setAddDiscoveredConverters(false)                  *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideRepeatedSetFalse")
    void repeatedSetAddDiscoveredConvertersFalse(List<Action> actions, boolean expected) {
        actions.forEach(this::apply);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "After actions " + actions + " flag should be " + expected);
    }

    /* --------------------------------------------------------------------- *
     * Group 6: Repeated setAddDiscoveredConverters(true)                   *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideRepeatedSetTrue")
    void repeatedSetAddDiscoveredConvertersTrue(List<Action> actions, boolean expected) {
        actions.forEach(this::apply);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "After actions " + actions + " flag should be " + expected);
    }

    /* --------------------------------------------------------------------- *
     * Group 7: setAddDiscoveredConverters(true) followed by setAddDiscoveredConverters(false)
     * --------------------------------------------------------------------- */
    @Test
    void setTrueFollowedBySetFalse() {
        builder.setAddDiscoveredConverters(true);
        builder.setAddDiscoveredConverters(false);
        assertFalse(builder.isAddDiscoveredConverters(), "The last setter call determines the final flag value; false overrides the previous true.");
    }

    /* --------------------------------------------------------------------- *
     * Group 8: setAddDiscoveredConverters(false) followed by addDiscoveredConverters()
     * --------------------------------------------------------------------- */
    @Test
    void setFalseFollowedByAddDiscoveredConverters() {
        builder.setAddDiscoveredConverters(false);
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Even if the flag was explicitly set to false, a subsequent addDiscoveredConverters() call should turn it true.");
    }

    /* --------------------------------------------------------------------- *
     * Group 9: addDiscoveredConverters() followed by setAddDiscoveredConverters(true)
     * --------------------------------------------------------------------- */
    @Test
    void addDiscoveredConvertersFollowedBySetTrue() {
        builder.addDiscoveredConverters();
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Calling setAddDiscoveredConverters(true) after addDiscoveredConverters() must keep the flag true.");
    }
}