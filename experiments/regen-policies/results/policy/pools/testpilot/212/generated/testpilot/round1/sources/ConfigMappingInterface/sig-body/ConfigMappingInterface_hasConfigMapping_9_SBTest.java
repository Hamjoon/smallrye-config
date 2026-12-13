package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link ConfigMappingInterface#hasConfigMapping()}.
 */
public class ConfigMappingInterface_hasConfigMapping_9_SBTest {

    // An interface annotated with @ConfigMapping – should cause hasConfigMapping() to return true.
    @ConfigMapping(prefix = "annotated")
    interface AnnotatedInterface {
    }

    // An interface without the annotation – should cause hasConfigMapping() to return false.
    interface NonAnnotatedInterface {
    }

    @Test
    public void testHasConfigMapping() throws Exception {
        // Obtain the (non‑public) constructor of ConfigMappingInterface.
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, NamingStrategy.class, ConfigMapping.class);
        ctor.setAccessible(true);

        // Instance for the annotated interface.
        ConfigMappingInterface annotated = ctor.newInstance(AnnotatedInterface.class, null, null);
        // Instance for the non‑annotated interface.
        ConfigMappingInterface nonAnnotated = ctor.newInstance(NonAnnotatedInterface.class, null, null);

        // Verify the behaviour.
        assertTrue("Annotated interface should report having a ConfigMapping", annotated.hasConfigMapping());
        assertFalse("Non‑annotated interface should report not having a ConfigMapping", nonAnnotated.hasConfigMapping());
    }
}
