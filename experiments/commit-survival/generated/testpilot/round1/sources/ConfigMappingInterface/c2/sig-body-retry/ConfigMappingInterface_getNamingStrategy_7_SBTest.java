package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_7_SBTest {

    // Interface annotated with a custom naming strategy
    @ConfigMapping(namingStrategy = NamingStrategy.SNAKE_CASE)
    interface AnnotatedInterface {
    }

    // Interface without the ConfigMapping annotation
    interface UnannotatedInterface {
    }

    @Test
    public void testGetNamingStrategy() {
        // Instance for the annotated interface – should return the strategy defined in the annotation
        ConfigMappingInterface annotated = new ConfigMappingInterface(
                AnnotatedInterface.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);
        NamingStrategy annotatedStrategy = annotated.getNamingStrategy();
        assertEquals("Expected naming strategy from annotation",
                NamingStrategy.SNAKE_CASE, annotatedStrategy);

        // Instance for the un‑annotated interface – should fall back to the default KEBAB_CASE
        ConfigMappingInterface unannotated = new ConfigMappingInterface(
                UnannotatedInterface.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);
        NamingStrategy defaultStrategy = unannotated.getNamingStrategy();
        assertEquals("Expected default naming strategy when no annotation is present",
                NamingStrategy.KEBAB_CASE, defaultStrategy);
    }
}
