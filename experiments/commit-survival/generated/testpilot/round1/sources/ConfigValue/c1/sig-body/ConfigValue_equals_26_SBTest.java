package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_26_SBTest {

    @Test
    public void testEquals() {
        // two identical ConfigValue instances
        ConfigValue cv1 = new ConfigValue(
                "my.name",          // name
                "value",            // value
                "rawValue",         // rawValue
                "dev",              // profile
                "mySource",         // configSourceName
                100,                // configSourceOrdinal
                1);                 // configSourcePosition

        ConfigValue cv2 = new ConfigValue(
                "my.name",
                "value",
                "rawValue",
                "dev",
                "mySource",
                100,
                1);

        // reflexive
        assertTrue(cv1.equals(cv1));

        // symmetric and logical equality
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // equality with null must be false
        assertFalse(cv1.equals(null));

        // equality with a different type must be false
        assertFalse(cv1.equals(new Object()));

        // change each field one by one and verify inequality
        ConfigValue differentName = new ConfigValue(
                "other.name", "value", "rawValue", "dev", "mySource", 100, 1);
        assertFalse(cv1.equals(differentName));

        ConfigValue differentValue = new ConfigValue(
                "my.name", "other", "rawValue", "dev", "mySource", 100, 1);
        assertFalse(cv1.equals(differentValue));

        ConfigValue differentRaw = new ConfigValue(
                "my.name", "value", "otherRaw", "dev", "mySource", 100, 1);
        assertFalse(cv1.equals(differentRaw));

        ConfigValue differentProfile = new ConfigValue(
                "my.name", "value", "rawValue", "prod", "mySource", 100, 1);
        assertFalse(cv1.equals(differentProfile));

        ConfigValue differentSourceName = new ConfigValue(
                "my.name", "value", "rawValue", "dev", "otherSource", 100, 1);
        assertFalse(cv1.equals(differentSourceName));

        ConfigValue differentOrdinal = new ConfigValue(
                "my.name", "value", "rawValue", "dev", "mySource", 200, 1);
        assertFalse(cv1.equals(differentOrdinal));

        ConfigValue differentPosition = new ConfigValue(
                "my.name", "value", "rawValue", "dev", "mySource", 100, 2);
        assertFalse(cv1.equals(differentPosition));
    }
}
