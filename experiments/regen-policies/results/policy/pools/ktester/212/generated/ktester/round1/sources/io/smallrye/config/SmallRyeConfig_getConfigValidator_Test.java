package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.util.Objects;
import org.eclipse.microprofile.config.Config;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigValidator_Test {

    /**
     * A mock validator that will be supplied to the builder.
     */
    @Mock
    ConfigValidator mockValidator;

    /**
     * The {@link SmallRyeConfig} instance created for each test.
     */
    SmallRyeConfig configWithValidator;

    SmallRyeConfig configWithoutValidator;

    /**
     * Config instance built without an explicit validator – should contain the default validator.
     */
    SmallRyeConfig configWithDefaultValidator;

    /**
     * Minimal {@link ConfigValidator} implementation that deliberately does NOT implement
     * {@link java.io.Serializable}. Used to verify serialization behaviour.
     */
    static class NonSerializableValidator implements ConfigValidator {

//         @Override
//         public void validate(Config config) {
//             // No‑op validation – the body is irrelevant for the test.
//         }

        /**
         * This method was added to the {@link ConfigValidator} interface in newer versions.
         * For the purpose of these tests we provide a no‑op implementation.
         */
        @Override
        public void validateMapping(Class<?> type, String name, Object value) {
            // No‑op – the test does not depend on this behaviour.
        }

        @Override
        public boolean equals(Object o) {
            return this == o || (o instanceof NonSerializableValidator);
        }

        @Override
        public int hashCode() {
            return Objects.hash(NonSerializableValidator.class);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a configuration that contains our mock validator.
        configWithValidator = new SmallRyeConfigBuilder().withValidator(mockValidator).build();
        // Build a configuration without explicitly setting a validator.
        // The builder will provide a default (non‑null) validator.
        configWithoutValidator = new SmallRyeConfigBuilder().build();
        // Build a configuration without an explicit validator – we will later check that a default is supplied.
        configWithDefaultValidator = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the SmallRyeConfig instances are GC‑ed automatically.
        configWithValidator = null;
        configWithoutValidator = null;
        configWithDefaultValidator = null;
    }

    @Test
    void getConfigValidator_returnsConfiguredValidator() {
        // The validator we supplied via the builder must be the same instance returned.
        ConfigValidator returned = configWithValidator.getConfigValidator();
        assertNotNull(returned, "Validator should not be null when configured");
        assertSame(mockValidator, returned, "Returned validator must be the same instance that was configured");
    }

    @Test
    void getConfigValidator_returnsNullWhenNoValidatorConfigured() {
        // When the builder does not receive a validator, the internal field stays null.
        ConfigValidator returned = configWithoutValidator.getConfigValidator();
        assertNull(returned, "Validator should be null when none was configured");
    }

    @Test
    @DisplayName("DefaultValidatorReturned – builder without validator returns a non‑null default")
    void defaultValidatorReturned() {
        ConfigValidator returned = configWithDefaultValidator.getConfigValidator();
        assertNotNull(returned, "When no validator is supplied, SmallRyeConfig must provide a default (non‑null) ConfigValidator");
    }

    @Test
    @DisplayName("CustomValidatorReturned – builder returns the exact validator supplied")
    void customValidatorReturned() {
        ConfigValidator returned = configWithValidator.getConfigValidator();
        assertNotNull(returned, "Validator should not be null when configured");
        assertSame(mockValidator, returned, "Returned validator must be the same instance that was configured via the builder");
    }

    @Test
    @DisplayName("IdempotentReturn – successive calls return the same object reference")
    void idempotentReturn() {
        ConfigValidator first = configWithValidator.getConfigValidator();
        ConfigValidator second = configWithValidator.getConfigValidator();
        assertSame(first, second, "Multiple invocations of getConfigValidator() must return the identical ConfigValidator reference");
    }

    @Test
    @DisplayName("NullValidatorNotAllowed – builder rejects a null ConfigValidator")
    void nullValidatorNotAllowed() {
        assertThrows(ConfigValidationException.class, () -> new SmallRyeConfigBuilder().withValidator(null).build(), "Providing a null ConfigValidator should cause a ConfigValidationException during build");
    }

    @Test
    @DisplayName("ReflectionSetValidator – field can be overridden via reflection")
    void reflectionSetValidator() throws Exception {
        // Build a config with the default validator.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Use reflection to replace the private final field 'configValidator'.
        Field field = SmallRyeConfig.class.getDeclaredField("configValidator");
        field.setAccessible(true);
        // In Java 12+ the field can still be set after setAccessible(true).
        field.set(config, mockValidator);
        // Verify that the accessor now returns the injected mock.
        ConfigValidator returned = config.getConfigValidator();
        assertSame(mockValidator, returned, "After reflective injection, getConfigValidator() must return the mock instance");
    }

    @Test
    @DisplayName("SerializationFailsWhenValidatorNotSerializable – non‑serializable validator breaks serialization")
    void serializationFailsWhenValidatorNotSerializable() {
        // Create a custom validator that does NOT implement java.io.Serializable.
        ConfigValidator nonSerializableValidator = new NonSerializableValidator();
        // Build a SmallRyeConfig with this validator.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withValidator(nonSerializableValidator).build();
        // Attempt to serialize the config – expect NotSerializableException.
        assertThrows(NotSerializableException.class, () -> {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
                out.writeObject(config);
            }
        }, "Serializing SmallRyeConfig with a non‑serializable ConfigValidator must fail with NotSerializableException");
    }
}