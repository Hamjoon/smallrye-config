package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultSources_13_STest {

    @Test
    public void testGetDefaultSources() throws Exception {
        // Create a builder with the default configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Use reflection to access the protected getDefaultSources() method
        Method getDefaultSources = SmallRyeConfigBuilder.class.getDeclaredMethod("getDefaultSources");
        getDefaultSources.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) getDefaultSources.invoke(builder);

        // Basic sanity checks
        assertNotNull("The default sources list must not be null", sources);
        assertFalse("The default sources list must contain at least one source", sources.isEmpty());

        // Verify that a System Properties source is present
        boolean hasSystemProperties = sources.stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("system"));
        assertTrue("System properties ConfigSource should be present in the default sources", hasSystemProperties);

        // Verify that an Environment Variables source is present
        boolean hasEnv = sources.stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("environment")
                        || cs.getName().toLowerCase().contains("env"));
        assertTrue("Environment variables ConfigSource should be present in the default sources", hasEnv);
    }
}
