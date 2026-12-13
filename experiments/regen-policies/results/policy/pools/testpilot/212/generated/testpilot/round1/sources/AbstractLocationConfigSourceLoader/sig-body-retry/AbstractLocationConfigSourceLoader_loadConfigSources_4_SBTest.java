package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

/**
 * Tests the protected {@code loadConfigSources(String[], int, ClassLoader)} method of
 * {@link AbstractLocationConfigSourceLoader}. The test creates a concrete subclass that
 * implements the abstract {@code loadConfigSource(URL, int)} method and supplies a custom
 * {@link ClassLoader} that returns a known {@link URL} for a given location name.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_4_SBTest {

    /**
     * Concrete loader used for the test – it simply wraps the supplied {@link URL}
     * into a minimal {@link ConfigSource} implementation.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return new ConfigSource() {
                @Override
                public String getName() {
                    return url.toString();
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public java.util.Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                // MicroProfile ConfigSource in newer versions also requires this method
                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
        }

        /**
         * The abstract {@code getFileExtensions()} method must be implemented.
         * For this test we simply return an empty array because the loader does not
         * rely on file extensions.
         */
        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }
    }

    /**
     * Verifies that {@code loadConfigSources} correctly discovers resources via the supplied
     * {@link ClassLoader} and creates a {@link ConfigSource} for each location. The test also
     * checks the behaviour when an empty location array is supplied.
     */
    @Test
    public void testLoadConfigSources() throws Exception {
        // ----------------------------------------------------------------------
        // 1. Prepare a temporary file that will act as the configuration resource.
        // ----------------------------------------------------------------------
        File tempFile = File.createTempFile("config-test", ".properties");
        tempFile.deleteOnExit();
        URL resourceUrl = tempFile.toURI().toURL();

        // ----------------------------------------------------------------------
        // 2. Create a custom ClassLoader that returns the above URL when the
        //    requested location name matches "myLocation".
        // ----------------------------------------------------------------------
        ClassLoader customLoader = new ClassLoader() {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if ("myLocation".equals(name)) {
                    return Collections.enumeration(Collections.singleton(resourceUrl));
                }
                return Collections.emptyEnumeration();
            }
        };

        // ----------------------------------------------------------------------
        // 3. Instantiate the concrete loader.
        // ----------------------------------------------------------------------
        TestLoader loader = new TestLoader();

        // ----------------------------------------------------------------------
        // 4. Obtain the protected three‑argument method via reflection.
        // ----------------------------------------------------------------------
        Method loadMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSources", String[].class, int.class, ClassLoader.class);
        loadMethod.setAccessible(true);

        // ----------------------------------------------------------------------
        // 5. Invoke the method with a single location and verify the result.
        // ----------------------------------------------------------------------
        int testOrdinal = 123;
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) loadMethod.invoke(
                loader,
                new String[] { "myLocation" },
                testOrdinal,
                customLoader);

        assertThat("Exactly one ConfigSource should be returned", result, Matchers.hasSize(1));
        ConfigSource cs = result.get(0);
        assertEquals("ConfigSource name must match the resource URL", resourceUrl.toString(), cs.getName());
        assertEquals("ConfigSource ordinal must be the supplied ordinal", testOrdinal, cs.getOrdinal());

        // ----------------------------------------------------------------------
        // 6. Invoke the method with an empty location array – expect an empty list.
        // ----------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<ConfigSource> emptyResult = (List<ConfigSource>) loadMethod.invoke(
                loader,
                new String[] {},          // no locations
                testOrdinal,
                customLoader);

        assertThat("No ConfigSource should be returned for an empty location array", emptyResult, Matchers.hasSize(0));
    }
}
