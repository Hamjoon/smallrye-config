package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_15_STest {

    // A simple config‑mapping interface used only for the test.
    @ConfigMapping(prefix = "test", namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE)
    interface TestConfig {
        String fooBar();

        String bazQux();

        String quxFoo();
    }

    @Test
    public void testGetProperties() {
        // Obtain the declared methods of the test interface.
        Method[] methods = TestConfig.class.getDeclaredMethods();

        // The order returned by reflection is not guaranteed – sort them
        // alphabetically so we can predict the indices we will pass.
        Arrays.sort(methods, Comparator.comparing(Method::getName));

        // We will request the first two methods (bazQux and fooBar after sorting).
        int si = 0;
        int ti = 2; // exclusive upper bound, i.e. methods[0] and methods[1]

        // Call the static method under test.
        ConfigMappingInterface.Property[] props = ConfigMappingInterface.getProperties(methods, si, ti);

        // Basic sanity checks.
        assertNotNull("Returned property array must not be null", props);
        assertEquals("Exactly two properties should be returned", 2, props.length);

        // Verify that the property names are the kebab‑case equivalents of the method names.
        Set<String> expectedNames = new HashSet<>();
        expectedNames.add("baz-qux");
        expectedNames.add("foo-bar");

        Set<String> actualNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : props) {
            // The Property API provides a name() accessor (not getName()).
            actualNames.add(p.name());
        }

        assertEquals("Property names must match the expected kebab‑case names", expectedNames, actualNames);
    }
}
