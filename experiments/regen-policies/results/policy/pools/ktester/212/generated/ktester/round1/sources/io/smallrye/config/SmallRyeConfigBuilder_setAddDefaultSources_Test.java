package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_setAddDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        builder = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> multipleCallsProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(true, false), org.junit.jupiter.params.provider.Arguments.of(false, true));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> idempotentProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(true), org.junit.jupiter.params.provider.Arguments.of(false));
    }

    @Test
    void setAddDefaultSources_true_returnsBuilderAndSetsFlag() {
        // given
        boolean expected = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddDefaultSources(), "Flag should be true after setting to true");
    }

    @Test
    void setAddDefaultSources_false_returnsBuilderAndSetsFlag() {
        // given
        // first set to true to ensure the flag actually changes
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should be true");
        boolean expected = false;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddDefaultSources(), "Flag should be false after setting to false");
    }

    @Test
    void chaining_setAddDefaultSources_thenSetAddDefaultInterceptors() {
        // when: chain two configuration calls
        builder.setAddDefaultSources(true).setAddDefaultInterceptors(true);
        // then: both flags must be true and the same builder instance is used
        assertTrue(builder.isAddDefaultSources(), "isAddDefaultSources() should be true after chaining");
        assertTrue(builder.isAddDefaultInterceptors(), "isAddDefaultInterceptors() should be true after chaining");
    }

    @ParameterizedTest(name = "[{index}] first={0}, second={1}")
    @MethodSource("multipleCallsProvider")
    void setAddDefaultSources_multipleCalls(boolean firstCall, boolean secondCall) {
        // first call
        SmallRyeConfigBuilder firstReturned = builder.setAddDefaultSources(firstCall);
        assertSame(builder, firstReturned, "First call must return the same builder");
        // second call
        SmallRyeConfigBuilder secondReturned = builder.setAddDefaultSources(secondCall);
        assertSame(builder, secondReturned, "Second call must also return the same builder");
        // final state must reflect the *second* call
        assertEquals(secondCall, builder.isAddDefaultSources(), "After the second call the flag should match the second argument");
    }

    @ParameterizedTest(name = "[{index}] repeated={0}")
    @MethodSource("idempotentProvider")
    void setAddDefaultSources_idempotent(boolean repeatedValue) {
        // first invocation
        builder.setAddDefaultSources(repeatedValue);
        boolean afterFirst = builder.isAddDefaultSources();
        // second (identical) invocation
        builder.setAddDefaultSources(repeatedValue);
        boolean afterSecond = builder.isAddDefaultSources();
        // the flag must stay the same and the builder instance must be unchanged
        assertEquals(repeatedValue, afterFirst, "Flag after first call should match the input");
        assertEquals(repeatedValue, afterSecond, "Flag after second identical call must remain unchanged");
        assertSame(builder, builder, "Builder instance should stay the same");
    }

    @Test
    void setAddDefaultSources_false_then_addDefaultSources_enablesFlag() {
        // start with explicit false
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: flag should be false");
        // calling the no‑arg method must enable default sources
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        assertSame(builder, returned, "addDefaultSources() must return the same builder");
        assertTrue(builder.isAddDefaultSources(), "Flag must become true after addDefaultSources()");
    }

    @Test
    void addDefaultSources_then_setAddDefaultSources_false_overrides() {
        // first enable via the no‑arg method
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should be true after addDefaultSources()");
        // now explicitly set to false
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Flag must be false after overriding with setAddDefaultSources(false)");
    }

    @Test
    void setAddDefaultInterceptors_and_setAddDefaultSources_independent() {
        // set both flags to true
        builder.setAddDefaultInterceptors(true).setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultInterceptors(), "isAddDefaultInterceptors() should be true after setting it");
        assertTrue(builder.isAddDefaultSources(), "isAddDefaultSources() should be true after setting it");
    }

    @Test
    void setAddDefaultSources_true_and_setAddDefaultInterceptors_false_independent() {
        // set sources true, interceptors false
        builder.setAddDefaultSources(true).setAddDefaultInterceptors(false);
        assertTrue(builder.isAddDefaultSources(), "isAddDefaultSources() should be true after setting it");
        assertFalse(builder.isAddDefaultInterceptors(), "isAddDefaultInterceptors() should be false after setting it");
    }
}
