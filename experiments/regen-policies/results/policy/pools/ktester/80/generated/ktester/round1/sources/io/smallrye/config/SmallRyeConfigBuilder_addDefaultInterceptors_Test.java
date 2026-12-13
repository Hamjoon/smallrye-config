package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the garbage collector and makes the intent clear.
        builder = null;
    }

    @Test
    void addDefaultInterceptors_shouldEnableFlagAndReturnSameBuilder() {
        // given – a newly created builder (already done in @BeforeEach)
        assertFalse(builder.isAddDefaultInterceptors(), "Default flag should be false before invoking addDefaultInterceptors");
        // when
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should be true after invoking addDefaultInterceptors");
    }

    @Test
    void addDefaultInterceptors_isIdempotent() {
        // given
        // first call sets the flag
        builder.addDefaultInterceptors();
        // when
        SmallRyeConfigBuilder secondCall = builder.addDefaultInterceptors();
        // then
        assertSame(builder, secondCall, "Second call should still return the same instance");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must remain true after repeated calls");
    }

    @Test
    void initialFlagState_isFalse() {
        // Verify that a newly created builder has the flag disabled.
        assertFalse(builder.isAddDefaultInterceptors(), "New builder must have addDefaultInterceptors flag set to false");
    }

    @Test
    void explicitSetter_canDisableFlagAfterAdd() {
        // given
        // flag = true
        builder.addDefaultInterceptors();
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(false);
        // then
        assertSame(builder, returned, "Setter should return the same builder instance");
        assertFalse(builder.isAddDefaultInterceptors(), "Flag must reflect the value supplied to setAddDefaultInterceptors(false)");
    }

    @Test
    void explicitSetter_canEnableFlagWithoutCallingAdd() {
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(true);
        // then
        assertSame(builder, returned, "Setter should return the same builder instance");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must be true after setAddDefaultInterceptors(true)");
    }

    @Test
    void addDefaultInterceptors_afterExplicitTrueSetter() {
        // given
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: flag is true");
        // when
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // then
        assertSame(builder, returned, "Method should return the same builder instance");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must stay true when addDefaultInterceptors() is called after an explicit true setter");
    }

    @Test
    void addDefaultInterceptors_afterExplicitFalseSetter() {
        // given
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "Pre‑condition: flag is false");
        // when
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // then
        assertSame(builder, returned, "Method should return the same builder instance");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must become true after addDefaultInterceptors() even if it was previously set to false");
    }

    @Test
    void explicitSetter_overridesMultiplePriorAdds() {
        // given
        builder.addDefaultInterceptors();
        // flag still true
        builder.addDefaultInterceptors();
        // when
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(false);
        // then
        assertSame(builder, returned, "Setter should return the same builder instance");
        assertFalse(builder.isAddDefaultInterceptors(), "Flag must be false after setAddDefaultInterceptors(false) even after multiple addDefaultInterceptors() calls");
    }

    @Test
    void fluentChaining_withValidateUnknown_keepsFlagTrue() {
        // when
        builder.addDefaultInterceptors().withValidateUnknown(true);
        // then
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must remain true after chaining withValidateUnknown");
    }

    @Test
    void builderIdentityAcrossMixedFluentChain(@Mock ConfigSource mockSource) {
        // Build a mixed chain where addDefaultInterceptors appears more than once.
        SmallRyeConfigBuilder step1 = builder.addDefaultInterceptors();
        SmallRyeConfigBuilder step2 = step1.withValidateUnknown(true);
        SmallRyeConfigBuilder step3 = step2.withSources(mockSource);
        SmallRyeConfigBuilder step4 = step3.addDefaultInterceptors();
        // All steps must be the same instance.
        assertAll(() -> assertSame(builder, step1, "First addDefaultInterceptors should return original builder"), () -> assertSame(builder, step2, "withValidateUnknown should return original builder"), () -> assertSame(builder, step3, "withSources should return original builder"), () -> assertSame(builder, step4, "Second addDefaultInterceptors should return original builder"));
        // Final flag state must be true.
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must be true after the mixed fluent chain");
    }

    @Test
    void addDefaultInterceptors_doesNotAffectOtherFlags() {
        // Pre‑condition: other flags are false.
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: addDefaultSources flag should be false");
        // when
        builder.addDefaultInterceptors();
        // then
        assertFalse(builder.isAddDefaultSources(), "Calling addDefaultInterceptors must not modify the addDefaultSources flag");
    }
}