package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyBeanStyleGetters_Test {

    // Mocks for the constructor dependencies
    @Mock
    SmallRyeConfig mockConfig;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder mockMappingBuilder;

    // The instance under test
    ConfigMappingContext context;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        final Boolean input;

        final boolean expected;

        final String description;

        ArgumentsHolder(Boolean input, boolean expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor performs a fair amount of work, but for the purpose of
        // testing {@code applyBeanStyleGetters} we can safely use mocks – the
        // constructor only reads from the mocks and never invokes any real
        // behaviour.
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
        // The constructor only reads from the supplied mocks; using them is safe.
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
    }

    /**
     * Helper that reads the private {@code beanStyleGetters} field via reflection.
     */
    private static boolean getBeanStyleGettersFlag(ConfigMappingContext ctx) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField("beanStyleGetters");
            f.setAccessible(true);
            return (boolean) f.get(ctx);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access beanStyleGetters field", e);
        }
    }

    private static Stream<ArgumentsHolder> trueFalseProvider() {
        return Stream.of(new ArgumentsHolder(Boolean.TRUE, true, "true input"), new ArgumentsHolder(Boolean.FALSE, false, "false input"));
    }

    @Test
    void applyBeanStyleGetters_shouldAcceptTrue() {
        assertDoesNotThrow(() -> context.applyBeanStyleGetters(Boolean.TRUE));
        // Calling again with a different non‑null value should also succeed
        assertDoesNotThrow(() -> context.applyBeanStyleGetters(Boolean.FALSE));
    }

    @Test
    void applyBeanStyleGetters_shouldAcceptFalse() {
        assertDoesNotThrow(() -> context.applyBeanStyleGetters(Boolean.FALSE));
        // Re‑apply the same value – still no exception
        assertDoesNotThrow(() -> context.applyBeanStyleGetters(Boolean.FALSE));
    }

    @Test
    void applyBeanStyleGetters_shouldIgnoreNull() {
        // First set a known state
        context.applyBeanStyleGetters(Boolean.TRUE);
        // Now pass null – the method must simply return without altering state
        assertDoesNotThrow(() -> context.applyBeanStyleGetters(null));
        // Subsequent non‑null call should still work normally
        assertDoesNotThrow(() -> context.applyBeanStyleGetters(Boolean.FALSE));
    }

    @Test
    void defaultBeanStyleGetters_isFalse() {
        assertFalse(getBeanStyleGettersFlag(context), "The beanStyleGetters flag should be false by default");
    }

    @Test
    void applyBeanStyleGetters_setsTrue() {
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getBeanStyleGettersFlag(context), "After applying Boolean.TRUE the flag must be true");
    }

    @Test
    void applyBeanStyleGetters_setsFalse() {
        // start from default false – calling with false should keep it false
        context.applyBeanStyleGetters(Boolean.FALSE);
        assertFalse(getBeanStyleGettersFlag(context), "After applying Boolean.FALSE the flag must be false");
    }

    @Test
    void applyBeanStyleGetters_nullLeavesTrueUnchanged() {
        // set true first
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getBeanStyleGettersFlag(context), "Pre‑condition: flag should be true");
        // null should not modify
        context.applyBeanStyleGetters(null);
        assertTrue(getBeanStyleGettersFlag(context), "Null argument must not change true flag");
    }

    @Test
    void applyBeanStyleGetters_nullLeavesFalseUnchanged() {
        // default is false, no prior change
        assertFalse(getBeanStyleGettersFlag(context), "Pre‑condition: flag should be false");
        context.applyBeanStyleGetters(null);
        assertFalse(getBeanStyleGettersFlag(context), "Null argument must not change false flag");
    }

    @Test
    void toggleTrueThenFalse() {
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getBeanStyleGettersFlag(context), "After first call flag must be true");
        context.applyBeanStyleGetters(Boolean.FALSE);
        assertFalse(getBeanStyleGettersFlag(context), "After second call flag must be false");
    }

    @Test
    void idempotentTrueCalls() {
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getBeanStyleGettersFlag(context), "First true call should set flag to true");
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getBeanStyleGettersFlag(context), "Second true call must leave flag true");
    }

    @Test
    void idempotentFalseCalls() {
        // start from default false
        context.applyBeanStyleGetters(Boolean.FALSE);
        assertFalse(getBeanStyleGettersFlag(context), "First false call keeps flag false");
        context.applyBeanStyleGetters(Boolean.FALSE);
        assertFalse(getBeanStyleGettersFlag(context), "Second false call keeps flag false");
    }

    @Test
    void multipleNullCallsDoNotChangeFlag() {
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getBeanStyleGettersFlag(context), "Initial true flag");
        context.applyBeanStyleGetters(null);
        assertTrue(getBeanStyleGettersFlag(context), "First null must keep true");
        context.applyBeanStyleGetters(null);
        assertTrue(getBeanStyleGettersFlag(context), "Second null must keep true");
    }

    @Test
    void booleanValueOfTrueBehavesLikeTRUE() {
        Boolean bool = Boolean.valueOf(true);
        context.applyBeanStyleGetters(bool);
        assertTrue(getBeanStyleGettersFlag(context), "Boolean.valueOf(true) should set flag to true");
    }

    @Test
    void newBooleanFalseBehavesLikeFALSE() {
        Boolean bool = new Boolean(false);
        context.applyBeanStyleGetters(bool);
        assertFalse(getBeanStyleGettersFlag(context), "new Boolean(false) should set flag to false");
    }

    @ParameterizedTest(name = "applyBeanStyleGetters({2}) sets flag to {1}")
    @MethodSource("trueFalseProvider")
    void applyBeanStyleGetters_parameterised(ArgumentsHolder holder) {
        context.applyBeanStyleGetters(holder.input);
        assertEquals(holder.expected, getBeanStyleGettersFlag(context), "Flag should match expected value for " + holder.description);
    }
}
