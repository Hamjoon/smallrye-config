package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Simple DTO to describe an operation in a test sequence.
     */
    private static class Operation {

        enum Type {

            SET, ADD
        }

        final Type type;

        // only used for SET; null for ADD
        final Boolean value;

        Operation(Type type, Boolean value) {
            this.type = type;
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The builder has a public no‑arg constructor.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        builder = null;
    }

    /**
     * Supplies a few representative operation sequences derived from the JSON cases.
     */
    private static Stream<Arguments> operationSequences() {
        return Stream.of(Arguments.of("set true → set false", new Operation[] { new Operation(Operation.Type.SET, true), new Operation(Operation.Type.SET, false) }, false), Arguments.of("add → set false", new Operation[] { new Operation(Operation.Type.ADD, null), new Operation(Operation.Type.SET, false) }, false), Arguments.of("set false → add", new Operation[] { new Operation(Operation.Type.SET, false), new Operation(Operation.Type.ADD, null) }, true), Arguments.of("add → add", new Operation[] { new Operation(Operation.Type.ADD, null), new Operation(Operation.Type.ADD, null) }, true));
    }

    @Test
    @DisplayName("Default value of addDiscoveredInterceptors should be false")
    void testDefaultIsAddDiscoveredInterceptors() {
        assertFalse(builder.isAddDiscoveredInterceptors(), "When a SmallRyeConfigBuilder is created, addDiscoveredInterceptors must be false");
    }

    @Test
    @DisplayName("Setter should enable addDiscoveredInterceptors")
    void testSetAddDiscoveredInterceptorsTrue() {
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "After setting to true, isAddDiscoveredInterceptors() must return true");
    }

    @Test
    @DisplayName("Setter should disable addDiscoveredInterceptors")
    void testSetAddDiscoveredInterceptorsFalse() {
        // First enable to ensure the flag can be changed back.
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag should be true after enabling");
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "After setting to false, isAddDiscoveredInterceptors() must return false");
    }

    @Test
    @DisplayName("Calling addDiscoveredInterceptors() enables the flag")
    void testAddDiscoveredInterceptorsEnablesFlag() {
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors() should set the flag to true");
    }

    @Test
    @DisplayName("addDiscoveredInterceptors() followed by setAddDiscoveredInterceptors(false) disables the flag")
    void testAddThenSetFalse() {
        // flag -> true
        builder.addDiscoveredInterceptors();
        // flag -> false
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "After addDiscoveredInterceptors() and then setAddDiscoveredInterceptors(false), flag must be false");
    }

    @Test
    @DisplayName("setAddDiscoveredInterceptors(true) followed by addDiscoveredInterceptors() keeps flag true")
    void testSetTrueThenAdd() {
        builder.setAddDiscoveredInterceptors(true);
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag should remain true when addDiscoveredInterceptors() is called after setAddDiscoveredInterceptors(true)");
    }

    @Test
    @DisplayName("setAddDiscoveredInterceptors(false) followed by addDiscoveredInterceptors() turns flag true")
    void testSetFalseThenAdd() {
        builder.setAddDiscoveredInterceptors(false);
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Calling addDiscoveredInterceptors() after explicitly setting false must turn the flag on");
    }

    @Test
    @DisplayName("Multiple invocations of addDiscoveredInterceptors() keep flag true")
    void testAddMultipleTimes() {
        builder.addDiscoveredInterceptors();
        // second call should be idempotent
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Repeated calls to addDiscoveredInterceptors() must leave the flag true");
    }

    @Test
    @DisplayName("Setting the flag to true twice keeps it true")
    void testSetTrueTwice() {
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Setting true twice should keep the flag true");
    }

    @Test
    @DisplayName("Setting the flag to false twice keeps it false")
    void testSetFalseTwice() {
        builder.setAddDiscoveredInterceptors(false);
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Setting false twice should keep the flag false");
    }

    @Test
    @DisplayName("Unrelated flags must not affect addDiscoveredInterceptors")
    void testUnrelatedFlagsDoNotImpact() {
        // Change unrelated flags
        builder.setAddDefaultSources(true);
        builder.setAddDefaultInterceptors(true);
        // Verify that addDiscoveredInterceptors remains at its default (false)
        assertFalse(builder.isAddDiscoveredInterceptors(), "Changing unrelated flags must not modify addDiscoveredInterceptors");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("operationSequences")
    @DisplayName("Sequence of operations on addDiscoveredInterceptors flag")
    void testOperationSequence(String description, Operation[] ops, boolean expected) {
        for (Operation op : ops) {
            switch(op.type) {
                case SET:
                    builder.setAddDiscoveredInterceptors(op.value);
                    break;
                case ADD:
                    builder.addDiscoveredInterceptors();
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported operation");
            }
        }
        assertEquals(expected, builder.isAddDiscoveredInterceptors(), "Final flag state does not match expectation for sequence: " + description);
    }
}