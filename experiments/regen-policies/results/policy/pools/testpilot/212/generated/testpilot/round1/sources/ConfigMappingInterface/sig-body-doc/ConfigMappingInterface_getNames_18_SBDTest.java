package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_18_SBDTest {

    // Simple mapping used for the test
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();

        Nested nested();

        @ConfigMapping(prefix = "")
        interface Nested {
            int count();
        }
    }

    @Test
    public void testGetNames() {
        // Build the ConfigMappingInterface representation of the mapping interface
        ConfigMappingInterface cmi = ConfigMappingInterface.from(MyConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Invoke the method under test
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(cmi);

        // We expect two classes: the root mapping and the nested interface
        assertEquals("There should be two classes represented", 2, names.size());

        // ----- Assertions for the root mapping (MyConfig) -----
        String rootClassName = MyConfig.class.getName();
        Map<String, Set<String>> rootGroups = names.get(rootClassName);
        assertNotNull("Root class entry must be present", rootGroups);
        // The root mapping has two paths: "" (root) and "nested"
        assertThat(rootGroups.keySet(), Matchers.containsInAnyOrder("", "nested"));

        // At the root path we have the properties "name" and the group "nested"
        Set<String> rootProps = rootGroups.get("");
        assertNotNull(rootProps);
        assertThat(rootProps, Matchers.containsInAnyOrder("name", "nested"));

        // Under the "nested" path we have the property "count"
        Set<String> nestedProps = rootGroups.get("nested");
        assertNotNull(nestedProps);
        assertThat(nestedProps, Matchers.containsInAnyOrder("count"));

        // ----- Assertions for the nested interface (MyConfig.Nested) -----
        String nestedClassName = MyConfig.Nested.class.getName();
        Map<String, Set<String>> nestedGroups = names.get(nestedClassName);
        assertNotNull("Nested class entry must be present", nestedGroups);
        // The nested interface only has the root path ""
        assertThat(nestedGroups.keySet(), Matchers.contains(""));
        Set<String> nestedRootProps = nestedGroups.get("");
        assertNotNull(nestedRootProps);
        assertThat(nestedRootProps, Matchers.containsInAnyOrder("count"));
    }
}
