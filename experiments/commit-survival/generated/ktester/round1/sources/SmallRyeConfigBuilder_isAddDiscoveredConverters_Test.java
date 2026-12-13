package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SmallRyeConfigBuilder_isAddDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – not strictly required but keeps the
        // test class tidy and mirrors typical teardown patterns.
        builder = null;
    }

    @Test
    @DisplayName("Default value of addDiscoveredConverters should be false")
    void defaultIsAddDiscoveredConverters() {
        // given – a newly constructed builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredConverters();
        // then
        assertFalse(result, "A new SmallRyeConfigBuilder should not add discovered converters by default");
    }

    @Test
    @DisplayName("Setter should enable addDiscoveredConverters")
    void setAddDiscoveredConvertersTrue() {
        // given
        builder.setAddDiscoveredConverters(true);
        // when
        boolean result = builder.isAddDiscoveredConverters();
        // then
        assertTrue(result, "After calling setAddDiscoveredConverters(true) the getter must return true");
    }

    @Test
    @DisplayName("Setter should disable addDiscoveredConverters")
    void setAddDiscoveredConvertersFalse() {
        // given – first enable the flag to ensure the setter really changes the state
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag should be true before disabling it");
        // when
        builder.setAddDiscoveredConverters(false);
        boolean result = builder.isAddDiscoveredConverters();
        // then
        assertFalse(result, "After calling setAddDiscoveredConverters(false) the getter must return false");
    }

    @ParameterizedTest(name = "setAddDiscoveredConverters({0}) should be reflected by isAddDiscoveredConverters")
    @ValueSource(booleans = { true, false })
    @DisplayName("Setter should correctly update addDiscoveredConverters")
    void setterReflectsValue(boolean flag) {
        // given
        builder.setAddDiscoveredConverters(flag);
        // when
        boolean result = builder.isAddDiscoveredConverters();
        // then
        assertEquals(flag, result, "After calling setAddDiscoveredConverters(" + flag + ") the getter must return " + flag);
    }

    @Test
    @DisplayName("Explicit toggle from true to false works")
    void toggleTrueToFalse() {
        // given – first enable the flag to ensure the setter really changes the state
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag should be true before disabling it");
        // when
        builder.setAddDiscoveredConverters(false);
        boolean result = builder.isAddDiscoveredConverters();
        // then
        assertFalse(result, "After calling setAddDiscoveredConverters(false) the getter must return false");
    }
}
