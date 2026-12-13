package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /** Simple {@link ConfigSource} implementation used by the test loader. */
    private static final class DummyConfigSource implements ConfigSource {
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

    /**
     * Concrete loader used in the tests.  It accepts a list of file extensions
     * and creates a {@link DummyConfigSource} for every resource it loads.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String[] extensions;
        private final boolean failOnMissing;

        TestLoader(String[] extensions) {
            this(extensions, false);
        }

        TestLoader(String[] extensions, boolean failOnMissing) {
            this.extensions = extensions;
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return extensions;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // The loader never reads the file – it simply returns a dummy source.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        /** expose protected {@code validExtension(String)} for testing */
        boolean isValidExtension(String name) {
            return validExtension(name);
        }
    }

    /** Simple {@link ClassLoader} that returns a predefined URL for a given resource name. */
    private static class SingleResourceClassLoader extends ClassLoader {
        private final String resourceName;
        private final URL resourceUrl;

        SingleResourceClassLoader(String resourceName, URL resourceUrl) {
            super(Thread.currentThread().getContextClassLoader());
            this.resourceName = resourceName;
            this.resourceUrl = resourceUrl;
        }

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            if (name.equals(resourceName)) {
                return Collections.enumeration(Collections.singleton(resourceUrl));
            }
            return Collections.emptyEnumeration();
        }
    }

    @Test
    public void loadConfigSources_nullLocation_returnsEmptyList() {
        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> result = loader.loadConfigSources((String) null, 100);
        assertTrue(result.isEmpty());
    }

    @Test
    public void loadConfigSources_singleFile_loadedSuccessfully() throws IOException {
        Path tempFile = Files.createTempFile("config", ".properties");
        tempFile.toFile().deleteOnExit();

        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> result = loader.loadConfigSources(tempFile.toUri().toString(), 200);

        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(200, cs.getOrdinal());
        assertEquals(tempFile.toUri().toURL().toString(), cs.getName());
    }

    @Test
    public void loadConfigSources_directoryFiltersByExtension() throws IOException {
        Path tempDir = Files.createTempDirectory("configDir");
        tempDir.toFile().deleteOnExit();

        // one matching file
        Path good = Files.createFile(tempDir.resolve("good.properties"));
        // one non‑matching file
        Path bad = Files.createFile(tempDir.resolve("bad.txt"));

        good.toFile().deleteOnExit();
        bad.toFile().deleteOnExit();

        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> result = loader.loadConfigSources(tempDir.toUri().toString(), 300);

        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(300, cs.getOrdinal());
        assertEquals(good.toUri().toURL().toString(), cs.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void tryFileSystem_missingFileAndFailOnMissing_throwsException() {
        // Build a URI that points to a non‑existent file.
        URI missing = URI.create("file:/does/not/exist.properties");

        TestLoader loader = new TestLoader(new String[]{"properties"}, true);
        // The call is protected – we invoke it via the public wrapper method.
        loader.loadConfigSources(new String[]{missing.toString()}, 400);
    }

    @Test
    public void validExtension_withEmptyExtensionArray_alwaysTrue() {
        TestLoader loader = new TestLoader(new String[0]);
        assertTrue(loader.isValidExtension("anyfile.xyz"));
        assertTrue(loader.isValidExtension("noExtension"));
    }

    @Test
    public void validExtension_respectsConfiguredExtensions() {
        TestLoader loader = new TestLoader(new String[]{"properties", "yml"});
        assertTrue(loader.isValidExtension("application.properties"));
        assertTrue(loader.isValidExtension("config.yml"));
        assertFalse(loader.isValidExtension("readme.txt"));
    }

    @Test
    public void addProfileName_transformsFileNameCorrectly() throws Exception {
        URI base = new URI("file:/etc/config/application.properties");
        URI profileUri = AbstractLocationConfigSourceLoader.addProfileName(base, "dev", "properties");
        assertEquals("/etc/config/application-dev.properties", profileUri.getPath());
    }

    @Test
    public void fallbackToUnknownProtocol_loadsResourceFromClassLoader() throws Exception {
        // Create a temporary file that will act as the class‑path resource.
        Path tempFile = Files.createTempFile("fallback", ".properties");
        tempFile.toFile().deleteOnExit();
        URL resourceUrl = tempFile.toUri().toURL();

        // The unknown‑scheme URI that triggers the fallback.
        URI unknown = new URI("foo:/myconfig.properties");

        // The custom class loader will return the temporary file for the exact URI string.
        SingleResourceClassLoader cl = new SingleResourceClassLoader(unknown.toString(), resourceUrl);

        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(unknown, 500, cl);

        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(500, cs.getOrdinal());
        assertEquals(resourceUrl.toString(), cs.getName());
    }

    @Test
    public void tryClassPath_unknownProtocolFallsBackToFallbackMethod() throws Exception {
        // Prepare a temporary file that matches the extension.
        Path tempFile = Files.createTempFile("classpath", ".properties");
        tempFile.toFile().deleteOnExit();
        URL resourceUrl = tempFile.toUri().toURL();

        // Use an unknown scheme to force the IllegalArgumentException inside tryClassPath.
        URI unknown = new URI("unknown:/config.properties");

        // Custom class loader that returns the temporary file for the fallback lookup.
        SingleResourceClassLoader cl = new SingleResourceClassLoader(unknown.toString(), resourceUrl);

        TestLoader loader = new TestLoader(new String[]{"properties"});
        // Directly invoke the protected method via reflection.
        List<ConfigSource> result = loader.tryClassPath(unknown, 600, cl);

        // The fallback should have loaded the single resource.
        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(600, cs.getOrdinal());
        assertEquals(resourceUrl.toString(), cs.getName());
    }
}
