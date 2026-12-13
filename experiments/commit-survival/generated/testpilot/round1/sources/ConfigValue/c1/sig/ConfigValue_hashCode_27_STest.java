package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_hashCode_27_STest {

    @Test
    public void testHashCode() {
        // two ConfigValue instances with identical state
        ConfigValue cv1 = new ConfigValue("my.prop", "value", "raw", "source", 100);
        ConfigValue cv2 = new ConfigValue("my.prop", "value", "raw", "source", 100);

        // hashCode must be consistent
        int hash1First = cv1.hashCode();
        int hash1Second = cv1.hashCode();
        assertEquals("hashCode should be consistent across invocations", hash1First, hash1Second);

        // equal objects must have equal hash codes
        assertEquals("Identical ConfigValue instances must have the same hashCode", cv1.hashCode(), cv2.hashCode());

        // a different ConfigValue should (very likely) produce a different hash code
        ConfigValue cvDifferent = new ConfigValue("my.prop", "different", "raw", "source", 100);
        assertNotEquals("Different ConfigValue should have a different hashCode", cv1.hashCode(), cvDifferent.hashCode());
    }
}
