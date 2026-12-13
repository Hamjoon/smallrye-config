package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassName_4_SDTest {

    // A simple configuration mapping interface used for the test
    @ConfigMapping(prefix = "test")
    interface TestConfig {
    }

    @Test
    public void testGetClassName() {
        // --------------------------------------------------------------
        // Create an instance of ConfigMappingInterface via reflection.
        // The constructor signature (as of the current SmallRye Config
        // version) is:
        //   ConfigMappingInterface(Class<?> iface,
        //                          ConfigMappingInterface[] parentInterfaces,
        //                          ConfigMappingInterface.Property[] properties)
        // --------------------------------------------------------------
        ConfigMappingInterface mapping;
        try {
            Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                    .getDeclaredConstructor(Class.class,
                                            ConfigMappingInterface[].class,
                                            ConfigMappingInterface.Property[].class);
            ctor.setAccessible(true);
            mapping = ctor.newInstance(TestConfig.class,
                                       new ConfigMappingInterface[0],
                                       new ConfigMappingInterface.Property[0]);
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate ConfigMappingInterface", e);
        }

        // Act
        String className = mapping.getClassName();

        // Assert – the class name must be composed of the interface name,
        // the hash code of that name and the suffix "Impl"
        String expectedInterfaceName = TestConfig.class.getName();
        int expectedHash = expectedInterfaceName.hashCode();
        String expectedClassName = expectedInterfaceName + expectedHash + "Impl";

        assertEquals("Generated class name does not match the expected format",
                     expectedClassName, className);
        assertTrue("Class name should end with 'Impl'", className.endsWith("Impl"));
        assertTrue("Class name should contain the interface name", className.contains(expectedInterfaceName));
    }
}
