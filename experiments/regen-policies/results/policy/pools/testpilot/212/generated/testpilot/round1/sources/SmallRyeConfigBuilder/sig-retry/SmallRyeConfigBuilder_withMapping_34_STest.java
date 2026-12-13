package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMapping(Class)}.
 */
public class SmallRyeConfigBuilder_withMapping_34_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String value();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple ConfigSource that provides the property my.value=hello
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.value", "hello");
            }

            @Override
            public String getValue(String name) {
                return getProperties().get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the configuration, registering the mapping class
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withMapping(MyConfig.class)
                .build();

        // Retrieve the mapping implementation and verify the value is correctly bound
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("hello", mapping.value());
    }
}
