package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code SmallRyeConfig#buildMappings(SmallRyeConfigBuilder)} method.
 */
public class SmallRyeConfig_buildMappings_1_SBTest {

    // A minimal config mapping used for the test.
    @ConfigMapping(prefix = "my")
    public interface MyMapping {
        @WithDefault("hello")
        String greeting();
    }

    @Test
    public void testBuildMappings() {
        // Build a configuration that contains a single mapping.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMapping(MyMapping.class);

        // Build the SmallRyeConfig instance.
        SmallRyeConfig config = builder.build();

        // Invoke the method under test.
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.buildMappings(builder);

        // Verify that a non‑empty map is returned and that it contains the mapping we added.
        assertNotNull("Resulting mappings map must not be null", mappings);
        assertThat("Result should contain the MyMapping class as a key",
                mappings.keySet(), Matchers.hasItem(MyMapping.class));

        Map<String, ConfigMappingObject> inner = mappings.get(MyMapping.class);
        assertNotNull("Inner map for MyMapping must not be null", inner);
        assertFalse("Inner map for MyMapping must not be empty", inner.isEmpty());
    }
}
