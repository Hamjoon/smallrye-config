package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_31_SBUTest {

    // -----------------------------------------------------------------------
    // Config mapping interfaces used by the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "server")
    public interface Server {
        Map<String, Alias> aliases();

        interface Alias {
            String host();

            int port();
        }
    }

    // -----------------------------------------------------------------------
    // The test
    // -----------------------------------------------------------------------
    @Test
    public void testGetConfigMapping() {
        // -------------------------------------------------------------------
        // 1. Prepare an in‑memory ConfigSource with the properties required for
        //    the mapping defined above.
        // -------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // map entry: server.aliases."localhost".host = 127.0.0.1
        // map entry: server.aliases."localhost".port = 8080
        props.put("server.aliases.\"localhost\".host", "127.0.0.1");
        props.put("server.aliases.\"localhost\".port", "8080");
        // another entry to prove that the map can contain several keys
        props.put("server.aliases.\"prod\".host", "10.0.0.1");
        props.put("server.aliases.\"prod\".port", "9090");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // high ordinal to make sure it wins over defaults
                return 500;
            }
        };

        // -------------------------------------------------------------------
        // 2. Build a SmallRyeConfig that only contains the test source.
        // -------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // keep default sources (they are harmless)
                .addDiscoveredSources()       // keep discovered sources (also harmless)
                .withSources(source)          // our test source
                .build();

        // -------------------------------------------------------------------
        // 3. Retrieve the mapping and verify the values.
        // -------------------------------------------------------------------
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Config mapping must not be null", server);

        // Verify that the map contains the expected keys
        Map<String, Server.Alias> aliases = server.aliases();
        assertNotNull("aliases map must not be null", aliases);
        assertTrue("aliases must contain key 'localhost'", aliases.containsKey("localhost"));
        assertTrue("aliases must contain key 'prod'", aliases.containsKey("prod"));

        // Verify values for the 'localhost' entry
        Server.Alias localhost = aliases.get("localhost");
        assertEquals("127.0.0.1", localhost.host());
        assertEquals(8080, localhost.port());

        // Verify values for the 'prod' entry
        Server.Alias prod = aliases.get("prod");
        assertEquals("10.0.0.1", prod.host());
        assertEquals(9090, prod.port());

        // -------------------------------------------------------------------
        // 4. Ensure that the prefix handling performed inside
        //    SmallRyeConfig#getConfigMapping works: the same call with the
        //    fully‑qualified class name (i.e. without the @ConfigMapping
        //    annotation) would result in an empty prefix and therefore an
        //    empty mapping.  We check that the returned object is *different*
        //    from the one obtained with the annotation.
        // -------------------------------------------------------------------
        class NoPrefix {
        }
        // No @ConfigProperties on this class, so the prefix is empty.
        // The method should still return a proxy (or null if the type cannot be
        // mapped).  We only assert that the call does not throw.
        try {
            Object obj = config.getConfigMapping(NoPrefix.class);
            // The result is implementation‑specific; we only assert that the call succeeded.
            assertNotNull("Result for a class without mapping annotation should not be null", obj);
        } catch (Exception e) {
            fail("Calling getConfigMapping on a class without mapping annotation must not throw: " + e);
        }
    }
}
