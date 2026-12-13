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
        // Obtain the ConfigMappingInterface class via reflection.
        // The constructor is package‑private, so we need to make it
        // accessible.  The exact signature may vary between versions,
        // but it always takes the interface type and a naming strategy.
        // ------------------------------------------------------------
        Class<?> cmiClass = Class.forName("io.smallrye.config.ConfigMappingInterface");

        java.lang.reflect.Constructor<?> ctor = null;
        for (java.lang.reflect.Constructor<?> c : cmiClass.getDeclaredConstructors()) {
            if (c.getParameterCount() == 2) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable ConfigMappingInterface constructor", ctor);
        ctor.setAccessible(true);

        // ------------------------------------------------------------
        // Resolve a suitable NamingStrategy value (any enum constant will do)
        // ------------------------------------------------------------
        Object namingStrategy = null;
        Class<?>[] paramTypes = ctor.getParameterTypes();
        if (paramTypes[1].isEnum()) {
            namingStrategy = paramTypes[1].getEnumConstants()[0];
        }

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
