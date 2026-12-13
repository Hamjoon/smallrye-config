package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_35_SUTest {

    @ConfigMapping(prefix = "my") // <-- explicit prefix for the mapping
    public interface Server {
        String host();

        int port();
    }

    @Test
    public void testWithMapping() {
        // Arrange – set the properties that the mapping should read
        String originalHost = System.getProperty("my.host");
        String originalPort = System.getProperty("my.port");
        System.setProperty("my.host", "localhost");
        System.setProperty("my.port", "8080");

        try {
            // Act – build a config with the mapping (prefix is taken from the annotation)
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()               // picks up the system properties we just set
                    .withMapping(Server.class)         // no explicit prefix needed here
                    .build();

            // Retrieve the mapping instance
            Server server = config.getConfigMapping(Server.class);

            // Assert – the mapping should expose the values from the properties
            assertNotNull("Mapping instance must not be null", server);
            assertEquals("localhost", server.host());
            assertEquals(8080, server.port());
        } finally {
            // Clean‑up – restore original system properties to avoid side effects
            if (originalHost != null) {
                System.setProperty("my.host", originalHost);
            } else {
                System.clearProperty("my.host");
            }
            if (originalPort != null) {
                System.setProperty("my.port", originalPort);
            } else {
                System.clearProperty("my.port");
            }
        }
    }
}
