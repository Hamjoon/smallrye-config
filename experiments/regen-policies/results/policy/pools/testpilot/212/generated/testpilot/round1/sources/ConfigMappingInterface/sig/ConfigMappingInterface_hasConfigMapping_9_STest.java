package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_hasConfigMapping_9_STest {

    // A class that implements the interface and is annotated with @ConfigMapping
    @ConfigMapping(prefix = "annotated")
    static class AnnotatedImpl implements ConfigMappingInterface {
        // No additional implementation needed – inherits the default hasConfigMapping()
    }

    // A class that implements the interface but is NOT annotated with @ConfigMapping
    static class NonAnnotatedImpl implements ConfigMappingInterface {
        // No additional implementation needed – inherits the default hasConfigMapping()
    }

    @Test
    public void testHasConfigMapping() {
        // Instance that should report having a ConfigMapping annotation
        ConfigMappingInterface annotated = new AnnotatedImpl();
        assertTrue("Annotated implementation should return true for hasConfigMapping()", 
                   annotated.hasConfigMapping());

        // Instance that should report NOT having a ConfigMapping annotation
        ConfigMappingInterface nonAnnotated = new NonAnnotatedImpl();
        assertFalse("Non‑annotated implementation should return false for hasConfigMapping()", 
                    nonAnnotated.hasConfigMapping());
    }
}
