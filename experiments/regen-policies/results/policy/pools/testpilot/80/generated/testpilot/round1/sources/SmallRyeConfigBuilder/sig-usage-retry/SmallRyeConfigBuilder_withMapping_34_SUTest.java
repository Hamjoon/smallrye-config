package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.source.MapConfigSource;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code SmallRyeConfigBuilder#withMapping(Class<?>)} method.
 */
public class SmallRyeConfigBuilder_withMapping_34_SUTest {

    // Simple config‑mapping used only for this test
    @ConfigMapping(prefix = "server")
    public interface Server {
        String host();
    }

    @Test
    public void testWithMapping() {
        // Prepare a minimal config source containing the property required by the mapping
        Map<String, String> values = new HashMap<>();
        values.put("server.host", "example.com");
        MapConfigSource testSource = new MapConfigSource("test-source", values);

        // Build the configuration, registering the mapping interface
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .withMapping(Server.class)
                .build();

        // Retrieve the mapping and verify that the property value is correctly bound
        Server serverMapping = config.getConfigMapping(Server.class);
        assertNotNull("The mapping instance should not be null", serverMapping);
        assertEquals("The mapped property value should match the source", "example.com", serverMapping.host());
    }
}
