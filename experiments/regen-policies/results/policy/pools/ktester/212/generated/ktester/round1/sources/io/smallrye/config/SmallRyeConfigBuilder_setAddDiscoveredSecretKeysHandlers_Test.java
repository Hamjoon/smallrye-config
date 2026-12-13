package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    private static Stream<Arguments> provideSequentialCalls() {
        return Stream.of(// true then false
        Arguments.of(Arrays.asList(true, false), false), // false then true
        Arguments.of(Arrays.asList(false, true), true), // three alternating calls: false → true → false
        Arguments.of(Arrays.asList(false, true, false), false));
    }

    private static Stream<Arguments> provideRepeatedCalls() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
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
    void setAddDiscoveredSecretKeysHandlers_trueIsReturnedByGetter() {
        // Given
        boolean expected = true;
        // When
        builder.setAddDiscoveredSecretKeysHandlers(expected);
        boolean actual = builder.isAddDiscoveredSecretKeysHandlers();
        // Then
        assertTrue(actual, "addDiscoveredSecretKeysHandlers should be true after setting it to true");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_falseIsReturnedByGetter() {
        // Given
        // change state first
        builder.setAddDiscoveredSecretKeysHandlers(true);
        boolean expected = false;
        // When
        builder.setAddDiscoveredSecretKeysHandlers(expected);
        boolean actual = builder.isAddDiscoveredSecretKeysHandlers();
        // Then
        assertFalse(actual, "addDiscoveredSecretKeysHandlers should be false after setting it to false");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_returnsSameBuilderInstance() {
        // Given
        SmallRyeConfigBuilder returnedBuilder = builder.setAddDiscoveredSecretKeysHandlers(true);
        // Then
        assertSame(builder, returnedBuilder, "setAddDiscoveredSecretKeysHandlers should return the same builder instance for fluent API");
    }

    @Test
    void fluentChainingMultipleCallsKeepsLastValue() {
        // When
        builder.setAddDiscoveredSecretKeysHandlers(true).setAddDiscoveredSecretKeysHandlers(false);
        // Then
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "The last call should determine the final value (false)");
    }

    /**
     * Test sequential calls where the expected final value is derived from the
     * last boolean supplied. This covers the groups:
     * - setAddDiscoveredSecretKeysHandlers (true→false, false→true)
     * - setAddDiscoveredSecretKeysHandlers_threeSequentialCalls
     */
    @ParameterizedTest(name = "[{index}] sequential calls {0} → final={1}")
    @MethodSource("provideSequentialCalls")
    void testSequentialCalls(List<Boolean> values, boolean expectedFinal) {
        for (Boolean v : values) {
            SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(v);
            assertSame(builder, returned, "Setter must return the same builder instance");
        }
        assertEquals(expectedFinal, builder.isAddDiscoveredSecretKeysHandlers(), "Final flag value does not match expected");
    }

    /**
     * Test repeated calls with the same value (idempotent behaviour).
     * Covers the group: setAddDiscoveredSecretKeysHandlers_multipleSameValueCalls
     */
    @ParameterizedTest(name = "[{index}] repeated calls with value {0} → final={0}")
    @MethodSource("provideRepeatedCalls")
    void testRepeatedCalls(Boolean value) {
        // first call
        SmallRyeConfigBuilder returned1 = builder.setAddDiscoveredSecretKeysHandlers(value);
        assertSame(builder, returned1, "First call must return the same builder");
        // second call with the same value
        SmallRyeConfigBuilder returned2 = builder.setAddDiscoveredSecretKeysHandlers(value);
        assertSame(builder, returned2, "Second call must also return the same builder");
        // final state
        assertEquals(value, builder.isAddDiscoveredSecretKeysHandlers(), "Flag should retain the repeated value");
    }

    /**
     * Test interleaved calls with another setter (setAddDiscoveredConverters).
     * Ensures that the other flag is independent.
     * Covers the group: setAddDiscoveredSecretKeysHandlers_interleavedOtherSetters
     */
    @Test
    void testInterleavedCallsWithOtherSetter() {
        // secret flag true
        SmallRyeConfigBuilder ret1 = builder.setAddDiscoveredSecretKeysHandlers(true);
        assertSame(builder, ret1, "First secret‑key‑handler call must return same builder");
        // set another flag (addDiscoveredConverters) to true
        SmallRyeConfigBuilder ret2 = builder.setAddDiscoveredConverters(true);
        assertSame(builder, ret2, "setAddDiscoveredConverters must also return same builder");
        // secret flag false (final)
        SmallRyeConfigBuilder ret3 = builder.setAddDiscoveredSecretKeysHandlers(false);
        assertSame(builder, ret3, "Final secret‑key‑handler call must return same builder");
        // verify final states
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Final secret‑key‑handler flag should be false");
        assertTrue(builder.isAddDiscoveredConverters(), "Interleaved addDiscoveredConverters flag should be true");
    }

    /**
     * Test fluent chaining across different setters.
     * After setting the secret‑key‑handler flag, we call a different setter and
     * verify that both flags retain their values.
     * Covers the case described in the last JSON entry.
     */
    @Test
    void testFluentChainingWithDifferentSetter() {
        // Chain two different setters
        builder.setAddDiscoveredSecretKeysHandlers(true).setAddDefaultSources(false);
        // Both flags must reflect the values supplied
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Secret‑key‑handler flag should be true after fluent call");
        assertFalse(builder.isAddDefaultSources(), "DefaultSources flag should be false after fluent call");
    }

    /**
     * Verify that the default getter returns false before any setter invocation.
     * This mirrors the group: setAddDiscoveredSecretKeysHandlers_defaultGetter
     */
    @Test
    void testDefaultGetterBeforeAnySetter() {
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Default value of addDiscoveredSecretKeysHandlers must be false");
    }
}