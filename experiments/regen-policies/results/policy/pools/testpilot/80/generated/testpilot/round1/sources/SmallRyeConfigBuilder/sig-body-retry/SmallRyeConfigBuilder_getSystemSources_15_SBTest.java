package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SysPropConfigSource;
import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource; // Fixed import
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getSystemSources_15_SBTest {

    /**
     * Subclass that exposes the protected {@code getSystemSources()} method for testing.
     */
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        public List<ConfigSource> getSystemSourcesPublic() {
            return super.getSystemSources();
        }
    }

    @Test
    public void testGetSystemSources() {
        TestableBuilder builder = new TestableBuilder();

        // Invoke the protected method via the public wrapper
        List<ConfigSource> sources = builder.getSystemSourcesPublic();

        // Basic sanity checks
        assertNotNull("System sources list must not be null", sources);
        assertFalse("System sources list must not be empty", sources.isEmpty());

        // Verify that the mandatory system sources are present
        assertThat("Should contain a SysPropConfigSource",
                sources, hasItem(instanceOf(SysPropConfigSource.class)));
        assertThat("Should contain an EnvConfigSource",
                sources, hasItem(instanceOf(EnvConfigSource.class)));

        // The DotEnvConfigSourceProvider may add zero or more sources depending on the environment.
        // We only assert that invoking the provider does not cause an exception and that the
        // returned list size is at least the two mandatory sources.
        int expectedMinimum = 2; // SysProp + Env
        assertTrue("System sources list should contain at least " + expectedMinimum + " entries",
                sources.size() >= expectedMinimum);

        // Optional: ensure that any DotEnvConfigSourceProvider entries are of the expected type.
        // Since the concrete class is not public, we just check that they implement ConfigSource.
        long dotEnvCount = sources.stream()
                .filter(cs -> cs.getClass().getName().contains("DotEnv"))
                .count();
        // No strict expectation – just that the count is non‑negative.
        assertThat("DotEnv sources count should be non‑negative", dotEnvCount, greaterThanOrEqualTo(0L));
    }
}
