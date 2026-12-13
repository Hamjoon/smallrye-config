package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Simple DTO representing a single step in the test sequence.
     */
    private static final class Step {

//         final OpType type;

        // used only for SET; ignored for CALL_ADD
        final boolean value;

//         private Step(OpType type, boolean value) {
            this.type = type;
            this.value = value;
        }

        static Step set(boolean v) {
            return new Step(OpType.SET, v);
        }

        static Step callAdd() {
            return new Step(OpType.CALL_ADD, false);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    /**
     * Executes a list of {@link Step}s against the {@code builder} instance.
     *
     * @param steps ordered list of actions to perform
     */
    private void executeSteps(List<Step> steps) {
        for (Step s : steps) {
            switch(s.type) {
                case CALL_ADD:
                    builder.addDiscoveredCustomizers();
                    break;
                case SET:
                    builder.setAddDiscoveredCustomizers(s.value);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported step type: " + s.type);
            }
        }
    }

    private static Stream<Arguments> addDiscoveredCustomizersMethodProvider() {
        return Stream.of(Arguments.of("Calling addDiscoveredCustomizers() on a fresh builder should set the flag to true", List.of(Step.callAdd()), true), Arguments.of("Calling addDiscoveredCustomizers() multiple times keeps the flag true", List.of(Step.callAdd(), Step.callAdd()), true));
    }

    private static Stream<Arguments> setterProvider() {
        return Stream.of(Arguments.of("Explicitly setting the flag to true via the setter", List.of(Step.set(true)), true), Arguments.of("Explicitly setting the flag to false via the setter", List.of(Step.set(false)), false), Arguments.of("Setter called twice (true then false) – last invocation wins", List.of(Step.set(true), Step.set(false)), false), Arguments.of("Repeated setter with same true value – idempotent", List.of(Step.set(true), Step.set(true)), true), Arguments.of("Repeated setter with same false value – idempotent", List.of(Step.set(false), Step.set(false)), false));
    }

    private static Stream<Arguments> addThenSetProvider() {
        return Stream.of(Arguments.of("addDiscoveredCustomizers() then setAddDiscoveredCustomizers(false) – setter overrides", List.of(Step.callAdd(), Step.set(false)), false), Arguments.of("setAddDiscoveredCustomizers(true) then addDiscoveredCustomizers() – flag stays true", List.of(Step.set(true), Step.callAdd()), true));
    }

    @Test
    void defaultValueShouldBeFalse() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertFalse(result, "addDiscoveredCustomizers should be false by default");
    }

    @Test
    void setAddDiscoveredCustomizersTrueShouldChangeFlag() {
        // given – builder from @BeforeEach
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredCustomizers(true);
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "addDiscoveredCustomizers should be true after setting it to true");
        assertSame(builder, returned, "setAddDiscoveredCustomizers should return the same builder instance for chaining");
    }

    @Test
    void setAddDiscoveredCustomizersFalseShouldLeaveFlagFalse() {
        // given – builder with flag already false (default)
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredCustomizers(false);
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertFalse(result, "addDiscoveredCustomizers should remain false after setting it to false");
        assertSame(builder, returned, "setAddDiscoveredCustomizers should return the same builder instance for chaining");
    }

    @Test
    void addDiscoveredCustomizersMethodShouldEnableFlag() {
        // given – builder with default flag false
        // when
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "addDiscoveredCustomizers() should set the flag to true");
        assertSame(builder, returned, "addDiscoveredCustomizers should return the same builder instance for chaining");
    }

    @Test
    @DisplayName("Default state – flag should be false")
    void defaultState() {
        // when
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertFalse(result, "addDiscoveredCustomizers should be false by default");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("addDiscoveredCustomizersMethodProvider")
    void addDiscoveredCustomizersMethod(String description, List<Step> steps, boolean expected) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredCustomizers(), "After sequence: " + description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("setterProvider")
    void setterTests(String description, List<Step> steps, boolean expected) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredCustomizers(), "After sequence: " + description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("addThenSetProvider")
    void interactionAddThenSet(String description, List<Step> steps, boolean expected) {
        executeSteps(steps);
        assertEquals(expected, builder.isAddDiscoveredCustomizers(), "After sequence: " + description);
    }

    @Test
    @DisplayName("setter false then addDiscoveredCustomizers() – add wins")
    void setterFalseThenAdd() {
        executeSteps(List.of(Step.set(false), Step.callAdd()));
        assertTrue(builder.isAddDiscoveredCustomizers(), "After setting false then calling addDiscoveredCustomizers(), flag must be true");
    }

    @Test
    @DisplayName("add → set false → set true – final flag true")
    void multipleSettersAfterAdd() {
        executeSteps(List.of(Step.callAdd(), Step.set(false), Step.set(true)));
        assertTrue(builder.isAddDiscoveredCustomizers(), "Sequence add, set false, set true should leave flag true");
    }

    @Test
    @DisplayName("set false → add → add – flag remains true")
    void multipleAddsAfterSetterFalse() {
        executeSteps(List.of(Step.set(false), Step.callAdd(), Step.callAdd()));
        assertTrue(builder.isAddDiscoveredCustomizers(), "After setting false then calling add twice, flag must be true");
    }

    @Test
    @DisplayName("add → set false → add – final flag true")
    void addSetAddSequence() {
        executeSteps(List.of(Step.callAdd(), Step.set(false), Step.callAdd()));
        assertTrue(builder.isAddDiscoveredCustomizers(), "Sequence add, set false, add should result in true");
    }
}