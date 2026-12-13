package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

// Allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SmallRyeConfigBuilder_isAddDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test interference.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

//     private static Stream<Arguments> stateChangeSequences() {
//         return Stream.of(// Sequence: set true → addDiscoveredValidator() → set false  => final false
//         Arguments.of((Runnable) () -> {
//             builder.setAddDiscoveredValidator(true);
//             builder.addDiscoveredValidator();
//             builder.setAddDiscoveredValidator(false);
//         }, false, "set true → addDiscoveredValidator() → set false should end with false"), // Sequence: set false → addDiscoveredValidator() → set true => final true
//         Arguments.of((Runnable) () -> {
//             builder.setAddDiscoveredValidator(false);
//             builder.addDiscoveredValidator();
//             builder.setAddDiscoveredValidator(true);
//         }, true, "set false → addDiscoveredValidator() → set true should end with true"));
//     }

    @Test
    void defaultIsAddDiscoveredValidator_isFalse() {
        // GIVEN a newly created builder (handled in @BeforeEach)
        // WHEN we query the flag
        boolean result = builder.isAddDiscoveredValidator();
        // THEN it should be false by default
        assertFalse(result, "addDiscoveredValidator should be false for a fresh builder");
    }

    @Test
    void setAddDiscoveredValidator_toTrue_returnsTrue() {
        // GIVEN a builder with the flag explicitly set to true
        builder.setAddDiscoveredValidator(true);
        // WHEN we query the flag
        boolean result = builder.isAddDiscoveredValidator();
        // THEN it should reflect the value we set
        assertTrue(result, "addDiscoveredValidator should be true after calling setAddDiscoveredValidator(true)");
    }

    @Test
    void setAddDiscoveredValidator_toFalse_returnsFalse() {
        // GIVEN a builder where the flag is first set to true and then back to false
        builder.setAddDiscoveredValidator(true);
        builder.setAddDiscoveredValidator(false);
        // WHEN we query the flag
        boolean result = builder.isAddDiscoveredValidator();
        // THEN it should be false
        assertFalse(result, "addDiscoveredValidator should be false after calling setAddDiscoveredValidator(false)");
    }

    @Test
    void addDiscoveredValidator_method_setsFlagToTrue() {
        // GIVEN a fresh builder
        // WHEN the fluent method is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        // THEN the flag must be true
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator() should set the flag to true");
        // AND the method should return the same builder instance (fluent contract)
        assertSame(builder, returned, "addDiscoveredValidator() must return the same SmallRyeConfigBuilder instance");
    }

    @Test
    void setAddDiscoveredValidator_returnsSameInstance() {
        // GIVEN a fresh builder
        // WHEN we call the fluent setter
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(true);
        // THEN the flag must be true
        assertTrue(builder.isAddDiscoveredValidator(), "setAddDiscoveredValidator(true) should set the flag to true");
        // AND the method should return the same builder instance
        assertSame(builder, returned, "setAddDiscoveredValidator(...) must return the same SmallRyeConfigBuilder instance");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("stateChangeSequences")
    void multipleStateChanges(Runnable sequence, boolean expected, String description) {
        // GIVEN a fresh builder (handled in @BeforeEach)
        // WHEN we execute the supplied sequence of state‑changing calls
        sequence.run();
        // THEN the final flag value must match the expectation
        assertEquals(expected, builder.isAddDiscoveredValidator(), "Final state after sequence: " + description);
    }

    @Test
    void fluentMethods_returnSameInstance() {
        // setAddDiscoveredValidator should return the same instance
        SmallRyeConfigBuilder afterSet = builder.setAddDiscoveredValidator(true);
        assertSame(builder, afterSet, "setAddDiscoveredValidator should return the same builder instance");
        // addDiscoveredValidator should also return the same instance
        SmallRyeConfigBuilder afterAdd = builder.addDiscoveredValidator();
        assertSame(builder, afterAdd, "addDiscoveredValidator should return the same builder instance");
    }
}