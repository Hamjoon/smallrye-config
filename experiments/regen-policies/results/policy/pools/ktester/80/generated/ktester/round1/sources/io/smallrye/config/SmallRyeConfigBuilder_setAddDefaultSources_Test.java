package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    private static class ToggleScenario {

        final List<Boolean> calls;

        final boolean expectedFinalState;

        final String description;

        ToggleScenario(List<Boolean> calls, boolean expectedFinalState, String description) {
            this.calls = calls;
            this.expectedFinalState = expectedFinalState;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " -> calls: " + calls;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        builder = null;
    }

    /**
     * Supplies all toggle scenarios described in the JSON test cases.
     */
    private static Stream<ToggleScenario> toggleScenarios() {
        return Stream.of(// single calls (already covered, kept for completeness)
        new ToggleScenario(List.of(false), false, "single false – should stay false"), new ToggleScenario(List.of(true), true, "single true – should become true"), // two‑step toggles
        new ToggleScenario(List.of(true, false), false, "true → false – final false"), new ToggleScenario(List.of(false, true), true, "false → true – final true"), // idempotent repetitions
        new ToggleScenario(List.of(true, true), true, "true → true – still true"), new ToggleScenario(List.of(false, false, false), false, "false three times – still false"), // three‑step toggle
        new ToggleScenario(List.of(true, false, true), true, "true → false → true – final true"));
    }

    @Test
    void setAddDefaultSources_true_shouldEnableDefaultSources_andReturnSameInstance() {
        // given – a fresh builder (already created in @BeforeEach)
        assertFalse(builder.isAddDefaultSources(), "Default value should be false before invocation");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(true);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag should be true after setting it to true");
    }

    @Test
    void setAddDefaultSources_false_shouldDisableDefaultSources_andReturnSameInstance() {
        // given – enable it first to ensure the method can also turn it off
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should be true before disabling");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag should be false after setting it to false");
    }

    @Test
    void initialState_builderIsNonNull_andFlagIsFalse() {
        assertNotNull(builder, "Builder instance should be non‑null after construction");
        assertFalse(builder.isAddDefaultSources(), "Newly created builder must have addDefaultSources == false");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("toggleScenarios")
    void setAddDefaultSources_toggleSequence(ToggleScenario scenario) {
        SmallRyeConfigBuilder current = builder;
        for (boolean value : scenario.calls) {
            // each call must return the same instance
            SmallRyeConfigBuilder returned = current.setAddDefaultSources(value);
            assertSame(builder, returned, "Each invocation should return the original builder (fluent API)");
        }
        assertEquals(scenario.expectedFinalState, builder.isAddDefaultSources(), "Final flag state does not match expectation after calls: " + scenario.calls);
    }

    @Test
    void combinedWithOtherSettings_flagToggleWorksAfterOtherCalls() {
        // Call an unrelated configuration method first (fluent API should still work)
        SmallRyeConfigBuilder afterOther = builder.withDefaultValue("some.key", "someValue");
        assertSame(builder, afterOther, "withDefaultValue must also return the original builder for fluent chaining");
        // Now toggle the flag twice as described in the JSON case
        SmallRyeConfigBuilder r1 = builder.setAddDefaultSources(true);
        SmallRyeConfigBuilder r2 = builder.setAddDefaultSources(false);
        assertSame(builder, r1, "First toggle should return original builder");
        assertSame(builder, r2, "Second toggle should also return original builder");
        assertFalse(builder.isAddDefaultSources(), "After true then false, final flag must be false");
    }

    @Test
    void idempotentMultiple_falseThreeTimes_flagRemainsFalse_andInstanceUnchanged() {
        SmallRyeConfigBuilder r1 = builder.setAddDefaultSources(false);
        SmallRyeConfigBuilder r2 = builder.setAddDefaultSources(false);
        SmallRyeConfigBuilder r3 = builder.setAddDefaultSources(false);
        assertSame(builder, r1, "First call should return original builder");
        assertSame(builder, r2, "Second call should return original builder");
        assertSame(builder, r3, "Third call should return original builder");
        assertFalse(builder.isAddDefaultSources(), "Flag must stay false after three consecutive false settings");
    }
}
