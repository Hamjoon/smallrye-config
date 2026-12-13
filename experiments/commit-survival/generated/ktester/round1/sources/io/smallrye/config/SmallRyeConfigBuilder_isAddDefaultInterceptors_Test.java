package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_isAddDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

    /**
     * Provides a stream of arguments for the {@code flagBehaviourTests} method.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used only for readability in the test report),</li>
     *   <li>a lambda that performs the required actions on the builder,</li>
     *   <li>the expected boolean result of {@code isAddDefaultInterceptors()} after the actions.</li>
     * </ul>
     */
    private static Stream<Arguments> flagBehaviourProvider() {
        return Stream.of(// ------------------- Default flag behavior -------------------
        Arguments.of("default flag is false", (Runnable) () -> {
            // no action – just inspect the default
        }, false), Arguments.of("setAddDefaultInterceptors(true)", (Runnable) () -> {
            // explicit setter to true
        }, true), Arguments.of("setAddDefaultInterceptors(false)", (Runnable) () -> {
            // explicit setter to false (should stay false)
        }, false), // ------------- addDefaultInterceptors method behavior ----------
        Arguments.of("call addDefaultInterceptors() once", (Runnable) () -> {
            // call once
        }, true), Arguments.of("call addDefaultInterceptors() twice", (Runnable) () -> {
            // call twice – idempotent
        }, true), Arguments.of("call addDefaultInterceptors() then setAddDefaultInterceptors(false)", (Runnable) () -> {
            // first enable via method, then disable via setter
        }, false), // ---------------- Interaction with other setters ----------------
        Arguments.of("setAddDefaultInterceptors(false) then addDefaultInterceptors()", (Runnable) () -> {
            // first explicit false, then enable via method
        }, true), Arguments.of("setAddDefaultInterceptors(true) then setAddDefaultInterceptors(false)", (Runnable) () -> {
            // true then false – last wins
        }, false));
    }

    @Test
    void defaultIsAddDefaultInterceptors_isFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag
        boolean result = builder.isAddDefaultInterceptors();
        // Then it should be false by default
        assertFalse(result, "addDefaultInterceptors should be false for a fresh builder");
    }

    @Test
    void setAddDefaultInterceptors_trueSetsFlag() {
        // Given a builder
        // When we explicitly set the flag to true
        builder.setAddDefaultInterceptors(true);
        // Then the getter must reflect the change
        assertTrue(builder.isAddDefaultInterceptors(), "setAddDefaultInterceptors(true) should make isAddDefaultInterceptors() return true");
    }

    @Test
    void setAddDefaultInterceptors_falseResetsFlag() {
        // Given a builder where the flag has been turned on
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "pre‑condition failed");
        // When we set it back to false
        builder.setAddDefaultInterceptors(false);
        // Then the getter must return false again
        assertFalse(builder.isAddDefaultInterceptors(), "setAddDefaultInterceptors(false) should make isAddDefaultInterceptors() return false");
    }

    @Test
    void addDefaultInterceptors_methodEnablesFlagAndReturnsBuilder() {
        // Given a builder
        // When we call the convenience method
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Then it should return the same builder instance (fluent API)
        assertSame(builder, returned, "addDefaultInterceptors() should return the same builder instance");
        // And the flag must be true
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors() should set addDefaultInterceptors flag to true");
    }

    /**
     * Executes the actions described by the {@code action} lambda and asserts the
     * expected state of {@link SmallRyeConfigBuilder#isAddDefaultInterceptors()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("flagBehaviourProvider")
    void flagBehaviourTests(String description, Runnable action, boolean expected) {
        // The builder is freshly created for each invocation (via @BeforeEach)
        // Perform the actions that correspond to the test case.
        switch(description) {
            case "setAddDefaultInterceptors(true)":
                builder.setAddDefaultInterceptors(true);
                break;
            case "setAddDefaultInterceptors(false)":
                builder.setAddDefaultInterceptors(false);
                break;
            case "call addDefaultInterceptors() once":
                builder.addDefaultInterceptors();
                break;
            case "call addDefaultInterceptors() twice":
                builder.addDefaultInterceptors();
                builder.addDefaultInterceptors();
                break;
            case "call addDefaultInterceptors() then setAddDefaultInterceptors(false)":
                builder.addDefaultInterceptors();
                builder.setAddDefaultInterceptors(false);
                break;
            case "setAddDefaultInterceptors(false) then addDefaultInterceptors()":
                builder.setAddDefaultInterceptors(false);
                builder.addDefaultInterceptors();
                break;
            case "setAddDefaultInterceptors(true) then setAddDefaultInterceptors(false)":
                builder.setAddDefaultInterceptors(true);
                builder.setAddDefaultInterceptors(false);
                break;
            case "default flag is false":
                // No operation – we just query the default.
                break;
            default:
                // If a new case is added to the provider but not handled here,
                // execute the supplied lambda as a fallback.
                action.run();
                break;
        }
        // Assert the final flag state.
        assertEquals(expected, builder.isAddDefaultInterceptors(), () -> "After action '" + description + "' the flag should be " + expected);
    }

    /**
     * Verifies that {@code addDefaultInterceptors()} always returns the same
     * builder instance, regardless of how many times it is invoked.
     */
    @Test
    void addDefaultInterceptors_returnsSameInstance_multipleCalls() {
        SmallRyeConfigBuilder first = builder.addDefaultInterceptors();
        SmallRyeConfigBuilder second = builder.addDefaultInterceptors();
        assertSame(first, second, "addDefaultInterceptors() must return the same builder instance on each call");
        assertSame(builder, first, "Returned instance must be the original builder");
    }
}
