package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_STest {

    @Test
    public void testGetSourceName() {
        // ConfigValue with an explicit source name
        ConfigValue withSource = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("mySource", withSource.getSourceName());

        // ConfigValue without a source name (should be null)
        ConfigValue withoutSource = ConfigValue.builder()
                .withName("other.prop")
                .withValue("456")
                .withConfigSourceOrdinal(200)
                .build();

        assertNull(withoutSource.getSourceName());
    }
}
