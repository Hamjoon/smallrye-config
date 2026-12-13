package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructGroup_2_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String prop();
    }

    @Test
    public void testConstructGroup() {
        // -----------------------------------------------------------------
        // Build a SmallRyeConfig containing a single property: my.prop=hello
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "hello");
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        });
        SmallRyeConfig config = builder.build();

        // ---------------------------------------------------------------
        // Create a ConfigMappingContext that will be used to construct the
        // mapping group implementation.
        // ---------------------------------------------------------------
        ConfigMappingLoader loader = ConfigMappingLoader.getInstance();
        ConfigMappingContext context = new ConfigMappingContext(config, loader);

        // ---------------------------------------------------------------
        // Invoke constructGroup and verify the returned proxy works.
        // ---------------------------------------------------------------
        MyConfig myConfig = context.constructGroup(MyConfig.class);
        assertNotNull("The constructed group must not be null", myConfig);
        assertEquals("The property value must be injected from the config source",
                "hello", myConfig.prop());
    }
}
