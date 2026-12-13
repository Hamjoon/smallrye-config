package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#validateAnnotations(Class)}.
 */
public class ConfigMappingLoader_validateAnnotations_7_STest {

    // A valid config mapping – should pass validation
    @ConfigMapping(prefix = "valid")
    interface ValidMapping {
        @ConfigProperty(name = "name")
        String name();
    }

    // An invalid config mapping – missing @ConfigMapping annotation
    static class InvalidMapping {
        @ConfigProperty(name = "name")
        String name() {
            return "invalid";
        }
    }

    @Test
    public void testValidateAnnotations() {
        // The valid mapping must not throw any exception
        ConfigMappingLoader.validateAnnotations(ValidMapping.class);

        // The invalid mapping must cause an IllegalArgumentException
        try {
            ConfigMappingLoader.validateAnnotations(InvalidMapping.class);
            fail("Expected IllegalArgumentException for class without @ConfigMapping");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing @ConfigMapping annotation
            assertThat(e.getMessage(), Matchers.containsString("@ConfigMapping"));
        }
    }
}
