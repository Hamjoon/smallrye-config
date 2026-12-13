package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getSystemSources_15_STest {

    /**
     * Subclass that exposes the protected {@code getSystemSources()} method as public.
     */
    private static class ExposedBuilder extends SmallRyeConfigBuilder {
        public List<ConfigSource> getSystemSourcesPublic() {
            return super.getSystemSources();
        }
    }

    @Test
    public void testGetSystemSources() {
        ExposedBuilder builder = new ExposedBuilder();

        // Invoke the protected method via the public wrapper
        List<ConfigSource> systemSources = builder.getSystemSourcesPublic();

        // Basic sanity checks
        assertNotNull("System sources list must not be null", systemSources);
        assertFalse("System sources list must contain at least one source", systemSources.isEmpty());

        // Verify that a source representing Java system properties is present.
        // Instead of relying on the ConfigSource name (which may vary across implementations),
        // we check that at least one source contains a well‑known system property such as
        // \"java.version\". This property is guaranteed to be present in the JVM system
        // properties and is not typically provided by other default sources (e.g., env vars).
        boolean hasSystemProperties = systemSources.stream()
                .anyMatch(cs -> cs.getProperties().containsKey("java.version"));
        assertTrue("System sources should contain a ConfigSource that provides Java system properties", hasSystemProperties);
    }
}
