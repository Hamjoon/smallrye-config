package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.inject.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_SBUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        int port();
    }

    @Test
    public void testWithMapping() {
        // Arrange – set a system property that will be read by the default system source
        String key = "server.port";
        String value = "8080";
        String previous = System.getProperty(key);
        System.setProperty(key, value);

        try {
            // Act – build a SmallRyeConfig with the mapping registered
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // include the system properties source
                    .withMapping(Server.class)    // register the mapping
                    .build();

            // Retrieve the mapping instance
            Server server = config.getConfigMapping(Server.class);

            // Assert – the mapping should reflect the property value
            assertNotNull("Mapping instance must not be null", server);
            assertEquals("Port value should be read from the system property", 8080, server.port());
        } finally {
            // Clean‑up – restore the original system property (or clear it)
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
