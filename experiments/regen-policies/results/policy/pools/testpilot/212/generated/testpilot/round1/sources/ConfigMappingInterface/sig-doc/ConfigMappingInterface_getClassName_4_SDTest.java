package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassName_4_SDTest {

    // A simple configuration mapping interface used for the test
    @ConfigMapping(prefix = "test")
    interface TestConfig {
    }

    // A concrete subclass that delegates to the protected constructor of ConfigMappingInterface
    static class TestConfigMapping extends ConfigMappingInterface {
        TestConfigMapping() {
            // Use any naming strategy – the default KEBAB_CASE works for the purpose of this test
            super(TestConfig.class, ConfigMapping.NamingStrategy.KEBAB_CASE);
        }
    }

    @Test
    public void testGetClassName() {
        // Arrange
        ConfigMappingInterface mapping = new TestConfigMapping();

        // Act
        String className = mapping.getClassName();

        // Assert – the class name must be composed of the interface name,
        // the hash code of that name and the suffix "Impl"
        String expectedInterfaceName = TestConfig.class.getName();
        int expectedHash = expectedInterfaceName.hashCode();
        String expectedClassName = expectedInterfaceName + expectedHash + "Impl";

        assertEquals("Generated class name does not match the expected format", expectedClassName, className);
        assertTrue("Class name should end with 'Impl'", className.endsWith("Impl"));
        assertTrue("Class name should contain the interface name", className.contains(expectedInterfaceName));
    }
}
