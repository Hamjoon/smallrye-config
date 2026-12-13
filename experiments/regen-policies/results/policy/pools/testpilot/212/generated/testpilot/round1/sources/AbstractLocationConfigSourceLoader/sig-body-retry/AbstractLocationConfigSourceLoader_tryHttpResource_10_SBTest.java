package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryHttpResource_10_SBTest {

    /**
     * Tests {@code AbstractLocationConfigSourceLoader#tryHttpResource(URI,int)} for both a
     * URI with a supported extension and a URI with an unsupported extension.
     *
     * <p>The test uses a concrete subclass that overrides the protected helper methods
     * {@code validExtension}, {@code loadConfigSource} and {@code profileConfigSourceFactory}
     * so that the behaviour can be observed without performing any real I/O.</p>
     */
    @Test
    public void testTryHttpResource() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a concrete loader that records the ConfigSource objects it
        // creates and pretends that only *.properties files are supported.
        // --------------------------------------------------------------------
        class TestLoader extends AbstractLocationConfigSourceLoader {
            ConfigSource mainMock;
            ConfigSource profileMock;

            @Override
            protected boolean validExtension(String path) {
                // Only ".properties" is considered a valid extension for the test.
                return path != null && path.endsWith(".properties");
            }

            @Override
            protected ConfigSource loadConfigSource(URI uri, int ordinal) {
                // Return a mock ConfigSource and remember it for later assertions.
                mainMock = Mockito.mock(ConfigSource.class);
                Mockito.when(mainMock.getOrdinal()).thenReturn(ordinal);
                return mainMock;
            }

            @Override
            protected ConfigSource profileConfigSourceFactory(URI uri, int ordinal) {
                // Return a second mock ConfigSource and remember it.
                profileMock = Mockito.mock(ConfigSource.class);
                Mockito.when(profileMock.getOrdinal()).thenReturn(ordinal);
                return profileMock;
            }
        }

        TestLoader loader = new TestLoader();

        // --------------------------------------------------------------------
        // Act – invoke the method with a URI that has a supported extension.
        // --------------------------------------------------------------------
        URI validUri = new URI("http://example.com/config.properties");
        int ordinal = 123;
        List<ConfigSource> validResult = loader.tryHttpResource(validUri, ordinal);

        // --------------------------------------------------------------------
        // Assert – we expect two ConfigSource objects: the main source and the
        // profile source, in that order.
        // --------------------------------------------------------------------
        assertEquals("A valid extension should produce two ConfigSources", 2, validResult.size());
        assertSame("The first ConfigSource must be the one returned by loadConfigSource",
                loader.mainMock, validResult.get(0));
        assertSame("The second ConfigSource must be the one returned by profileConfigSourceFactory",
                loader.profileMock, validResult.get(1));
        assertEquals("Ordinal of the main source must match the supplied ordinal",
                ordinal, validResult.get(0).getOrdinal());
        assertEquals("Ordinal of the profile source must match the supplied ordinal",
                ordinal, validResult.get(1).getOrdinal());

        // --------------------------------------------------------------------
        // Act – invoke the method with a URI that has an unsupported extension.
        // --------------------------------------------------------------------
        URI invalidUri = new URI("http://example.com/config.txt");
        List<ConfigSource> invalidResult = loader.tryHttpResource(invalidUri, ordinal);

        // --------------------------------------------------------------------
        // Assert – no ConfigSource objects should be returned.
        // --------------------------------------------------------------------
        assertTrue("An invalid extension should result an empty list", invalidResult.isEmpty());
    }
}
