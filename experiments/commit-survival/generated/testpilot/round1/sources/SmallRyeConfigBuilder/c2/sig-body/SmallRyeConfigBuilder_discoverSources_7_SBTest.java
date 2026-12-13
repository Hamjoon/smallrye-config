package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceProvider;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;

/**
 * Tests the {@code discoverSources()} method of {@link SmallRyeConfigBuilder}.
 * The test replaces the {@link ServiceLoader} calls with mocks that return
 * a single {@link ConfigSource}, a single {@link ConfigSourceProvider} (which
 * itself returns a {@link ConfigSource}), and a single {@link ConfigSourceFactory}.
 * The expected result is a list containing three discovered sources.
 */
public class SmallRyeConfigBuilder_discoverSources_7_SBTest {

    @Test
    public void testDiscoverSources() {
        // ----- prepare mocks for the three service types -----
        ConfigSource directSource = Mockito.mock(ConfigSource.class);

        ConfigSourceProvider provider = Mockito.mock(ConfigSourceProvider.class);
        ConfigSource providerSource = Mockito.mock(ConfigSource.class);
        Mockito.when(provider.getConfigSources(Mockito.any(ClassLoader.class)))
               .thenReturn(Collections.singletonList(providerSource));

        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);

        // ServiceLoader for ConfigSource
        ServiceLoader<ConfigSource> csLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(csLoader.iterator()).thenReturn(Collections.singleton(directSource).iterator());

        // ServiceLoader for ConfigSourceProvider
        ServiceLoader<ConfigSourceProvider> providerLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(providerLoader.iterator()).thenReturn(Collections.singleton(provider).iterator());

        // ServiceLoader for ConfigSourceFactory
        ServiceLoader<ConfigSourceFactory> factoryLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(factoryLoader.iterator()).thenReturn(Collections.singleton(factory).iterator());

        // ----- mock static ServiceLoader.load calls -----
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(ConfigSource.class, Mockito.any(ClassLoader.class)))
                  .thenReturn(csLoader);
            mocked.when(() -> ServiceLoader.load(ConfigSourceProvider.class, Mockito.any(ClassLoader.class)))
                  .thenReturn(providerLoader);
            mocked.when(() -> ServiceLoader.load(ConfigSourceFactory.class, Mockito.any(ClassLoader.class)))
                  .thenReturn(factoryLoader);

            // ----- invoke the method under test -----
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<ConfigSource> discovered = builder.discoverSources();

            // ----- verify the result -----
            assertNotNull("discoverSources() must not return null", discovered);
            // we expect three sources: one direct, one from provider, one from factory
            assertEquals("Unexpected number of discovered ConfigSources", 3, discovered.size());
            // ensure the list contains the mocked instances (order is not guaranteed)
            assertTrue("Direct ConfigSource not found", discovered.contains(directSource));
            assertTrue("Provider ConfigSource not found", discovered.contains(providerSource));
            // the source created from the factory is a ConfigurableConfigSource, which we cannot
            // reference directly; we only verify that the total count matches.
        }
    }
}
