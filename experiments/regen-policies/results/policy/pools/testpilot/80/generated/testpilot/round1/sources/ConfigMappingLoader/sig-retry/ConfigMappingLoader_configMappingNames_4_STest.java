package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingLoader_configMappingNames_4_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        @WithDefault("default")
        String name();

        @WithName("age")
        int getAge();
    }

    @Test
    public void testConfigMappingNames() {
        // Act
        Map<String, Map<String, Set<String>>> result = ConfigMappingLoader.configMappingNames(MyConfig.class);

        // ---- Basic sanity checks -------------------------------------------------
        assertNotNull("Result map should not be null", result);
        // The loader should return exactly one prefix entry – the one defined in @ConfigMapping
        assertEquals("Result map should contain exactly one prefix entry", 1, result.size());

        // Retrieve the (single) prefix entry
        String prefix = result.keySet().iterator().next();
        assertEquals("The prefix key should match the @ConfigMapping prefix", "my", prefix);

        Map<String, Set<String>> innerMap = result.get(prefix);
        assertNotNull("Inner map for prefix '" + prefix + "' should not be null", innerMap);

        // ---- Verify mapping for the 'name' method -------------------------------
        assertTrue("Inner map should contain entry for method 'name'", innerMap.containsKey("name"));
        Set<String> nameProps = innerMap.get("name");
        assertNotNull("Property set for 'name' should not be null", nameProps);
        assertTrue("Property set for 'name' should contain 'my.name'", nameProps.contains("my.name"));

        // ---- Verify mapping for the 'age' method (exposed as 'age' via @WithName) --
        // The method name exposed to the mapping is the value of @WithName, i.e. "age"
        assertTrue("Inner map should contain entry for method 'age'", innerMap.containsKey("age"));
        Set<String> ageProps = innerMap.get("age");
        assertNotNull("Property set for 'age' should not be null", ageProps);
        assertTrue("Property set for 'age' should contain 'my.age'", ageProps.contains("my.age"));
    }
}
