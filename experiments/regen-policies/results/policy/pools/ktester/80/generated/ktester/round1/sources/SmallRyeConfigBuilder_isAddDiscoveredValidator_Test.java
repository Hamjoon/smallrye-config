package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SmallRyeConfigBuilder_isAddDiscoveredValidator_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new builder before each test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    @Test
    @DisplayName("Default value of addDiscoveredValidator is false")
    void testDefaultIsFalse() {
        // Given: a freshly created SmallRyeConfigBuilder (handled by @BeforeEach)
        // When: we query the flag
        boolean result = builder.isAddDiscoveredValidator();
        // Then: the default should be false
        assertFalse(result, "addDiscoveredValidator should be false by default");
    }

    @Test
    @DisplayName("Setter changes the value returned by isAddDiscoveredValidator")
    void testSetterChangesValue() {
        // Given: a builder with the default state
        assertFalse(builder.isAddDiscoveredValidator(), "Pre‑condition: flag should start as false");
        // When: we enable the discovered validator
        builder.setAddDiscoveredValidator(true);
        // Then: the getter must reflect the new state
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should be true after calling setAddDiscoveredValidator(true)");
        // When: we disable it again
        builder.setAddDiscoveredValidator(false);
        // Then: the getter must return false again
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should be false after calling setAddDiscoveredValidator(false)");
    }

    @Test
    @DisplayName("Repeated toggling ends with the last assigned value")
    void testRepeatedToggling() {
        // true → false → true
        builder.setAddDiscoveredValidator(true);
        builder.setAddDiscoveredValidator(false);
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "After true‑false‑true toggling, the flag must be true");
    }

    @Test
    @DisplayName("Unrelated setter does not affect validator flag")
    void testUnrelatedSetterDoesNotAffectValidator() {
        // Invoke a different setter
        builder.setAddDefaultSources(true);
        // The validator flag must stay at its default false
        assertFalse(builder.isAddDiscoveredValidator(), "Calling setAddDefaultSources must not modify addDiscoveredValidator");
    }

    @Test
    @DisplayName("Method chaining preserves validator state")
    void testChainedSettersPreserveValidatorState() {
        // Chain two setters, the first one sets the validator flag
        builder.setAddDiscoveredValidator(true).setAddDefaultSources(// chaining returns the builder itself
        false);
        assertTrue(builder.isAddDiscoveredValidator(), "Chained setters must keep the validator flag set to true");
    }

    @ParameterizedTest(name = "Idempotent call setAddDiscoveredValidator({0}) twice results in {0}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("Idempotent setter calls keep the same value")
    void testIdempotentSetterCalls(boolean input, boolean expected) {
        // Call the setter twice with the same value
        builder.setAddDiscoveredValidator(input);
        builder.setAddDiscoveredValidator(input);
        assertEquals(expected, builder.isAddDiscoveredValidator(), "Calling setAddDiscoveredValidator(" + input + ") twice should leave the flag as " + expected);
    }

    @Test
    @DisplayName("Builder state after build does not alter original validator flag")
    void testBuilderStateAfterBuild() {
        // Enable the validator before building
        builder.setAddDiscoveredValidator(true);
        // Build the configuration (the actual SmallRyeConfig instance is not needed for the test)
        SmallRyeConfig config = builder.build();
        // Ensure the builder still reports true
        assertTrue(builder.isAddDiscoveredValidator(), "After calling build(), the builder's addDiscoveredValidator flag must remain true");
        // (Optional) sanity check that the built config is not null – not required for the flag test
        assertNotNull(config, "build() should return a non‑null SmallRyeConfig instance");
    }
}
