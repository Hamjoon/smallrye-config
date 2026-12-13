package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_SBTest {

    /**
     * Tests that {@code fallbackToUnknownProtocol} correctly loads a resource whose
     * file name has a supported extension and returns a list containing the main
     * {@link ConfigSource} and a {@link ConfigurableConfigSource} for profile handling.
     */
    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // URI that will be looked up via the ClassLoader
        final URI testUri = new URI("test.properties");
        // Mock URL that represents the found resource
        final URL resourceUrl = new URL("file:/some/path/test.properties");
        // Mock ClassLoader that returns the above URL when asked for the resource
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Enumeration<URL> resourcesEnum = Collections.enumeration(Collections.singletonList(resourceUrl));
        Mockito.when(mockClassLoader.getResources(testUri.toString())).thenReturn(resourcesEnum);
        // The ordinal we will pass to the method
        final int ordinal = 123;

        // ----- Create a concrete loader ---------------------------------------
        // Minimal concrete implementation of the abstract class – only the abstract
        // methods required for the test are overridden.
        class TestLoader extends AbstractLocationConfigSourceLoader {
            @Override
            protected List<String> getFileExtensions() {
                return Collections.singletonList("properties");
            }

            @Override
            protected boolean validExtension(String fileName) {
                return fileName != null && fileName.endsWith(".properties");
            }

            @Override
            protected ConfigSource loadConfigSourceInternal(URL url, int ord) {
                // Return a mock ConfigSource that reports the supplied ordinal
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getOrdinal()).thenReturn(ord);
                Mockito.when(cs.getName()).thenReturn("main-source");
                return cs;
            }

            @Override
            protected List<ConfigSource> loadProfileConfigSource(URL url, int ord) {
                // No profile resources are needed for this test
                return Collections.emptyList();
            }

            @Override
            protected URI addProfileName(URI uri, String profile, String fileExtension) {
                // Not exercised in this test – simply return the original URI
                return uri;
            }
        }

        TestLoader loader = new TestLoader();

        // ----- Act ------------------------------------------------------------
        // The method under test is protected, so we invoke it via reflection.
        Method method = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("fallbackToUnknownProtocol", URI.class, int.class, ClassLoader.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) method.invoke(loader, testUri, ordinal, mockClassLoader);

        // ----- Assert ---------------------------------------------------------
        // Expect exactly two ConfigSource instances:
        // 1. The main source returned by loadConfigSourceInternal
        // 2. A ConfigurableConfigSource that wraps profile handling logic
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list should contain exactly two ConfigSource objects", 2, result.size());

        ConfigSource mainSource = result.get(0);
        assertEquals("Main source should have the supplied ordinal", ordinal, mainSource.getOrdinal());
        assertEquals("Main source should have the expected name", "main-source", mainSource.getName());

        ConfigSource profileWrapper = result.get(1);
        // The wrapper is an instance of ConfigurableConfigSource; we only verify that it
        // implements ConfigSource and is not the same instance as the main source.
        assertNotSame("Profile wrapper must be a different instance", mainSource, profileWrapper);
        assertTrue("Profile wrapper must implement ConfigSource", profileWrapper instanceof ConfigSource);
    }
}
