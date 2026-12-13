package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_registerConfigProperties_2_SBTest {

    // Simple @ConfigMapping interface used for the test
    @io.smallrye.config.ConfigMapping(prefix = "my")
    public interface MyConfig {
        String prop();
    }

    @Test
    public void testRegisterConfigProperties() {
        // 1. Build a SmallRyeConfig with a single property "my.prop=hello"
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "hello");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 2. Prepare the Set<ConfigMappings.ConfigClassWithPrefix> required by the method
        Set<ConfigMappings.ConfigClassWithPrefix> configClasses = new HashSet<>();
        // ConfigClassWithPrefix has package‑private visibility, but this test lives in the same package,
        // so we can instantiate it directly.
        configClasses.add(new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my"));

        // 3. Invoke the method under test
        ConfigMappings.registerConfigProperties(config, configClasses);

        // 4. Verify that the mapping is now available and returns the expected value
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping should have been registered", mapping);
        assertEquals("hello", mapping.prop());
    }
}
