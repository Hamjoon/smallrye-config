package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SmallRyeConfigBuilder_discoverSources_7_SBTest {

    @Test
    public void testDiscoverSources() {
        // ----- prepare mocks -------------------------------------------------
        ConfigSource directSource = Mockito.mock(ConfigSource.class);

        ConfigSourceProvider provider = Mockito.mock(ConfigSourceProvider.class);
        ConfigSource providerSource = Mockito.mock(ConfigSource.class);
        Mockito.when(provider.getConfigSources(Mockito.any(ClassLoader.class)))
                .thenReturn(Arrays.asList(providerSource));

        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);

        // ServiceLoader for ConfigSource
        ServiceLoader<ConfigSource> csLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(csLoader.iterator()).thenReturn(Arrays.asList(directSource).iterator());

        // ServiceLoader for ConfigSourceProvider
        ServiceLoader<ConfigSourceProvider> providerLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(providerLoader.iterator()).thenReturn(Arrays.asList(provider).iterator());

        // ServiceLoader for ConfigSourceFactory
        ServiceLoader<ConfigSourceFactory> factoryLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(factoryLoader.iterator()).thenReturn(Arrays.asList(factory).iterator());

        // ----- mock static ServiceLoader.load --------------------------------
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(ConfigSource.class, Mockito.any(ClassLoader.class)))
                    .thenReturn(csLoader);
            mocked.when(() -> ServiceLoader.load(ConfigSourceProvider.class, Mockito.any(ClassLoader.class)))
                    .thenReturn(providerLoader);
            mocked.when(() -> ServiceLoader.load(ConfigSourceFactory.class, Mockito.any(ClassLoader.class)))
                    .thenReturn(factoryLoader);

            // ----- invoke the method under test --------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<ConfigSource> discovered = builder.discoverSources();

            // ----- verify results -----------------------------------------------
            assertEquals("Exactly three config sources should be discovered", 3, discovered.size());
            assertTrue("Direct ConfigSource must be present", discovered.contains(directSource));
            assertTrue("ConfigSource from provider must be present", discovered.contains(providerSource));
            // the third element is a ConfigurableConfigSource wrapping the factory
            assertThat("Last element must be a ConfigurableConfigSource",
                    discovered.get(2), instanceOf(SmallRyeConfigBuilder.ConfigurableConfigSource.class));
        }
    }
}
