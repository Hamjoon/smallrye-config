package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests that {@link SmallRyeConfigBuilder#addDiscoveredSources()} correctly discovers
 * {@link ConfigSourceProvider} implementations via {@link ServiceLoader} and adds the
 * {@link ConfigSource}s they provide to the resulting {@link SmallRyeConfig}.
 */
public class SmallRyeConfigBuilder_addDiscoveredSources_2_STest {

    @Test
    public void testAddDiscoveredSources() {
        // Mock a ConfigSource that will be returned by our mock provider
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("test-source");
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getProperties()).thenReturn(Collections.emptyMap());

        // Mock a ConfigSourceProvider that returns the mock ConfigSource
        ConfigSourceProvider mockProvider = Mockito.mock(ConfigSourceProvider.class);
        Mockito.when(mockProvider.getConfigSources(any(ClassLoader.class)))
                .thenReturn(Collections.singletonList(mockSource));

        // Mock the static ServiceLoader.load(...) calls used by SmallRyeConfigBuilder
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            // For ConfigSourceProvider discovery return our mock provider
            mocked.when(() -> ServiceLoader.load(ConfigSourceProvider.class, any(ClassLoader.class)))
                    .thenReturn(Collections.singleton(mockProvider));

            // For other discovery types return empty iterables to avoid side‑effects
            mocked.when(() -> ServiceLoader.load(ConfigSource.class, any(ClassLoader.class)))
                    .thenReturn(Collections.emptyList());
            mocked.when(() -> ServiceLoader.load(ConfigSourceInterceptorFactory.class, any(ClassLoader.class)))
                    .thenReturn(Collections.emptyList());

            // Build the configuration using the builder under test
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            builder.addDiscoveredSources(); // method under test
            SmallRyeConfig config = builder.build();

            // Verify that the config contains the discovered mock source
            List<ConfigSource> sources = config.getConfigSources();
            boolean containsMock = sources.stream()
                    .anyMatch(cs -> "test-source".equals(cs.getName()));
            assertTrue("Discovered ConfigSource should be present in the built config", containsMock);
        }
    }
}
