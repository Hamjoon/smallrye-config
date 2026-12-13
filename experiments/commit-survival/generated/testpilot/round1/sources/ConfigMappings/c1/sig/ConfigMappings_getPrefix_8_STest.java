package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_getPrefix_8_STest {

    // Interface annotated with @ConfigMapping – should yield the defined prefix
    @ConfigMapping(prefix = "my.prefix")
    static interface WithPrefix {}

    // Interface without @ConfigMapping – should yield null
    static interface WithoutPrefix {}

    @Test
    public void testGetPrefix() {
        // Verify that the prefix defined by the annotation is returned
        String prefix = ConfigMappings.getPrefix(WithPrefix.class);
        assertEquals("my.prefix", prefix);

        // Verify that a class without the annotation returns null
        String noPrefix = ConfigMappings.getPrefix(WithoutPrefix.class);
        assertNull(noPrefix);
    }
}
