package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps GC in larger test suites
        builder = null;
    }

    /**
     * Provides a stream of arguments for the basic true/false scenarios.
     * Each argument contains:
     *   - the value to set,
     *   - the expected flag value after the call,
     *   - a short description used in the test name.
     */
    private static Stream<Arguments> basicFlagValues() {
        return Stream.of(Arguments.of(false, false, "default false stays false"), Arguments.of(true, true, "setting true makes flag true"));
    }

    @Test
    void setAddDiscoveredInterceptors_true_shouldEnableFlagAndReturnSelf() {
        // given
        boolean flag = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(flag);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddDiscoveredInterceptors(), "isAddDiscoveredInterceptors() should return true after setting the flag to true");
    }

    @Test
    void setAddDiscoveredInterceptors_false_shouldDisableFlagAndReturnSelf() {
        // given
        // start with true to ensure the method actually changes the state
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag should be true before resetting");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddDiscoveredInterceptors(), "isAddDiscoveredInterceptors() should return false after setting the flag to false");
    }

    @Test
    void setAddDiscoveredInterceptors_multipleCalls_shouldReflectLastValue() {
        // when
        builder.setAddDiscoveredInterceptors(true).setAddDiscoveredInterceptors(false).setAddDiscoveredInterceptors(true);
        // then
        assertTrue(builder.isAddDiscoveredInterceptors(), "The builder should reflect the value from the last invocation");
    }

    @ParameterizedTest(name = "setAddDiscoveredInterceptors({0}) → expected flag {1} ({2})")
    @MethodSource("basicFlagValues")
    void setAddDiscoveredInterceptors_basicScenarios(boolean input, boolean expected, String _desc) {
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(input);
        assertSame(builder, returned, "Should return the same builder instance for chaining");
        assertEquals(expected, builder.isAddDiscoveredInterceptors(), "Flag should be " + expected + " after setting to " + input);
    }

    /**
     * Tests toggling the flag with two successive calls.
     */
    @Test
    void setAddDiscoveredInterceptors_toggleTwice() {
        // first call – true
        SmallRyeConfigBuilder r1 = builder.setAddDiscoveredInterceptors(true);
        assertSame(builder, r1);
        assertTrue(builder.isAddDiscoveredInterceptors());
        // second call – false
        SmallRyeConfigBuilder r2 = builder.setAddDiscoveredInterceptors(false);
        assertSame(builder, r2);
        assertFalse(builder.isAddDiscoveredInterceptors());
    }

    /**
     * Idempotent behaviour when the same value is set repeatedly.
     */
    @Test
    void setAddDiscoveredInterceptors_idempotentTrue() {
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Repeated true should leave flag true");
    }

    @Test
    void setAddDiscoveredInterceptors_idempotentFalse() {
        builder.setAddDiscoveredInterceptors(false);
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Repeated false should leave flag false");
    }

    /**
     * Verify that setting the interceptor discovery flag does NOT affect any other
     * discovery‑related flags.
     */
    @Test
    void setAddDiscoveredInterceptors_doesNotAffectOtherDiscoveryFlags() {
        // pre‑condition: all other flags are false by default
        assertAll(() -> assertFalse(builder.isAddDiscoveredSources()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredValidator()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()));
        // act
        builder.setAddDiscoveredInterceptors(true);
        // assert that only the interceptor flag changed
        assertAll(() -> assertTrue(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSources()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredValidator()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()));
    }

    /**
     * Fluent chaining of two different discovery setters.
     */
    @Test
    void setAddDiscoveredInterceptors_and_setAddDiscoveredSources_fluentChaining() {
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(true).setAddDiscoveredSources(true);
        assertSame(builder, returned, "Chaining should return the original builder instance");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Interceptor flag should be true");
        assertTrue(builder.isAddDiscoveredSources(), "Sources flag should be true");
    }

    /**
     * Autounboxing test – passing a {@link Boolean} variable.
     */
    @Test
    void setAddDiscoveredInterceptors_autounboxingFromBooleanVariable() {
        // could also be false in another test
        final Boolean flag = Boolean.TRUE;
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(flag);
        assertSame(builder, returned);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Builder should treat Boolean.TRUE as primitive true");
    }
}