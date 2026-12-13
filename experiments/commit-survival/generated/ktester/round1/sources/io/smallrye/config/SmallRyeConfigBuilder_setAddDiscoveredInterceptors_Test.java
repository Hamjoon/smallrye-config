package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;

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
        // Nothing to clean up after each test
        builder = null;
    }

    private static Stream<Arguments> provideSingleCallCases() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    private static Stream<Arguments> provideTwoCallCases() {
        return Stream.of(// false → true
        Arguments.of(List.of(false, true), true), // true → false
        Arguments.of(List.of(true, false), false), // true → true
        Arguments.of(List.of(true, true), true), // false → false
        Arguments.of(List.of(false, false), false));
    }

    private static Stream<Arguments> provideThreeCallCases() {
        return Stream.of(Arguments.of(List.of(true, true, true), true), Arguments.of(List.of(false, false, false), false));
    }

    private static Stream<Arguments> provideIsolationCases() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    void setAddDiscoveredInterceptors_true_shouldEnableFlagAndReturnSameBuilder() {
        // Given
        boolean expected = true;
        // When
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(expected);
        // Then
        assertSame(builder, returned, "Method should return the same builder instance");
        assertTrue(builder.isAddDiscoveredInterceptors(), "isAddDiscoveredInterceptors() should reflect the value set to true");
    }

    @Test
    void setAddDiscoveredInterceptors_false_shouldDisableFlagAndReturnSameBuilder() {
        // Given
        // First enable the flag to ensure we are actually toggling it
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag should be true");
        boolean expected = false;
        // When
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(expected);
        // Then
        assertSame(builder, returned, "Method should return the same builder instance");
        assertFalse(builder.isAddDiscoveredInterceptors(), "isAddDiscoveredInterceptors() should reflect the value set to false");
    }

    /* --------------------------------------------------------------
     *  Single‑call behaviour (true / false)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "setAddDiscoveredInterceptors({0}) → flag={1}")
    @MethodSource("provideSingleCallCases")
    void setAddDiscoveredInterceptors_singleCall(boolean input, boolean expectedFlag) {
        // When
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(input);
        // Then
        assertSame(builder, returned, "Method must return the same builder instance for fluent usage");
        assertEquals(expectedFlag, builder.isAddDiscoveredInterceptors(), "isAddDiscoveredInterceptors() should reflect the value that was set");
    }

    /* --------------------------------------------------------------
     *  Chaining variations – two calls with different or same values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "chain({0}) → final flag={1}")
    @MethodSource("provideTwoCallCases")
    void setAddDiscoveredInterceptors_twoCalls(List<Boolean> calls, boolean finalExpected) {
        // Execute the chain, checking that each call returns the same instance
        SmallRyeConfigBuilder current = builder;
        for (boolean val : calls) {
            SmallRyeConfigBuilder ret = current.setAddDiscoveredInterceptors(val);
            assertSame(current, ret, "Each call must return the same builder instance");
            current = ret;
        }
        // Verify final state
        assertEquals(finalExpected, builder.isAddDiscoveredInterceptors(), "Final flag value must match the value from the last call");
    }

    /* --------------------------------------------------------------
     *  Idempotent behaviour – three calls with the same value
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "three identical calls({0}) → final flag={1}")
    @MethodSource("provideThreeCallCases")
    void setAddDiscoveredInterceptors_threeIdenticalCalls(List<Boolean> calls, boolean finalExpected) {
        SmallRyeConfigBuilder current = builder;
        for (boolean val : calls) {
            SmallRyeConfigBuilder ret = current.setAddDiscoveredInterceptors(val);
            assertSame(current, ret, "Each call must return the same builder instance");
            current = ret;
        }
        assertEquals(finalExpected, builder.isAddDiscoveredInterceptors(), "After three identical calls the flag must stay at that value");
    }

    /* --------------------------------------------------------------
     *  Isolation – other flags must remain at their default values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "isolation test setAddDiscoveredInterceptors({0})")
    @MethodSource("provideIsolationCases")
    void setAddDiscoveredInterceptors_isolation(boolean input) {
        // When
        builder.setAddDiscoveredInterceptors(input);
        // Then – the flag under test reflects the input
        assertEquals(input, builder.isAddDiscoveredInterceptors(), "The targeted flag must reflect the supplied value");
        // All other boolean flags defined in SmallRyeConfigBuilder should stay false
        assertAll("Other flags remain untouched", () -> assertFalse(builder.isAddDefaultInterceptors(), "isAddDefaultInterceptors() should stay false"), () -> assertFalse(builder.isAddDefaultSources(), "isAddDefaultSources() should stay false"), () -> assertFalse(builder.isAddDiscoveredConverters(), "isAddDiscoveredConverters() should stay false"), () -> assertFalse(builder.isAddDiscoveredCustomizers(), "isAddDiscoveredCustomizers() should stay false"), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "isAddDiscoveredSecretKeysHandlers() should stay false"), () -> assertFalse(builder.isAddDiscoveredSources(), "isAddDiscoveredSources() should stay false"), () -> assertFalse(builder.isAddDiscoveredValidator(), "isAddDiscoveredValidator() should stay false"));
    }
}
