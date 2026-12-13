package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – helps the GC in large test suites
        builder = null;
    }

    @Test
    @DisplayName("Default value of addSystemSources should be false")
    void testDefaultIsAddSystemSources() {
        assertFalse(builder.isAddSystemSources(), "When a SmallRyeConfigBuilder is created, addSystemSources must be false by default");
    }

    @Test
    @DisplayName("setAddSystemSources(true) should make isAddSystemSources() return true")
    void testSetAddSystemSourcesTrue() {
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "After calling setAddSystemSources(true), isAddSystemSources() must return true");
    }

    @Test
    @DisplayName("setAddSystemSources(false) should make isAddSystemSources() return false")
    void testSetAddSystemSourcesFalse() {
        // First set to true to ensure the flag can be toggled back
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Pre‑condition failed: flag should be true after first set");
        // Now set to false and verify
        builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources(), "After calling setAddSystemSources(false), isAddSystemSources() must return false");
    }

    @Test
    @DisplayName("Fluent API chaining – setAddSystemSources returns the same builder")
    void testFluentApiChaining() {
        // The setter should return the builder itself, enabling method chaining
        SmallRyeConfigBuilder returned = builder.setAddSystemSources(true);
        assertSame(builder, returned, "setAddSystemSources(true) must return the same builder instance for fluent chaining");
        assertTrue(builder.isAddSystemSources(), "After fluent call, isAddSystemSources() must report true");
    }

    @Test
    @DisplayName("Idempotent enable – calling setAddSystemSources(true) twice leaves flag true")
    void testIdempotentEnable() {
        builder.setAddSystemSources(true);
        // second call should have no adverse effect
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Calling setAddSystemSources(true) twice should keep the flag true");
    }

    @Test
    @DisplayName("Idempotent disable – calling setAddSystemSources(false) twice leaves flag false")
    void testIdempotentDisable() {
        builder.setAddSystemSources(false);
        // second call should keep it false
        builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources(), "Calling setAddSystemSources(false) twice should keep the flag false");
    }

    @Test
    @DisplayName("addSystemSources() convenience method sets the flag to true")
    void testAddSystemSourcesMethodEffect() {
        // The convenience method should enable the flag regardless of its previous state
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources(), "Invoking addSystemSources() must set addSystemSources to true");
    }

    @Test
    @DisplayName("addSystemSources() re‑enables after an explicit disable")
    void testAddSystemSourcesAfterExplicitDisable() {
        builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources(), "Pre‑condition: flag should be false after explicit disable");
        // should flip the flag back to true
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources(), "After calling addSystemSources() following a disable, flag must be true");
    }

    @Test
    @DisplayName("Unrelated builder method does not affect addSystemSources flag")
    void testUnrelatedMethodDoesNotAffectFlag() {
        // Call a method that has no documented side‑effect on the system‑source flag
        builder.withDefaultValue("my.key", "default");
        assertFalse(builder.isAddSystemSources(), "Calling withDefaultValue must not change the default addSystemSources flag (should remain false)");
    }
}
