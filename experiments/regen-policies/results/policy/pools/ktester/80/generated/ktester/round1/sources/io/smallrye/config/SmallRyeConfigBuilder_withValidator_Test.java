package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withValidator_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigValidator // Mockito will create a mock instance
    mockValidator;

    /**
     * Simple {@link ConfigValidator} implementation used in tests.
     */
    static class DummyValidator implements ConfigValidator {

//         @Override
//         public void validate(Config config) {
//             // No‑op for test purposes
//         }

        @Override
        public void validateMapping(Class<?> type, String name, Object value) {
            // No‑op for test purposes
        }
    }

    /**
     * Another simple {@link ConfigValidator} implementation.
     */
    static class AnotherValidator implements ConfigValidator {

//         @Override
//         public void validate(Config config) {
//             // No‑op for test purposes
//         }

        @Override
        public void validateMapping(Class<?> type, String name, Object value) {
            // No‑op for test purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the GC when many tests run
        builder = null;
    }

    static Stream<Arguments> validatorProvider() {
        return Stream.of(Arguments.of(new DummyValidator()), Arguments.of((ConfigValidator) null), Arguments.of(ConfigValidator.EMPTY));
    }

    @Test
    @DisplayName("Default validator should be EMPTY")
    void defaultValidatorIsEmpty() {
        // The builder is freshly created in @BeforeEach
        ConfigValidator defaultValidator = builder.getValidator();
        assertNotNull(defaultValidator, "Validator should never be null");
        assertSame(ConfigValidator.EMPTY, defaultValidator, "The default validator must be ConfigValidator.EMPTY");
    }

    @Test
    @DisplayName("withValidator returns the same builder instance")
    void withValidatorReturnsSameBuilder() {
        SmallRyeConfigBuilder returned = builder.withValidator(mockValidator);
        assertSame(builder, returned, "withValidator should return the same builder instance to allow method chaining");
    }

    @Test
    @DisplayName("withValidator correctly stores the provided ConfigValidator")
    void withValidatorStoresValidator() {
        builder.withValidator(mockValidator);
        ConfigValidator stored = builder.getValidator();
        assertSame(mockValidator, stored, "The validator set via withValidator must be returned by getValidator()");
    }

    /**
     * Parameterised test covering the three scenarios described in the JSON:
     * <ul>
     *   <li>non‑null validator (DummyValidator)</li>
     *   <li>null validator</li>
     *   <li>ConfigValidator.EMPTY</li>
     * </ul>
     * For each case we assert that:
     * <ul>
     *   <li>the method returns the original builder (fluent API)</li>
     *   <li>the internal validator field matches the supplied value (including null)</li>
     * </ul>
     */
    @ParameterizedTest(name = "withValidator stores [{0}]")
    @MethodSource("validatorProvider")
    @DisplayName("withValidator stores various validator values")
    void withValidatorStoresVariousValues(ConfigValidator validator) {
        SmallRyeConfigBuilder returned = builder.withValidator(validator);
        assertSame(builder, returned, "Method must return the same builder instance");
        assertSame(validator, builder.getValidator(), "Builder should hold the exact validator instance supplied (including null)");
    }

    /**
     * Verifies that multiple successive calls to {@code withValidator}
     * keep the same builder instance and that the last supplied validator
     * overwrites any previous one.
     */
    @Test
    @DisplayName("Multiple withValidator calls overwrite previous validator")
    void withValidatorMultipleCallsOverwrite() {
        DummyValidator first = new DummyValidator();
        AnotherValidator second = new AnotherValidator();
        SmallRyeConfigBuilder afterFirst = builder.withValidator(first);
        SmallRyeConfigBuilder afterSecond = builder.withValidator(second);
        // Both calls must return the original builder instance
        assertSame(builder, afterFirst, "First call should return the original builder");
        assertSame(builder, afterSecond, "Second call should also return the original builder");
        // The stored validator must be the one from the last call
        assertSame(second, builder.getValidator(), "Validator after the second call must be the secondValidator instance");
    }

    /**
     * Edge case: start with {@link ConfigValidator#EMPTY} and then set {@code null}.
     * The builder must accept {@code null} without throwing and store it.
     */
    @Test
    @DisplayName("Setting EMPTY then null works correctly")
    void withValidatorEmptyThenNull() {
        builder.withValidator(ConfigValidator.EMPTY);
        SmallRyeConfigBuilder afterNull = builder.withValidator(null);
        assertSame(builder, afterNull, "Method should still return the same builder");
        assertNull(builder.getValidator(), "Validator should be null after setting null");
    }
}