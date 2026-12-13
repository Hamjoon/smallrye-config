package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigValue_equals_24_STest {

    @Test
    public void testEquals() {
        // Create two identical ConfigValue instances
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();

        // Reflexive
        assertTrue(cv1.equals(cv1));

        // Symmetric and transitive for equal objects
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // Equality with null should be false
        assertFalse(cv1.equals(null));

        // Equality with an object of a different type should be false
        assertFalse(cv1.equals("some string"));

        // Create a ConfigValue that differs in one field (rawValue)
        ConfigValue cvDifferent = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("differentRaw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build();

        // Objects with different state must not be equal
        assertFalse(cv1.equals(cvDifferent));
        assertFalse(cvDifferent.equals(cv1));
    }
}
