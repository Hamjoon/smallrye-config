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

        // Assert that the result is not null and contains the expected structure
        assertNotNull("Result map should not be null", result);
        assertTrue("Result should contain the prefix 'my'", result.containsKey("my"));

        Map<String, Set<String>> innerMap = result.get("my");
        assertNotNull("Inner map for prefix 'my' should not be null", innerMap);

        // Verify that the method 'name' maps to the property 'my.name'
        assertTrue("Inner map should contain entry for method 'name'", innerMap.containsKey("name"));
        Set<String> nameProps = innerMap.get("name");
        assertNotNull("Property set for 'name' should not be null", nameProps);
        assertTrue("Property set for 'name' should contain 'my.name'", nameProps.contains("my.name"));

        // Verify that the method 'getAge' (exposed as 'age' via @WithName) maps to the property 'my.age'
        assertTrue("Inner map should contain entry for method 'age'", innerMap.containsKey("age"));
        Set<String> ageProps = innerMap.get("age");
        assertNotNull("Property set for 'age' should not be null", ageProps);
        assertTrue("Property set for 'age' should contain 'my.age'", ageProps.contains("my.age"));
    }
}
