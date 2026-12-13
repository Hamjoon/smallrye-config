package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredSources_Test {

    /**
     * The builder instance used in each test.
     */
    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

    @Test
    @DisplayName("Default value of addDiscoveredSources should be false")
    void defaultIsAddDiscoveredSources() {
        assertFalse(builder.isAddDiscoveredSources(), "When a SmallRyeConfigBuilder is created, addDiscoveredSources must be false by default");
    }

    @Test
    @DisplayName("setAddDiscoveredSources(true) should enable the flag")
    void setAddDiscoveredSourcesTrue() {
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "After calling setAddDiscoveredSources(true) the flag must be true");
    }

    @Test
    @DisplayName("setAddDiscoveredSources(false) should disable the flag")
    void setAddDiscoveredSourcesFalse() {
        // First enable it to ensure the setter really changes the state.
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition failed: flag should be true");
        // Now disable it.
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "After calling setAddDiscoveredSources(false) the flag must be false");
    }

    @Test
    @DisplayName("Toggling the flag multiple times works as expected")
    void toggleAddDiscoveredSourcesMultipleTimes() {
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources());
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources());
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources());
    }

    @Test
    @DisplayName("setAddDiscoveredSources(true) returns the builder (fluid interface)")
    void fluidInterfaceReturnsBuilder() {
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(true);
        assertSame(builder, returned, "setAddDiscoveredSources(true) must return the same builder instance");
        assertTrue(builder.isAddDiscoveredSources(), "After the call the flag must be true");
    }

    @Test
    @DisplayName("Calling setAddDiscoveredSources(true) twice is idempotent")
    void idempotentTrue() {
        builder.setAddDiscoveredSources(true);
        // second call should not change anything
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Invoking setAddDiscoveredSources(true) twice must leave the flag true");
    }

    @Test
    @DisplayName("Sequence true → false results in false")
    void toggleSequenceTrueThenFalse() {
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "A true→false sequence must end with the flag false");
    }

    @Test
    @DisplayName("Unrelated setters must not affect addDiscoveredSources")
    void unrelatedSettersDoNotAffectFlag() {
        // Call a couple of other setters that are unrelated to discovered sources.
        builder.setAddDefaultSources(true);
        builder.setAddSystemSources(true);
        // Verify the flag is still at its default value.
        assertFalse(builder.isAddDiscoveredSources(), "Calling other setters must not change addDiscoveredSources (should stay false)");
    }

    @Test
    @DisplayName("forClassLoader does not toggle addDiscoveredSources")
    void afterForClassLoaderFlagRemainsDefault(@Mock ClassLoader customClassLoader) {
        // The builder is created, then a custom class loader is supplied.
        builder.forClassLoader(customClassLoader);
        // The flag must still be false.
        assertFalse(builder.isAddDiscoveredSources(), "Using forClassLoader must not change the default value of addDiscoveredSources");
    }
}
