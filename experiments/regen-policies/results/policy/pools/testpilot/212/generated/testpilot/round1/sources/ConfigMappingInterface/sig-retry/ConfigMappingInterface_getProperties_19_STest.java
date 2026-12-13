package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterface_getProperties_19_STest {

    // A simple config‑mapping class used for the test.
    // It implements ConfigMappingInterface (which is a class in this version of the library)
    // and is annotated with @ConfigMapping so that the static helper can inspect it.
    @ConfigMapping(prefix = "my", namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE)
    static class MyConfig implements ConfigMappingInterface {
        public String name() {
            return null;
        }

        public int count() {
            return 0;
        }
    }

    @Test
    public void testGetProperties() {
        // Create a mock of the mapping class – the static method only inspects the
        // runtime type (the class) and does not invoke any behaviour.
        MyConfig config = Mockito.mock(MyConfig.class);

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(config);

        // The top‑level map must contain an entry for the mapping class
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain MyConfig.class as a key", result.containsKey(MyConfig.class));

        // Retrieve the per‑group map for the class
        Map<String, Map<String, Property>> groups = result.get(MyConfig.class);
        assertNotNull("Group map must not be null", groups);
        // The default (empty) group is used when no explicit group is defined
        Map<String, Property> defaultGroup = groups.get("");
        assertNotNull("Default group must be present", defaultGroup);

        // Verify that both properties defined in the class are present
        assertThat("Property 'name' must be discovered", defaultGroup.keySet(), hasItem("name"));
        assertThat("Property 'count' must be discovered", defaultGroup.keySet(), hasItem("count"));

        // Basic sanity checks on the Property objects
        Property nameProp = defaultGroup.get("name");
        Property countProp = defaultGroup.get("count");
        assertNotNull("Property object for 'name' must not be null", nameProp);
        assertNotNull("Property object for 'count' must not be null", countProp);
        // The property name stored inside the Property instance should match the method name
        assertEquals("name", nameProp.name());
        assertEquals("count", countProp.name());
        // The type information should correspond to the method return types
        assertEquals(String.class, nameProp.type());
        assertEquals(int.class, countProp.type());
    }
}
