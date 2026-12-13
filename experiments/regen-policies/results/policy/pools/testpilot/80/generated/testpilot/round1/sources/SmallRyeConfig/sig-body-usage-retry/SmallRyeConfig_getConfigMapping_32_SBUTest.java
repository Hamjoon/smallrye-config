package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_SBUTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String hello();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple in‑memory config source
        final Map<String, String> props = new HashMap<>();
        props.put("my.hello", "world");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public int getOrdinal() {
                        return 100;
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return props.get(propertyName);
                    }

                    @Override
                    public Map<String, String> getProperties() {
                        return props;
                    }
                })
                .build();

        // Retrieve the config mapping and verify the value
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping should not be null", mapping);
        assertEquals("world", mapping.hello());
    }
}
