package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_STest {

    @Test
    public void testAddDefaultSources() {
        // Build a configuration with the default sources added
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultSources();               // the method under test
        SmallRyeConfig config = builder.build();

        // Collect the names of all config sources that were registered
        List<String> sourceNames = new ArrayList<>();
        for (ConfigSource cs : config.getConfigSources()) {
            sourceNames.add(cs.getName());
        }

        // Verify that the well‑known default sources are present.
        // The exact names are implementation‑specific but they contain the
        // substrings "System properties" and "Environment variables".
        boolean hasSystemProperties = sourceNames.stream()
                .anyMatch(name -> name.toLowerCase().contains("system properties"));
        boolean hasEnvVariables = sourceNames.stream()
                .anyMatch(name -> name.toLowerCase().contains("environment variables"));

        assertTrue("System properties source should be present when addDefaultSources() is called", hasSystemProperties);
        assertTrue("Environment variables source should be present when addDefaultSources() is called", hasEnvVariables);
    }
}
