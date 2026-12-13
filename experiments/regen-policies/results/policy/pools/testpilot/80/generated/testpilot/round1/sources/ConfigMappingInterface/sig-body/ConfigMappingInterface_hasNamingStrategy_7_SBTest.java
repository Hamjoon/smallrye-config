package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_hasNamingStrategy_7_SBTest {

    @ConfigMapping(prefix = "test")
    interface WithMapping {}

    interface WithoutMapping {}

    @Test
    public void testHasNamingStrategy() {
        // Interface annotated with @ConfigMapping should report true
        ConfigMappingInterface withMapping = new ConfigMappingInterface(WithMapping.class);
        assertTrue("Expected hasNamingStrategy() to be true for annotated interface", withMapping.hasNamingStrategy());

        // Interface without @ConfigMapping should report false
        ConfigMappingInterface withoutMapping = new ConfigMappingInterface(WithoutMapping.class);
        assertFalse("Expected hasNamingStrategy() to be false for non‑annotated interface", withoutMapping.hasNamingStrategy());
    }
}
