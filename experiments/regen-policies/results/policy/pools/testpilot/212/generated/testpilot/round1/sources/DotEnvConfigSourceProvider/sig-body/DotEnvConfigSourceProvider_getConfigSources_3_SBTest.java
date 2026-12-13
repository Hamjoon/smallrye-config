package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // Create a real provider instance
        DotEnvConfigSourceProvider realProvider = new DotEnvConfigSourceProvider();

        // Force the private 'location' field to a known value
        Field locationField = DotEnvConfigSourceProvider.class.getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(realProvider, "my-test.env");

        // Spy the provider so we can stub the protected loadConfigSources method
        DotEnvConfigSourceProvider providerSpy = Mockito.spy(realProvider);

        // Prepare a stubbed list to be returned from loadConfigSources
        List<ConfigSource> stubbedList = Collections.emptyList();

        // Stub the protected method (using doReturn because the method is not public)
        doReturn(stubbedList)
                .when(providerSpy)
                .loadConfigSources(eq("my-test.env"), eq(295), any(ClassLoader.class));

        // Mock a ClassLoader to pass to the method under test
        ClassLoader mockClassLoader = mock(ClassLoader.class);

        // Invoke the method under test
        List<ConfigSource> result = providerSpy.getConfigSources(mockClassLoader);

        // Verify that loadConfigSources was called with the expected arguments
        verify(providerSpy, times(1)).loadConfigSources(eq("my-test.env"), eq(295), eq(mockClassLoader));

        // Assert that the result is exactly the stubbed list
        assertSame("The returned list should be the stubbed list from loadConfigSources", stubbedList, result);
    }
}
