package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_hashCode_27_SBTest {

    @Test
    public void testHashCode() {
        // two identical ConfigValue instances should have the same hash code
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        assertEquals("Hash codes of equal ConfigValue objects must match", cv1.hashCode(), cv2.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstHash = cv1.hashCode();
        int secondHash = cv1.hashCode();
        assertEquals("hashCode should be consistent", firstHash, secondHash);

        // a ConfigValue that differs in at least one field should (very likely) have a different hash code
        ConfigValue cv3 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("different") // different value
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        assertNotEquals("Different ConfigValue objects should have different hash codes", cv1.hashCode(), cv3.hashCode());
    }
}
