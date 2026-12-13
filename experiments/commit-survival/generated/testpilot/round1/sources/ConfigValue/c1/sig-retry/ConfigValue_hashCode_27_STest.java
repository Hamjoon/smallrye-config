package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_hashCode_27_STest {

    private ConfigValue create(String name, String value, String raw, String source, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(raw)
                .withSourceName(source)
                .withSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testHashCode() {
        // two ConfigValue instances with identical state
        ConfigValue cv1 = create("my.prop", "value", "raw", "source", 100);
        ConfigValue cv2 = create("my.prop", "value", "raw", "source", 100);

        // hashCode must be consistent
        int hash1First = cv1.hashCode();
        int hash1Second = cv1.hashCode();
        assertEquals("hashCode should be consistent across invocations", hash1First, hash1Second);

        // equal objects must have equal hash codes
        assertEquals("Identical ConfigValue instances must have the same hashCode", cv1.hashCode(), cv2.hashCode());

        // a different ConfigValue should (very likely) produce a different hash code
        ConfigValue cvDifferent = create("my.prop", "different", "raw", "source", 100);
        assertNotEquals("Different ConfigValue should have a different hashCode", cv1.hashCode(), cvDifferent.hashCode());
    }
}
