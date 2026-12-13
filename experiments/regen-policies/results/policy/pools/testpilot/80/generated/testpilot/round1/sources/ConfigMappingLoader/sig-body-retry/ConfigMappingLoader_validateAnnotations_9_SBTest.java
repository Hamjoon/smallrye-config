package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_validateAnnotations_9_SBTest {

    @Test
    public void testValidateAnnotations() {
        // -------------------------------------------------
        // 1. Class (not an interface) annotated with @ConfigMapping
        //    → should throw mappingAnnotationNotSupportedInClass
        // -------------------------------------------------
        @ConfigMapping(prefix = "class.mapping")
        class ClassWithConfigMapping {
        }

        try {
            ConfigMappingLoader.validateAnnotations(ClassWithConfigMapping.class);
            fail("Expected an exception because @ConfigMapping is not allowed on a class");
        } catch (RuntimeException e) {
            // the message produced by ConfigMessages contains the offending class name
            assertTrue(e.getMessage().contains(ClassWithConfigMapping.class.getName()));
        }

        // -------------------------------------------------
        // 2. Interface annotated with @ConfigProperties
        //    → should throw propertiesAnnotationNotSupportedInInterface
        // -------------------------------------------------
        @ConfigProperties(prefix = "interface.props")
        interface InterfaceWithConfigProperties {
        }

        try {
            ConfigMappingLoader.validateAnnotations(InterfaceWithConfigProperties.class);
            fail("Expected an exception because @ConfigProperties is not allowed on an interface");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains(InterfaceWithConfigProperties.class.getName()));
        }

        // -------------------------------------------------
        // 3. Valid usages – should NOT throw any exception
        // -------------------------------------------------
        // a) Interface annotated with @ConfigMapping (allowed)
        @ConfigMapping(prefix = "valid.interface")
        interface ValidInterface {
        }

        // b) Plain class without any mapping annotation (allowed)
        class PlainClass {
        }

        // No exception expected for the valid cases
        ConfigMappingLoader.validateAnnotations(ValidInterface.class);
        ConfigMappingLoader.validateAnnotations(PlainClass.class);
    }
}
