package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SmallRyeConfigBuilder_addDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the builder reference; helps GC in long test runs.
        builder = null;
    }

    @Test
    @DisplayName("addDiscoveredValidator() enables validator discovery and returns the same builder")
    void testAddDiscoveredValidatorEnablesFlagAndReturnsSelf() {
        // Given: a freshly created builder (already prepared in @BeforeEach)
        // When: the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        // Then: the same instance is returned (method chaining)
        assertSame(builder, returned, "addDiscoveredValidator() should return the same builder instance");
        // And: the internal flag is set to true
        assertTrue(builder.isAddDiscoveredValidator(), "After calling addDiscoveredValidator(), isAddDiscoveredValidator() must return true");
    }

    @Test
    @DisplayName("addDiscoveredValidator() is idempotent")
    void testAddDiscoveredValidatorIdempotent() {
        // Given: the flag is already true after the first call
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: flag must be true after first call");
        // When: the method is called again
        SmallRyeConfigBuilder secondCall = builder.addDiscoveredValidator();
        // Then: the same instance is returned and flag remains true
        assertSame(builder, secondCall, "Second call should also return the same builder instance");
        assertTrue(builder.isAddDiscoveredValidator(), "Flag must remain true after subsequent calls");
    }

    @Test
    @DisplayName("Default flag is false before any call")
    void testDefaultFlagIsFalse() {
        assertFalse(builder.isAddDiscoveredValidator(), "The validator discovery flag must be false on a newly created builder");
    }

    @Test
    @DisplayName("Explicitly set flag to false then call addDiscoveredValidator()")
    void testSetterOverridesThenAddDiscoveredValidator() {
        builder.setAddDiscoveredValidator(false);
        assertFalse(builder.isAddDiscoveredValidator(), "Pre‑condition: flag must be false after setter");
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator() must set the flag back to true");
    }

    @Test
    @DisplayName("Explicitly set flag to true then call addDiscoveredValidator() (idempotent after true)")
    void testSetterTrueThenAddDiscoveredValidator() {
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: flag must be true after setter");
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        assertSame(builder, returned, "Method must still return the same instance");
        assertTrue(builder.isAddDiscoveredValidator(), "Flag must remain true after the call");
    }

    @Test
    @DisplayName("addDiscoveredValidator() flips only its own flag")
    void testOnlyValidatorFlagIsFlipped() {
        // Ensure all flags are false before the call.
        assertAll("pre‑condition flags", () -> assertFalse(builder.isAddDefaultSources()), () -> assertFalse(builder.isAddDefaultInterceptors()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertFalse(builder.isAddDiscoveredSources()), () -> assertFalse(builder.isAddPropertiesSources()), () -> assertFalse(builder.isAddSystemSources()), () -> assertFalse(builder.isAddDiscoveredValidator()));
        builder.addDiscoveredValidator();
        // Only the validator flag should be true now.
        assertAll("post‑call flags", () -> assertTrue(builder.isAddDiscoveredValidator(), "Validator flag must be true"), () -> assertFalse(builder.isAddDefaultSources()), () -> assertFalse(builder.isAddDefaultInterceptors()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredCustomizers()), () -> assertFalse(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertFalse(builder.isAddDiscoveredSources()), () -> assertFalse(builder.isAddPropertiesSources()), () -> assertFalse(builder.isAddSystemSources()));
    }

    @Test
    @DisplayName("Chaining addDiscoveredValidator() with addDefaultSources() keeps validator flag")
    void testChainWithAddDefaultSources() {
        SmallRyeConfigBuilder afterValidator = builder.addDiscoveredValidator();
        assertTrue(afterValidator.isAddDiscoveredValidator(), "Validator flag must be true after addDiscoveredValidator()");
        SmallRyeConfigBuilder afterDefaultSources = afterValidator.addDefaultSources();
        assertSame(builder, afterDefaultSources, "Chained call must still return the original builder instance");
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag must stay true after subsequent fluent call");
    }

    @Test
    @DisplayName("Calling withValidateUnknown(true) after addDiscoveredValidator() does not reset flag")
    void testWithValidateUnknownDoesNotResetValidatorFlag() {
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag must be true before withValidateUnknown()");
        SmallRyeConfigBuilder afterValidate = builder.withValidateUnknown(true);
        assertSame(builder, afterValidate, "withValidateUnknown() should return the same builder instance");
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag must remain true after withValidateUnknown()");
    }

    @Test
    @DisplayName("Multiple fluent calls preserve flag across different orderings")
    void testMultipleFluentCallsPreserveFlag() {
        // Different ordering: first withValidateUnknown, then addDiscoveredValidator, then addDefaultSources
        builder.withValidateUnknown(true).addDiscoveredValidator().addDefaultSources();
        assertAll("final state", () -> assertTrue(builder.isAddDiscoveredValidator(), "Validator flag must be true after mixed fluent calls"), () -> assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true after its call"), () -> assertFalse(builder.isAddDefaultInterceptors(), "Unrelated flags must stay false"));
    }
}
