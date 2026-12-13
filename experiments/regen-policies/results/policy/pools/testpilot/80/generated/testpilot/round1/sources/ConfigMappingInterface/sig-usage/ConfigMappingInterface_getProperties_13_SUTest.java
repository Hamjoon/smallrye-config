package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_SUTest {

    // A simple config‑mapping interface used only for the test.
    @ConfigMapping(prefix = "test", namingStrategy = ConfigMapping.NamingStrategy.VERBATIM)
    interface TestConfig {
        String someProperty();

        String anotherProperty();
    }

    @Test
    public void testGetProperties() throws Exception {
        // Obtain the declared methods of the test interface
        Method[] methods = TestConfig.class.getDeclaredMethods();

        // Call the static method under test – we ask it to process the whole array
        Property[] properties = ConfigMappingInterface.getProperties(methods, 0, methods.length - 1);

        // Verify that a Property instance is created for each method
        assertEquals("There should be a Property for each method", methods.length, properties.length);

        // Helper to read the private 'name' field of Property
        String name0 = (String) getPrivateField(properties[0], "name");
        String name1 = (String) getPrivateField(properties[1], "name");

        // With VERBATIM naming strategy the property name must be exactly the method name
        assertEquals("someProperty", name0);
        assertEquals("anotherProperty", name1);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
