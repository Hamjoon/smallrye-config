package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// Keeps the original template's annotation
@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    private static Stream<Arguments> provideSetAddDefaultSourcesCases() {
        return Stream.of(// true → true
        Arguments.of(true, true), // false → false (even after a previous true)
        Arguments.of(false, false));
    }

    private static Stream<Arguments> provideInteractionOrderCases() {
        return Stream.of(Arguments.of("builder.addDefaultSources().setAddDefaultSources(false)", false), Arguments.of("builder.setAddDefaultSources(true).addDefaultSources()", true));
    }

    private static Stream<Arguments> provideMultipleInvocationsCases() {
        return Stream.of(Arguments.of("builder.addDefaultSources().addDefaultSources()", true), Arguments.of("builder.setAddDefaultSources(true).setAddDefaultSources(true)", true));
    }

    @Test
    @DisplayName("Default value of addDefaultSources is false")
    void testDefaultIsAddDefaultSources() {
        // GIVEN – a newly created builder (handled in @BeforeEach)
        // WHEN
        boolean result = builder.isAddDefaultSources();
        // THEN
        assertFalse(result, "A freshly instantiated SmallRyeConfigBuilder should not add default sources by default");
    }

    @Test
    @DisplayName("setAddDefaultSources(true) enables default sources")
    void testSetAddDefaultSourcesTrue() {
        // GIVEN
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: default sources must be disabled before the test");
        // WHEN
        builder.setAddDefaultSources(true);
        boolean result = builder.isAddDefaultSources();
        // THEN
        assertTrue(result, "Calling setAddDefaultSources(true) should enable default sources");
    }

    @Test
    @DisplayName("setAddDefaultSources(false) disables default sources")
    void testSetAddDefaultSourcesFalse() {
        // GIVEN
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: default sources must be enabled before the test");
        // WHEN
        builder.setAddDefaultSources(false);
        boolean result = builder.isAddDefaultSources();
        // THEN
        assertFalse(result, "Calling setAddDefaultSources(false) should disable default sources");
    }

    @Test
    @DisplayName("addDefaultSources() method toggles the flag to true")
    void testAddDefaultSourcesMethod() {
        // GIVEN
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: default sources must be disabled before invoking addDefaultSources()");
        // WHEN
        // this method returns the builder, but we only need the side‑effect
        builder.addDefaultSources();
        boolean result = builder.isAddDefaultSources();
        // THEN
        assertTrue(result, "addDefaultSources() should set addDefaultSources flag to true");
    }

    /* -------------------------------------------------------------
     *  2. setAddDefaultSources(boolean) – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => setAddDefaultSources({0}) => expected {1}")
    @MethodSource("provideSetAddDefaultSourcesCases")
    @DisplayName("setAddDefaultSources(boolean) toggles the flag")
    void testSetAddDefaultSources(boolean input, boolean expected) {
        // GIVEN – builder is freshly created (addDefaultSources == false)
        // WHEN
        builder.setAddDefaultSources(input);
        boolean actual = builder.isAddDefaultSources();
        // THEN
        assertEquals(expected, actual, () -> String.format("After setAddDefaultSources(%s) expected %s", input, expected));
    }

    /* -------------------------------------------------------------
     *  4. Interaction order – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {0} => expected {1}")
    @MethodSource("provideInteractionOrderCases")
    @DisplayName("Interaction order between addDefaultSources() and setAddDefaultSources(boolean)")
    void testInteractionOrder(String setupExpression, boolean expected) {
        // GIVEN – execute the setup expression on the builder
        // The expression is limited to the two fluent calls we need for the test.
        // Using eval‑like parsing would be over‑kill; we just handle the two known patterns.
        if (setupExpression.equals("builder.addDefaultSources().setAddDefaultSources(false)")) {
            builder.addDefaultSources().setAddDefaultSources(false);
        } else if (setupExpression.equals("builder.setAddDefaultSources(true).addDefaultSources()")) {
            builder.setAddDefaultSources(true).addDefaultSources();
        } else {
            fail("Unsupported setup expression: " + setupExpression);
        }
        // WHEN
        boolean actual = builder.isAddDefaultSources();
        // THEN
        assertEquals(expected, actual, () -> String.format("After \"%s\" expected isAddDefaultSources() == %s", setupExpression, expected));
    }

    /* -------------------------------------------------------------
     *  5. Multiple invocations – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {0} => expected {1}")
    @MethodSource("provideMultipleInvocationsCases")
    @DisplayName("Repeated invocations of the same method keep the flag true")
    void testMultipleInvocations(String setupExpression, boolean expected) {
        // GIVEN – execute the setup expression
        if (setupExpression.equals("builder.addDefaultSources().addDefaultSources()")) {
            builder.addDefaultSources().addDefaultSources();
        } else if (setupExpression.equals("builder.setAddDefaultSources(true).setAddDefaultSources(true)")) {
            builder.setAddDefaultSources(true).setAddDefaultSources(true);
        } else {
            fail("Unsupported setup expression: " + setupExpression);
        }
        // WHEN
        boolean actual = builder.isAddDefaultSources();
        // THEN
        assertEquals(expected, actual, () -> String.format("After \"%s\" expected isAddDefaultSources() == %s", setupExpression, expected));
    }
}