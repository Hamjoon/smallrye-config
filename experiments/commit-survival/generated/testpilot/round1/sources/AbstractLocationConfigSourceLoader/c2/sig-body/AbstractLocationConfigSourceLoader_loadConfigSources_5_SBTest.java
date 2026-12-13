package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_5_SBTest {

    // -----------------------------------------------------------------------
    // Dummy ConfigSource implementation used by the test loader
    // -----------------------------------------------------------------------
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    // -----------------------------------------------------------------------
    // Concrete loader that records the arguments it receives and returns a
    // deterministic ConfigSource for each scheme.
    // -----------------------------------------------------------------------
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        final List<URI> fileSystemCalls = new ArrayList<>();
        final List<URI> jarCalls = new ArrayList<>();
        final List<URI> httpCalls = new ArrayList<>();
        final List<URI> classPathCalls = new ArrayList<>();
        final List<ClassLoader> classLoaders = new ArrayList<>();

        @Override
        protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
            fileSystemCalls.add(uri);
            return Collections.singletonList(new DummyConfigSource("fs:" + uri, ordinal));
        }

        @Override
        protected List<ConfigSource> tryJar(URI uri, int ordinal) {
            jarCalls.add(uri);
            return Collections.singletonList(new DummyConfigSource("jar:" + uri, ordinal));
        }

        @Override
        protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
            httpCalls.add(uri);
            return Collections.singletonList(new DummyConfigSource("http:" + uri, ordinal));
        }

        @Override
        protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
            classPathCalls.add(uri);
            classLoaders.add(classLoader);
            return Collections.singletonList(new DummyConfigSource("cp:" + uri, ordinal));
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        int ordinal = 123;

        // -------------------------------------------------------------------
        // 1. Successful loading for each supported scheme
        // -------------------------------------------------------------------
        String[] locations = new String[] {
                "file:/tmp/config.properties",                     // file scheme
                "jar:file:/tmp/some.jar!/",                        // jar scheme
                "http://example.com/config.properties",            // http scheme
                "classpath:myconfig.properties"                  // no scheme -> treated as file + classpath
        };

        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal, cl);
        // Expect one ConfigSource per location (classpath yields only the class‑path branch)
        assertEquals("Total number of ConfigSources returned", 4, result.size());

        // Verify ordering matches the iteration order in the loader
        assertEquals("fs:file:/tmp/config.properties", result.get(0).getName());
        assertEquals("jar:jar:file:/tmp/some.jar!/", result.get(1).getName());
        assertEquals("http:http://example.com/config.properties", result.get(2).getName());
        assertEquals("cp:classpath:myconfig.properties", result.get(3).getName());

        // Verify that each try* method was called exactly once with the expected URI
        assertEquals(Collections.singletonList(URI.create("file:/tmp/config.properties")), loader.fileSystemCalls);
        assertEquals(Collections.singletonList(URI.create("jar:file:/tmp/some.jar!/")), loader.jarCalls);
        assertEquals(Collections.singletonList(URI.create("http://example.com/config.properties")), loader.httpCalls);
        // For the class‑path location the loader first tries the file‑system (no scheme) and then the class‑path.
        // The file‑system call for the class‑path location is already covered by the first file‑system entry,
        // because the loader adds both tryFileSystem and tryClassPath when the scheme is null.
        // Hence we only need to check the class‑path specific call.
        assertEquals(Collections.singletonList(URI.create("classpath:myconfig.properties")), loader.classPathCalls);
        assertSame("ClassLoader passed to tryClassPath must be the one supplied to loadConfigSources", cl, loader.classLoaders.get(0));

        // -------------------------------------------------------------------
        // 2. Unsupported scheme must result in an IllegalArgumentException
        // -------------------------------------------------------------------
        String[] badLocation = new String[] { "ftp://example.com/config.properties" };
        try {
            loader.loadConfigSources(badLocation, ordinal, cl);
            fail("Expected an IllegalArgumentException for unsupported scheme");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.schemeNotSupported(...)
            assertTrue("Exception message should contain the unsupported scheme",
                    e.getMessage().contains("ftp"));
        }
    }
}
