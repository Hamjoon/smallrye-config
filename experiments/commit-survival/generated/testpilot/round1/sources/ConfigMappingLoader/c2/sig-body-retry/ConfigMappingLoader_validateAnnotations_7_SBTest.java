package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.junit.Assert.*;

public class ConfigMappingLoader_validateAnnotations_7_SBTest {

    // Class (not interface) annotated with @ConfigMapping – should trigger an exception
    @ConfigMapping(prefix = "test")
    static class AnnotatedClass {
    }

    // Interface annotated with @ConfigProperties – should trigger an exception
    @ConfigProperties(prefix = "test")
    interface AnnotatedInterface {
    }

    // Plain class without any config annotation – should pass validation
    static class PlainClass {
    }

    // Plain interface without any config annotation – should pass validation
    interface PlainInterface {
    }

    @Test
    public void testValidateAnnotations() {
        // 1. Class annotated with @ConfigMapping → expect exception
        try {
            ConfigMappingLoader.validateAnnotations(AnnotatedClass.class);
            fail("Expected an exception for @ConfigMapping on a class");
        } catch (RuntimeException e) {
            // Verify that the exception comes from ConfigMessages
            assertEquals(
                ConfigMessages.msg.mappingAnnotationNotSupportedInClass(AnnotatedClass.class).getMessage(),
                e.getMessage()
            );
        }

        // 2. Interface annotated with @ConfigProperties → expect exception
        try {
            ConfigMappingLoader.validateAnnotations(AnnotatedInterface.class);
            fail("Expected an exception for @ConfigProperties on an interface");
        } catch (RuntimeException e) {
            // Verify that the exception comes from ConfigMessages
            assertEquals(
                ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface(AnnotatedInterface.class).getMessage(),
                e.getMessage()
            );
        }

        // 3. Plain class (no annotation) → should not throw
        ConfigMappingLoader.validateAnnotations(PlainClass.class);

        // 4. Plain interface (no annotation) → should not throw
        ConfigMappingLoader.validateAnnotations(PlainInterface.class);
    }
}

/**
 * Stub of the {@code @ConfigProperties} annotation.
 * <p>
 * The real {@code ConfigProperties} annotation is not present in the test class‑path,
 * so we provide a minimal runtime‑retained definition that matches the expected
 * signature. This allows the {@link ConfigMappingLoader#validateAnnotations(Class)}
 * method to detect the annotation and exercise the intended validation logic.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface ConfigProperties {
    /**
     * The configuration prefix.
     */
    String prefix() default "";
}
