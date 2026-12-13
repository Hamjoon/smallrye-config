package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#hasConfigMapping()}.
 *
 * The original test tried to invoke a non‑existent three‑argument constructor.
 * This version discovers the actual constructor (either the historic three‑argument
 * one or the current two‑argument variant) and uses it, keeping the original
 * intent of the test intact.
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
        // Try to obtain the historic three‑argument constructor first.
        Constructor<ConfigMappingInterface> ctor;
        try {
            ctor = ConfigMappingInterface.class
                    .getDeclaredConstructor(Class.class, NamingStrategy.class, ConfigMapping.class);
        } catch (NoSuchMethodException e) {
            // Fall back to the current two‑argument constructor (Class, ConfigMapping).
            ctor = ConfigMappingInterface.class
                    .getDeclaredConstructor(Class.class, ConfigMapping.class);
        }
        ctor.setAccessible(true);

        ConfigMappingInterface annotated;
        ConfigMappingInterface nonAnnotated;

        // Instantiate according to the discovered constructor signature.
        if (ctor.getParameterCount() == 3) {
            annotated = ctor.newInstance(AnnotatedInterface.class, null, null);
            nonAnnotated = ctor.newInstance(NonAnnotatedInterface.class, null, null);
        } else if (ctor.getParameterCount() == 2) {
            annotated = ctor.newInstance(AnnotatedInterface.class, null);
            nonAnnotated = ctor.newInstance(NonAnnotatedInterface.class, null);
        } else {
            fail("Unexpected constructor signature for ConfigMappingInterface");
            return; // never reached
        }

        // Verify the behaviour.
        assertTrue("Annotated interface should report having a ConfigMapping",
                annotated.hasConfigMapping());
        assertFalse("Non‑annotated interface should report not having a ConfigMapping",
                nonAnnotated.hasConfigMapping());
    }
}
