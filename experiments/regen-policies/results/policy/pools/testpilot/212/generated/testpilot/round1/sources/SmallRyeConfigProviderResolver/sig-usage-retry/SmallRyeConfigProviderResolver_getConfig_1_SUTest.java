package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getConfig()}.
 *
 * The contract of {@code getConfig()} in SmallRye is to return a non‑null {@link Config}
 * instance and to return the same instance on subsequent invocations (i.e. it behaves
 * like a singleton per resolver instance). This test verifies both aspects.
 */
public class SmallRyeConfigProviderResolver_getConfig_1_SUTest {

    @Test
    public void testGetConfig() {
        // Arrange: create a fresh resolver instance.
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Act: obtain the Config twice.
        Config firstConfig = resolver.getConfig();
        Config secondConfig = resolver.getConfig();

        // Assert: the returned Config must never be null.
        assertNotNull("The first Config instance should not be null", firstConfig);
        assertNotNull("The second Config instance should not be null", secondConfig);

        // Assert: both calls must return the exact same Config object.
        assertThat("Subsequent calls to getConfig() must return the same instance",
                firstConfig, sameInstance(secondConfig));
    }
}
