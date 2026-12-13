package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental reuse
        builder = null;
    }

    private static Stream<Boolean> booleanValuesProvider() {
        return Stream.of(true, false);
    }

    @Test
    void defaultAddDiscoveredSecretKeysHandlers_isFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag without any prior configuration
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // Then the default should be false
        assertFalse(result, "The default value of addDiscoveredSecretKeysHandlers should be false");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_true_returnsBuilderAndUpdatesFlag() {
        // Given a builder (setup in @BeforeEach)
        // When we enable the flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        // Then the method should return the same builder instance (fluent API)
        assertSame(builder, returned, "setAddDiscoveredSecretKeysHandlers should return the same builder instance");
        // And the internal flag should now be true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "The flag should be true after calling setAddDiscoveredSecretKeysHandlers(true)");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_false_returnsBuilderAndUpdatesFlag() {
        // Given a builder where the flag has been set to true first
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Pre‑condition: flag should be true before resetting to false");
        // When we disable the flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(false);
        // Then the method should return the same builder instance
        assertSame(builder, returned, "setAddDiscoveredSecretKeysHandlers should return the same builder instance");
        // And the internal flag should now be false
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "The flag should be false after calling setAddDiscoveredSecretKeysHandlers(false)");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "setAddDiscoveredSecretKeysHandlers({0}) should return builder and update flag")
    @MethodSource("booleanValuesProvider")
    void setAddDiscoveredSecretKeysHandlers_updatesFlag(boolean value) {
        // When we enable/disable the flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(value);
        // Then the method should return the same builder instance (fluent API)
        assertSame(builder, returned, "Method must return the same builder instance");
        // And the internal flag should reflect the supplied value
        assertEquals(value, builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be " + value + " after calling setAddDiscoveredSecretKeysHandlers(" + value + ")");
    }

    // -----------------------------------------------------------------------
    @Test
    void setAddDiscoveredSecretKeysHandlers_multipleCalls_lastCallWins() {
        // First call sets true
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Pre‑condition: flag should be true after first call");
        // Second call sets false
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(false);
        // Both calls must return the same instance
        assertSame(builder, returned, "Both calls should return the same builder instance");
        // Final flag value must be false (the last call wins)
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "After the second call the flag must be false");
    }

    // -----------------------------------------------------------------------
    @Test
    void setAddDiscoveredSecretKeysHandlers_idempotentTrue() {
        // First call
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // Second call with the same value
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        assertSame(builder, returned, "Both calls should return the same builder instance");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should remain true after idempotent calls");
    }

    // -----------------------------------------------------------------------
    @Test
    void setAddDiscoveredSecretKeysHandlers_idempotentFalse() {
        // First call
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // Second call with the same value
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(false);
        assertSame(builder, returned, "Both calls should return the same builder instance");
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should remain false after idempotent calls");
    }

    // -----------------------------------------------------------------------
    @Test
    void setAddDiscoveredSecretKeysHandlers_isolationFromOtherFlags() {
        // Set a different flag first
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: addDefaultSources flag should be true");
        // Now set the secret‑keys flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        // Verify fluent return
        assertSame(builder, returned, "Method must return the same builder instance");
        // Both flags must retain their individual values
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must stay true after setting secret‑keys flag");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers flag must be true after setting it");
    }

    // -----------------------------------------------------------------------
    @Test
    void setAddDiscoveredSecretKeysHandlers_chainingWithOtherSetters() {
        // Chain several setters
        SmallRyeConfigBuilder chain = builder.setAddDiscoveredSecretKeysHandlers(true).setAddDiscoveredConverters(false).setAddPropertiesSources(true);
        // The chain must still be the original builder
        assertSame(builder, chain, "All setters should return the same builder instance");
        // Verify each flag individually
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Secret‑keys flag should be true");
        assertFalse(builder.isAddDiscoveredConverters(), "Discovered converters flag should be false");
        assertTrue(builder.isAddPropertiesSources(), "Properties sources flag should be true");
    }

    // -----------------------------------------------------------------------
    @Test
    void setAddDiscoveredSecretKeysHandlers_noSideEffectsOnBuild() {
        // Enable the flag
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // Build should succeed and return a SmallRyeConfig instance
        assertDoesNotThrow(() -> {
            SmallRyeConfig config = builder.build();
            assertNotNull(config, "build() must return a non‑null SmallRyeConfig instance");
        }, "Enabling discovered secret‑key handlers must not cause build() to throw");
    }
}
