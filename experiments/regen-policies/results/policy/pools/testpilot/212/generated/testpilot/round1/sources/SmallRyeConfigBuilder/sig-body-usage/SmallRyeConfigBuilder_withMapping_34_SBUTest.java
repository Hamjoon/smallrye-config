package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SBUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        int port();
    }

    @Test
    public void testWithMapping() {
        // set a system property that will be picked up by the default sources
        System.setProperty("server.port", "8080");
        try {
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

            // verify fluent API contract
            SmallRyeConfigBuilder returned = builder.withMapping(Server.class);
            assertSame("withMapping should return the same builder instance", builder, returned);

            // add the default sources (which include system properties) and build the config
            SmallRyeConfig config = builder.addDefaultSources().build();

            // obtain the mapping and verify the value is correctly bound
            Server server = config.getConfigMapping(Server.class);
            assertNotNull("Mapping instance must not be null", server);
            assertEquals("Mapped property value must be read from system property", 8080, server.port());
        } finally {
            // clean up the system property to avoid side‑effects on other tests
            System.clearProperty("server.port");
        }
    }
}
