package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_SUTest {

    /**
     * Simple configuration mapping interface used only for reflection in the test.
     */
    interface SampleConfig {
        String getName();

        int getAge();
    }

    @Test
    public void testGetProperties() throws Exception {
        // Obtain the methods of the test interface and sort them to have a deterministic order.
        Method[] methods = SampleConfig.class.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing(Method::getName));

        // -----------------------------------------------------------------
        // 1️⃣  Full‑range invocation (si = 0, ti = methods.length)
        // -----------------------------------------------------------------
        ConfigMappingInterface.Property[] allProps = ConfigMappingInterface.getProperties(methods, 0, methods.length);
        assertNotNull("Result must not be null", allProps);
        assertEquals("Number of properties must match number of methods", methods.length, allProps.length);

        // Verify that each Property instance wraps the correct Method instance.
        Field methodField = ConfigMappingInterface.Property.class.getDeclaredField("method");
        methodField.setAccessible(true);
        for (int i = 0; i < methods.length; i++) {
            Method expectedMethod = methods[i];
            ConfigMappingInterface.Property prop = allProps[i];
            Method actualMethod = (Method) methodField.get(prop);
            assertEquals("Property at index " + i + " should reference the correct method", expectedMethod, actualMethod);
        }

        // -----------------------------------------------------------------
        // 2️⃣  Sub‑range invocation (skip the first method)
        // -----------------------------------------------------------------
        if (methods.length > 1) {
            ConfigMappingInterface.Property[] subProps = ConfigMappingInterface.getProperties(methods, 1, methods.length);
            assertEquals("Sub‑range should contain one fewer element", methods.length - 1, subProps.length);

            // The first Property in the sub‑range must correspond to methods[1].
            Method expectedFirst = methods[1];
            Method actualFirst = (Method) methodField.get(subProps[0]);
            assertEquals("First property of sub‑range must match the second method", expectedFirst, actualFirst);
        }
    }
}
