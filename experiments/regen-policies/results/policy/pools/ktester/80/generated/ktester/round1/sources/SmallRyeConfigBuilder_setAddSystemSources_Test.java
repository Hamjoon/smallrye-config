package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_setAddSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        builder = null;
    }

    /**
     * Provides sequences of boolean arguments to be applied consecutively on the same builder.
     * Each {@code Arguments} contains:
     * <ul>
     *   <li>a {@code boolean[]} representing the values passed to successive {@code setAddSystemSources} calls</li>
     *   <li>the expected final flag value after the whole sequence</li>
     * </ul>
     */
    private static Stream<Arguments> chainingSequences() {
        return Stream.of(// true → false
        Arguments.of(new boolean[] { true, false }, false), // true → true → false
        Arguments.of(new boolean[] { true, true, false }, false), // true → true (idempotent true)
        Arguments.of(new boolean[] { true, true }, true), // false → false (idempotent false)
        Arguments.of(new boolean[] { false, false }, false));
    }

    @Test
    void setAddSystemSources_shouldEnableSystemSources() {
        // given – a builder with the default state (addSystemSources == false)
        assertFalse(builder.isAddSystemSources(), "Pre‑condition: addSystemSources should be false by default");
        // when – the flag is set to true
        SmallRyeConfigBuilder returned = builder.setAddSystemSources(true);
        // then – the builder reflects the new state and returns itself
        assertTrue(builder.isAddSystemSources(), "addSystemSources should be true after calling setAddSystemSources(true)");
        assertSame(builder, returned, "setAddSystemSources should return the same builder instance for fluent usage");
    }

    @Test
    void setAddSystemSources_shouldAllowChangingFlagMultipleTimes() {
        // given – enable the flag first
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "addSystemSources should be true after first call");
        // when – disable the flag
        builder.setAddSystemSources(false);
        // then – the flag is updated accordingly
        assertFalse(builder.isAddSystemSources(), "addSystemSources should be false after calling setAddSystemSources(false)");
    }

    @Test
    void defaultFlag_isFalse() {
        // Verify the initial state of a newly created builder.
        assertFalse(builder.isAddSystemSources(), "addSystemSources should be false by default");
    }

    @ParameterizedTest(name = "setAddSystemSources({0}) should set flag to {0}")
    @CsvSource({ "true", "false" })
    void setAddSystemSources_singleCall_updatesFlagAndReturnsBuilder(boolean value) {
        // When the setter is invoked once.
        SmallRyeConfigBuilder returned = builder.setAddSystemSources(value);
        // Then the internal flag matches the argument and the same instance is returned.
        assertEquals(value, builder.isAddSystemSources(), "addSystemSources flag should reflect the argument");
        assertSame(builder, returned, "Method must return the same builder instance for fluent usage");
    }

    @ParameterizedTest(name = "Chaining sequence {0} results in final flag {1}")
    @MethodSource("chainingSequences")
    void setAddSystemSources_chainingUpdatesFlagCorrectly(boolean[] sequence, boolean expectedFinal) {
        SmallRyeConfigBuilder current = builder;
        for (boolean value : sequence) {
            SmallRyeConfigBuilder returned = current.setAddSystemSources(value);
            // each call must return the same instance (fluent API)
            assertSame(builder, returned, "Each call should return the original builder instance");
            current = returned;
        }
        assertEquals(expectedFinal, builder.isAddSystemSources(), "Final flag after chaining does not match expectation");
    }

    @Test
    void setAddSystemSources_multipleTrueCalls_idempotentBehaviour() {
        // First call
        SmallRyeConfigBuilder firstReturned = builder.setAddSystemSources(true);
        // Second call with the same value
        SmallRyeConfigBuilder secondReturned = builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Flag should remain true after two consecutive true calls");
        assertSame(builder, firstReturned, "First call must return the original builder");
        assertSame(builder, secondReturned, "Second call must also return the original builder");
    }

    @Test
    void setAddSystemSources_multipleFalseCalls_idempotentBehaviour() {
        // First call
        SmallRyeConfigBuilder firstReturned = builder.setAddSystemSources(false);
        // Second call with the same value
        SmallRyeConfigBuilder secondReturned = builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources(), "Flag should remain false after two consecutive false calls");
        assertSame(builder, firstReturned, "First call must return the original builder");
        assertSame(builder, secondReturned, "Second call must also return the original builder");
    }

    @Test
    void setAddSystemSources_afterOtherBuilderMethod_isIndependent() {
        // Invoke another configuration method before setting the flag.
        builder.withDefaultValue("some.key", "someValue");
        // Ensure the flag is still at its default before the setter.
        assertFalse(builder.isAddSystemSources(), "Pre‑condition: flag should still be false before setAddSystemSources");
        // Now set the flag.
        SmallRyeConfigBuilder returned = builder.setAddSystemSources(true);
        // Verify that the flag is correctly updated and the fluent contract holds.
        assertTrue(builder.isAddSystemSources(), "Flag must be true after calling setAddSystemSources(true)");
        assertSame(builder, returned, "Method must return the same builder instance even after other configuration steps");
    }
}
