package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_getPrefix_5_SBTest {

    @Test
    public void testGetPrefix() {
        // Class annotated with @ConfigMapping should return its prefix
        String annotatedPrefix = ConfigMappings.getPrefix(AnnotatedClass.class);
        assertEquals("test.prefix", annotatedPrefix);

        // Class without @ConfigMapping should return an empty string
        String nonAnnotatedPrefix = ConfigMappings.getPrefix(NonAnnotatedClass.class);
        assertEquals("", nonAnnotatedPrefix);
    }

    @ConfigMapping(prefix = "test.prefix")
    static class AnnotatedClass {
        // empty – only the annotation matters for this test
    }

    static class NonAnnotatedClass {
        // empty – no @ConfigMapping annotation
    }
}
