package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test (or each parameterized iteration).
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    /**
     * Supplies the arguments for {@link #testIsAddDiscoveredValidatorAdditional}.
     */
    static Stream<Arguments> additionalCases() {
        return Stream.of(// 1. Calling setAddDiscoveredValidator(true) twice should leave the flag true.
        arguments("Calling setAddDiscoveredValidator(true) twice should leave the flag true.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredValidator(true);
            b.setAddDiscoveredValidator(true);
        }, true), // 2. Calling setAddDiscoveredValidator(false) twice should leave the flag false.
        arguments("Calling setAddDiscoveredValidator(false) twice should leave the flag false.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredValidator(false);
            b.setAddDiscoveredValidator(false);
        }, false), // 3. After setting false, then true, then true again, the final state must be true.
        arguments("After setting false, then true, then true again, the final state must be true.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredValidator(false);
            b.setAddDiscoveredValidator(true);
            b.setAddDiscoveredValidator(true);
        }, true), // 4. Changing unrelated builder options must not affect the validator flag.
        arguments("Changing unrelated builder options (e.g., setAddDefaultSources(true)) must not affect the discovered‑validator flag.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDefaultSources(true);
        }, // unrelated option
        false));
    }

    @Test
    void defaultAddDiscoveredValidatorIsFalse() {
        // given – a newly constructed builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredValidator();
        // then
        assertFalse(result, "addDiscoveredValidator should be false by default");
    }

    @Test
    void setAddDiscoveredValidatorTrueReturnsTrue() {
        // given
        builder.setAddDiscoveredValidator(true);
        // when
        boolean result = builder.isAddDiscoveredValidator();
        // then
        assertTrue(result, "addDiscoveredValidator should be true after setting it to true");
    }

    @Test
    void setAddDiscoveredValidatorFalseReturnsFalse() {
        // given
        // first set to true
        builder.setAddDiscoveredValidator(true);
        // then set back to false
        builder.setAddDiscoveredValidator(false);
        // when
        boolean result = builder.isAddDiscoveredValidator();
        // then
        assertFalse(result, "addDiscoveredValidator should be false after setting it to false");
    }

    /**
     * Parameterized test covering the additional scenarios described in the
     * JSON test‑case group {@code isAddDiscoveredValidator_additional}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used as the display name),</li>
     *   <li>a {@link Consumer} that performs a series of configuration calls on the builder,</li>
     *   <li>the expected boolean result of {@link SmallRyeConfigBuilder#isAddDiscoveredValidator()}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("additionalCases")
    void testIsAddDiscoveredValidatorAdditional(String description, Consumer<SmallRyeConfigBuilder> configurator, boolean expected) {
        // given – the builder is freshly created by @BeforeEach
        configurator.accept(builder);
        // when
        boolean result = builder.isAddDiscoveredValidator();
        // then
        assertEquals(expected, result, description);
    }
}
