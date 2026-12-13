package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_17_SBDTest {

    // Simple ConfigMapping interface used for the test
    @ConfigMapping(prefix = "my")
    interface MyMapping {
        String hello();

        int count();
    }

    @Test
    public void testGetProperties() {
        // ------------------------------------------------------------
        // Prepare a mock ConfigMappingInterface that represents MyMapping
        // ------------------------------------------------------------
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
                .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        Mockito.when(mockMapping.getMappingClass())
                .thenReturn(MyMapping.class);
        Mockito.when(mockMapping.getPrefix())
                .thenReturn("my");

        // ------------------------------------------------------------
        // Invoke the method under test
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(mockMapping);

        // ------------------------------------------------------------
        // Basic sanity checks
        // ------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain an entry for MyMapping.class",
                result.containsKey(MyMapping.class));

        // ------------------------------------------------------------
        // Verify the structure for the root path (empty string)
        // ------------------------------------------------------------
        Map<String, Map<String, Property>> classMap = result.get(MyMapping.class);
        assertNotNull("Class map must not be null", classMap);
        assertTrue("Class map must contain the root path \"\"",
                classMap.containsKey(""));

        Map<String, Property> rootProperties = classMap.get("");
        assertNotNull("Root properties map must not be null", rootProperties);

        // ------------------------------------------------------------
        // The two properties defined in MyMapping must be present
        // ------------------------------------------------------------
        assertTrue("Property \"hello\" must be present", rootProperties.containsKey("hello"));
        assertTrue("Property \"count\" must be present", rootProperties.containsKey("count"));

        // ------------------------------------------------------------
        // Verify that the Property objects are not null and have the
        // expected name (the name stored inside Property is not part of
        // the public API, but we can at least check the objects exist)
        // ------------------------------------------------------------
        Property helloProp = rootProperties.get("hello");
        Property countProp = rootProperties.get("count");
        assertNotNull("Property object for \"hello\" must not be null", helloProp);
        assertNotNull("Property object for \"count\" must not be null", countProp);
    }
}
