package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#getNames(ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getNames_4_SBTest {

    // -----------------------------------------------------------------------
    // Test configuration interface used for the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "my")
    interface MyConfig {

        @ConfigMappingInterface.LeafProperty
        String name();

        @ConfigMappingInterface.GroupProperty
        interface Server {
            @ConfigMappingInterface.LeafProperty
            int port();
        }

        @ConfigMappingInterface.CollectionProperty
        List<Server> servers();
    }

    @Test
    public void testGetNames() {
        // Build the ConfigClassWithPrefix instance required by the API
        ConfigClassWithPrefix configClass = new ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test
        Map<String, Map<String, Set<String>>> names = ConfigMappings.getNames(configClass);

        // -------------------------------------------------------------------
        // Verify the top‑level map contains an entry for the configuration class
        // -------------------------------------------------------------------
        String expectedClassName = MyConfig.class.getName();
        assertThat("Result must contain the configuration class name",
                names, Matchers.hasKey(expectedClassName));

        Map<String, Set<String>> groups = names.get(expectedClassName);
        assertNotNull("Groups map must not be null", groups);

        // -------------------------------------------------------------------
        // Verify the root (empty) group contains the leaf property "name"
        // -------------------------------------------------------------------
        assertThat("Root group must be present", groups, Matchers.hasKey(""));
        Set<String> rootProps = groups.get("");
        assertNotNull("Root properties set must not be null", rootProps);
        assertThat("Root properties must contain 'name'", rootProps, Matchers.hasItem("name"));

        // -------------------------------------------------------------------
        // Verify the collection group "servers" contains the leaf property "port"
        // -------------------------------------------------------------------
        assertThat("Collection group 'servers' must be present", groups, Matchers.hasKey("servers"));
        Set<String> serverProps = groups.get("servers");
        assertNotNull("Server properties set must not be null", serverProps);
        assertThat("Server properties must contain 'port'", serverProps, Matchers.hasItem("port"));
    }
}
