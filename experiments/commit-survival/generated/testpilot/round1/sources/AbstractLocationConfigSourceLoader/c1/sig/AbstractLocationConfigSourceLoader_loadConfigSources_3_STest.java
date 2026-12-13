package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Tests the {@link AbstractLocationConfigSourceLoader#loadConfigSources(String, int, ClassLoader)} method.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_3_STest {

    /**
     * Concrete loader used only for the test – it supplies a dummy location string.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String getLocation() {
            // The actual value is irrelevant because we pass the location explicitly to
            // {@code loadConfigSources}.
            return "unused-location";
        }
    }

    @Test
    public void testLoadConfigSources() throws IOException {
        // --------------------------------------------------------------------
        // 1. Prepare a temporary properties file that will be returned by the
        //    mocked ClassLoader.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("foo=bar\n");
        }
        final URL resourceUrl = tempFile.toURI().toURL();

        // --------------------------------------------------------------------
        // 2. Mock a ClassLoader so that getResources("my-test.properties")
        //    returns an enumeration containing the URL of the temporary file.
        // --------------------------------------------------------------------
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        Enumeration<URL> urls = Collections.enumeration(Collections.singleton(resourceUrl));
        Mockito.when(mockCl.getResources("my-test.properties")).thenReturn(urls);

        // --------------------------------------------------------------------
        // 3. Invoke the protected method via a concrete subclass.
        // --------------------------------------------------------------------
        TestLoader loader = new TestLoader();
        int expectedOrdinal = 123;
        List<ConfigSource> sources = loader.loadConfigSources("my-test.properties", expectedOrdinal, mockCl);

        // --------------------------------------------------------------------
        // 4. Verify the result.
        // --------------------------------------------------------------------
        assertNotNull("The returned list must not be null", sources);
        assertThat("Exactly one ConfigSource should be loaded", sources, Matchers.hasSize(1));

        ConfigSource cs = sources.get(0);
        // The ConfigSource should expose the property we wrote.
        assertEquals("Property value must be read from the temporary file", "bar", cs.getValue("foo"));
        // The ordinal supplied to the loader must be honoured.
        assertEquals("Ordinal must match the one supplied to loadConfigSources", expectedOrdinal, cs.getOrdinal());
    }
}
