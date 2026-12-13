package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;          // <-- fixed import
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_33_SUTest {

    // -----------------------------------------------------------------------
    // Config mapping interfaces used by the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "unused") // prefix is overridden by the method argument
    public interface Server {
        Map<String, Alias> aliases();
    }

    public interface Alias {
        String host();

        int port();
    }

    // -----------------------------------------------------------------------
    // Test
    // -----------------------------------------------------------------------
    @Test
    public void testGetConfigMapping() {
        // ---------------------------------------------------------------
        // 1. Prepare a set of configuration properties with a custom prefix
        // ---------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.aliases.localhost.host", "localhost");
        props.put("my.prefix.aliases.localhost.port", "8080");
        props.put("my.prefix.aliases.prod.host", "prodhost");
        props.put("my.prefix.aliases.prod.port", "80");

        // ---------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that knows about the mapping
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", props)) // <-- fixed usage
                .withMapping(Server.class)          // register the mapping interface
                .build();

        // ---------------------------------------------------------------
        // 3. Retrieve the mapping using the explicit prefix argument
        // ---------------------------------------------------------------
        Server server = config.getConfigMapping(Server.class, "my.prefix");

        // ---------------------------------------------------------------
        // 4. Verify that the mapping is correctly populated
        // ---------------------------------------------------------------
        assertNotNull("The Server mapping must not be null", server);
        assertNotNull("The aliases map must not be null", server.aliases());

        Alias localhost = server.aliases().get("localhost");
        assertNotNull("Alias for 'localhost' must be present", localhost);
        assertThat(localhost.host(), Matchers.is("localhost"));
        assertThat(localhost.port(), Matchers.is(8080));

        Alias prod = server.aliases().get("prod");
        assertNotNull("Alias for 'prod' must be present", prod);
        assertThat(prod.host(), Matchers.is("prodhost"));
        assertThat(prod.port(), Matchers.is(80));
    }
}
