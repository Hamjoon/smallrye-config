package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.Config;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withValidator_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    private ConfigValidator validatorMock;

    /**
     * Simple {@link ConfigValidator} implementation used in many test cases.
     * It implements the (currently) two abstract methods of {@link ConfigValidator}.
     */
    private static class TestValidator implements ConfigValidator {

        private final String name;

        TestValidator() {
            this.name = "";
        }

        TestValidator(String name) {
            this.name = name;
        }

        // The original method – kept for compatibility but not annotated with @Override
        // because the current ConfigValidator interface may no longer declare it.
        public void validate(Config config) {
            // No‑op for testing
        }

        // New abstract method introduced in ConfigValidator
        @Override
        public void validateMapping(Class<?> type, String name, Object value) {
            // No‑op for testing
        }

        @Override
        public String toString() {
            return "TestValidator{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        builder = null;
    }

    @Test
    void withValidatorShouldReplaceValidatorAndReturnBuilderItself() {
        // Given: a mock ConfigValidator (already provided by @Mock)
        // When: the validator is set on the builder
        SmallRyeConfigBuilder returned = builder.withValidator(validatorMock);
        // Then: the builder returns itself (fluent API)
        assertSame(builder, returned, "withValidator should return the same builder instance");
        // And: the internal validator reference is the one we passed
        assertSame(validatorMock, builder.getValidator(), "The validator stored in the builder should be the one supplied to withValidator");
    }

    @Test
    void withValidatorShouldAcceptNullAndStoreIt() {
        // When: we pass null as the validator
        SmallRyeConfigBuilder returned = builder.withValidator(null);
        // Then: the builder still returns itself
        assertSame(builder, returned, "withValidator should return the same builder instance even when null");
        // And: the internal validator reference becomes null
        assertNull(builder.getValidator(), "The validator stored in the builder should be null when null is supplied");
    }

    @Test
    void defaultValidatorIsEmptyBeforeAnyCall() {
        // The builder is freshly constructed in @BeforeEach
        assertSame(ConfigValidator.EMPTY, builder.getValidator(), "A newly created SmallRyeConfigBuilder should have ConfigValidator.EMPTY as its default validator");
    }

    @Test
    void assignNonNullValidator() {
        TestValidator testValidator = new TestValidator();
        SmallRyeConfigBuilder returned = builder.withValidator(testValidator);
        assertSame(builder, returned, "Method must return the same builder for fluent API");
        assertSame(testValidator, builder.getValidator(), "Builder must store the exact validator instance supplied");
    }

    @Test
    void overrideExistingValidator() {
        TestValidator first = new TestValidator("first");
        TestValidator second = new TestValidator("second");
        SmallRyeConfigBuilder r1 = builder.withValidator(first);
        SmallRyeConfigBuilder r2 = builder.withValidator(second);
        assertSame(builder, r1, "First call should return the original builder");
        assertSame(builder, r2, "Second call should also return the original builder");
        assertSame(second, builder.getValidator(), "The later validator must overwrite the earlier one");
    }

    @Test
    void acceptEmptyValidatorExplicitly() {
        SmallRyeConfigBuilder returned = builder.withValidator(ConfigValidator.EMPTY);
        assertSame(builder, returned, "Fluent return must be the same builder");
        assertSame(ConfigValidator.EMPTY, builder.getValidator(), "Explicitly passing ConfigValidator.EMPTY must be stored unchanged");
    }

    @Test
    void reassignSameValidatorInstance() {
        TestValidator shared = new TestValidator("shared");
        SmallRyeConfigBuilder r1 = builder.withValidator(shared);
        SmallRyeConfigBuilder r2 = builder.withValidator(shared);
        assertSame(builder, r1, "First call returns original builder");
        assertSame(builder, r2, "Second call also returns original builder");
        assertSame(shared, builder.getValidator(), "Validator reference must stay the same after re‑assigning the identical instance");
    }

    @Test
    void fluentChainingWithOtherBuilderMethods() {
        TestValidator testValidator = new TestValidator();
        SmallRyeConfigBuilder returned = builder.withValidator(testValidator).withProfile(// another builder method
        "dev");
        // The builder itself must be returned from each call
        assertSame(builder, returned, "Chaining must keep the same builder instance");
        // Verify validator is stored
        assertSame(testValidator, builder.getValidator(), "Validator should be stored after chaining");
        // Verify profile was added
        List<String> profiles = builder.getProfiles();
        assertTrue(profiles.contains("dev"), "Profile list must contain the value supplied via withProfile");
    }

    @Test
    void overridesDiscoveredValidator() {
        // Simulate discovery being enabled – the method is package‑private, but the test class is in the same package.
        builder.setAddDiscoveredValidator(true);
        // Trigger discovery (the actual implementation may load via ServiceLoader; we only need to ensure the call succeeds)
        // result is ignored – we only care that a discovered validator existed
        builder.discoverValidator();
        TestValidator custom = new TestValidator("custom");
        builder.withValidator(custom);
        assertSame(custom, builder.getValidator(), "Custom validator must overwrite any validator that might have been discovered");
    }

    @Test
    void doesNotAffectConvertersMap() {
        // Capture the converters map before invoking withValidator
        // use wildcard to avoid needing ConverterWithPriority type
        Map<Type, ?> beforeMap = builder.getConverters();
        int beforeSize = beforeMap.size();
        TestValidator validator = new TestValidator("no-side-effects");
        builder.withValidator(validator);
        // The map reference must stay the same
        Map<Type, ?> afterMap = builder.getConverters();
        assertSame(beforeMap, afterMap, "Converters map reference must not change after withValidator");
        // Its contents must also stay unchanged
        assertEquals(beforeSize, afterMap.size(), "Converters map size must remain unchanged after withValidator");
    }

    @Test
    void mixedNullAndNonNullCalls() {
        // First call with null
        SmallRyeConfigBuilder r1 = builder.withValidator(null);
        // Second call with a real validator
        TestValidator afterNull = new TestValidator("after-null");
        SmallRyeConfigBuilder r2 = builder.withValidator(afterNull);
        assertSame(builder, r1, "First call must return the original builder");
        assertSame(builder, r2, "Second call must also return the original builder");
        assertSame(afterNull, builder.getValidator(), "Validator after the non‑null call must be stored, overriding the earlier null assignment");
    }
}
