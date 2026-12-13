package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMapping(Class)}.
 */
public class SmallRyeConfigBuilder_withMapping_31_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple in‑memory config source
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "hello");
        values.put("my.count", "5");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return values;
            }

            @Override
            public String getValue(String name) {
                return values.get(name);
            }
        };

        // Build the configuration with the mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withMapping(MyConfig.class)
                .build();

        // Retrieve the mapping instance
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);

        // Verify that the values are correctly read via the mapping
        assertEquals("hello", myConfig.name());
        assertEquals(5, myConfig.count());
    }
}
