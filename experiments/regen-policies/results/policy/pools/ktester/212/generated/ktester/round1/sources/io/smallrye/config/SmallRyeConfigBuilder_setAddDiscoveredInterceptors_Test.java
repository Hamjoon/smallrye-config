package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        builder = null;
    }

    private static Stream<Arguments> chainingScenarios() {
        return Stream.of(// true → false → true  (final true)
        Arguments.of("Chain true → false → true, final flag true", new boolean[] { true, false, true }, true), // true → false (final false)
        Arguments.of("Chain true → false, final flag false", new boolean[] { true, false }, false), // true → true (idempotent, stays true)
        Arguments.of("Chain true → true, final flag true", new boolean[] { true, true }, true), // false → false (idempotent, stays false)
        Arguments.of("Chain false → false, final flag false", new boolean[] { false, false }, false));
    }

    @Test
    void setAddDiscoveredInterceptors_true_returnsSelfAndUpdatesFlag() {
        // GIVEN
        assertFalse(builder.isAddDiscoveredInterceptors(), "Default value of addDiscoveredInterceptors should be false");
        // WHEN
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(true);
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be true after setting it to true");
    }

    @Test
    void setAddDiscoveredInterceptors_false_returnsSelfAndUpdatesFlag() {
        // GIVEN
        // first set it to true to ensure the method really changes the state
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag should be true before resetting to false");
        // WHEN
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(false);
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be false after setting it to false");
    }

    @Test
    void defaultState_isAddDiscoveredInterceptors_isFalse() {
        // No method call – just verify the default.
        assertFalse(builder.isAddDiscoveredInterceptors(), "A newly created SmallRyeConfigBuilder must have addDiscoveredInterceptors disabled by default");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("chainingScenarios")
    void setAddDiscoveredInterceptors_chaining(String description, boolean[] inputs, boolean expectedFinalFlag) {
        // GIVEN a fresh builder (already provided by @BeforeEach)
        // WHEN we apply the series of calls
        for (boolean value : inputs) {
            SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(value);
            // each call must return the same instance
            assertSame(builder, returned, "Each call should return the same builder instance");
        }
        // THEN the final flag state matches expectation
        assertEquals(expectedFinalFlag, builder.isAddDiscoveredInterceptors(), "Final flag value does not match expected after chaining calls");
    }

    @Test
    void setAddDiscoveredInterceptors_doesNotAffectOtherFlags() {
        // GIVEN a fresh builder where all other flags are known to be false
        assertAll(() -> assertFalse(builder.isAddDefaultInterceptors(), "Default interceptors flag should start false"), () -> assertFalse(builder.isAddDefaultSources(), "Default sources flag should start false"), () -> assertFalse(builder.isAddDiscoveredSources(), "Discovered sources flag should start false"));
        // WHEN we enable discovered interceptors
        builder.setAddDiscoveredInterceptors(true);
        // THEN other flags remain unchanged
        assertAll(() -> assertFalse(builder.isAddDefaultInterceptors(), "Enabling discovered interceptors must not toggle addDefaultInterceptors"), () -> assertFalse(builder.isAddDefaultSources(), "Enabling discovered interceptors must not toggle addDefaultSources"), () -> assertFalse(builder.isAddDiscoveredSources(), "Enabling discovered interceptors must not toggle addDiscoveredSources"));
    }

    @Test
    void setAddDiscoveredInterceptors_identityPreserved() {
        // GIVEN a fresh builder
        SmallRyeConfigBuilder original = builder;
        // WHEN disabling (no‑op if already false)
        SmallRyeConfigBuilder after = builder.setAddDiscoveredInterceptors(false);
        // THEN the instance is exactly the same
        assertSame(original, after, "Builder instance must not be replaced when setting flag to false");
    }
}