package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoaderTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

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
     * Concrete loader used for the majority of the tests.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties", "txt" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Do not actually read the URL – just return a simple ConfigSource wrapping the URL string.
            return new SimpleConfigSource(url.toString(), ordinal);
        }
    }

    /**
     * Loader that forces {@link #failOnMissingFile()} to be {@code true}.
     */
    private static class FailOnMissingFileLoader extends TestLoader {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1. loadConfigSources – single file (valid extension)                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesSingleFile() throws Exception {
        File file = folder.newFile("app.properties");
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.loadConfigSources(file.getAbsolutePath(), 100);

        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getName(), endsWith("app.properties"));
        assertEquals(100, cs.getOrdinal());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. loadConfigSources – directory with mixed extensions                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesDirectoryFiltering() throws Exception {
        File dir = folder.newFolder("config");
        folder.newFile("config/app.properties");
        folder.newFile("config/readme.txt");
        folder.newFile("config/ignore.xml"); // not a supported extension

        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.loadConfigSources(dir.getAbsolutePath(), 200);

        // Only the two supported files should be loaded
        assertThat(sources, hasSize(2));
        List<String> names = new ArrayList<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertThat(names, hasItem(endsWith("app.properties")));
        assertThat(names, hasItem(endsWith("readme.txt")));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Missing file with failOnMissingFile = true                         */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testMissingFileFailsWhenConfigured() throws Exception {
        // Create a path that does not exist
        Path missing = folder.getRoot().toPath().resolve("no-such-file.properties");
        FailOnMissingFileLoader loader = new FailOnMissingFileLoader();

        // This should throw IllegalArgumentException wrapped by ConfigMessages.msg.failedToLoadResource
        loader.loadConfigSources(missing.toUri().toString(), 10);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Class‑path resource loading (no scheme)                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesFromClasspath() throws Exception {
        // The test class itself is guaranteed to be on the classpath
        String resourcePath = this.getClass().getName().replace('.', '/') + ".class";

        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.loadConfigSources(resourcePath, 300);

        // The class file does not have a supported extension, therefore the list should be empty
        assertThat(sources, is(empty()));

        // Now ask for a resource that *does* have a supported extension.
        // We'll copy a temporary .properties file onto the classpath using the system classloader's
        // resource directory (target/test-classes) – this works because the test runs from that directory.
        File classpathFile = new File("target/test-classes/test-config.properties");
        classpathFile.getParentFile().mkdirs();
        classpathFile.createNewFile();

        try {
            List<ConfigSource> cs = loader.loadConfigSources("test-config.properties", 300);
            assertThat(cs, hasSize(1));
            assertThat(cs.get(0).getName(), endsWith("test-config.properties"));
        } finally {
            classpathFile.delete();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Scheme not supported throws the correct exception                  */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedSchemeThrows() {
        TestLoader loader = new TestLoader();
        loader.loadConfigSources("ftp://example.com/config.properties", 400);
    }

    /* ---------------------------------------------------------------------- */
    /*  6. validExtension logic                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testValidExtension() {
        TestLoader loader = new TestLoader();

        // Directly invoke the private method via reflection
        try {
            java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                    .getDeclaredMethod("validExtension", String.class);
            m.setAccessible(true);
            assertTrue((Boolean) m.invoke(loader, "application.properties"));
            assertTrue((Boolean) m.invoke(loader, "readme.txt"));
            assertFalse((Boolean) m.invoke(loader, "image.png"));
        } catch (Exception e) {
            fail("Reflection on validExtension failed: " + e);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  7. addProfileName – normal file name                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddProfileNameWithExtension() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);

        URI base = new URI("file:/config/application.properties");
        URI profiled = (URI) m.invoke(new TestLoader(), base, "dev", "properties");

        assertEquals("file", profiled.getScheme());
        assertEquals("/config/application-dev.properties", profiled.getPath());
    }

    /* ---------------------------------------------------------------------- */
    /*  8. addProfileName – file without an extension                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddProfileNameWithoutExtension() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);

        URI base = new URI("file:/config/application");
        URI profiled = (URI) m.invoke(new TestLoader(), base, "prod", "properties");

        // No dot in original name, profile name is simply appended with a dash and the provided extension
        assertEquals("/config/application-prod", profiled.getPath());
    }

    /* ---------------------------------------------------------------------- */
    /*  9. tryHttpResource – main source + configurable profile wrapper      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTryHttpResourceAddsMainAndProfileWrapper() throws Exception {
        TestLoader loader = new TestLoader();

        // Use a dummy HTTP URI with a supported extension
        URI httpUri = new URI("http://example.com/config/app.properties");
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("tryHttpResource", URI.class, int.class);
        m.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) m.invoke(loader, httpUri, 500);

        // Expect two ConfigSources: the main one and a ConfigurableConfigSource for profiles
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getName(), endsWith("app.properties"));
        assertThat(result.get(1).getClass().getSimpleName(), is("ConfigurableConfigSource"));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. tryProfiles – factory returns correct priority                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTryProfilesFactoryPriority() throws Exception {
        TestLoader loader = new TestLoader();

        // Build a dummy main ConfigSource
        ConfigSource main = new SimpleConfigSource("http://example.com/app.properties", 600);

        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("tryProfiles", URI.class, ConfigSource.class);
        m.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) m.invoke(loader,
                new URI("http://example.com/app.properties"), main);

        assertThat(result, hasSize(1));
        Object configurable = result.get(0);
        assertThat(configurable.getClass().getSimpleName(), is("ConfigurableConfigSource"));

        // Use reflection to obtain the factory and verify its priority matches the main source ordinal
        java.lang.reflect.Field factoryField = configurable.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(configurable);

        java.lang.reflect.Method getPriority = factory.getClass()
                .getDeclaredMethod("getPriority");
        getPriority.setAccessible(true);
        OptionalInt priority = (OptionalInt) getPriority.invoke(factory);
        assertTrue(priority.isPresent());
        assertEquals(600, priority.getAsInt());
    }

    /* ---------------------------------------------------------------------- */
    /* 11. fallbackToUnknownProtocol – when resources are found via classloader */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFallbackToUnknownProtocolLoadsResource() throws Exception {
        // Create a temporary properties file on the classpath (target/test-classes)
        File tmp = new File("target/test-classes/fallback-test.properties");
        tmp.getParentFile().mkdirs();
        tmp.createNewFile();

        try {
            TestLoader loader = new TestLoader();

            java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                    .getDeclaredMethod("fallbackToUnknownProtocol", URI.class, int.class, ClassLoader.class);
            m.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<ConfigSource> cs = (List<ConfigSource>) m.invoke(loader,
                    new URI("fallback-test.properties"), 700, Thread.currentThread().getContextClassLoader());

            // The file has a supported extension, so we should receive at least one ConfigSource
            assertThat(cs, not(empty()));
            assertThat(cs.get(0).getName(), endsWith("fallback-test.properties"));
        } finally {
            tmp.delete();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 12. toURL conversion error handling (invalid URI)                       */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testToURLInvalidUriThrows() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("toURL", URI.class);
        m.setAccessible(true);

        // This URI cannot be converted to a URL (space in path without proper encoding)
        URI bad = new URI("file:/bad path/invalid.properties");
        m.invoke(new TestLoader(), bad);
    }
}
