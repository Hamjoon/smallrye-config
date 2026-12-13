package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.common.utils.StringUtil;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 */
public class ConfigMappingLoader_getConfigMapping_2_SUTest {

    // -----------------------------------------------------------------------
    // Test configuration mapping interface
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "server")
    public interface Server {
        String host();

        int port();

        @WithParentName
        Map<String, Alias> aliases();

        interface Alias {
            String url();
        }
    }

    @Test
    public void testGetConfigMapping() {
        // -------------------------------------------------------------------
        // 1. Build a SmallRyeConfig instance with a few properties
        // -------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("server.host", "localhost");
        props.put("server.port", "8080");
        props.put("server.aliases.localhost.url", "http://localhost");
        props.put("server.aliases.any.url", "http://any");

        // Use an anonymous ConfigSource instead of the missing MapPropertySource
        ConfigSource mapConfigSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test";
            }

            @Override
            public int getOrdinal() {
                // Default ordinal for map‑based sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapConfigSource)
                .build();

        // -------------------------------------------------------------------
        // 2. Register the config so that ConfigProviderResolver returns it
        // -------------------------------------------------------------------
        ConfigProviderResolver resolver = ConfigProviderResolver.instance();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(config, cl);

        try {
            // ----------------------------------------------------------------
            // 3. Invoke the method under test
            // ----------------------------------------------------------------
            Server server = ConfigMappingLoader.getConfigMapping(Server.class);

            // ----------------------------------------------------------------
            // 4. Verify the mapping values
            // ----------------------------------------------------------------
            assertNotNull("Server mapping must not be null", server);
            assertEquals("localhost", server.host());
            assertEquals(8080, server.port());

            Map<String, Server.Alias> aliases = server.aliases();
            assertNotNull("Aliases map must not be null", aliases);
            assertEquals(2, aliases.size());

            Server.Alias localhostAlias = aliases.get("localhost");
            assertNotNull("Alias for 'localhost' must exist", localhostAlias);
            assertEquals("http://localhost", localhostAlias.url());

            Server.Alias anyAlias = aliases.get("any");
            assertNotNull("Alias for 'any' must exist", anyAlias);
            assertEquals("http://any", anyAlias.url());
        } finally {
            // ----------------------------------------------------------------
            // 5. Clean up the registration to avoid side‑effects for other tests
            // ----------------------------------------------------------------
            resolver.releaseConfig(config);
        }
    }
}
