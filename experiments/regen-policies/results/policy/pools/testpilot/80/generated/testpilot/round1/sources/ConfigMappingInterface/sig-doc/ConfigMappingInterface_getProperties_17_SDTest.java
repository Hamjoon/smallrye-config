package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterface_getProperties_17_SDTest {

    // Simple config mapping used for the test
    @ConfigMapping(prefix = "test")
    interface TestMapping {
        String hello();

        Sub sub();

        interface Sub {
            String world();
        }
    }

    @Test
    public void testGetProperties() {
        // Mock a ConfigMappingInterface that represents the TestMapping class
        ConfigMappingInterface cmi = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(cmi.getMappingClass()).thenReturn(TestMapping.class);
        Mockito.when(cmi.getNamingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        Mockito.when(cmi.getPrefix()).thenReturn("test");

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(cmi);

        // Verify top‑level map contains the mapping class
        assertThat(result, aMapWithSize(1));
        assertTrue(result.containsKey(TestMapping.class));

        Map<String, Map<String, Property>> classMap = result.get(TestMapping.class);
        // The root path (empty string) should contain the "hello" property
        assertThat(classMap, hasKey(""));
        Map<String, Property> rootProps = classMap.get("");
        assertThat(rootProps.keySet(), containsInAnyOrder("hello"));

        // The nested path "sub" should contain the "world" property
        assertThat(classMap, hasKey("sub"));
        Map<String, Property> subProps = classMap.get("sub");
        assertThat(subProps.keySet(), containsInAnyOrder("world"));

        // Additional sanity checks on the Property objects
        Property helloProp = rootProps.get("hello");
        assertNotNull(helloProp);
        assertEquals("hello", helloProp.getName());

        Property worldProp = subProps.get("world");
        assertNotNull(worldProp);
        assertEquals("world", worldProp.getName());
    }
}
