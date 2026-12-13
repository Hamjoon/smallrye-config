package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the static {@code getProperties(Method[], int, int)} method of {@link ConfigMappingInterface}.
 */
public class ConfigMappingInterface_getProperties_13_STest {

    // A simple configuration interface used only for reflection in the test.
    interface DummyConfig {
        String getFoo();

        int getBar();

        // default methods are ignored by the mapping logic – they are present to ensure they do not affect the result.
        default String getDefault() {
            return "default";
        }
    }

    @Test
    public void testGetProperties() {
        // Obtain all declared methods of the dummy configuration interface.
        Method[] methods = DummyConfig.class.getDeclaredMethods();

        // The start index (si) and target index (ti) cover the whole array.
        int si = 0;
        int ti = methods.length;

        // Invoke the method under test.
        ConfigMappingInterface.Property[] properties = ConfigMappingInterface.getProperties(methods, si, ti);

        // Basic sanity checks – the method must never return null.
        assertNotNull("The returned properties array must not be null", properties);

        // The number of properties returned should be equal to the number of methods supplied.
        // (The implementation treats every method as a property; default methods are also counted,
        //  but they are still represented as Property objects, so the lengths must match.)
        assertEquals("The number of properties should match the number of supplied methods",
                methods.length, properties.length);

        // Verify that each Property instance refers to the corresponding Method instance.
        for (int i = 0; i < methods.length; i++) {
            assertEquals("Property at index " + i + " should reference the correct method",
                    methods[i], properties[i].getMethod());
        }
    }
}
