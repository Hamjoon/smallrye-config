package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import io.smallrye.config.ConfigException;
import io.smallrye.config.inject.ConfigMapping;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_32_SBUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        String host();

        int port();
    }

    @Test
    public void testGetConfigMapping() {
        // -----------------------------------------------------------------
        // Build a SmallRyeConfig with a simple map‑backed source and a mapping
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("server.host", "localhost");
        props.put("server.port", "8080");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", props))
                .withMapping(Server.class)
                .build();

        // --------------------------------------------------------------
        // 1. Normal usage – prefix matches the mapping defined on the type
        // --------------------------------------------------------------
        Server server = config.getConfigMapping(Server.class, "server");
        assertNotNull("Mapping should not be null", server);
        assertEquals("localhost", server.host());
        assertEquals(8080, server.port());

        // --------------------------------------------------------------
        // 2. Null prefix – should delegate to getConfigMapping(Class)
        // --------------------------------------------------------------
        Server serverViaNull = config.getConfigMapping(Server.class, null);
        assertSame("Null prefix should return the same instance as the no‑prefix overload",
                server, serverViaNull);

        // --------------------------------------------------------------
        // 3. Unknown prefix – should throw the appropriate ConfigException
        // --------------------------------------------------------------
        try {
            config.getConfigMapping(Server.class, "unknown");
            fail("Expected ConfigException because the prefix does not exist");
        } catch (ConfigException e) {
            // Expected – no further checks needed for the message
        }
    }
}
