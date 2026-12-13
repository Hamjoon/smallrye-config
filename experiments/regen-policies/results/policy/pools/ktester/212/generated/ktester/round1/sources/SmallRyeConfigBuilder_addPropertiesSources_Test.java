package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addPropertiesSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no leftover state interferes with other tests
        builder = null;
    }

    /**
     * Supplies the two idempotence scenarios.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> idempotenceScenarios() {
        return Stream.of(// Scenario 1: flag already true via setter, then call addPropertiesSources()
        org.junit.jupiter.params.provider.Arguments.of("Flag true via setter before call", (Runnable) () -> {
            // 'builder' is injected by the test method; we need a reference.
            // Use a static helper that will be executed inside the test instance.
        }), // Scenario 2: three consecutive addPropertiesSources() calls
        org.junit.jupiter.params.provider.Arguments.of("Three consecutive addPropertiesSources() calls", (Runnable) () -> {
            // No preparation needed; the test method will invoke addPropertiesSources()
            // multiple times inside the parameterised test.
        }));
    }

    @Test
    void addPropertiesSources_shouldReturnSameBuilderInstance() {
        // Given: a newly created builder (already set up in @BeforeEach)
        // When
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        // Then
        assertSame(builder, returned, "addPropertiesSources() should return the same builder instance");
    }

    @Test
    void addPropertiesSources_shouldEnableFlag() {
        // Given: a newly created builder where the flag is expected to be false
        assertFalse(builder.isAddPropertiesSources(), "Before calling addPropertiesSources(), the flag should be false");
        // When
        builder.addPropertiesSources();
        // Then
        assertTrue(builder.isAddPropertiesSources(), "After calling addPropertiesSources(), the flag should be true");
    }

    @Test
    void addPropertiesSources_isIdempotent() {
        // Given: flag already set to true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Precondition: flag must be true after first call");
        // When: call again
        builder.addPropertiesSources();
        // Then: flag remains true and no exception is thrown
        assertTrue(builder.isAddPropertiesSources(), "Calling addPropertiesSources() multiple times should keep the flag true");
    }

    /**
     * Scenario: the flag is explicitly set to false via the setter,
     * then {@code addPropertiesSources()} is invoked.
     * Expected: flag becomes true and the same builder is returned.
     */
    @Test
    void addPropertiesSources_overridesExplicitFalse() {
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources(), "Precondition: flag must be false after explicit setter");
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources() must set the flag to true even if it was previously false");
        assertSame(builder, returned, "Returned instance must still be the original builder");
    }

    /**
     * Scenario: the flag is explicitly set to true via the setter,
     * then {@code addPropertiesSources()} is invoked.
     * Expected: flag stays true and the same builder is returned.
     */
    @Test
    void addPropertiesSources_keepsExplicitTrue() {
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "Precondition: flag must be true after explicit setter");
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Flag should remain true after calling addPropertiesSources()");
        assertSame(builder, returned, "Returned instance must still be the original builder");
    }

    /**
     * Scenario: after calling {@code addPropertiesSources()} on a fresh builder,
     * verify that no other boolean flags are unintentionally modified.
     */
    @Test
    void addPropertiesSources_doesNotAffectOtherFlags() {
        // Ensure all other flags are at their default (false) before the call
        assertAll("pre‑condition defaults", () -> assertFalse(builder.isAddDefaultSources()), () -> assertFalse(builder.isAddSystemSources()), () -> assertFalse(builder.isAddDefaultInterceptors()), () -> assertFalse(builder.isAddDiscoveredSources()), () -> assertFalse(builder.isAddDiscoveredConverters()), () -> assertFalse(builder.isAddDiscoveredInterceptors()), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertFalse(builder.isAddDiscoveredValidator()));
        // Action
        builder.addPropertiesSources();
        // Verify only the targeted flag changed
        assertAll("post‑condition flag states", () -> assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag must be true"), () -> assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag must stay false"), () -> assertFalse(builder.isAddSystemSources(), "addSystemSources flag must stay false"), () -> assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag must stay false"), () -> assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources flag must stay false"), () -> assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must stay false"), () -> assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag must stay false"), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers flag must stay false"), () -> assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag must stay false"));
    }

    /**
     * Scenario: a complex sequence of setters and calls:
     * <pre>
     * setAddPropertiesSources(false)
     * addPropertiesSources()
     * setAddPropertiesSources(false)
     * addPropertiesSources()
     * </pre>
     * Expected: the flag ends up true after each {@code addPropertiesSources()} call,
     * and the builder instance returned each time is the original one.
     */
    @Test
    void addPropertiesSources_sequenceWithMixedSetters() {
        // 1st round
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources(), "Step 1 – flag false after setter");
        SmallRyeConfigBuilder r1 = builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Step 1 – flag true after addPropertiesSources()");
        assertSame(builder, r1, "Step 1 – returned instance must be original builder");
        // 2nd round – reset to false then call again
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources(), "Step 2 – flag false after setter");
        SmallRyeConfigBuilder r2 = builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources(), "Step 2 – flag true after addPropertiesSources()");
        assertSame(builder, r2, "Step 2 – returned instance must be original builder");
    }

    /**
     * Parameterised test covering the two idempotence scenarios described in the JSON:
     * <ul>
     *   <li>set flag true → addPropertiesSources()</li>
     *   <li>multiple consecutive addPropertiesSources() calls</li>
     * </ul>
     *
     * @param description textual description of the scenario (used only for readability)
     * @param preAction   a {@code Runnable} that prepares the builder before the main call
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("idempotenceScenarios")
    void addPropertiesSources_idempotenceScenarios(String description, Runnable preAction) {
        // Apply the scenario‑specific preparation
        preAction.run();
        // The main call under test (the builder should already have the flag true)
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        // Assertions common to both scenarios
        assertTrue(builder.isAddPropertiesSources(), "After invoking addPropertiesSources() the flag must be true");
        assertSame(builder, returned, "Method must return the original builder instance");
    }

    @Test
    void addPropertiesSources_idempotence_withSetterTrue() {
        // Pre‑condition: flag set to true via setter
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources(), "Precondition: flag must be true after setter");
        // Action
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        // Verify
        assertTrue(builder.isAddPropertiesSources(), "Flag must stay true after addPropertiesSources()");
        assertSame(builder, returned, "Returned instance must be the original builder");
    }

    @Test
    void addPropertiesSources_multipleConsecutiveCalls() {
        // Call three times in a row
        builder.addPropertiesSources();
        builder.addPropertiesSources();
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        // Verify final state
        assertTrue(builder.isAddPropertiesSources(), "Flag must be true after multiple calls");
        assertSame(builder, returned, "Each call must return the original builder");
    }
}
