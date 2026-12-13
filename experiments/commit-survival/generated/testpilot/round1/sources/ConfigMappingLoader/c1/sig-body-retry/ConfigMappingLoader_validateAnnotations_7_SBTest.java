package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConfigMappingLoader#validateAnnotations(Class)}.
 *
 * <p>This test verifies that:
 * <ul>
 *   <li>A concrete class annotated with {@code @ConfigMapping} causes a validation exception.</li>
 *   <li>A class without any of the mapping‑related annotations passes validation without throwing.</li>
 * </ul>
 * The original test also referenced {@code @ConfigProperties}, which is not present in the
 * version of SmallRye Config used for this kata. The test has therefore been simplified
 * to cover the supported annotations only.</p>
 */
public class ConfigMappingLoader_validateAnnotations_7_SBTest {

    // A concrete class (not an interface) annotated with @ConfigMapping – should trigger an exception.
    @ConfigMapping(prefix = "test")
    static class AnnotatedClass {
    }

    // A normal class without any of the relevant annotations – should pass without exception.
    static class PlainClass {
    }

    @Test
    public void testValidateAnnotations() {
        // 1. Class annotated with @ConfigMapping should cause a mapping‑annotation‑not‑supported exception.
        RuntimeException ex1 = assertThrows(RuntimeException.class,
                () -> ConfigMappingLoader.validateAnnotations(AnnotatedClass.class));
        // Verify that the exception message mentions the offending class (optional but useful).
        assert ex1.getMessage().contains(AnnotatedClass.class.getName());

        // 2. A plain class without annotations must not throw any exception.
        try {
            ConfigMappingLoader.validateAnnotations(PlainClass.class);
        } catch (Exception e) {
            fail("No exception expected for a class without ConfigMapping/ConfigProperties annotations, but got: " + e);
        }
    }
}
