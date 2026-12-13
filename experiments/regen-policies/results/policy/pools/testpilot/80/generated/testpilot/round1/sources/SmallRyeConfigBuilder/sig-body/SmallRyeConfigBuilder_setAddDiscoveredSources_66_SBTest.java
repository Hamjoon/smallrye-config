package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.Converters;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.PropertiesConfigSourceLoader;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_66_SBTest {

    @Test
    public void testSetAddDiscoveredSources() throws Exception {
        // Create a new builder instance (default addDiscoveredSources = true)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Disable discovered sources
        builder.setAddDiscoveredSources(false);

        // Use reflection to verify the private field was updated
        Field addDiscoveredSourcesField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        addDiscoveredSourcesField.setAccessible(true);
        assertFalse("addDiscoveredSources should be false after disabling", (Boolean) addDiscoveredSourcesField.get(builder));

        // Re‑enable discovered sources
        builder.setAddDiscoveredSources(true);
        assertTrue("addDiscoveredSources should be true after re‑enabling", (Boolean) addDiscoveredSourcesField.get(builder));
    }
}
