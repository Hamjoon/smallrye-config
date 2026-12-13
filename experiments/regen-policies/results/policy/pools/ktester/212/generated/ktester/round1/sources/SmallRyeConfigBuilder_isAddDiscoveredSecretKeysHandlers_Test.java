package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        builder = null;
    }

    /**
     * Provides sequences of setter calls together with the expected final flag value.
     *
     * <p>Each {@code Arguments} consists of:
     * <ul>
     *   <li>A {@code boolean[]} representing the values passed to successive
     *       {@code setAddDiscoveredSecretKeysHandlers(...)} calls.</li>
     *   <li>The expected final result of {@code isAddDiscoveredSecretKeysHandlers()}.</li>
     * </ul>
     */
    private static Stream<Arguments> setterSequencesProvider() {
        return Stream.of(// Single true → true
        Arguments.of(new boolean[] { true }, true), // Single false → false
        Arguments.of(new boolean[] { false }, false), // true then false → false (last call wins)
        Arguments.of(new boolean[] { true, false }, false), // false then true → true
        Arguments.of(new boolean[] { false, true }, true), // true, true, true → true (idempotent)
        Arguments.of(new boolean[] { true, true, true }, true), // false, false → false (idempotent)
        Arguments.of(new boolean[] { false, false }, false));
    }

    /**
     * Provides sequences mixing the convenience method {@code addDiscoveredSecretKeysHandlers()}
     * with explicit setter calls.
     *
     * <p>Each {@code Arguments} consists of:
     * <ul>
     *   <li>A {@code String[]} describing the actions in order. Valid actions are:
     *       <ul>
     *         <li>{@code "add"} – invoke {@code addDiscoveredSecretKeysHandlers()}</li>
     *         <li>{@code "true"} – invoke {@code setAddDiscoveredSecretKeysHandlers(true)}</li>
     *         <li>{@code "false"} – invoke {@code setAddDiscoveredSecretKeysHandlers(false)}</li>
     *       </ul>
     *   </li>
     *   <li>The expected final flag value.</li>
     * </ul>
     */
    private static Stream<Arguments> mixedActionSequencesProvider() {
        return Stream.of(// Only the convenience method → true
        Arguments.of(new String[] { "add" }, true), // add → true, then explicit false → false
        Arguments.of(new String[] { "add", "false" }, false), // false → false, then add → true (add overrides)
        Arguments.of(new String[] { "false", "add" }, true), // true → true, then add (still true)
        Arguments.of(new String[] { "true", "add" }, true), // add, add, add → true (idempotent)
        Arguments.of(new String[] { "add", "add", "add" }, true), // false, false, add → true (last action wins)
        Arguments.of(new String[] { "false", "false", "add" }, true));
    }

    @Test
    void isAddDiscoveredSecretKeysHandlers_defaultIsFalse() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertFalse(result, "The default value of addDiscoveredSecretKeysHandlers should be false");
    }

    @Test
    void isAddDiscoveredSecretKeysHandlers_reflectsSetter() {
        // given
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertTrue(result, "The getter should reflect the value set via setAddDiscoveredSecretKeysHandlers(true)");
    }

    @Test
    void isAddDiscoveredSecretKeysHandlers_canToggleBackAndForth() {
        // given – set true first
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Should be true after setting to true");
        // when – set false again
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // then
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Should be false after setting back to false");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_setsFlagToTrue() {
        // when – call the convenience method
        builder.addDiscoveredSecretKeysHandlers();
        // then – the flag must be true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Calling addDiscoveredSecretKeysHandlers() should set the flag to true");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_thenSetterCanResetFlag() {
        // given – flag is true after the convenience method
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Pre‑condition: flag should be true after addDiscoveredSecretKeysHandlers()");
        // when – explicitly reset via the setter
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // then – the flag must be false again
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "After resetting with setAddDiscoveredSecretKeysHandlers(false) the flag should be false");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_isIdempotent() {
        // when – call the convenience method multiple times
        builder.addDiscoveredSecretKeysHandlers();
        // second call should not change the state
        builder.addDiscoveredSecretKeysHandlers();
        // then – flag stays true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Calling addDiscoveredSecretKeysHandlers() multiple times should keep the flag true");
    }

    @ParameterizedTest(name = "setter sequence {0} results in {1}")
    @MethodSource("setterSequencesProvider")
    void setAddDiscoveredSecretKeysHandlers_multipleCalls_behavesAsLastWrite(boolean[] sequence, boolean expected) {
        // Apply each value in the sequence to the builder
        for (boolean value : sequence) {
            builder.setAddDiscoveredSecretKeysHandlers(value);
        }
        // Verify that the getter reflects the last call
        assertEquals(expected, builder.isAddDiscoveredSecretKeysHandlers(), "The getter should reflect the value of the last setter invocation");
    }

    @ParameterizedTest(name = "mixed actions {0} result in {1}")
    @MethodSource("mixedActionSequencesProvider")
    void mixedActions_sequenceProducesExpectedFlag(String[] actions, boolean expected) {
        for (String action : actions) {
            switch(action) {
                case "add":
                    builder.addDiscoveredSecretKeysHandlers();
                    break;
                case "true":
                    builder.setAddDiscoveredSecretKeysHandlers(true);
                    break;
                case "false":
                    builder.setAddDiscoveredSecretKeysHandlers(false);
                    break;
                default:
                    fail("Unsupported action in test data: " + action);
            }
        }
        assertEquals(expected, builder.isAddDiscoveredSecretKeysHandlers(), "Final flag value does not match the expected outcome for actions " + String.join(", ", actions));
    }
}
