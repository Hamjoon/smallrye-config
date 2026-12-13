package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingInterface#getClassName()}.
 */
public class ConfigMappingInterface_getClassName_3_STest {

    @Test
    public void testGetClassName() throws Exception {
        // Create a mock that will invoke the real implementation of getClassName()
        ConfigMappingInterface configMappingInterface = Mockito.mock(ConfigMappingInterface.class,
                Mockito.CALLS_REAL_METHODS);

        // The className field is private – set it via reflection
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expectedClassName = "com.example.DummyConfigImpl";
        classNameField.set(configMappingInterface, expectedClassName);

        // Call the method under test
        String actualClassName = configMappingInterface.getClassName();

        // Verify that the returned value matches the value we injected
        assertEquals(expectedClassName, actualClassName);
    }
}
