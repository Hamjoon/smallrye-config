package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBTest {

    /**
     * Verifies that {@link DotEnvConfigSourceProvider#getConfigSources(ClassLoader)} delegates to
     * {@code loadConfigSources(String, int, ClassLoader)} with the expected arguments:
     * <ul>
     *   <li>the {@code location} field value</li>
     *   <li>the hard‑coded ordinal {@code 295}</li>
     *   <li>the {@code ClassLoader} supplied to the method</li>
     * </ul>
     * The overridden {@code loadConfigSources} simply records the arguments and returns an empty list,
     * allowing us to assert the delegation behaviour without needing any real .env files.
     */
    @Test
    public void testGetConfigSources() throws Exception {
        // Arrange – create a provider that records the arguments passed to loadConfigSources
        class RecordingProvider extends DotEnvConfigSourceProvider {
            String capturedLocation;
            int capturedOrdinal;
            ClassLoader capturedClassLoader;

            @Override
            protected List<ConfigSource> loadConfigSources(String location, int ordinal, ClassLoader classLoader) {
                this.capturedLocation = location;
                this.capturedOrdinal = ordinal;
                this.capturedClassLoader = classLoader;
                // Return an empty list – the actual content is irrelevant for this test
                return Collections.emptyList();
            }
        }

        RecordingProvider provider = new RecordingProvider();

        // Use reflection to set the private 'location' field to a known value
        Field locationField = DotEnvConfigSourceProvider.class.getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(provider, "my-test.env");

        // Mock a ClassLoader to pass into the method
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act – invoke the method under test
        List<ConfigSource> result = provider.getConfigSources(mockClassLoader);

        // Assert – verify delegation arguments
        assertEquals("my-test.env", provider.capturedLocation);
        assertEquals(295, provider.capturedOrdinal);
        assertSame(mockClassLoader, provider.capturedClassLoader);

        // The overridden method returns an empty list, so the result should be empty as well
        assertTrue("Resulting config source list should be empty", result.isEmpty());
    }
}
