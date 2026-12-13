package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#loadConfigSources(String, int)}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_2_STest {

    @Test
    public void testLoadConfigSources() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary properties file that will act as a resource
        File tempFile = File.createTempFile("test-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("key=value");
        }
        final URL resourceUrl = tempFile.toURI().toURL();

        final String location = "my-test-location.properties";
        final int expectedOrdinal = 123;

        // custom ClassLoader that returns the URL for the given location
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        ClassLoader testCl = new ClassLoader(originalCl) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if (location.equals(name)) {
                    return Collections.enumeration(Collections.singletonList(resourceUrl));
                }
                // delegate to parent for any other name
                return super.getResources(name);
            }
        };
        Thread.currentThread().setContextClassLoader(testCl);

        // concrete loader that records the URL and ordinal it receives
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                // simple ConfigSource implementation for testing
                return new ConfigSource() {
                    @Override
                    public String getName() {
                        return "test-source:" + url.toString();
                    }

                    @Override
                    public int getOrdinal() {
                        return ordinal;
                    }

                    @Override
                    public java.util.Map<String, String> getProperties() {
                        // not needed for this test
                        return java.util.Collections.emptyMap();
                    }
                };
            }
        };

        try {
            // ----- act ---------------------------------------------------------
            List<ConfigSource> sources = loader.loadConfigSources(location, expectedOrdinal);

            // ----- assert ------------------------------------------------------
            assertThat("Exactly one ConfigSource should be loaded", sources, hasSize(1));
            ConfigSource cs = sources.get(0);
            assertThat(cs.getName(), containsString(resourceUrl.toString()));
            assertThat(cs.getOrdinal(), is(expectedOrdinal));

            // also verify that a non‑existent location yields an empty list
            List<ConfigSource> empty = loader.loadConfigSources("non‑existent-location", expectedOrdinal);
            assertThat("No ConfigSource should be loaded for an unknown location", empty, is(empty()));
        } finally {
            // restore original context class loader
            Thread.currentThread().setContextClassLoader(originalCl);
        }
    }
}
