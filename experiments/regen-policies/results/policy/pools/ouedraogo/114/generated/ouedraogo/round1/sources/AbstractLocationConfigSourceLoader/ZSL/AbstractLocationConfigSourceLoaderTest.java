package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourceClassPathConsumer;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        SimpleConfigSource(String name, int ordinal) {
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Concrete loader used for the tests. It recognises the {@code properties} extension
     * and creates {@link SimpleConfigSource} instances.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // No actual I/O is performed – we just return a simple source.
            return new SimpleConfigSource(url.toString(), ordinal);
        }
    }

    @Test
    public void testLoadFileScheme() throws Exception {
        Path tempFile = Files.createTempFile("test", ".properties");
        tempFile.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.loadConfigSources(tempFile.toUri().toString(), 100);

        // The loader should create the main source and a profile-configurable source.
        assertEquals(2, sources.size());
        assertTrue(sources.get(0) instanceof SimpleConfigSource);
        assertEquals(tempFile.toUri().toString(), sources.get(0).getName());
        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testLoadDirectory() throws Exception {
        Path tempDir = Files.createTempDirectory("dirTest");
        tempDir.toFile().deleteOnExit();

        // One matching file and one non‑matching file
        Path matching = Files.createFile(tempDir.resolve("a.properties"));
        Path nonMatching = Files.createFile(tempDir.resolve("b.txt"));
        matching.toFile().deleteOnExit();
        nonMatching.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.loadConfigSources(tempDir.toUri().toString(), 200);

        // Only the matching file should be processed → main + profile source = 2
        assertEquals(2, sources.size());
        assertTrue(sources.get(0) instanceof SimpleConfigSource);
        assertEquals(matching.toUri().toString(), sources.get(0).getName());
        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testAddProfileName_fileScheme() throws Exception {
        // Use reflection to access the private static method
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);

        URI original = new URI("file:/some/path/config.properties");
        URI profiled = (URI) method.invoke(null, original, "dev", "properties");

        assertEquals("file:/some/path/config-dev.properties", profiled.toString());
    }

    @Test
    public void testAddProfileName_jarScheme() throws Exception {
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);

        URI original = new URI("jar:file:/tmp/my.jar!/config.properties");
        URI profiled = (URI) method.invoke(null, original, "test", "properties");

        // The resulting URI must still be a jar URI with the inner part altered
        assertEquals("jar:file:/tmp/my.jar!/config-test.properties", profiled.toString());
    }

    @Test
    public void testConfigurableProfileConfigSourceFactory() throws Exception {
        // Create a main file and a corresponding profile file
        Path mainFile = Files.createTempFile("app", ".properties");
        Path profileFile = Files.createFile(Paths.get(mainFile.toString().replace(".properties", "-dev.properties")));
        mainFile.toFile().deleteOnExit();
        profileFile.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        URI mainUri = mainFile.toUri();

        ConfigurableProfileConfigSourceFactory factory =
                loader.new ConfigurableProfileConfigSourceFactory(mainUri, 300);

        List<ConfigSource> profileSources = new ArrayList<>();
        for (ConfigSource cs : factory.getProfileConfigSources(Collections.singletonList("dev"))) {
            profileSources.add(cs);
        }

        // The profile source should be present and have an ordinal of 301 (300 + 1)
        assertEquals(1, profileSources.size());
        ConfigSource profile = profileSources.get(0);
        assertEquals(profileFile.toUri().toString(), profile.getName());
        assertEquals(301, profile.getOrdinal());
    }

    @Test
    public void testTryHttpResource() throws Exception {
        TestLoader loader = new TestLoader();
        URI httpUri = new URI("http://example.com/config.properties");

        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 400);

        // For a valid http resource the loader creates the main source and a profile source wrapper
        assertEquals(2, sources.size());
        assertTrue(sources.get(0) instanceof SimpleConfigSource);
        assertEquals(httpUri.toString(), sources.get(0).getName());
        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testValidExtension_privateMethod() throws Exception {
        TestLoader loader = new TestLoader();

        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("validExtension", String.class);
        method.setAccessible(true);

        // Positive case – matches configured extension
        assertTrue((Boolean) method.invoke(loader, "myconfig.properties"));

        // Negative case – does not match
        assertFalse((Boolean) method.invoke(loader, "myconfig.txt"));
    }

    @Test
    public void testValidExtension_noExtensionsDefined() throws Exception {
        // Loader that returns an empty extension array – everything should be accepted
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                return new SimpleConfigSource(url.toString(), ordinal);
            }
        };

        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("validExtension", String.class);
        method.setAccessible(true);

        assertTrue((Boolean) method.invoke(loader, "anyfile.xyz"));
        assertTrue((Boolean) method.invoke(loader, "another.file"));
    }

    @Test
    public void testTryJar_withInvalidUri() throws Exception {
        TestLoader loader = new TestLoader();

        // Create a malformed jar URI that will cause toURL() to throw MalformedURLException
        URI badJarUri = new URI("jar:invalid!uri");

        try {
            loader.tryJar(badJarUri, 500);
            fail("Expected IllegalArgumentException from toURL conversion");
        } catch (IllegalArgumentException expected) {
            // Expected path – the loader wraps the MalformedURLException in IllegalArgumentException
        }
    }

    @Test
    public void testTryClassPath_fallbackWhenIllegalArgument() throws Exception {
        // Create a custom ClassLoader that throws IllegalArgumentException from getResources
        ClassLoader faultyLoader = new ClassLoader() {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                throw new IllegalArgumentException("forced");
            }
        };

        // Use a URI with a scheme that will trigger the fallback (e.g., "http" would not go there,
        // but an unknown scheme will cause IllegalArgumentException in consumeAsPaths)
        URI unknownSchemeUri = new URI("unknown:/resource.properties");

        TestLoader loader = new TestLoader();

        // The method should catch the IllegalArgumentException and return an empty list (fallback path)
        List<ConfigSource> result = loader.tryClassPath(unknownSchemeUri, 600, faultyLoader);
        assertTrue(result.isEmpty());
    }

    // -------------------------------------------------------------------------
    // Helper classes for the tests – they are deliberately simple and rely only
    // on the public API of the classes under test.
    // -------------------------------------------------------------------------

    // No additional helper code is required; all tests are self‑contained.
}
