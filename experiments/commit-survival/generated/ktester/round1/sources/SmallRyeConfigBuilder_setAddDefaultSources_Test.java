package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid side‑effects
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    private static Stream<Arguments> singleCallProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    private static Stream<Arguments> multipleCallsProvider() {
        return Stream.of(// idempotent false → false
        Arguments.of(false, false, false), // idempotent true → true
        Arguments.of(true, true, true), // false then true
        Arguments.of(false, true, true), // true then false (covered by other group but kept for completeness)
        Arguments.of(true, false, false));
    }

    @Test
    void setAddDefaultSources_shouldEnableDefaultSources_andReturnSameBuilder() {
        // given
        boolean expected = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(expected);
        // then
        assertSame(builder, returned, "setAddDefaultSources should return the same builder instance");
        assertTrue(builder.isAddDefaultSources(), "Builder should report that default sources are enabled");
    }

    @Test
    void setAddDefaultSources_shouldDisableDefaultSources_andReturnSameBuilder() {
        // given
        // first enable to ensure the flag can be toggled off
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Precondition failed: default sources should be enabled");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(false);
        // then
        assertSame(builder, returned, "setAddDefaultSources should return the same builder instance");
        assertFalse(builder.isAddDefaultSources(), "Builder should report that default sources are disabled");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] setAddDefaultSources({0}) → expected flag={1}")
    @MethodSource("singleCallProvider")
    void setAddDefaultSources_singleCall(boolean input, boolean expectedFlag) {
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(input);
        // then
        assertSame(builder, returned, "Method must return the same builder instance");
        assertEquals(expectedFlag, builder.isAddDefaultSources(), "Builder flag should reflect the value passed to setAddDefaultSources");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] setAddDefaultSources({0}) then setAddDefaultSources({1}) → final flag={2}")
    @MethodSource("multipleCallsProvider")
    void setAddDefaultSources_multipleCalls(boolean first, boolean second, boolean expectedFinalFlag) {
        // first invocation
        SmallRyeConfigBuilder firstReturned = builder.setAddDefaultSources(first);
        assertSame(builder, firstReturned, "First call must return the same builder instance");
        // second invocation
        SmallRyeConfigBuilder secondReturned = builder.setAddDefaultSources(second);
        assertSame(builder, secondReturned, "Second call must also return the same builder instance");
        // final state verification
        assertEquals(expectedFinalFlag, builder.isAddDefaultSources(), "Final flag must match the value supplied by the last invocation");
    }

    // --------------------------------------------------------------------- //
    @Test
    void setAddDefaultSources_overwriteAfterAddDefaultSources() {
        // addDefaultSources() internally sets the flag to true (and returns the builder)
        SmallRyeConfigBuilder afterAdd = builder.addDefaultSources();
        assertSame(builder, afterAdd, "addDefaultSources() should return the same builder");
        assertTrue(builder.isAddDefaultSources(), "Precondition: flag must be true after addDefaultSources()");
        // now overwrite with false
        SmallRyeConfigBuilder afterSet = builder.setAddDefaultSources(false);
        assertSame(builder, afterSet, "setAddDefaultSources should still return the same builder");
        assertFalse(builder.isAddDefaultSources(), "Flag must be overwritten to false");
    }

    // --------------------------------------------------------------------- //
    @Test
    void setAddDefaultSources_initialState() {
        // freshly created builder has flag = false (default)
        assertFalse(builder.isAddDefaultSources(), "New builder should start with flag = false");
        // enable it for the first time
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(true);
        assertSame(builder, returned, "Method must return the same builder instance");
        assertTrue(builder.isAddDefaultSources(), "Flag should be true after first enable");
    }
}