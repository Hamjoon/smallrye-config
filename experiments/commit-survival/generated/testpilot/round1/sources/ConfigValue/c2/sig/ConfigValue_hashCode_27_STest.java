package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_hashCode_27_STest {

    @Test
    public void testHashCode() {
        // two identical ConfigValue instances
        ConfigValue cv1 = new ConfigValue(
                "my.prop",          // name
                "value1",           // value
                "rawValue1",        // rawValue
                "sourceA",          // sourceName
                100,                // sourceOrdinal
                "dev"               // profile
        );

        ConfigValue cv2 = new ConfigValue(
                "my.prop",
                "value1",
                "rawValue1",
                "sourceA",
                100,
                "dev"
        );

        // a different ConfigValue instance (different name)
        ConfigValue cv3 = new ConfigValue(
                "other.prop",
                "value1",
                "rawValue1",
                "sourceA",
                100,
                "dev"
        );

        // hashCode must be consistent
        int h1 = cv1.hashCode();
        assertEquals(h1, cv1.hashCode());

        // equal objects must have the same hashCode
        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // objects that are not equal should (very likely) have different hashCodes
        assertNotEquals(cv1, cv3);
        assertNotEquals(cv1.hashCode(), cv3.hashCode());
    }
}
