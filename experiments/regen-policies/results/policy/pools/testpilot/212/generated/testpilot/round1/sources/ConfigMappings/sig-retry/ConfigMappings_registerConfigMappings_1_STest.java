package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_registerConfigMappings_1_STest {

    @Test
    public void testRegisterConfigMappings() {
        // Arrange: mock the SmallRyeConfig and a ConfigClass that will fail validation
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigClass configClass = Mockito.mock(ConfigClass.class);

        ConfigValidationException validationException = new ConfigValidationException("invalid mapping");
        // Simulate a validation failure when the ConfigClass is processed
        Mockito.doThrow(validationException).when(configClass).validate();

        Set<ConfigClass> configClasses = Collections.singleton(configClass);

        // Act & Assert: the method must propagate the ConfigValidationException
        try {
            ConfigMappings.registerConfigMappings(config, configClasses);
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // The same exception instance should be propagated
            assertSame(validationException, e);
        }
    }
}

/**
 * Minimal stub for {@code ConfigClass} used only for compilation of the test.
 * The real library may provide its own implementation; this stub mirrors the
 * {@code validate()} method that the test expects to be called.
 */
class ConfigClass {
    void validate() {
        // no‑op – real implementation is provided by the library
    }
}

/**
 * Minimal stub for {@code SmallRyeConfig} used only for compilation of the test.
 * The real library provides a richer implementation; the test only needs a
 * mock instance, so an empty class is sufficient.
 */
class SmallRyeConfig {
    // no‑op – real implementation is provided by the library
}
