package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getClassName()}.
 */
public class ConfigMappingInterface_getClassName_4_SBDTest {

    @Test
    public void testGetClassName() throws Exception {
        // ------------------------------------------------------------
        // A dummy configuration mapping interface used only for the test
        // ------------------------------------------------------------
        @ConfigMapping(prefix = "dummy")
        interface DummyConfig {
        }

        // ------------------------------------------------------------
        // Load the ConfigMappingInterface class and its inner NamingStrategy enum
        // ------------------------------------------------------------
        Class<?> cmiClass = Class.forName("io.smallrye.config.ConfigMappingInterface");
        Class<?> namingStrategyEnum = Class.forName("io.smallrye.config.ConfigMappingInterface$NamingStrategy");

        // ------------------------------------------------------------
        // Find a constructor that takes (Class<?>, NamingStrategy)
        // ------------------------------------------------------------
        java.lang.reflect.Constructor<?> ctor = null;
        for (java.lang.reflect.Constructor<?> c : cmiClass.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            if (pt.length == 2 && Class.class.isAssignableFrom(pt[0]) && pt[1].equals(namingStrategyEnum)) {
                ctor = c;
                break;
            }
        }
        // If the exact signature is not found, fall back to any 2‑arg constructor whose
        // first argument is a Class and whose second argument is an enum (covers older versions).
        if (ctor == null) {
            for (java.lang.reflect.Constructor<?> c : cmiClass.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 2 && Class.class.isAssignableFrom(pt[0]) && pt[1].isEnum()) {
                    ctor = c;
                    namingStrategyEnum = pt[1]; // remember the actual enum type
                    break;
                }
            }
        }

        assertNotNull("Unable to locate a suitable ConfigMappingInterface constructor", ctor);
        ctor.setAccessible(true);

        // ------------------------------------------------------------
        // Resolve a suitable NamingStrategy enum constant (any will do)
        // ------------------------------------------------------------
        Object namingStrategy = namingStrategyEnum.getEnumConstants()[0];
        assertNotNull("NamingStrategy enum constants are empty", namingStrategy);

        // ------------------------------------------------------------
        // Create the ConfigMappingInterface instance for DummyConfig
        // ------------------------------------------------------------
        Object cmiInstance = ctor.newInstance(DummyConfig.class, namingStrategy);

        // ------------------------------------------------------------
        // Invoke getClassName() and verify its contract
        // ------------------------------------------------------------
        java.lang.reflect.Method getClassName = cmiClass.getMethod("getClassName");
        String className = (String) getClassName.invoke(cmiInstance);

        assertNotNull("Class name must not be null", className);
        // The generated name must start with the fully‑qualified interface name
        assertThat(className, Matchers.startsWith(DummyConfig.class.getName()));
        // and must end with the suffix "Impl"
        assertThat(className, Matchers.endsWith("Impl"));
    }
}
