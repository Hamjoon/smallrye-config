package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_32_SUTest {

    // -----------------------------------------------------------------------
    // Config mapping interfaces used by the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "unused") // prefix is overridden in the test call
    public interface Server {
        @WithDefault("8080")
        int port();

        Map<String, Alias> aliases();
    }

    @ConfigMapping
    public interface Alias {
        String host();

        @WithDefault("0")
        int port();
    }

    // -----------------------------------------------------------------------
    // Test
    // -----------------------------------------------------------------------
    @Test
    public void testGetConfigMapping() {
        // Build a SmallRyeConfig with a known set of properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(
                        // In‑memory source with the required properties
                        new ConfigSource() {
                            private final Map<String, String> props = Map.of(
                                    "my.server.port", "9090",
                                    "my.server.aliases.foo.host", "foo.com",
                                    "my.server.aliases.foo.port", "1234",
                                    "my.server.aliases.bar.host", "bar.org",
                                    "my.server.aliases.bar.port", "5678"
                            );

                            @Override
                            public Map<String, String> getProperties() {
                                return props;
                            }

                            @Override
                            public String getValue(String key) {
                                return props.get(key);
                            }

                            @Override
                            public String getName() {
                                return "test-source";
                            }

                            @Override
                            public int getOrdinal() {
                                return 100;
                            }
                        }
                )
                .build();

        // Retrieve the mapping using an explicit prefix
        Server server = config.getConfigMapping(Server.class, "my.server");

        // Verify simple scalar property
        assertEquals(9090, server.port());

        // Verify map of nested config mappings
        Map<String, Alias> aliases = server.aliases();
        assertThat(aliases.keySet(), Matchers.containsInAnyOrder("foo", "bar"));

        Alias foo = aliases.get("foo");
        assertNotNull(foo);
        assertEquals("foo.com", foo.host());
        assertEquals(1234, foo.port());

        Alias bar = aliases.get("bar");
        assertNotNull(bar);
        assertEquals("bar.org", bar.host());
        assertEquals(5678, bar.port());
    }
}
