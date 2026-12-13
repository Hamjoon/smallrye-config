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
class SmallRyeConfigBuilder_setAddDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC (not strictly necessary)
        builder = null;
    }

    /**
     * Provides the two basic boolean values.
     */
    private static Stream<Arguments> basicBooleanProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    /**
     * Provides toggle sequences together with the expected final flag value.
     * Each argument consists of:
     * <ul>
     *   <li>boolean[] – the sequence of values passed to setAddDefaultInterceptors</li>
     *   <li>boolean   – the expected final state of the flag</li>
     *   <li>String    – a human‑readable description for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(// true → false  => final false
        Arguments.of(new boolean[] { true, false }, false, "true → false"), // true → false → true => final true
        Arguments.of(new boolean[] { true, false, true }, true, "true → false → true"));
    }

    @Test
    void setAddDefaultInterceptors_shouldEnableInterceptors_andReturnSameBuilder() {
        // given
        Assertions.assertFalse(builder.isAddDefaultInterceptors(), "Default value of addDefaultInterceptors should be false");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(true);
        // then
        Assertions.assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be true after setting it");
        Assertions.assertSame(builder, returned, "setAddDefaultInterceptors should return the same builder instance for fluent API");
    }

    @Test
    void setAddDefaultInterceptors_shouldDisableInterceptors_andReturnSameBuilder() {
        // given
        // first enable to ensure the flag can be switched off
        builder.setAddDefaultInterceptors(true);
        Assertions.assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: flag should be true before disabling");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(false);
        // then
        Assertions.assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be false after disabling");
        Assertions.assertSame(builder, returned, "setAddDefaultInterceptors should return the same builder instance for fluent API");
    }

    /**
     * Default state – a newly created builder must have the flag set to false.
     */
    @Test
    void initialDefaultState_isAddDefaultInterceptors_false() {
        Assertions.assertFalse(builder.isAddDefaultInterceptors(), "A newly created SmallRyeConfigBuilder should have addDefaultInterceptors = false");
    }

    /**
     * Basic true / false behaviour – supplied by a method source.
     */
    @ParameterizedTest(name = "setAddDefaultInterceptors({0}) should set flag accordingly")
    @MethodSource("basicBooleanProvider")
    void setAddDefaultInterceptors_basicBehavior(boolean value) {
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(value);
        Assertions.assertEquals(value, builder.isAddDefaultInterceptors(), "Flag should reflect the value passed to setAddDefaultInterceptors");
        Assertions.assertSame(builder, returned, "Method must return the same builder instance for fluent chaining");
    }

    /**
     * Idempotent calls – setting the same value twice must leave the flag unchanged.
     */
    @ParameterizedTest(name = "setAddDefaultInterceptors({0}) called twice")
    @MethodSource("basicBooleanProvider")
    void setAddDefaultInterceptors_idempotent(boolean value) {
        // first call
        builder.setAddDefaultInterceptors(value);
        // second call
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(value);
        Assertions.assertEquals(value, builder.isAddDefaultInterceptors(), "Flag should remain the same after idempotent call");
        Assertions.assertSame(builder, returned, "Method must continue to return the same builder instance");
    }

    /**
     * Toggle sequences – the flag must reflect the *last* invocation in the series.
     */
    @ParameterizedTest(name = "toggle sequence {2} -> final flag = {1}")
    @MethodSource("toggleSequenceProvider")
    void setAddDefaultInterceptors_toggleSequence(boolean[] sequence, boolean expectedFinal, String description) {
        SmallRyeConfigBuilder lastReturned = null;
        for (boolean v : sequence) {
            lastReturned = builder.setAddDefaultInterceptors(v);
        }
        Assertions.assertEquals(expectedFinal, builder.isAddDefaultInterceptors(), "After the sequence " + description + " the flag should be " + expectedFinal);
        Assertions.assertSame(builder, lastReturned, "Each call must return the same builder instance");
    }

    /**
     * Fluent chaining – calling another setter must not modify the previously set flag.
     */
    @Test
    void setAddDefaultInterceptors_fluentChainingWithOtherSetters() {
        // set the flag first
        builder.setAddDefaultInterceptors(true);
        // invoke a different builder setter
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(true);
        // verify the flag is untouched
        Assertions.assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should stay true after calling setAddDefaultSources");
        Assertions.assertSame(builder, returned, "setAddDefaultSources must also return the same builder instance");
    }
}
