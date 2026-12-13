package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_SUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        String host();
    }

    @Test
    public void testWithMapping() {
        // arrange – set a system property that the mapping will read
        String key = "server.host";
        String value = "localhost";
        String previous = System.getProperty(key);
        System.setProperty(key, value);

        try {
            // act – build a config that knows about the Server mapping
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .withMapping(Server.class)   // the method under test
                    .addDefaultSources()        // picks up the system property above
                    .build();

            // assert – the mapping is present and resolves the property correctly
            Server server = config.getConfigMapping(Server.class);
            assertNotNull("Config mapping should not be null", server);
            assertEquals("Mapping should resolve the property value", value, server.host());
        } finally {
            // clean up the system property to avoid side‑effects for other tests
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
