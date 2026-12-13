package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingClass#getClassName()}.
 */
public class ConfigMappingClass_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Create an instance of ConfigMappingClass via reflection (it has no public constructor)
        Constructor<ConfigMappingClass> ctor = ConfigMappingClass.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingClass mapping = ctor.newInstance();

        // Inject a known value into the private 'interfaceName' field
        Field nameField = ConfigMappingClass.class.getDeclaredField("interfaceName");
        nameField.setAccessible(true);
        String expectedName = "com.example.MyConfig";
        nameField.set(mapping, expectedName);

        // Verify that getClassName() returns the injected value
        assertEquals("The class name should match the injected interface name", expectedName, mapping.getClassName());
    }
}
