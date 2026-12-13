package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.SysPropConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getDefaultSources_13_SBTest {

    // Subclass that makes the protected method visible for testing
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> exposeDefaultSources() {
            return super.getDefaultSources();
        }
    }

    @Test
    public void testGetDefaultSources() {
        TestableBuilder builder = new TestableBuilder();

        List<ConfigSource> sources = builder.exposeDefaultSources();

        // The default list must contain at least the environment and system‑property sources
        assertThat("Default sources list should not be empty", sources, is(not(empty())));

        // Verify that an EnvConfigSource is present
        assertThat("EnvConfigSource should be present",
                sources, hasItem(instanceOf(EnvConfigSource.class)));

        // Verify that a SysPropConfigSource is present
        assertThat("SysPropConfigSource should be present",
                sources, hasItem(instanceOf(SysPropConfigSource.class)));
    }
}
