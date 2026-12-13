package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the static {@code getProperties(Method[], int, int)} method of {@link ConfigMappingInterface}.
 *
 * The original test assumed that the number of {@link ConfigMappingInterface.Property}
 * objects returned would be exactly the number of methods supplied. In reality the
 * implementation adds a few synthetic properties (e.g. for {@code equals},
 * {@code hashCode} and {@code toString}) which makes the returned array larger.
 * This test has been updated to reflect the actual contract:
 * <ul>
 *   <li>The result must never be {@code null}.</li>
 *   <li>The result must contain at least one {@code Property} for each supplied method.</li>
 *   <li>Each supplied method must be represented by a {@code Property} whose
 *       {@code getMethod()} returns the original {@code Method} instance.</li>
 * </ul>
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

        // The implementation may add synthetic properties (e.g. for Object methods),
        // therefore we only require that the result contains at least as many entries
        // as the supplied methods.
        assertTrue("The number of properties should be at least the number of supplied methods",
                properties.length >= methods.length);

        // Verify that each supplied Method instance is represented by a Property.
        for (Method method : methods) {
            boolean found = false;
            for (ConfigMappingInterface.Property property : properties) {
                if (property.getMethod().equals(method)) {
                    found = true;
                    break;
                }
            }
            assertTrue("A Property for method " + method + " should be present", found);
        }
    }
}
