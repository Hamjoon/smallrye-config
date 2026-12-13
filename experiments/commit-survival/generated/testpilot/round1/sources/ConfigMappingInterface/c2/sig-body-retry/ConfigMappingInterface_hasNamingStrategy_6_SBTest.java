package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.Property;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_hasNamingStrategy_6_SBTest {

    // Interface annotated with @ConfigMapping – should cause hasNamingStrategy() to return true
    @ConfigMapping(prefix = "test")
    interface WithConfigMapping {}

    // Interface without @ConfigMapping – should cause hasNamingStrategy() to return false
    interface WithoutConfigMapping {}

    @Test
    public void testHasNamingStrategy() {
        // Instance built from a class that carries @ConfigMapping
        ConfigMappingInterface withMapping = new ConfigMappingInterface(
                WithConfigMapping.class,
                new ConfigMappingInterface[0],
                new Property[0]);
        assertTrue("Expected hasNamingStrategy() to be true when @ConfigMapping is present",
                withMapping.hasNamingStrategy());

        // Instance built from a class that does NOT carry @ConfigMapping
        ConfigMappingInterface withoutMapping = new ConfigMappingInterface(
                WithoutConfigMapping.class,
                new ConfigMappingInterface[0],
                new Property[0]);
        assertFalse("Expected hasNamingStrategy() to be false when @ConfigMapping is absent",
                withoutMapping.hasNamingStrategy());
    }
}
