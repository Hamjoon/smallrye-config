package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SystemPropertiesConfigSource;
import io.smallrye.config.EnvironmentVariablesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultSources_14_STest {

    /**
     * Subclass that exposes the protected {@code getDefaultSources()} method.
     */
    private static class ExposedBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> exposeDefaultSources() {
            return super.getDefaultSources();
        }
    }

    @Test
    public void testGetDefaultSources() {
        ExposedBuilder builder = new ExposedBuilder();

        // invoke the protected method via the subclass
        List<ConfigSource> sources = builder.exposeDefaultSources();

        // basic sanity checks
        assertNotNull("Default sources list must not be null", sources);
        assertFalse("Default sources list must not be empty", sources.isEmpty());

        // verify that a System Properties source is present
        boolean hasSystemProperties = sources.stream()
                .anyMatch(cs -> cs instanceof SystemPropertiesConfigSource);
        assertTrue("Default sources should contain a System Properties source", hasSystemProperties);

        // verify that an Environment Variables source is present
        boolean hasEnvVariables = sources.stream()
                .anyMatch(cs -> cs instanceof EnvironmentVariablesConfigSource);
        assertTrue("Default sources should contain an Environment Variables source", hasEnvVariables);
    }
}
