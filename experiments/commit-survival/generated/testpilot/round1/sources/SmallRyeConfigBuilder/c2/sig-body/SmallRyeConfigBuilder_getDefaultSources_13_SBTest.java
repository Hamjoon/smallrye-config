package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.SysPropConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultSources_13_SBTest {

    /**
     * Subclass that makes the protected {@code getDefaultSources()} method visible for testing.
     */
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> exposeDefaultSources() {
            return super.getDefaultSources();
        }
    }

    @Test
    public void testGetDefaultSources() {
        TestableBuilder builder = new TestableBuilder();

        // invoke the protected method via the subclass helper
        List<ConfigSource> sources = builder.exposeDefaultSources();

        // basic sanity checks
        assertNotNull("Default sources list must not be null", sources);
        assertTrue("Default sources list must contain at least two entries", sources.size() >= 2);

        // verify that an EnvConfigSource is present
        boolean hasEnv = sources.stream().anyMatch(s -> s instanceof EnvConfigSource);
        assertTrue("Default sources must contain an EnvConfigSource", hasEnv);

        // verify that a SysPropConfigSource is present
        boolean hasSysProp = sources.stream().anyMatch(s -> s instanceof SysPropConfigSource);
        assertTrue("Default sources must contain a SysPropConfigSource", hasSysProp);
    }
}
