package io.smallrye.config;

import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_7_SBTest {

    // Interface annotated with a custom naming strategy
    @ConfigMapping(namingStrategy = ConfigMapping.NamingStrategy.SNAKE_CASE)
    interface AnnotatedConfig {}

    // Interface without any ConfigMapping annotation
    interface UnannotatedConfig {}

    @Test
    public void testGetNamingStrategy() {
        // When the interface is annotated, the naming strategy should be taken from the annotation
        ConfigMappingInterface annotated = new ConfigMappingInterface(
                AnnotatedConfig.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);
        assertEquals(NamingStrategy.SNAKE_CASE, annotated.getNamingStrategy());

        // When the interface is not annotated, the default naming strategy (KEBAB_CASE) should be used
        ConfigMappingInterface unannotated = new ConfigMappingInterface(
                UnannotatedConfig.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);
        assertEquals(NamingStrategy.KEBAB_CASE, unannotated.getNamingStrategy());
    }
}
