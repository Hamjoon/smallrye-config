package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    /**
     * Provides test data for {@link #isAddDiscoveredInterceptors_ChainingParameterized(List, boolean)}.
     */
    private static Stream<Arguments> chainingSequences() {
        return Stream.of(// single true
        Arguments.of(List.of(true), true), // true then false
        Arguments.of(List.of(true, false), false), // false then true then false
        Arguments.of(List.of(false, true, false), false), // true, false, true (the case from the JSON description)
        Arguments.of(List.of(true, false, true), true));
    }

    @Test
    void isAddDiscoveredInterceptors_ShouldBeFalseByDefault() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredInterceptors();
        // then
        assertFalse(result, "addDiscoveredInterceptors should be false by default");
    }

    @Test
    void isAddDiscoveredInterceptors_ShouldReflectSetValue() {
        // given
        builder.setAddDiscoveredInterceptors(true);
        // when
        boolean result = builder.isAddDiscoveredInterceptors();
        // then
        assertTrue(result, "addDiscoveredInterceptors should be true after calling setAddDiscoveredInterceptors(true)");
    }

    @Test
    void isAddDiscoveredInterceptors_ShouldReturnFalseWhenSetToFalse() {
        // given
        // first set true
        builder.setAddDiscoveredInterceptors(true);
        // then set false
        builder.setAddDiscoveredInterceptors(false);
        // when
        boolean result = builder.isAddDiscoveredInterceptors();
        // then
        assertFalse(result, "addDiscoveredInterceptors should be false after calling setAddDiscoveredInterceptors(false)");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Fluent API chaining
     *
     *  The builder methods are fluent; chaining multiple setAddDiscoveredInterceptors
     *  calls should leave the last call's value as the effective state.
     * --------------------------------------------------------------------- */
    @Test
    void isAddDiscoveredInterceptors_FluentChaining_ShouldRespectLastCall() {
        // given – chain three calls: true, false, true
        builder.setAddDiscoveredInterceptors(true).setAddDiscoveredInterceptors(false).setAddDiscoveredInterceptors(true);
        // when
        boolean result = builder.isAddDiscoveredInterceptors();
        // then
        assertTrue(result, "The final state should reflect the last chained call (true)");
    }

    /* --------------------------------------------------------------------- *
     *  Optional: Parameterised version for the chaining scenario.
     *  Demonstrates how a sequence of values can be tested with a single method.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => sequence={0}, expected={1}")
    @MethodSource("chainingSequences")
    void isAddDiscoveredInterceptors_ChainingParameterized(List<Boolean> sequence, boolean expected) {
        // Apply each value in order using the fluent API.
        for (Boolean value : sequence) {
            builder.setAddDiscoveredInterceptors(value);
        }
        // Verify the final state matches the expected outcome.
        assertEquals(expected, builder.isAddDiscoveredInterceptors(), () -> "After applying sequence " + sequence + " the result should be " + expected);
    }
}