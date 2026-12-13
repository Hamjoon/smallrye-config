package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_getPrefix_8_STest {

    @ConfigMapping(prefix = "my.prefix")
    interface AnnotatedMapping {
        // no members needed for this test
    }

    interface NoAnnotation {
        // no members needed for this test
    }

    @Test
    public void testGetPrefix() {
        // Interface annotated with @ConfigMapping should return its prefix
        String annotatedPrefix = ConfigMappings.getPrefix(AnnotatedMapping.class);
        assertEquals("my.prefix", annotatedPrefix);

        // Interface without @ConfigMapping should return an empty string
        String noPrefix = ConfigMappings.getPrefix(NoAnnotation.class);
        assertEquals("", noPrefix);
    }
}
