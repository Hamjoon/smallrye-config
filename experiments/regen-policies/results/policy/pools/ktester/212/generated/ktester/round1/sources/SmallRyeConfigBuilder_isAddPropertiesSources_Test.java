package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SmallRyeConfigBuilder_isAddPropertiesSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required)
        builder = null;
    }

    @Test
    void testDefaultAddPropertiesSourcesIsFalse() {
        // By default the flag should be false
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources should be false by default");
    }

    @Test
    void testSetAddPropertiesSourcesTrue() {
        // Enable the flag using the public setter
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources should be true after setting it to true");
    }

    @Test
    void testSetAddPropertiesSourcesFalse() {
        // Explicitly set the flag to false and verify
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources should be false after setting it to false");
    }

    @Test
    void testToggleAddPropertiesSourcesMultipleTimes() {
        // Toggle the flag a few times to ensure the setter works consistently
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources());
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources());
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources());
    }

    @Test
    void testAddPropertiesSourcesMethodSetsFlagTrue() {
        // The convenience method should set the flag to true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources() should set the flag to true");
    }

    @Test
    void testAddPropertiesSourcesMethodIdempotent() {
        // Calling the method repeatedly must keep the flag true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources());
        // second call – should stay true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Repeated calls to addPropertiesSources() must remain true");
    }

    @Test
    void testUnrelatedSetAddDefaultSourcesDoesNotAffectFlag() {
        builder.setAddDefaultSources(true);
        assertFalse(builder.isAddPropertiesSources(), "Setting addDefaultSources must not change addPropertiesSources flag");
    }

    @Test
    void testUnrelatedSetAddSystemSourcesDoesNotAffectFlag() {
        builder.setAddSystemSources(true);
        assertFalse(builder.isAddPropertiesSources(), "Setting addSystemSources must not change addPropertiesSources flag");
    }

    @Test
    void testMultipleUnrelatedSettersDoNotAffectFlag() {
        builder.setAddDefaultSources(true);
        builder.setAddSystemSources(true);
        assertFalse(builder.isAddPropertiesSources(), "Setting multiple unrelated flags must leave addPropertiesSources false");
    }

    @Test
    void testSetterOverridesAddPropertiesSourcesMethod() {
        // First set via method, then clear via setter
        // flag becomes true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Flag should be true after addPropertiesSources() call");
        // explicit override
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources(), "Setter should override previous true value and set flag to false");
    }

    @Test
    void testAddPropertiesSourcesMethodAfterSetterKeepsTrue() {
        // Set true via setter first
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "Flag should be true after setter call");
        // Call the method – it should leave the flag true (idempotent)
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Calling addPropertiesSources() after flag is already true must keep it true");
    }
}
