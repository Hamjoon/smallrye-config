package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    @Test
    void defaultAddDiscoveredSecretKeysHandlers_isFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag without having called the setter
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // Then the default value should be false
        assertFalse(result, "addDiscoveredSecretKeysHandlers should be false by default");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_setsFlagAndReturnsBuilder() {
        // Given a newly created builder
        // When we enable the flag
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        // Then the method should return the same builder instance (fluent API)
        assertSame(builder, returned, "setAddDiscoveredSecretKeysHandlers should return the same builder instance");
        // And the internal flag should now be true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers should be true after setting it to true");
        // When we disable the flag again
        returned = builder.setAddDiscoveredSecretKeysHandlers(false);
        // Then the method still returns the same instance
        assertSame(builder, returned, "setAddDiscoveredSecretKeysHandlers should continue to return the same builder instance");
        // And the flag should be false again
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers should be false after setting it to false");
    }

    /* ---------------------------------------------------------------
     *  Chaining tests – ensure the flag persists after other builder calls
     * --------------------------------------------------------------- */
    @ParameterizedTest(name = "setAddDiscoveredSecretKeysHandlers({0}) followed by setAddDefaultSources({1})")
    @CsvSource({ "true, false", "false, true" })
    void setAddDiscoveredSecretKeysHandlers_chaining(boolean flagValue, boolean otherFlag) {
        // Set the flag we are testing
        builder.setAddDiscoveredSecretKeysHandlers(flagValue);
        // Invoke another builder configuration method (setAddDefaultSources)
        builder.setAddDefaultSources(otherFlag);
        // The original flag must remain unchanged
        assertEquals(flagValue, builder.isAddDiscoveredSecretKeysHandlers(), "Flag should persist after subsequent builder configuration");
    }

    /* ---------------------------------------------------------------
     *  Idempotent tests – calling the setter repeatedly with the same value
     * --------------------------------------------------------------- */
    @ParameterizedTest(name = "idempotent setAddDiscoveredSecretKeysHandlers({0})")
    @CsvSource({ "true", "false" })
    void setAddDiscoveredSecretKeysHandlers_idempotent(boolean flagValue) {
        // First invocation
        SmallRyeConfigBuilder first = builder.setAddDiscoveredSecretKeysHandlers(flagValue);
        // Second invocation with the same value
        SmallRyeConfigBuilder second = builder.setAddDiscoveredSecretKeysHandlers(flagValue);
        // Both calls must return the same builder instance
        assertSame(first, second, "Both invocations should return the same builder instance");
        // The flag must stay at the value we set
        assertEquals(flagValue, builder.isAddDiscoveredSecretKeysHandlers(), "Flag should remain " + flagValue + " after repeated setting");
    }

    /* ---------------------------------------------------------------
     *  Toggle tests – the last invocation determines the final state
     * --------------------------------------------------------------- */
    @Test
    void setAddDiscoveredSecretKeysHandlers_toggle_trueToFalse() {
        // Start with true
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // Toggle to false
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(false);
        // Verify fluent return
        assertSame(builder, returned, "Fluent return should still be the same instance");
        // Final state must be false
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "After toggling to false the flag should be false");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_toggle_falseToTrue() {
        // Start with false (default)
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // Toggle to true
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        // Verify fluent return
        assertSame(builder, returned, "Fluent return should still be the same instance");
        // Final state must be true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "After toggling to true the flag should be true");
    }
}