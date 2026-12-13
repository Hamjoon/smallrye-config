package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_32_SUTest {

    @ConfigMapping(prefix = "ignored") // the prefix should be overridden by the argument to withMapping
    public interface ServerConfig {
        int port();

        String host();
    }

    @Test
    public void testWithMapping() {
        // -----------------------------------------------------------------
        // 1. Prepare a Properties source that contains the configuration we
        //    want to map.  The keys use the prefix we will pass to
        //    withMapping (\"my\").
        // -----------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("my.port", "8080");
        props.setProperty("my.host", "localhost");

        // -----------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance, adding the Properties source
        //    and registering the mapping with an explicit prefix.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props)
                        .getConfigSources(Thread.currentThread().getContextClassLoader()))
                .withMapping(ServerConfig.class, "my") // <-- method under test
                .build();

        // -----------------------------------------------------------------
        // 3. Retrieve the mapping and verify that the values are correctly
        //    bound.  The mapping must respect the prefix supplied to
        //    withMapping, not the one declared on the @ConfigMapping
        //    annotation (which is deliberately set to a different value).
        // -----------------------------------------------------------------
        ServerConfig server = config.getConfigMapping(ServerConfig.class);
        assertNotNull("Mapping should not be null", server);
        assertEquals("Port should be read from my.port", 8080, server.port());
        assertEquals("Host should be read from my.host", "localhost", server.host());
    }
}
