package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappings_getNames_4_SBTest {

    // -------------------------------------------------------------------------
    // Test configuration mapping interface used for the test
    // -------------------------------------------------------------------------
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("default")
        String name();

        @WithDefault("10")
        int count();

        @WithDefault("true")
        boolean enabled();

        Sub sub();

        // The nested interface is treated as a group by ConfigMappings even without
        // an explicit @ConfigGroup annotation in the version of SmallRye Config used
        // for this test.
        interface Sub {
            @WithDefault("sub-default")
            String subName();
        }
    }

    @Test
    public void testGetNames() {
        // Build the ConfigClassWithPrefix instance that the method under test expects
        ConfigMappings.ConfigClassWithPrefix configClassWithPrefix =
                new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my");

        // Call the method under test
        Map<String, Map<String, Set<String>>> names = ConfigMappings.getNames(configClassWithPrefix);

        // There should be exactly one top‑level entry – the name of the mapping interface
        assertThat(names.keySet(), contains(MyConfig.class.getName()));
        Map<String, Set<String>> groups = names.get(MyConfig.class.getName());

        // The root group (empty string) must contain the leaf properties and the group name
        assertThat(groups, hasKey(""));
        Set<String> rootProps = groups.get("");
        assertThat(rootProps, containsInAnyOrder("name", "count", "enabled", "sub"));

        // The nested group "sub" must contain its own leaf property
        assertThat(groups, hasKey("sub"));
        Set<String> subProps = groups.get("sub");
        assertThat(subProps, containsInAnyOrder("subName"));
    }
}
