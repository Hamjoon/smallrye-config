package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        builder = null;
    }

    private static Stream<Arguments> chainingProvider() {
        return Stream.of(Arguments.of(true, false), Arguments.of(false, true));
    }

    private static Stream<Arguments> repeatedCallsProvider() {
        return Stream.of(// two true calls
        Arguments.of(new boolean[] { true, true }), // three false calls
        Arguments.of(new boolean[] { false, false, false }));
    }

    @Test
    void setAddDiscoveredValidator_true_shouldEnableValidator() {
        // given
        assertFalse(builder.isAddDiscoveredValidator(), "Default value of addDiscoveredValidator should be false");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(true);
        // then
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should be true after setting it to true");
    }

    @Test
    void setAddDiscoveredValidator_false_shouldDisableValidator() {
        // given
        // first enable it to ensure the method can also turn it off
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: validator should be enabled");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should be false after setting it to false");
    }

    /* --------------------------------------------------------------
     *  Default state verification
     * -------------------------------------------------------------- */
    @Test
    void defaultState_shouldBeFalse() {
        // The builder is newly created; the flag must be false.
        assertFalse(builder.isAddDiscoveredValidator(), "For a newly created SmallRyeConfigBuilder, addDiscoveredValidator should be false");
    }

    /* --------------------------------------------------------------
     *  Basic setter behavior (true / false)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "setAddDiscoveredValidator({0}) should store the flag and return the same builder")
    @ValueSource(booleans = { true, false })
    void basicSetterBehavior_booleanValues(boolean value) {
        // pre‑condition: default is false
        assertFalse(builder.isAddDiscoveredValidator(), "Pre‑condition: flag should start as false");
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(value);
        // fluent API: same instance
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        // state reflects the supplied value
        assertEquals(value, builder.isAddDiscoveredValidator(), "addDiscoveredValidator should reflect the value passed to the setter");
    }

    /* --------------------------------------------------------------
     *  Method chaining and overwriting
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Chaining setAddDiscoveredValidator({0}) then ({1}) should result in {1}")
    @MethodSource("chainingProvider")
    void chainingOverwritesFlag(boolean firstValue, boolean secondValue) {
        // first call
        SmallRyeConfigBuilder afterFirst = builder.setAddDiscoveredValidator(firstValue);
        assertSame(builder, afterFirst, "First call must return the same builder");
        assertEquals(firstValue, builder.isAddDiscoveredValidator(), "After first call the flag must match firstValue");
        // second call (chaining)
        SmallRyeConfigBuilder afterSecond = builder.setAddDiscoveredValidator(secondValue);
        assertSame(builder, afterSecond, "Second call must also return the same builder");
        // final state must be the second value
        assertEquals(secondValue, builder.isAddDiscoveredValidator(), "After chaining, flag must reflect the last invocation");
    }

    /* --------------------------------------------------------------
     *  Idempotent repeated calls
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Repeated setAddDiscoveredValidator({0}) calls should stay {0}")
    @MethodSource("repeatedCallsProvider")
    void idempotentRepeatedCalls(boolean[] values) {
        // Apply each call sequentially
        for (boolean v : values) {
            SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(v);
            assertSame(builder, returned, "Each call must return the same builder instance");
        }
        // The final state must equal the last value (all values are identical in each test case)
        assertEquals(values[values.length - 1], builder.isAddDiscoveredValidator(), "After repeated calls the flag should remain unchanged");
    }

    /* --------------------------------------------------------------
     *  Interleaved with other setters
     * -------------------------------------------------------------- */
    @Test
    void interleavedWithOtherSetter_setAddDiscoveredValidatorFirst() {
        // set validator first
        builder.setAddDiscoveredValidator(true);
        // then change a different flag
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(false);
        assertSame(builder, returned, "Other setter must also return the same builder");
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag must stay true after invoking another setter");
    }

    @Test
    void interleavedWithOtherSetter_setAddDiscoveredValidatorSecond() {
        // change a different flag first
        builder.setAddDefaultSources(true);
        // then set validator
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        assertSame(builder, returned, "Validator setter must return the same builder");
        assertFalse(builder.isAddDiscoveredValidator(), "Validator flag must reflect the value set after another setter");
    }
}