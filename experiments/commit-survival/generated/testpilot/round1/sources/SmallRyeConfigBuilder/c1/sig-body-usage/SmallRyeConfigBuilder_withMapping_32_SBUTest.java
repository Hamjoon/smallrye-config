package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_32_SBUTest {

    @ConfigMapping(prefix = "my.prefix")
    public interface Server {
        int port();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple property source: my.prefix.port=8080
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.port", "8080");

        // Build the configuration, explicitly registering the mapping with a prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSourceProvider(new PropertiesConfigSourceProvider(props))
                .withMapping(Server.class, "my.prefix")
                .build();

        // Retrieve the mapped configuration
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Mapping should not be null", server);
        assertEquals("Port value should be read from the config source", 8080, server.port());
    }
}
