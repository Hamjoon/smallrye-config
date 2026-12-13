package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_getPrefix_8_STest {

    // Interface annotated with @ConfigMapping – should yield the defined prefix
    @ConfigMapping(prefix = "my.prefix")
    static interface WithPrefix {}

    // Interface without @ConfigMapping – should yield an empty string (not null)
    static interface WithoutPrefix {}

    @Test
    public void testGetPrefix() {
        // Verify that the prefix defined by the annotation is returned
        String prefix = ConfigMappings.getPrefix(WithPrefix.class);
        assertEquals("my.prefix", prefix);

        // Verify that a class without the annotation returns an empty string
        String noPrefix = ConfigMappings.getPrefix(WithoutPrefix.class);
        assertEquals("", noPrefix);
    }
}
