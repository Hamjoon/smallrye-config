package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigProviderResolver_releaseConfig_7_STest {

    @Test
    public void testReleaseConfig() {
        // Arrange: create a resolver and obtain a Config instance for the current ClassLoader
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        Config firstConfig = resolver.getConfig(classLoader);
        assertNotNull("First config should not be null", firstConfig);

        // Act: release the Config associated with the ClassLoader
        resolver.releaseConfig(classLoader);

        // Assert: a subsequent call to getConfig should return a new Config instance,
        // not the one that was previously cached.
        Config secondConfig = resolver.getConfig(classLoader);
        assertNotNull("Second config should not be null", secondConfig);
        assertThat("Config instance should be recreated after release", secondConfig, is(not(sameInstance(firstConfig))));
    }
}
