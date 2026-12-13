package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        builder = null;
    }

    @Test
    void addDiscoveredSources_ShouldEnableFlagAndReturnSameBuilder() {
        // Given: a newly created builder where the flag is false by default
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should be false before invoking the method");
        // When: the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        // Then: the same builder instance is returned (fluent API)
        assertSame(builder, returned, "addDiscoveredSources should return the same builder instance");
        // And: the internal flag is now true
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should be true after invoking the method");
    }

    @Test
    void addDiscoveredSources_IdempotentWhenCalledMultipleTimes() {
        // First invocation
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Flag should be true after first call");
        // Second invocation should keep the flag true and not affect the builder instance
        SmallRyeConfigBuilder secondReturned = builder.addDiscoveredSources();
        assertSame(builder, secondReturned, "Second call should still return the same builder instance");
        assertTrue(builder.isAddDiscoveredSources(), "Flag should remain true after subsequent calls");
    }

    @Test
    void addDiscoveredSources_OverridesExplicitSetterToFalse() {
        // Explicitly set the flag to false
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "Explicit setter should set flag to false");
        // addDiscoveredSources must override it to true
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources should set flag to true even after explicit false");
    }

    @Test
    void addDiscoveredSources_DoesNotAffectOtherBooleanFlags() {
        // Ensure all other flags are at their default (false) before the call
        assertAll("pre‑condition defaults", () -> assertFalse(builder.isAddDefaultInterceptors()), () -> assertFalse(builder.isAddDefaultSources()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertFalse(builder.isAddDiscoveredValidator()), () -> assertFalse(builder.isAddPropertiesSources()), () -> assertFalse(builder.isAddSystemSources()));
        // Call the method under test
        builder.addDiscoveredSources();
        // Verify that only its own flag changed
        assertAll("post‑condition flags", () -> assertTrue(builder.isAddDiscoveredSources()), () -> assertFalse(builder.isAddDefaultInterceptors()), () -> assertFalse(builder.isAddDefaultSources()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertFalse(builder.isAddDiscoveredValidator()), () -> assertFalse(builder.isAddPropertiesSources()), () -> assertFalse(builder.isAddSystemSources()));
    }

    @Test
    void addDiscoveredSources_FlagRemainsTrueWhenExplicitlySetToTrueAfterwards() {
        // Enable via method
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
        // Explicitly set to true again – should stay true
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Explicitly setting to true after it is already true must keep it true");
    }

    @Test
    void addDiscoveredSources_FlagCanBeResetToFalseUsingExplicitSetter() {
        // Enable via method
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
        // Reset using explicit setter
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "Explicit setter should be able to clear the flag after it was set by addDiscoveredSources()");
    }

    @Test
    void addDiscoveredSources_NoSideEffectWhenOtherSettersAreUsed() {
        // Enable discovered sources
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
        // Change a different flag
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Other flag should be set to true as requested");
        // Verify discovered‑sources flag is still true and all others unchanged
        assertAll("combined state", () -> assertTrue(builder.isAddDiscoveredSources()), () -> assertTrue(builder.isAddDefaultSources()), () -> assertFalse(builder.isAddDefaultInterceptors()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertFalse(builder.isAddDiscoveredValidator()), () -> assertFalse(builder.isAddPropertiesSources()), () -> assertFalse(builder.isAddSystemSources()));
    }

    @Test
    void addDiscoveredSources_ChainsWithOtherBuilderMethods() {
        // Chain with a different builder method (withDefaultValue) and verify fluent API
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources().withDefaultValue("my.prop", "value");
        // The returned builder must be the original instance
        assertSame(builder, returned, "Chaining should return the same builder instance");
        // Flag must stay true after the chain
        assertTrue(builder.isAddDiscoveredSources(), "Flag must remain true after chaining with another builder method");
    }

    @Test
    void addDiscoveredSources_RepeatedToggleSequenceEndsWithTrue() {
        // Sequence: false -> addDiscoveredSources -> false -> addDiscoveredSources
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources());
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources());
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Final state after alternating calls must be true");
    }
}