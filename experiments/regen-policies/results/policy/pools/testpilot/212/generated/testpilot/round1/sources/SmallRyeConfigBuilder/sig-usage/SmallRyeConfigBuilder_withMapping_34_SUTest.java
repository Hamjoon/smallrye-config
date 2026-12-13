package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        int port();
    }

    @Test
    public void testWithMapping() {
        // Arrange – set a system property that the mapping will read
        String key = "server.port";
        String value = "8080";
        System.setProperty(key, value);

        try {
            // Act – build a SmallRyeConfig with the mapping registered
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // include system properties
                    .withMapping(Server.class)    // register the mapping
                    .build();

            // Retrieve the mapping instance from the config
            Server server = config.getConfigMapping(Server.class);

            // Assert – the mapping should expose the value from the system property
            assertNotNull("Mapping instance must not be null", server);
            assertEquals("Mapping should return the value supplied via system property",
                    Integer.parseInt(value), server.port());
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
        }
    }
}
