package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddPropertiesSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent
        builder = null;
    }

    @Test
    void testDefaultAddPropertiesSourcesIsFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag
        boolean result = builder.isAddPropertiesSources();
        // Then it should be false by default
        assertFalse(result, "addPropertiesSources should be false by default");
    }

    @Test
    void testSetAddPropertiesSourcesTrue() {
        // Given a builder
        // When we enable the flag
        builder.setAddPropertiesSources(true);
        // Then the getter should reflect the change
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources should be true after calling setAddPropertiesSources(true)");
    }

    @Test
    void testSetAddPropertiesSourcesFalse() {
        // Given a builder where the flag has been set to true first
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "Pre‑condition failed: flag should be true");
        // When we disable the flag
        builder.setAddPropertiesSources(false);
        // Then the getter should return false
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources should be false after calling setAddPropertiesSources(false)");
    }

    @Test
    void testAddPropertiesSourcesEnablesFlag() {
        // The convenience method must turn the flag on
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources() should enable the flag");
    }

    @Test
    void testAddPropertiesSourcesThenSetFalse() {
        // First enable via the convenience method
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Pre‑condition failed: flag should be true");
        // Then explicitly clear it
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources(), "Flag must be false after setAddPropertiesSources(false) following addPropertiesSources()");
    }

    @Test
    void testSetTrueThenAddPropertiesSources() {
        // Set true via the mutator
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "Pre‑condition failed: flag should be true");
        // Call the convenience method – it should leave the flag true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Flag must remain true after addPropertiesSources() when it was already true");
    }

    @Test
    void testMultipleAddPropertiesSourcesCalls() {
        // Call the method several times – the flag must stay true and never toggle
        builder.addPropertiesSources();
        builder.addPropertiesSources();
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Repeated addPropertiesSources() calls must leave the flag true");
    }

    @Test
    void testFluentChainingSetTrueAddPropertiesSources() {
        // Verify that fluent chaining works as expected
        builder.setAddPropertiesSources(true).// both methods return the builder itself
        addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Fluent chain setAddPropertiesSources(true).addPropertiesSources() should result in true");
    }
}