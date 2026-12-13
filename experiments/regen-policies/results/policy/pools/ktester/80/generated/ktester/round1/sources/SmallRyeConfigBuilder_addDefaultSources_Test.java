package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage between tests
        builder = null;
    }

    @Test
    void addDefaultSourcesShouldEnableFlagAndReturnBuilderItself() {
        // GIVEN – a newly created SmallRyeConfigBuilder (already prepared in @BeforeEach)
        // WHEN
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // THEN
        assertSame(builder, returned, "addDefaultSources should return the same builder instance");
        assertTrue(builder.isAddDefaultSources(), "After calling addDefaultSources the internal flag should be true");
    }

    @Test
    void addDefaultSourcesIsIdempotentWhenCalledMultipleTimes() {
        // Call once
        SmallRyeConfigBuilder first = builder.addDefaultSources();
        // Call a second time
        SmallRyeConfigBuilder second = builder.addDefaultSources();
        // The builder instance must stay the same and the flag must stay true
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        assertTrue(builder.isAddDefaultSources(), "Flag must remain true after multiple invocations");
    }

    @Test
    void addDefaultSourcesOverridesExplicitFalseFlag() {
        // Explicitly set the flag to false
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: flag should be false");
        // WHEN
        builder.addDefaultSources();
        // THEN
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources must set the flag to true even if it was previously false");
    }

    /* --------------------------------------------------------------
     * Fluent chaining – ensure other builder methods can be chained
     * -------------------------------------------------------------- */
    @Test
    void addDefaultSourcesParticipatesInFluentChaining() {
        // Chain another builder method after addDefaultSources()
        SmallRyeConfigBuilder chained = builder.addDefaultSources().addSystemSources();
        assertSame(builder, chained, "Fluent chaining must preserve the original builder instance");
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true after chaining");
        assertTrue(builder.isAddSystemSources(), "System sources flag must be true after chaining");
    }

    /* --------------------------------------------------------------
     * Interaction with other flags – addDefaultSources must not touch them
     * -------------------------------------------------------------- */
    @Test
    void addDefaultSourcesDoesNotAffectDefaultInterceptorsFlag() {
        // Default interceptors flag is false by default
        assertFalse(builder.isAddDefaultInterceptors(), "Pre‑condition: default interceptors flag should be false");
        // Invoke the method under test
        builder.addDefaultSources();
        // Verify that only the default‑sources flag changed
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true");
        assertFalse(builder.isAddDefaultInterceptors(), "Default interceptors flag must stay false");
    }

    @Test
    void addDefaultSourcesLeavesAlreadyTrueDefaultInterceptorsIntact() {
        // Set default interceptors flag to true first
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: default interceptors flag should be true");
        // Invoke the method under test
        builder.addDefaultSources();
        // Both flags should be true now
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true");
        assertTrue(builder.isAddDefaultInterceptors(), "Default interceptors flag must remain true");
    }

    @Test
    void addDefaultSourcesDoesNotAffectDiscoveredSourcesFlag() {
        // Discovered sources flag is false by default
        assertFalse(builder.isAddDiscoveredSources(), "Pre‑condition: discovered sources flag should be false");
        // Invoke the method under test
        builder.addDefaultSources();
        // Verify independence
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true");
        assertFalse(builder.isAddDiscoveredSources(), "Discovered sources flag must stay false");
    }

    @Test
    void addDefaultSourcesCoexistsWithPreviouslyEnabledDiscoveredSources() {
        // Enable discovered sources first
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: discovered sources flag should be true");
        // Invoke the method under test
        builder.addDefaultSources();
        // Both flags should now be true
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true");
        assertTrue(builder.isAddDiscoveredSources(), "Discovered sources flag must remain true");
    }

    /* --------------------------------------------------------------
     * Behavior when flag is already true before calling the method
     * -------------------------------------------------------------- */
    @Test
    void addDefaultSourcesWhenFlagAlreadyTrueIsIdempotent() {
        // Set the flag to true via the explicit setter
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should already be true");
        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // Verify no state regression and same instance
        assertSame(builder, returned, "Returned builder must be the original instance");
        assertTrue(builder.isAddDefaultSources(), "Flag must stay true after calling addDefaultSources again");
    }

    /* --------------------------------------------------------------
     * Builder identity and concrete type verification
     * -------------------------------------------------------------- */
    @Test
    void addDefaultSourcesReturnsSameInstanceOfCorrectRuntimeType() {
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // Identity check
        assertSame(builder, returned, "Returned instance must be the same as the original builder");
        // Runtime type check
        assertEquals(SmallRyeConfigBuilder.class, returned.getClass(), "Returned object must be of type SmallRyeConfigBuilder");
    }
}