package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withValidator_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    private ConfigValidator validatorMock;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed because we use @Mock fields)
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito mock context
        if (mocks != null) {
            mocks.close();
        }
    }

    /* ------------------------------------------------------------
     *  Parameterized test covering the three scenarios from the JSON spec
     * ------------------------------------------------------------ */
    private static Stream<Arguments> validatorScenarios() {
        ConfigValidator first = mock(ConfigValidator.class, "first");
        ConfigValidator second = mock(ConfigValidator.class, "second");
        return Stream.of(// Scenario 1 – basic functionality
        Arguments.of(first, first, "Basic functionality: validator stored and same builder returned"), // Scenario 2 – null handling
        Arguments.of(null, null, "Null handling: builder stores null without exception"), // Scenario 3 – multiple invocations (first then second)
        Arguments.of(new ConfigValidator[] { first, second }, second, "Multiple invocations: second validator replaces first"));
    }

    @Test
    void withValidatorShouldReturnSameBuilderInstance() {
        // given
        ConfigValidator customValidator = validatorMock;
        // when
        SmallRyeConfigBuilder returned = builder.withValidator(customValidator);
        // then
        assertSame(builder, returned, "withValidator should return the same builder instance for fluent usage");
    }

    @Test
    void withValidatorShouldStoreProvidedValidator() {
        // given
        ConfigValidator customValidator = validatorMock;
        // when
        builder.withValidator(customValidator);
        // then
        ConfigValidator stored = builder.getValidator();
        assertSame(customValidator, stored, "Builder should store the validator supplied via withValidator");
    }

    @Test
    void withValidatorShouldOverridePreviousValidator() {
        // given
        ConfigValidator firstValidator = mock(ConfigValidator.class, "firstValidator");
        ConfigValidator secondValidator = mock(ConfigValidator.class, "secondValidator");
        builder.withValidator(firstValidator);
        // when
        builder.withValidator(secondValidator);
        // then
        ConfigValidator stored = builder.getValidator();
        assertSame(secondValidator, stored, "Subsequent calls to withValidator should replace the previous validator");
        assertNotSame(firstValidator, stored, "The first validator should no longer be stored after replacement");
    }

    @Test
    void withValidatorAcceptsEmptyValidator() {
        // given
        ConfigValidator emptyValidator = ConfigValidator.EMPTY;
        // when
        builder.withValidator(emptyValidator);
        // then
        assertSame(emptyValidator, builder.getValidator(), "Builder should accept ConfigValidator.EMPTY without alteration");
    }

    @Test
    void withValidatorHandlesNullGracefully() {
        // This test documents the current behaviour when null is passed.
        // The implementation does not guard against null, so a NullPointerException is expected.
        // If the implementation changes, this test will need to be updated accordingly.
        // given
        ConfigValidator nullValidator = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withValidator(nullValidator), "Passing null to withValidator should throw NullPointerException");
    }

    /* ------------------------------------------------------------
     *  Null handling – API does not forbid null, should be stored as null
     * ------------------------------------------------------------ */
    @Test
    void withValidatorAcceptsNullWithoutThrowing() {
        // given
        ConfigValidator nullValidator = null;
        // when
        SmallRyeConfigBuilder returned = builder.withValidator(nullValidator);
        // then
        assertSame(builder, returned, "Even when null is supplied, the method should return the same builder instance");
        assertNull(builder.getValidator(), "Builder should store null as the validator when null is passed");
    }

    @Test
    void withValidatorChainingMultipleCallsKeepsSameInstance() {
        // given
        ConfigValidator firstValidator = mock(ConfigValidator.class, "firstValidator");
        ConfigValidator secondValidator = mock(ConfigValidator.class, "secondValidator");
        // when
        SmallRyeConfigBuilder intermediate = builder.withValidator(firstValidator);
        SmallRyeConfigBuilder finalBuilder = intermediate.withValidator(secondValidator);
        // then
        assertSame(builder, intermediate, "First call should return the original builder");
        assertSame(builder, finalBuilder, "Second call should also return the original builder");
        assertSame(secondValidator, builder.getValidator(), "After the chain, the stored validator should be the last one supplied");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validatorScenarios")
    void withValidatorParameterized(Object input, ConfigValidator expectedValidator, String description) {
        // The parameter type varies per scenario, so we handle it dynamically.
        if (input instanceof ConfigValidator) {
            // Single invocation scenario
            ConfigValidator validator = (ConfigValidator) input;
            builder.withValidator(validator);
        } else if (input instanceof ConfigValidator[]) {
            // Multiple invocations scenario
            ConfigValidator[] validators = (ConfigValidator[]) input;
            for (ConfigValidator v : validators) {
                builder.withValidator(v);
            }
        } else {
            // input is null
            builder.withValidator(null);
        }
        assertSame(expectedValidator, builder.getValidator(), "Validator stored in builder should match the expected validator for scenario: " + description);
    }
}