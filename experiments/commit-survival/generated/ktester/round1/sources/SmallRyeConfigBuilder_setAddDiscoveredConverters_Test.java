package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(Arguments.of(true, false), Arguments.of(false, true));
    }

    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    void setAddDiscoveredConverters_shouldEnableFlag_andReturnSameBuilder() {
        // given – the builder is freshly created; the default flag is false
        assertFalse(builder.isAddDiscoveredConverters(), "Default value of addDiscoveredConverters should be false");
        // when – we enable the flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(true);
        // then – the same instance is returned (fluent API)
        assertSame(builder, returned, "setAddDiscoveredConverters should return the same builder instance");
        // and – the flag is now true
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag should be true after setting it to true");
    }

    @Test
    void setAddDiscoveredConverters_shouldDisableFlag_andReturnSameBuilder() {
        // given – enable the flag first to ensure we can later disable it
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag should be true after enabling it");
        // when – we disable the flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(false);
        // then – the same instance is returned
        assertSame(builder, returned, "setAddDiscoveredConverters should return the same builder instance");
        // and – the flag is now false
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag should be false after setting it to false");
    }

    @ParameterizedTest(name = "[{index}] first={0}, second={1}")
    @MethodSource("toggleSequenceProvider")
    void setAddDiscoveredConverters_toggleSequence(boolean firstCall, boolean secondCall) {
        // first invocation
        SmallRyeConfigBuilder afterFirst = builder.setAddDiscoveredConverters(firstCall);
        assertSame(builder, afterFirst, "First call must return the same builder instance");
        assertEquals(firstCall, builder.isAddDiscoveredConverters(), "Flag after first call should match the supplied value");
        // second invocation
        SmallRyeConfigBuilder afterSecond = builder.setAddDiscoveredConverters(secondCall);
        assertSame(builder, afterSecond, "Second call must also return the same builder instance");
        assertEquals(secondCall, builder.isAddDiscoveredConverters(), "Flag after second call should reflect the second supplied value");
    }

    @Test
    void setAddDiscoveredConverters_fluentChaining_multipleValues() {
        // chain: true -> false -> true
        List<Boolean> chainValues = Arrays.asList(true, false, true);
        SmallRyeConfigBuilder current = builder;
        for (Boolean value : chainValues) {
            SmallRyeConfigBuilder returned = current.setAddDiscoveredConverters(value);
            assertSame(builder, returned, "Each call in the chain must return the original builder");
            current = returned;
        }
        // final state must be the last value in the list
        assertEquals(chainValues.get(chainValues.size() - 1), builder.isAddDiscoveredConverters(), "Final flag state should match the last value in the chain");
    }

    @ParameterizedTest(name = "[{index}] repeatedValue={0}")
    @MethodSource("idempotentProvider")
    void setAddDiscoveredConverters_idempotent(boolean repeatedValue) {
        // first call
        SmallRyeConfigBuilder first = builder.setAddDiscoveredConverters(repeatedValue);
        assertSame(builder, first, "First call must return the same builder");
        assertEquals(repeatedValue, builder.isAddDiscoveredConverters(), "Flag after first call should be set to the repeated value");
        // second (idempotent) call
        SmallRyeConfigBuilder second = builder.setAddDiscoveredConverters(repeatedValue);
        assertSame(builder, second, "Second call must also return the same builder");
        assertEquals(repeatedValue, builder.isAddDiscoveredConverters(), "Flag after second (idempotent) call should remain unchanged");
    }

    @Test
    void setAddDiscoveredConverters_isolationFromOtherFlags() {
        // set discovered converters flag
        SmallRyeConfigBuilder returned1 = builder.setAddDiscoveredConverters(true);
        assertSame(builder, returned1, "setAddDiscoveredConverters should return the same builder");
        // set a different flag (addDefaultSources) to false
        SmallRyeConfigBuilder returned2 = builder.setAddDefaultSources(false);
        assertSame(builder, returned2, "setAddDefaultSources should also return the same builder");
        // verify each flag reflects only its own setter
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must be true after its setter");
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag must be false after its setter");
    }

    @Test
    void setAddDiscoveredConverters_mixedChainingWithOtherMethods() {
        // chain: set flag true -> add a default value -> set flag false
        SmallRyeConfigBuilder step1 = builder.setAddDiscoveredConverters(true);
        assertSame(builder, step1, "First step must return the same builder");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should be true after first step");
        SmallRyeConfigBuilder step2 = builder.withDefaultValue("my.key", "myValue");
        assertSame(builder, step2, "Second step (withDefaultValue) must return the same builder");
        assertEquals("myValue", builder.getDefaultValues().get("my.key"), "Default values map must contain the entry added via withDefaultValue");
        SmallRyeConfigBuilder step3 = builder.setAddDiscoveredConverters(false);
        assertSame(builder, step3, "Third step must return the same builder");
        assertFalse(builder.isAddDiscoveredConverters(), "Flag should be false after the final setAddDiscoveredConverters call");
    }
}
