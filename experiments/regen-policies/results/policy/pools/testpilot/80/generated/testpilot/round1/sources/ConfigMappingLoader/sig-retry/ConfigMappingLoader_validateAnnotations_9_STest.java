package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMessages;          // corrected import
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link ConfigMappingLoader#validateAnnotations(Class)}.
 */
public class ConfigMappingLoader_validateAnnotations_9_STest {

    // ---------- Test fixtures ------------------------------------------------

    /**
     * A class that is **not** a config mapping – it lacks the {@code @ConfigMapping}
     * annotation. {@code validateAnnotations} must reject it.
     */
    static class InvalidMapping {
        // no annotations
    }

    /**
     * A proper config‑mapping interface – it is annotated with {@code @ConfigMapping}.
     * {@code validateAnnotations} must accept it without throwing.
     */
    @ConfigMapping(prefix = "valid")
    interface ValidMapping {
        // a simple accessor; the details are irrelevant for the validation logic
        String someProperty();
    }

    // ---------- Test ---------------------------------------------------------

    @Test
    public void testValidateAnnotations() {
        // 1️⃣  Verify that a type without @ConfigMapping causes an IllegalArgumentException
        try {
            ConfigMappingLoader.validateAnnotations(InvalidMapping.class);
            fail("Expected IllegalArgumentException for a class without @ConfigMapping");
        } catch (IllegalArgumentException e) {
            // The message should contain the standard SmallRye‑Config error text
            String expected = ConfigMessages.msg.invalidConfigMappingClass(InvalidMapping.class);
            assertThat(e.getMessage(), Matchers.containsString(expected));
        }

        // 2️⃣  Verify that a correctly annotated config‑mapping interface passes validation
        // No exception should be thrown – if one is, the test will fail automatically.
        ConfigMappingLoader.validateAnnotations(ValidMapping.class);
    }
}
