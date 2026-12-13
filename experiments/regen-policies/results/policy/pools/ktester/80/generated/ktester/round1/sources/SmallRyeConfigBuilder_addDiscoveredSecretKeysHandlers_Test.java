package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigValidator // used for fluent‑chaining test
    dummyValidator;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    @DisplayName("addDiscoveredSecretKeysHandlers() should enable the flag and return the builder")
    void testAddDiscoveredSecretKeysHandlersEnablesFlag() {
        // given – the builder is freshly created, the flag must be false
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be false before the method is invoked");
        // when – the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        // then – the flag is true and the same instance is returned
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after invoking addDiscoveredSecretKeysHandlers()");
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
    }

    @Test
    @DisplayName("Calling addDiscoveredSecretKeysHandlers() multiple times remains idempotent")
    void testAddDiscoveredSecretKeysHandlersIdempotent() {
        // first call
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after first invocation");
        // second call – should stay true and not throw
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should remain true after subsequent invocations");
    }

    @Test
    @DisplayName("Default flag is false before any invocation")
    void testDefaultFlagIsFalse() {
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "The flag should be false on a newly created builder");
    }

    @Test
    @DisplayName("Fluent chaining works after enabling secret‑key handlers")
    void testFluentChainingAfterEnabling() {
        SmallRyeConfigBuilder chained = builder.addDiscoveredSecretKeysHandlers().withValidator(dummyValidator);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must stay true after further fluent calls");
        assertSame(builder, chained, "Chaining should continue to return the original builder instance");
    }

    @Test
    @DisplayName("Setter false → fluent true overrides the flag")
    void testSetterFalseThenFluentTrue() {
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Setter should set flag to false");
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Fluent method must overwrite and set flag to true");
    }

    @Test
    @DisplayName("Fluent true → setter false clears the flag")
    void testFluentTrueThenSetterFalse() {
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Fluent call sets flag to true");
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Explicit setter must be able to clear the flag afterwards");
    }

    @Test
    @DisplayName("Setter true → fluent true leaves flag true (idempotent)")
    void testSetterTrueThenFluentTrue() {
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Setter should set flag to true");
        // should stay true
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Fluent method must keep the flag true when it is already true");
    }

    @Test
    @DisplayName("Only the secret‑key‑handlers flag is affected")
    void testOnlyOwnFlagIsAffected() {
        builder.addDiscoveredSecretKeysHandlers();
        // The flag under test must be true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Secret‑key‑handlers flag should be true after invocation");
        // All other boolean configuration flags must remain false
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag must stay false");
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag must stay false");
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must stay false");
        assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers flag must stay false");
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag must stay false");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources flag must stay false");
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag must stay false");
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources flag must stay false");
        assertFalse(builder.isAddSystemSources(), "addSystemSources flag must stay false");
    }

    @Test
    @DisplayName("Other flags can be set independently after enabling secret‑key‑handlers")
    void testIndependentOtherFlagSetting() {
        builder.addDiscoveredSecretKeysHandlers();
        // Enable another flag via its fluent setter
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Secret‑key‑handlers flag should stay true");
        assertTrue(builder.isAddDiscoveredConverters(), "DiscoveredConverters flag should be true after explicit setting");
    }
}
