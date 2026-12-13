package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test that {@code SmallRyeConfigBuilder#withMapping(Class<?>, String)} correctly registers a
 * configuration mapping with the supplied prefix.
 */
public class SmallRyeConfigBuilder_withMapping_35_SBUTest {

    // Simple mapping interface – the prefix will be supplied via the builder, not the annotation.
    @ConfigMapping
    public interface Server {
        int port();

        String host();
    }

    @Test
    public void testWithMapping() {
        // Prepare a config source containing the expected properties.
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.port", "1234");
        props.put("my.prefix.host", "example.com");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MapConfigSource("test-source", props, 100))
                .withMapping(Server.class, "my.prefix")
                .build();

        // Retrieve the mapping instance from the built config.
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Mapping instance should not be null", server);
        assertEquals("Port value should be read from the config source", 1234, server.port());
        assertEquals("Host value should be read from the config source", "example.com", server.host());
    }
}
