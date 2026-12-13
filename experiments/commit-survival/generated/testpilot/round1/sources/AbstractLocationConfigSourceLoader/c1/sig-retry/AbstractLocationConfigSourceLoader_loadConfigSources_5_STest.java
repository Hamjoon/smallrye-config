package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.URL;
import java.util.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_5_STest {

    // Simple concrete loader that creates a ConfigSource whose name encodes the URL it was given.
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return new ConfigSource() {
                @Override
                public String getName() {
                    return "source-" + url.toString();
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }
            };
        }
    }

    @Test
    public void testLoadConfigSources() throws IOException {
        // Arrange – two locations, the first resolves to two URLs, the second resolves to none.
        String[] locations = new String[] { "locationOne", "locationTwo" };
        int expectedOrdinal = 42;

        URL urlA = new URL("file:/tmp/configA.properties");
        URL urlB = new URL("file:/tmp/configB.properties");

        ClassLoader mockClassLoader = mock(ClassLoader.class);
        // locationOne -> two resources
        when(mockClassLoader.getResources("locationOne"))
                .thenReturn(Collections.enumeration(Arrays.asList(urlA, urlB)));
        // locationTwo -> empty enumeration
        when(mockClassLoader.getResources("locationTwo"))
                .thenReturn(Collections.emptyEnumeration());

        TestLoader loader = new TestLoader();

        // Act
        List<ConfigSource> result = loader.loadConfigSources(locations, expectedOrdinal, mockClassLoader);

        // Assert – we should have exactly two ConfigSources, one per URL returned for locationOne.
        assertThat(result, Matchers.hasSize(2));

        // Verify that each ConfigSource reflects the URL it was created from and the supplied ordinal.
        ConfigSource cs0 = result.get(0);
        ConfigSource cs1 = result.get(1);

        // The order of enumeration is preserved, so first should correspond to urlA, second to urlB.
        assertEquals("source-" + urlA.toString(), cs0.getName());
        assertEquals("source-" + urlB.toString(), cs1.getName());

        assertEquals(expectedOrdinal, cs0.getOrdinal());
        assertEquals(expectedOrdinal, cs1.getOrdinal());

        // Verify that the class loader was asked for resources exactly once per location.
        verify(mockClassLoader, times(1)).getResources("locationOne");
        verify(mockClassLoader, times(1)).getResources("locationTwo");
        verifyNoMoreInteractions(mockClassLoader);
    }
}
