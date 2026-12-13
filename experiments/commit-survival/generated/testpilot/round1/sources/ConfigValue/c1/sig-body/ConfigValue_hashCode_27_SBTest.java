package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_hashCode_27_SBTest {

    @Test
    public void testHashCode() {
        // Build two identical ConfigValue instances
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        // The hash codes of equal objects must be equal
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // Consistency: multiple invocations must return the same value
        int firstHash = cv1.hashCode();
        assertEquals(firstHash, cv1.hashCode());
        assertEquals(firstHash, cv1.hashCode());

        // Build a different ConfigValue (different value field)
        ConfigValue cv3 = ConfigValue.builder()
                .withName("my.name")
                .withValue("differentValue")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        // The hash code should differ when any field differs
        assertNotEquals(cv1.hashCode(), cv3.hashCode());
    }
}
