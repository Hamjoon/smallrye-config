package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_SBUTest {

    // -------------------------------------------------------------------------
    // Helper interfaces used for the test
    // -------------------------------------------------------------------------

    // Valid configuration interface – only public abstract, no‑arg, non‑void methods
    interface ValidConfig {
        String getName();

        int getCount();

        // default methods are not abstract and must be ignored
        default void ignoredDefault() {
        }

        // static methods are also ignored
        static String ignoredStatic() {
            return "";
        }
    }

    // Interface containing a void‑return method – should trigger an exception
    interface VoidReturnConfig {
        void badMethod();
    }

    // Interface containing a method with parameters – should trigger an exception
    interface ParamConfig {
        String withParam(String p);
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------

    @Test
    public void testGetProperties() throws Exception {
        // -------------------------------------------------
        // 1. Normal case – only valid methods are returned
        // -------------------------------------------------
        Method[] validMethods = ValidConfig.class.getDeclaredMethods();
        // The order returned by reflection is not guaranteed, so we sort by name for deterministic assertions
        Arrays.sort(validMethods, (m1, m2) -> m1.getName().compareTo(m2.getName()));

        Property[] props = ConfigMappingInterface.getProperties(validMethods, 0, 0);
        // We expect exactly two properties (getName, getCount)
        assertEquals("Expected two properties for ValidConfig", 2, props.length);

        // Verify that the properties correspond to the two abstract methods
        String propNames = Arrays.stream(props)
                .map(p -> {
                    try {
                        // Property exposes the underlying method via getMethod()
                        Method m = (Method) p.getClass().getMethod("getMethod").invoke(p);
                        return m.getName();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .sorted()
                .collect(Collectors.joining(","));
        assertEquals("getCount,getName", propNames);

        // -------------------------------------------------
        // 2. Void return type – should throw IllegalArgumentException
        // -------------------------------------------------
        Method[] voidMethods = VoidReturnConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(voidMethods, 0, 0);
            fail("Expected IllegalArgumentException for void return type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Void config methods are not allowed"));
        }

        // -------------------------------------------------
        // 3. Method with parameters – should throw IllegalArgumentException
        // -------------------------------------------------
        Method[] paramMethods = ParamConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(paramMethods, 0, 0);
            fail("Expected IllegalArgumentException for method with parameters");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Configuration methods cannot accept parameters"));
        }
    }
}
