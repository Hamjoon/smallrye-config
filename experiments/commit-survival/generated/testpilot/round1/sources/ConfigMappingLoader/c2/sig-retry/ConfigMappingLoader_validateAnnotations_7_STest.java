package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#validateAnnotations(Class)}.
 */
public class ConfigMappingLoader_validateAnnotations_7_STest {

    // A valid config mapping – should pass validation
    @ConfigMapping(prefix = "valid")
    public interface ValidConfig {
        @ConfigProperty(name = "value")
        String value();
    }

    // An invalid config mapping – missing @ConfigMapping, should fail validation
    public interface InvalidConfig {
        String value();
    }

    @Test
    public void testValidateAnnotations() {
        // The valid mapping must not throw any exception
        ConfigMappingLoader.validateAnnotations(ValidConfig.class);

        // The invalid mapping must cause an IllegalArgumentException (or a subclass thereof)
        try {
            ConfigMappingLoader.validateAnnotations(InvalidConfig.class);
            fail("Expected an IllegalArgumentException for a config mapping without @ConfigMapping");
        } catch (IllegalArgumentException e) {
            // Verify that we got a non‑empty message – the exact wording is not part of the contract
            assertTrue("Exception message should not be empty", e.getMessage() != null && !e.getMessage().isEmpty());
            // Optionally, check that the message mentions the missing annotation
            assertThat(e.getMessage(), Matchers.containsString("@ConfigMapping"));
        }
    }
}
