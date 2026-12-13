package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSource;
import org.eclipse.microprofile.config.inject.ConfigMapping;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SBUTest {

    @ConfigMapping(prefix = "my")
    public interface Server {
        String host();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("my.host", "localhost");

        ConfigSource source = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Build the configuration, exercising withMapping(Class<?>)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Verify the fluent contract
        assertSame("withMapping should return the same builder instance",
                builder, builder.withMapping(Server.class));

        SmallRyeConfig config = builder
                .withSources(source)
                .withMapping(Server.class)
                .build();

        // The property defined in the source must be accessible
        assertEquals("localhost", config.getValue("my.host", String.class));

        // The mapping interface should be materialised correctly
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Mapping instance must not be null", server);
        assertEquals("localhost", server.host());
    }
}
