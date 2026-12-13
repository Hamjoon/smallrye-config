package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected {@code loadConfigSources} method of {@link AbstractLocationConfigSourceLoader}.
 * The test creates a concrete subclass that records which delegate methods are invoked and
 * verifies the correct handling of different URI schemes as well as the behaviour for an
 * unsupported scheme.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_5_SBTest {

    /** Simple {@link ConfigSource} implementation that only exposes its name. */
    private static final class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return 0; }
        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
    }

    /** Concrete loader that overrides all delegate methods to return identifiable dummy sources. */
    private static final class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
            return Collections.singletonList(new DummyConfigSource("file:" + uri));
        }

        @Override
        protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.singletonList(new DummyConfigSource("classpath:" + uri));
        }

        @Override
        protected List<ConfigSource> tryJar(URI uri, int ordinal) {
            return Collections.singletonList(new DummyConfigSource("jar:" + uri));
        }

        @Override
        protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
            return Collections.singletonList(new DummyConfigSource("http:" + uri));
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();

        // --------------------------------------------------------------------
        // 1. Verify handling of the various supported URI schemes
        // --------------------------------------------------------------------
        String[] locations = new String[] {
                "file:/tmp/file-config.properties",                     // file scheme
                "jar:file:/tmp/some.jar!/config.properties",           // jar scheme
                "http://example.com/config.properties",                // http scheme
                "classpath:myconfig.properties",                       // explicit classpath scheme
                "/tmp/no-scheme.properties"                            // no scheme (null) – should trigger both file & classpath
        };
        int ordinal = 123;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal, cl);

        // Expected names (order is not guaranteed)
        List<String> expectedNames = new ArrayList<>();
        expectedNames.add("file:" + URI.create("file:/tmp/file-config.properties"));
        expectedNames.add("jar:" + URI.create("jar:file:/tmp/some.jar!/config.properties"));
        expectedNames.add("http:" + URI.create("http://example.com/config.properties"));
        expectedNames.add("classpath:" + URI.create("classpath:myconfig.properties"));
        // For the location without a scheme we get *both* file‑system and class‑path sources
        expectedNames.add("file:" + URI.create("/tmp/no-scheme.properties"));
        expectedNames.add("classpath:" + URI.create("/tmp/no-scheme.properties"));

        // Extract the names from the returned ConfigSources
        List<String> actualNames = new ArrayList<>();
        for (ConfigSource cs : result) {
            actualNames.add(cs.getName());
        }

        // Verify that all expected names are present, regardless of order
        assertThat("All expected ConfigSources should be returned",
                actualNames, Matchers.containsInAnyOrder(expectedNames.toArray()));

        // --------------------------------------------------------------------
        // 2. Verify that an unsupported scheme results in the expected exception
        // --------------------------------------------------------------------
        String[] unsupported = new String[] { "ftp://example.com/config.properties" };
        try {
            loader.loadConfigSources(unsupported, ordinal, cl);
            fail("Expected an exception for unsupported scheme 'ftp'");
        } catch (RuntimeException e) {
            // The message is produced by ConfigMessages.msg.schemeNotSupported(...)
            assertTrue("Exception message should mention the unsupported scheme",
                    e.getMessage().toLowerCase().contains("ftp"));
        }
    }
}
