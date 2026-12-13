package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapPropertySource;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMapping_2_SUTest {

    // -----------------------------------------------------------------------
    // Test configuration mapping interface used by the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "server")
    public interface Server {
        Map<String, Alias> aliases();

        interface Alias {
            String host();

            int port();
        }
    }

    @Test
    public void testGetConfigMapping() {
        // -------------------------------------------------------------------
        // 1. Build a SmallRyeConfig instance with the properties required for
        //    the mapping defined above.
        // -------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("server.aliases.\"localhost\".host", "localhost");
        props.put("server.aliases.\"localhost\".port", "8080");
        props.put("server.aliases.\"prod\".host", "prod.example.com");
        props.put("server.aliases.\"prod\".port", "9090");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapPropertySource("test", props))
                .build();

        // Register the config so that ConfigMappingLoader can obtain it via
        // ConfigProviderResolver.getConfig().
        ConfigProviderResolver.instance()
                .registerConfig(config, Thread.currentThread().getContextClassLoader());

        try {
            // ----------------------------------------------------------------
            // 2. Invoke the method under test.
            // ----------------------------------------------------------------
            ConfigMapping cfgMapping = ConfigMappingLoader.getConfigMapping(Server.class);
            Server server = cfgMapping.getMapping(Server.class);

            // ----------------------------------------------------------------
            // 3. Verify the returned mapping instance and its content.
            // ----------------------------------------------------------------
            assertNotNull("The mapping instance must not be null", server);
            assertNotNull("The aliases map must not be null", server.aliases());

            // Verify the 'localhost' entry
            Server.Alias localhost = server.aliases().get("localhost");
            assertNotNull("Alias for 'localhost' must be present", localhost);
            assertEquals("localhost", localhost.host());
            assertEquals(8080, localhost.port());

            // Verify the 'prod' entry
            Server.Alias prod = server.aliases().get("prod");
            assertNotNull("Alias for 'prod' must be present", prod);
            assertEquals("prod.example.com", prod.host());
            assertEquals(9090, prod.port());

        } finally {
            // ----------------------------------------------------------------
            // 4. Clean up the registration to avoid side‑effects for other tests.
            // ----------------------------------------------------------------
            ConfigProviderResolver.instance()
                    .releaseConfig(config);
        }
    }
}
