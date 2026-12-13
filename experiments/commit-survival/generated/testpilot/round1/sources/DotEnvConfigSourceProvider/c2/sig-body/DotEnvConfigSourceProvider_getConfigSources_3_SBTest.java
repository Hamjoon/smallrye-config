package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBTest {

    @Test
    public void testGetConfigSources() {
        // Arrange: create a provider with a dummy location
        String dummyLocation = "dummy-location";
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(dummyLocation);

        // Spy the provider so we can stub the protected loadConfigSources method
        DotEnvConfigSourceProvider spyProvider = Mockito.spy(provider);

        // Prepare a mock ConfigSource and the expected list
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        List<ConfigSource> expectedList = Collections.singletonList(mockSource);

        // Stub the loadConfigSources method to return the expected list regardless of arguments
        // The method signature is (String location, int ordinal, ClassLoader classLoader)
        Mockito.doReturn(expectedList)
                .when(spyProvider)
                .loadConfigSources(Mockito.eq(dummyLocation), Mockito.eq(295), Mockito.any(ClassLoader.class));

        // Act: invoke getConfigSources with a mock ClassLoader
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        List<ConfigSource> actualList = spyProvider.getConfigSources(mockClassLoader);

        // Assert: the returned list is exactly the stubbed list
        assertSame("The returned ConfigSource list should be the one provided by loadConfigSources",
                expectedList, actualList);
    }
}
