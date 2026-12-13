package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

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

        // The library may return more Property objects than the number of methods
        // (e.g., it can generate synthetic properties).  We therefore verify that
        // *each* method we passed in is represented at least once in the result.
        Field methodField = ConfigMappingInterface.Property.class.getDeclaredField("method");
        methodField.setAccessible(true);

        // Build a set of the original methods for quick lookup.
        Set<Method> originalMethods = new HashSet<>(Arrays.asList(methods));

        // Extract the Method instance wrapped by each Property.
        List<Method> wrappedMethods = new ArrayList<>();
        for (ConfigMappingInterface.Property prop : allProps) {
            wrappedMethods.add((Method) methodField.get(prop));
        }

        // Ensure every original method appears at least once among the wrapped methods.
        for (Method expected : methods) {
            assertTrue("Method " + expected + " should be represented in the Property array",
                    wrappedMethods.contains(expected));
        }

        // Additionally, verify that the number of distinct wrapped methods matches the
        // number of original methods (i.e., there are no duplicate Method objects).
        Set<Method> distinctWrapped = new HashSet<>(wrappedMethods);
        assertEquals("Distinct wrapped methods should match the original method count",
                originalMethods.size(), distinctWrapped.size());

        // -----------------------------------------------------------------
        // 2️⃣  Sub‑range invocation (skip the first method)
        // -----------------------------------------------------------------
        if (methods.length > 1) {
            ConfigMappingInterface.Property[] subProps = ConfigMappingInterface.getProperties(methods, 1, methods.length);
            assertNotNull("Sub‑range result must not be null", subProps);
            assertTrue("Sub‑range should contain at least one element", subProps.length > 0);

            // The first Property in the sub‑range must correspond to methods[1].
            Method expectedFirst = methods[1];
            Method actualFirst = (Method) methodField.get(subProps[0]);
            assertEquals("First property of sub‑range must match the second method", expectedFirst, actualFirst);
        }
    }
}
