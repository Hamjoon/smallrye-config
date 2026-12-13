package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    @Test
    @DisplayName("addSystemSources() should enable system sources and return the same builder")
    void testAddSystemSourcesEnablesFlagAndReturnsSelf() {
        // Given: a newly created builder (system sources disabled by default)
        assertFalse(builder.isAddSystemSources(), "System sources should be disabled before calling addSystemSources()");
        // When: the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        // Then: the same builder instance is returned
        assertSame(builder, returned, "addSystemSources() must return the same builder instance");
        // And: the internal flag is now true
        assertTrue(builder.isAddSystemSources(), "System sources should be enabled after calling addSystemSources()");
    }

    @Test
    @DisplayName("addSystemSources() is idempotent")
    void testAddSystemSourcesIdempotent() {
        // First call
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources(), "System sources should be enabled after first call");
        // Second call should keep the flag true and still return the same instance
        SmallRyeConfigBuilder secondReturned = builder.addSystemSources();
        assertSame(builder, secondReturned, "Second call should still return the same builder");
        assertTrue(builder.isAddSystemSources(), "System sources should remain enabled after second call");
    }

    @Test
    @DisplayName("Explicitly reset flag to false then enable via addSystemSources()")
    void testResetFlagAndEnableAgain() {
        // Reset the flag using the setter
        builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources(), "Flag should be false after setAddSystemSources(false)");
        // Enable again via the method under test
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        assertSame(builder, returned, "Returned builder must be the original instance");
        assertTrue(builder.isAddSystemSources(), "Flag should be true after calling addSystemSources()");
    }

    @Test
    @DisplayName("addSystemSources() supports fluent chaining with other builder methods")
    void testFluentChainingBehavior() {
        // Chain several builder methods, each should return the same instance
        SmallRyeConfigBuilder chained = builder.addSystemSources().addDefaultSources().withDefaultValue("my.key", "myValue");
        assertSame(builder, chained, "All chained calls must return the original builder");
        // Verify that the system‑sources flag is still true after the chain
        assertTrue(builder.isAddSystemSources(), "System sources flag must stay true after chaining");
        // The default‑sources flag should now be true because addDefaultSources() was called
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true after addDefaultSources()");
    }

    @Test
    @DisplayName("Chaining multiple configuration calls does not create new builder instances")
    void testMultipleChainedCallsMaintainReference() {
        SmallRyeConfigBuilder afterChain = builder.addSystemSources().addDefaultSources().addDiscoveredSources();
        assertSame(builder, afterChain, "The builder reference must remain unchanged through the chain");
        assertTrue(builder.isAddSystemSources(), "System sources flag must be true");
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true");
        assertTrue(builder.isAddDiscoveredSources(), "Discovered sources flag must be true");
    }

    @Test
    @DisplayName("addSystemSources() does not affect other feature flags")
    void testOtherFlagsUnaffectedByAddSystemSources() {
        // Verify defaults first
        assertFalse(builder.isAddDefaultSources(), "Default sources flag should be false by default");
        assertFalse(builder.isAddDiscoveredSources(), "Discovered sources flag should be false by default");
        assertFalse(builder.isAddDefaultInterceptors(), "Default interceptors flag should be false by default");
        // Call the method under test
        builder.addSystemSources();
        // Ensure only its own flag changed
        assertTrue(builder.isAddSystemSources(), "System sources flag must be true after call");
        assertFalse(builder.isAddDefaultSources(), "Default sources flag must remain false");
        assertFalse(builder.isAddDiscoveredSources(), "Discovered sources flag must remain false");
        assertFalse(builder.isAddDefaultInterceptors(), "Default interceptors flag must remain false");
    }

    @Test
    @DisplayName("addSystemSources() preserves previously set flags")
    void testPreservePreviouslySetFlags() {
        // Set some unrelated flags to true via their setters
        builder.setAddDefaultSources(true);
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: default sources flag true");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: discovered interceptors flag true");
        // Invoke addSystemSources()
        builder.addSystemSources();
        // Verify that the previously set flags stay true
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must stay true after addSystemSources()");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Discovered interceptors flag must stay true after addSystemSources()");
        // And the system‑sources flag is now true
        assertTrue(builder.isAddSystemSources(), "System sources flag must be true after addSystemSources()");
    }

    @Test
    @DisplayName("addSystemSources() idempotent when flag already true via setter")
    void testIdempotentWhenFlagPreEnabled() {
        // Pre‑enable the flag using the setter
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Pre‑condition: system sources flag already true");
        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        // The builder instance must be unchanged and the flag must stay true
        assertSame(builder, returned, "Returned builder must be the original instance");
        assertTrue(builder.isAddSystemSources(), "System sources flag must remain true after addSystemSources()");
    }

    @Test
    @DisplayName("Two consecutive addSystemSources() calls keep flag true when pre‑enabled")
    void testTwoConsecutiveCallsWhenPreEnabled() {
        // Pre‑enable
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Flag should be true before first call");
        // First call (should be a no‑op)
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources(), "Flag should stay true after first call");
        // Second call
        SmallRyeConfigBuilder secondReturned = builder.addSystemSources();
        assertSame(builder, secondReturned, "Second call returns same builder");
        assertTrue(builder.isAddSystemSources(), "Flag should stay true after second call");
    }
}
