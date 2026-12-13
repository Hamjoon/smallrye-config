package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.ConfigSourceCustomizer;   // <-- correct package
import java.util.Collections;
import java.util.ServiceLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests that {@link SmallRyeConfigBuilder#addDiscoveredCustomizers()} discovers
 * {@link ConfigSourceCustomizer} implementations via {@link ServiceLoader}
 * and registers them with the builder.
 */
public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SUTest {

    @Test
    public void testAddDiscoveredCustomizers() {
        // -----------------------------------------------------------------
        // Arrange – a mock ConfigSourceCustomizer that we expect to be added
        // -----------------------------------------------------------------
        ConfigSourceCustomizer discoveredCustomizer = Mockito.mock(ConfigSourceCustomizer.class);

        // Mock a ServiceLoader that returns the above customizer
        ServiceLoader<ConfigSourceCustomizer> mockedLoader = Mockito.mock(ServiceLoader.class);
        Mockito.when(mockedLoader.iterator())
                .thenReturn(Collections.singletonList(discoveredCustomizer).iterator());

        // Mock the static ServiceLoader.load(...) call used inside the builder
        try (MockedStatic<ServiceLoader> staticMock = Mockito.mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(ConfigSourceCustomizer.class,
                                                     Mockito.any(ClassLoader.class)))
                      .thenReturn(mockedLoader);

            // -----------------------------------------------------------------
            // Act – create a builder, spy on it and invoke addDiscoveredCustomizers()
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
            SmallRyeConfigBuilder builderSpy = Mockito.spy(realBuilder);

            // The method under test
            builderSpy.addDiscoveredCustomizers();

            // -----------------------------------------------------------------
            // Assert – verify that the builder registered the discovered customizer
            // -----------------------------------------------------------------
            // withCustomizers is a var‑args method; Mockito matches the exact array
            Mockito.verify(builderSpy).withCustomizers(Mockito.eq(discoveredCustomizer));
        }
    }
}
