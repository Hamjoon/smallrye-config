package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_STest {

    // A minimal ConfigMapping interface used only for reflection in the test
    interface TestConfig extends ConfigMapping {
        String getFoo();

        int getBar();
    }

    @Test
    public void testGetProperties() throws Exception {
        // Obtain the declared methods of the test interface and sort them for deterministic order
        Method[] methods = TestConfig.class.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing(Method::getName));

        // Call the static method under test.
        // The `end` parameter of getProperties is exclusive, so we pass methods.length.
        Property[] properties = ConfigMappingInterface.getProperties(methods, 0, methods.length);

        // Basic sanity checks
        assertNotNull("Returned properties array must not be null", properties);
        assertEquals("Number of properties must match number of methods supplied",
                methods.length, properties.length);

        // Access the private fields of Property via reflection (the API does not expose getters)
        Field methodField = Property.class.getDeclaredField("method");
        methodField.setAccessible(true);
        Field nameField = Property.class.getDeclaredField("name");
        nameField.setAccessible(true);

        // Verify each Property corresponds to the original Method and that a name was derived
        for (int i = 0; i < methods.length; i++) {
            Property prop = properties[i];

            Method reflectedMethod = (Method) methodField.get(prop);
            assertEquals("Property method should match the original method", methods[i], reflectedMethod);

            String propName = (String) nameField.get(prop);
            assertNotNull("Property name must not be null", propName);
            assertFalse("Property name must not be empty", propName.isEmpty());

            // Expected name: strip leading "get"/"is" and lower‑case the remainder (default naming strategy)
            String expected = methods[i].getName()
                    .replaceAll("^(get|is)", "")
                    .toLowerCase();
            assertEquals("Derived property name should follow the default naming strategy",
                    expected, propName);
        }
    }
}
