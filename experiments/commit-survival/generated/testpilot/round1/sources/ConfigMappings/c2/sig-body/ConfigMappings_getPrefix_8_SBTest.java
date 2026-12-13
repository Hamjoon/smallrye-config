package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_getPrefix_8_SBTest {

    @ConfigMapping(prefix = "my.prefix")
    interface WithPrefix {}

    interface WithoutPrefix {}

    @Test
    public void testGetPrefix() {
        // Class annotated with @ConfigMapping should return its prefix
        String prefix = ConfigMappings.getPrefix(WithPrefix.class);
        assertEquals("my.prefix", prefix);

        // Class without the annotation should return an empty string
        String empty = ConfigMappings.getPrefix(WithoutPrefix.class);
        assertEquals("", empty);
    }
}
