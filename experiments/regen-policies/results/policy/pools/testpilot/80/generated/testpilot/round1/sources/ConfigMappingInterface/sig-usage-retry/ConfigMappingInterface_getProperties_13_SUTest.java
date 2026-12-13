package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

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

        // Call the static method under test – we ask it to process the whole array.
        // The `end` parameter of getProperties is exclusive, therefore we pass methods.length.
        Property[] properties = ConfigMappingInterface.getProperties(methods, 0, methods.length);

        // Verify that a Property instance is created for each method
        assertEquals("There should be a Property for each method", methods.length, properties.length);

        // Collect the property names (the 'name' field is private)
        Set<String> propertyNames = new HashSet<>();
        for (Property p : properties) {
            propertyNames.add((String) getPrivateField(p, "name"));
        }

        // With VERBATIM naming strategy the property name must be exactly the method name
        Set<String> expectedNames = new HashSet<>();
        expectedNames.add("someProperty");
        expectedNames.add("anotherProperty");

        assertEquals("Property names must match the method names", expectedNames, propertyNames);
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
