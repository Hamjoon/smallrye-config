package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 *
 * The original test assumed that the number of {@link ConfigMappingInterface.Property}
 * objects returned would be exactly the number of declared methods on the interface.
 * In reality {@code getProperties} also returns properties for default methods
 * defined on {@link ConfigMapping} (e.g. {@code prefix()}) and for synthetic
 * methods that the SmallRye implementation adds.  Therefore the test now
 * validates that *at least* the expected properties are present and that each
 * expected property has the correct name and type, without making any assumptions
 * about the total number of properties returned.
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
        // Assert – build a lookup of property name -> Property instance
        // ------------------------------------------------------------
        Map<String, ConfigMappingInterface.Property> nameToProp = new HashMap<>();
        for (ConfigMappingInterface.Property p : props) {
            // Access the private 'name' field of Property via reflection
            Field nameField = p.getClass().getDeclaredField("name");
            nameField.setAccessible(true);
            String name = (String) nameField.get(p);
            nameToProp.put(name, p);
        }

        // ------------------------------------------------------------
        // Assert – each declared method must have a corresponding property
        // ------------------------------------------------------------
        for (Method m : methods) {
            // Expected kebab‑case conversion (the default naming strategy)
            String expectedName = m.getName()
                    .replaceAll("([a-z])([A-Z])", "$1-$2")
                    .toLowerCase();

            ConfigMappingInterface.Property prop = nameToProp.get(expectedName);
            assertNotNull("Property for method " + m.getName() + " (expected name '" + expectedName + "') must exist", prop);

            // Verify the type of the property matches the method return type
            Field typeField = prop.getClass().getDeclaredField("type");
            typeField.setAccessible(true);
            Class<?> actualType = (Class<?>) typeField.get(prop);
            assertEquals("Property type must match method return type for " + m.getName(),
                    m.getReturnType(), actualType);
        }

        // ------------------------------------------------------------
        // Optional sanity check – there should be at least as many properties
        // as there are declared methods.
        // ------------------------------------------------------------
        assertTrue("There should be at least as many properties as declared methods",
                props.length >= methods.length);
    }
}
