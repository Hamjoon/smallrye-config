package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_propertiesSources_7_SBTest {

    @Test
    public void testPropertiesSources() {
        // Arrange
        String location = "dummy-location.properties";
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // Mock a ConfigSource and a list containing it
        ConfigSource mockConfigSource = Mockito.mock(ConfigSource.class);
        List<ConfigSource> expectedList = Collections.singletonList(mockConfigSource);

        // Mock a PropertiesConfigSourceProvider (which implements ConfigSourceProvider)
        // and stub its getConfigSources method
        PropertiesConfigSourceProvider mockProvider = Mockito.mock(PropertiesConfigSourceProvider.class);
        Mockito.when(mockProvider.getConfigSources(classLoader)).thenReturn(expectedList);

        // Mock the static method PropertiesConfigSourceProvider.resource(...)
        try (MockedStatic<PropertiesConfigSourceProvider> mockedStatic = Mockito.mockStatic(PropertiesConfigSourceProvider.class)) {
            // When resource(...) is called, return our mock provider
            mockedStatic.when(() -> PropertiesConfigSourceProvider.resource(location, classLoader))
                        .thenReturn(mockProvider);

            // Act
            List<ConfigSource> actualList = PropertiesConfigSourceProvider.propertiesSources(location, classLoader);

            // Assert
            assertSame("The returned list should be the one provided by the mocked ConfigSourceProvider",
                       expectedList, actualList);
        }
    }
}
