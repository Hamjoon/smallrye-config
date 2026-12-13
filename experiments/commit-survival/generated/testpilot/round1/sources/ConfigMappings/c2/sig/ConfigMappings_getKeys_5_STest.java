package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappings#getKeys(ConfigMappings.ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getKeys_5_STest {

    // Simple mapping interface used for the test
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        String foo();

        int bar();
    }

    @Test
    public void testGetKeys() {
        // Build the ConfigClassWithPrefix instance that the method under test expects
        ConfigMappings.ConfigClassWithPrefix configClassWithPrefix =
                new ConfigMappings.ConfigClassWithPrefix(TestConfig.class, "test");

        // Invoke the method under test
        java.util.Set<String> keys = ConfigMappings.getKeys(configClassWithPrefix);

        // Verify that the returned set contains the fully‑qualified property keys
        assertNotNull("Returned key set must not be null", keys);
        assertThat("Key set should contain exactly the expected keys",
                keys, Matchers.containsInAnyOrder("test.foo", "test.bar"));
        assertEquals("Exactly two keys should be present", 2, keys.size());
    }
}
