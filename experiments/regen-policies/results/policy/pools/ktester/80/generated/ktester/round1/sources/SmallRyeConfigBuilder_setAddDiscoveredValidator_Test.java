package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        builder = null;
    }

    /**
     * Provides various sequences of boolean inputs together with the expected final flag value.
     */
    static Stream<Arguments> sequenceProvider() {
        return Stream.of(// single true
        Arguments.of(List.of(true), true), // single false
        Arguments.of(List.of(false), false), // enable then disable
        Arguments.of(List.of(true, false), false), // double false (idempotent)
        Arguments.of(List.of(false, false), false), // three consecutive true calls
        Arguments.of(List.of(true, true, true), true), // toggle true → false → true
        Arguments.of(List.of(true, false, true), true), // longer alternating sequence ending with false
        Arguments.of(List.of(true, false, true, false, false), false));
    }

    @Test
    void setAddDiscoveredValidator_shouldEnableValidator() {
        // given – the builder is freshly created, default is false
        assertFalse(builder.isAddDiscoveredValidator(), "Validator flag should be false by default");
        // when – we enable the discovered validator
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(true);
        // then – the method returns the same builder instance (fluent API)
        assertSame(builder, returned, "setAddDiscoveredValidator should return the same builder instance");
        // and – the internal flag is now true
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag should be true after enabling it");
    }

    @Test
    void setAddDiscoveredValidator_shouldDisableValidator() {
        // given – enable first to ensure the flag can be turned off
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag should be true after first enable");
        // when – we disable the discovered validator
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        // then – the method returns the same builder instance
        assertSame(builder, returned, "setAddDiscoveredValidator should return the same builder instance");
        // and – the internal flag is now false
        assertFalse(builder.isAddDiscoveredValidator(), "Validator flag should be false after disabling it");
    }

    @Test
    void setAddDiscoveredValidator_isIdempotent() {
        // given – set to true twice
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag should be true after first enable");
        // when – set to true again
        builder.setAddDiscoveredValidator(true);
        // then – flag remains true and no exception is thrown
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag should remain true after setting true again");
    }

    /**
     * Executes a series of {@code setAddDiscoveredValidator} calls and verifies:
     * <ul>
     *   <li>Each call returns the original builder (fluent API).</li>
     *   <li>The final state of {@code isAddDiscoveredValidator()} matches the expected value.</li>
     * </ul>
     *
     * @param inputs          List of boolean values to pass to the setter, in order.
     * @param expectedFinal   Expected result of {@code isAddDiscoveredValidator()} after all calls.
     */
    @ParameterizedTest(name = "setAddDiscoveredValidator sequence {0} → expected {1}")
    @MethodSource("sequenceProvider")
    void setAddDiscoveredValidator_sequence(List<Boolean> inputs, boolean expectedFinal) {
        SmallRyeConfigBuilder localBuilder = new SmallRyeConfigBuilder();
        for (Boolean value : inputs) {
            SmallRyeConfigBuilder returned = localBuilder.setAddDiscoveredValidator(value);
            // each invocation must return the same instance for fluent usage
            assertSame(localBuilder, returned, () -> "Each call should return the original builder; failed on input " + value);
        }
        assertEquals(expectedFinal, localBuilder.isAddDiscoveredValidator(), () -> "Final flag state does not match expected after inputs " + inputs);
    }

    @Test
    void setAddDiscoveredValidator_doesNotAffectOtherFlags() {
        // Setting the validator flag must not change the discovered sources flag
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Validator flag should be true after setting it");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should remain false (its default) after setting validator");
    }
}
