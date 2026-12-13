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
                .withRawValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Verify that equals reports true for identical objects
        assertEquals("ConfigValue instances with same data should be equal", cv1, cv2);

        // Verify that hashCode is consistent (multiple invocations give same result)
        int hash1First = cv1.hashCode();
        int hash1Second = cv1.hashCode();
        assertEquals("hashCode must be deterministic", hash1First, hash1Second);

        // Verify that equal objects have identical hash codes
        assertEquals("Equal ConfigValue instances must have same hashCode", cv1.hashCode(), cv2.hashCode());

        // Build a different ConfigValue and ensure hash codes differ (high probability)
        ConfigValue cvDifferent = ConfigValue.builder()
                .withName("other.prop")
                .withValue("456")
                .withRawValue("456")
                .withSourceName("otherSource")
                .withSourceOrdinal(200)
                .build();

        // Not equal
        assertNotEquals("ConfigValue instances with different data should not be equal", cv1, cvDifferent);
        // Hash codes should differ (while not guaranteed by contract, the implementation uses all fields)
        assertNotEquals("Different ConfigValue instances should have different hashCode", cv1.hashCode(),
                cvDifferent.hashCode());
    }
}
