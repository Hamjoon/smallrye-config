package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    @Test
    void addDiscoveredValidatorShouldEnableFlag() {
        // given – a newly created builder (default flag is false)
        assertFalse(builder.isAddDiscoveredValidator(), "Pre‑condition: addDiscoveredValidator flag must be false before invocation");
        // when – the method under test is invoked
        builder.addDiscoveredValidator();
        // then – the flag is set to true
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator() should set the internal flag to true");
    }

    @Test
    void addDiscoveredValidatorShouldReturnSameBuilderInstance() {
        // given
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        // then – the returned instance is the same as the original (fluent API)
        assertSame(builder, returned, "addDiscoveredValidator() must return the same builder instance for chaining");
    }

    @Test
    void addDiscoveredValidatorIsIdempotent() {
        // first call
        SmallRyeConfigBuilder first = builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "Flag must be true after first call");
        // second call – should return the same instance and keep the flag true
        SmallRyeConfigBuilder second = builder.addDiscoveredValidator();
        assertSame(first, second, "Subsequent calls must return the same builder");
        assertTrue(builder.isAddDiscoveredValidator(), "Flag must remain true after subsequent calls");
    }

    @Test
    void explicitSetterTrueThenAddDiscoveredValidatorKeepsFlagTrue() {
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: flag set to true via setter");
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "Flag must stay true after addDiscoveredValidator()");
    }

    @Test
    void explicitSetterFalseThenAddDiscoveredValidatorFlipsToTrue() {
        builder.setAddDiscoveredValidator(false);
        assertFalse(builder.isAddDiscoveredValidator(), "Pre‑condition: flag set to false via setter");
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator() must set flag to true even if previously false");
    }

    @Test
    void addDiscoveredValidatorThenSetterTrueResultsInTrue() {
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: flag true after addDiscoveredValidator()");
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Explicitly setting true must keep flag true");
    }

    @Test
    void addDiscoveredValidatorThenSetterFalseResultsInFalse() {
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: flag true after addDiscoveredValidator()");
        builder.setAddDiscoveredValidator(false);
        assertFalse(builder.isAddDiscoveredValidator(), "Explicitly setting false must turn flag false");
    }

    @Test
    void otherFlagsRemainUnchangedWhenSetTrueBeforeCallingAddDiscoveredValidator() {
        // set a couple of unrelated flags to true
        builder.setAddDefaultSources(true);
        builder.setAddDefaultInterceptors(true);
        // sanity check
        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddDefaultInterceptors());
        // invoke the method under test
        builder.addDiscoveredValidator();
        // verify the validator flag is true
        assertTrue(builder.isAddDiscoveredValidator());
        // verify the unrelated flags stayed true
        assertTrue(builder.isAddDefaultSources(), "addDiscoveredValidator() must not modify addDefaultSources flag");
        assertTrue(builder.isAddDefaultInterceptors(), "addDiscoveredValidator() must not modify addDefaultInterceptors flag");
    }

    @Test
    void otherDiscoveredFlagsRemainUnchanged() {
        builder.setAddDiscoveredConverters(true);
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredSources());
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator());
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredValidator() must not affect addDiscoveredConverters flag");
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredValidator() must not affect addDiscoveredSources flag");
    }

    @Test
    void mixedFlagsUnaffectedExceptValidator() {
        // set a mixture of flags
        builder.setAddDefaultSources(true);
        builder.setAddDefaultInterceptors(false);
        builder.setAddDiscoveredConverters(true);
        builder.setAddPropertiesSources(false);
        builder.setAddSystemSources(true);
        builder.setAddDiscoveredInterceptors(false);
        builder.setAddDiscoveredSecretKeysHandlers(true);
        builder.setAddDiscoveredSources(false);
        // capture current state
        boolean defaultSources = builder.isAddDefaultSources();
        boolean defaultInterceptors = builder.isAddDefaultInterceptors();
        boolean discoveredConverters = builder.isAddDiscoveredConverters();
        boolean propertiesSources = builder.isAddPropertiesSources();
        boolean systemSources = builder.isAddSystemSources();
        boolean discoveredInterceptors = builder.isAddDiscoveredInterceptors();
        boolean discoveredSecretHandlers = builder.isAddDiscoveredSecretKeysHandlers();
        boolean discoveredSources = builder.isAddDiscoveredSources();
        // invoke method under test
        builder.addDiscoveredValidator();
        // validator must be true
        assertTrue(builder.isAddDiscoveredValidator());
        // all other flags must retain their original values
        assertEquals(defaultSources, builder.isAddDefaultSources());
        assertEquals(defaultInterceptors, builder.isAddDefaultInterceptors());
        assertEquals(discoveredConverters, builder.isAddDiscoveredConverters());
        assertEquals(propertiesSources, builder.isAddPropertiesSources());
        assertEquals(systemSources, builder.isAddSystemSources());
        assertEquals(discoveredInterceptors, builder.isAddDiscoveredInterceptors());
        assertEquals(discoveredSecretHandlers, builder.isAddDiscoveredSecretKeysHandlers());
        assertEquals(discoveredSources, builder.isAddDiscoveredSources());
    }

    @Test
    void multipleCallsDoNotAlterOtherFlags() {
        // set several unrelated flags to true
        builder.setAddDefaultSources(true);
        builder.setAddDefaultInterceptors(true);
        builder.setAddDiscoveredConverters(true);
        builder.setAddDiscoveredSources(true);
        builder.setAddPropertiesSources(true);
        builder.setAddSystemSources(true);
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // first call
        builder.addDiscoveredValidator();
        // second call – should be a no‑op for other flags
        builder.addDiscoveredValidator();
        // validator flag must be true
        assertTrue(builder.isAddDiscoveredValidator());
        // verify all other flags are still true
        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddDefaultInterceptors());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddPropertiesSources());
        assertTrue(builder.isAddSystemSources());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
    }
}
