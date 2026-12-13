package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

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
        /*
         * In the current SmallRye Config API the `ConfigMappingInterface` class does not expose
         * the methods `getMappingClass()`, `getPrefix()` or `getNamingStrategy()` that were used
         * in the original test.  Instead of mocking the class we create a real instance using
         * its public constructor.  This gives us a fully‑initialised `ConfigMappingInterface`
         * that can be passed to the static `getProperties` method.
         *
         * The constructor signature is:
         *   ConfigMappingInterface(Class<?> mappingClass,
         *                          ConfigMapping.NamingStrategy namingStrategy,
         *                          String prefix,
         *                          ConfigMappingInterface parent,
         *                          String path)
         *
         * For a top‑level mapping there is no parent and the path is the empty string.
         */
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                TestMapping.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE,
                "test",
                null,
                "");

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

        // Additional sanity checks on the Property objects – we only verify they are present.
        Property helloProp = rootProps.get("hello");
        assertNotNull(helloProp);

        Property worldProp = subProps.get("world");
        assertNotNull(worldProp);
    }
}
