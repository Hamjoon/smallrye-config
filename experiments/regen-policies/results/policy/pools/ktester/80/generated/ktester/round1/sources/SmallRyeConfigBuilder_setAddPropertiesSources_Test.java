package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddPropertiesSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    private static Stream<Arguments> basicBooleanProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    void setAddPropertiesSources_true_shouldEnableFlagAndReturnSelf() {
        // when
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(true);
        // then
        assertSame(builder, returned, "setAddPropertiesSources should return the same builder instance");
        assertTrue(builder.isAddPropertiesSources(), "After setting true, isAddPropertiesSources() should return true");
    }

    @Test
    void setAddPropertiesSources_false_shouldDisableFlagAndReturnSelf() {
        // given: enable first to ensure the flag can be turned off
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "Pre‑condition failed: flag should be true");
        // when
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(false);
        // then
        assertSame(builder, returned, "setAddPropertiesSources should return the same builder instance");
        assertFalse(builder.isAddPropertiesSources(), "After setting false, isAddPropertiesSources() should return false");
    }

    @Test
    void setAddPropertiesSources_true_twice_idempotent() {
        SmallRyeConfigBuilder first = builder.setAddPropertiesSources(true);
        SmallRyeConfigBuilder second = builder.setAddPropertiesSources(true);
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        assertTrue(builder.isAddPropertiesSources(), "Flag must remain true after two identical true calls");
    }

    @Test
    void setAddPropertiesSources_false_twice_idempotent() {
        SmallRyeConfigBuilder first = builder.setAddPropertiesSources(false);
        SmallRyeConfigBuilder second = builder.setAddPropertiesSources(false);
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        assertFalse(builder.isAddPropertiesSources(), "Flag must remain false after two identical false calls");
    }

    @Test
    void toggle_true_then_false() {
        SmallRyeConfigBuilder r1 = builder.setAddPropertiesSources(true);
        SmallRyeConfigBuilder r2 = builder.setAddPropertiesSources(false);
        assertSame(builder, r1, "First call should return the original builder");
        assertSame(builder, r2, "Second call should also return the original builder");
        assertFalse(builder.isAddPropertiesSources(), "After true → false sequence, flag must be false");
    }

    @Test
    void toggle_false_then_true() {
        // start from default (false)
        SmallRyeConfigBuilder r1 = builder.setAddPropertiesSources(false);
        SmallRyeConfigBuilder r2 = builder.setAddPropertiesSources(true);
        assertSame(builder, r1, "First call (no‑op) should return the original builder");
        assertSame(builder, r2, "Second call should also return the original builder");
        assertTrue(builder.isAddPropertiesSources(), "After false → true sequence, flag must be true");
    }

    @Test
    void methodChaining_withOtherSetter() {
        // chain setAddPropertiesSources and setAddDefaultSources
        SmallRyeConfigBuilder r1 = builder.setAddPropertiesSources(true);
        SmallRyeConfigBuilder r2 = builder.setAddDefaultSources(true);
        assertSame(builder, r1, "setAddPropertiesSources should return the original builder");
        assertSame(builder, r2, "setAddDefaultSources should also return the original builder");
        assertTrue(builder.isAddPropertiesSources(), "isAddPropertiesSources() must be true after chaining");
        assertTrue(builder.isAddDefaultSources(), "isAddDefaultSources() must be true after chaining");
    }

    @Test
    void setAddPropertiesSources_withBooleanWrapper_true() {
        // autounboxed to primitive
        Boolean wrapper = Boolean.TRUE;
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(wrapper);
        assertSame(builder, returned, "Method should return the same builder instance");
        assertTrue(builder.isAddPropertiesSources(), "Wrapper TRUE should result in flag being true");
    }

    @Test
    void setAddPropertiesSources_withBooleanWrapper_false() {
        // autounboxed to primitive
        Boolean wrapper = Boolean.FALSE;
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(wrapper);
        assertSame(builder, returned, "Method should return the same builder instance");
        assertFalse(builder.isAddPropertiesSources(), "Wrapper FALSE should result in flag being false");
    }

    @ParameterizedTest(name = "setAddPropertiesSources({0}) should set flag to {0}")
    @MethodSource("basicBooleanProvider")
    void parameterized_basicBehavior(boolean value) {
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(value);
        assertSame(builder, returned);
        assertEquals(value, builder.isAddPropertiesSources(), "Flag must match the supplied value");
    }
}