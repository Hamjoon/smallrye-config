package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_24_STest {

    @Test
    public void testEquals() {
        // Create two identical ConfigValue instances
        ConfigValue cv1 = new ConfigValue("my.prop", "value", "raw", "source", 100);
        ConfigValue cv2 = new ConfigValue("my.prop", "value", "raw", "source", 100);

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
        ConfigValue cvDifferent = new ConfigValue("my.prop", "value", "differentRaw", "source", 100);

        // Objects with different state must not be equal
        assertFalse(cv1.equals(cvDifferent));
        assertFalse(cvDifferent.equals(cv1));
    }
}
