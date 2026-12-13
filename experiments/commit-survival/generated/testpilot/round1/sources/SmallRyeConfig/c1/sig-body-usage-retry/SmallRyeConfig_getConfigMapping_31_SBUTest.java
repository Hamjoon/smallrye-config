package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_31_SBUTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String hello();
    }

    @Test
    public void testGetConfigMapping() {
        // Build a SmallRyeConfig instance with a single property that matches the mapping prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("my.hello", "world");
                    }

                    @Override
                    public String getValue(String key) {
                        return getProperties().get(key);
                    }

                    @Override
                    public String getName() {
                        return "test-config-source";
                    }

                    @Override
                    public int getOrdinal() {
                        // Ordinal higher than default sources to ensure it is picked up
                        return 500;
                    }
                })
                .build();

        // Retrieve the config mapping for the annotated interface
        MyConfig mapping = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping correctly resolves the property value
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("world", mapping.hello());
    }
}
