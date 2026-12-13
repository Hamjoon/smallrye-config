package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 */
public class ConfigMappingInterface_getProperties_15_SUTest {

    // A simple config‑mapping interface used only for reflection in the test.
    interface TestConfig {
        String fooBar();          // should become "foo-bar"
        int bazQux();             // should become "baz-qux"
    }

    @Test
    public void testGetProperties() throws Exception {
        // ------------------------------------------------------------
        // Arrange – obtain the Method[] for the test interface
        // ------------------------------------------------------------
        Method[] methods = TestConfig.class.getDeclaredMethods();

        // ------------------------------------------------------------
        // Act – invoke the static method under test
        // ------------------------------------------------------------
        ConfigMappingInterface.Property[] props =
                ConfigMappingInterface.getProperties(methods, 0, methods.length);

        // ------------------------------------------------------------
        // Assert – basic size check
        // ------------------------------------------------------------
        assertEquals("Number of properties returned must match number of methods", methods.length, props.length);

        // ------------------------------------------------------------
        // Assert – each Property must expose the correct name and type.
        // The default naming strategy used by ConfigMappingInterface is
        // ConfigMapping.NamingStrategy.KEBAB_CASE, therefore method names
        // are converted from camelCase to kebab‑case.
        // ------------------------------------------------------------
        for (int i = 0; i < methods.length; i++) {
            Method m = methods[i];
            ConfigMappingInterface.Property p = props[i];

            // Access the private 'name' field of Property via reflection
            Field nameField = p.getClass().getDeclaredField("name");
            nameField.setAccessible(true);
            String actualName = (String) nameField.get(p);

            // Expected kebab‑case conversion
            String expectedName = m.getName()
                    .replaceAll("([a-z])([A-Z])", "$1-$2")
                    .toLowerCase();

            assertThat("Property name derived from method " + m.getName(),
                    actualName, Matchers.is(expectedName));

            // Access the private 'type' field of Property via reflection
            Field typeField = p.getClass().getDeclaredField("type");
            typeField.setAccessible(true);
            Class<?> actualType = (Class<?>) typeField.get(p);

            assertEquals("Property type must match method return type for " + m.getName(),
                    m.getReturnType(), actualType);
        }
    }
}
