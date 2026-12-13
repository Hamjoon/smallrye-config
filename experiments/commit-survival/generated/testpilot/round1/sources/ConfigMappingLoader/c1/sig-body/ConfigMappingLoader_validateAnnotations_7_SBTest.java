package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConfigMappingLoader#validateAnnotations(Class)}.
 */
public class ConfigMappingLoader_validateAnnotations_7_SBTest {

    // A concrete class (not an interface) annotated with @ConfigMapping – should trigger an exception.
    @ConfigMapping(prefix = "test")
    static class AnnotatedClass {
    }

    // An interface annotated with @ConfigProperties – should trigger an exception.
    @ConfigProperties(prefix = "test")
    interface AnnotatedInterface {
    }

    // A normal class without any of the relevant annotations – should pass without exception.
    static class PlainClass {
    }

    @Test
    public void testValidateAnnotations() {
        // 1. Class annotated with @ConfigMapping should cause a mapping‑annotation‑not‑supported exception.
        RuntimeException ex1 = assertThrows(RuntimeException.class,
                () -> ConfigMappingLoader.validateAnnotations(AnnotatedClass.class));
        // Verify that the exception originates from ConfigMessages (optional but useful).
        assert ex1.getMessage().contains(AnnotatedClass.class.getName());

        // 2. Interface annotated with @ConfigProperties should cause a properties‑annotation‑not‑supported exception.
        RuntimeException ex2 = assertThrows(RuntimeException.class,
                () -> ConfigMappingLoader.validateAnnotations(AnnotatedInterface.class));
        assert ex2.getMessage().contains(AnnotatedInterface.class.getName());

        // 3. A plain class without annotations must not throw any exception.
        try {
            ConfigMappingLoader.validateAnnotations(PlainClass.class);
        } catch (Exception e) {
            fail("No exception expected for a class without ConfigMapping/ConfigProperties annotations, but got: " + e);
        }
    }
}
