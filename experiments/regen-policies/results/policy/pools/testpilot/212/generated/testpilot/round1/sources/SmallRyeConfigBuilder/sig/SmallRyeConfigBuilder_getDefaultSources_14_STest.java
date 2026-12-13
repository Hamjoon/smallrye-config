package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SystemPropertiesConfigSource;
import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultSources_14_STest {

    @Test
    public void testGetDefaultSources() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the protected getDefaultSources() method via reflection
        Method getDefaultSources = SmallRyeConfigBuilder.class.getDeclaredMethod("getDefaultSources");
        getDefaultSources.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) getDefaultSources.invoke(builder);

        // Basic sanity checks
        assertNotNull("Default sources list must not be null", sources);
        assertFalse("Default sources list must not be empty", sources.isEmpty());

        // Verify that the expected default config sources are present
        boolean hasSystemProperties = sources.stream()
                .anyMatch(s -> s instanceof SystemPropertiesConfigSource);
        boolean hasEnv = sources.stream()
                .anyMatch(s -> s instanceof EnvConfigSource);

        assertTrue("Default sources should contain SystemPropertiesConfigSource", hasSystemProperties);
        assertTrue("Default sources should contain EnvConfigSource", hasEnv);
    }
}
