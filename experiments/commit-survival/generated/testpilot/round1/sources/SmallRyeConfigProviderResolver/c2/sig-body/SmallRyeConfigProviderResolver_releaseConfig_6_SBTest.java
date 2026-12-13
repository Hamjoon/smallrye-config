package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#releaseConfig(Config)}.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_6_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Arrange: create resolver and inject a mock Config into its internal map
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Access the private field `configsForClassLoader`
        Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> configsMap = (Map<ClassLoader, Config>) field.get(resolver);

        // Put the mock config into the map
        configsMap.put(cl, mockConfig);
        assertThat("Pre‑condition: map should contain the mock config", configsMap.values(), hasItem(mockConfig));

        // Act: release the config
        resolver.releaseConfig(mockConfig);

        // Assert: the config should have been removed
        assertThat("After release, map should no longer contain the mock config", configsMap.values(), not(hasItem(mockConfig)));
        assertTrue("Map should be empty after releasing the only entry", configsMap.isEmpty());

        // Additional check: releasing a config that is not present does not throw and leaves map unchanged
        Config anotherMock = Mockito.mock(Config.class);
        resolver.releaseConfig(anotherMock); // should be a no‑op
        assertTrue("Map should remain empty after releasing a non‑existent config", configsMap.isEmpty());
    }
}
