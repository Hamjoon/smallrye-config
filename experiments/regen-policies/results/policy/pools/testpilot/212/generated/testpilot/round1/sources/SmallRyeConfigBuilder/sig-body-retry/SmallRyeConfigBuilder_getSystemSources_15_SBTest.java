package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SysPropConfigSource;
import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;   // fixed import
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getSystemSources_15_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        public List<ConfigSource> getSystemSourcesPublic() {
            return super.getSystemSources();
        }
    }

    @Test
    public void testGetSystemSources() {
        TestableBuilder builder = new TestableBuilder();
        List<ConfigSource> sources = builder.getSystemSourcesPublic();

        // basic sanity checks
        assertNotNull("System sources list should not be null", sources);
        assertTrue("System sources list should contain at least two entries", sources.size() >= 2);

        // verify presence of the standard system sources
        boolean hasSysProp = sources.stream().anyMatch(s -> s instanceof SysPropConfigSource);
        boolean hasEnv = sources.stream().anyMatch(s -> s instanceof EnvConfigSource);

        assertTrue("System sources should contain a SysPropConfigSource", hasSysProp);
        assertTrue("System sources should contain an EnvConfigSource", hasEnv);

        // optional: ensure that any DotEnv sources (if present) are instances of ConfigSource
        sources.stream()
               .filter(s -> !(s instanceof SysPropConfigSource) && !(s instanceof EnvConfigSource))
               .forEach(s -> assertTrue("Additional system source should be a ConfigSource", s instanceof ConfigSource));
    }
}
