package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Build two ConfigValue instances with identical state
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("sourceA")
                .withConfigSourceOrdinal(100)
                .withExpression(false)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("sourceA")
                .withConfigSourceOrdinal(100)
                .withExpression(false)
                .build();

        // Consistency: repeated calls return the same value
        int firstHash = cv1.hashCode();
        assertEquals(firstHash, cv1.hashCode());

        // Equality of hash codes for equal objects
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // Change a significant field (source name) and verify hash code differs
        ConfigValue cv3 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("sourceB") // different source name
                .withConfigSourceOrdinal(100)
                .withExpression(false)
                .build();

        assertNotEquals(cv1.hashCode(), cv3.hashCode());
    }
}
