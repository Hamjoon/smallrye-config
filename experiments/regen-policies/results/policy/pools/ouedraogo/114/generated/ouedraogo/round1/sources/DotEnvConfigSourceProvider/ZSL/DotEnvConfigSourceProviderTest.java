package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProviderTest {

    private static final String ORIGINAL_USER_DIR = System.getProperty("user.dir");
    private Path tempRoot;
    private ClassLoader testClassLoader;

    @Before
    public void setUp() throws IOException {
        // Create an isolated temporary directory that will act as our working directory for the tests
        tempRoot = Files.createTempDirectory("dotenv-test-");
        testClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() throws IOException {
        // Restore original user.dir (important for other tests that may rely on it)
        System.setProperty("user.dir", ORIGINAL_USER_DIR);
        // Recursively delete the temporary directory
        deleteRecursively(tempRoot);
    }

    private void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }

    /**
     * Helper that creates a .env file with the given content inside {@code tempRoot}
     * and returns the file's {@code file://} URI as a String.
     */
    private String createDotEnvFile(String content) throws IOException {
        Path envFile = tempRoot.resolve(".env");
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write(content);
        }
        return envFile.toUri().toString();
    }

    @Test
    public void testGetFileExtensionsReturnsSingleEmptyString() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("Exactly one extension expected", 1, extensions.length);
        assertEquals("The only extension must be the empty string", "", extensions[0]);
    }

    @Test
    public void testLoadConfigSourceCreatesEnvConfigSourceWithCorrectNameAndOrdinal() throws IOException {
        // Create a temporary .env file with a single property
        String uri = createDotEnvFile("TEST_KEY=TEST_VALUE");

        // Use the provider to load the ConfigSource
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(testClassLoader);

        assertThat("Exactly one ConfigSource should be loaded", sources, hasSize(1));
        ConfigSource cs = sources.get(0);

        // Verify ordinal (295 is the hard‑coded ordinal used by the provider)
        assertEquals("Ordinal should be the one supplied by the provider", 295, cs.getOrdinal());

        // Verify name contains the special suffix added in loadConfigSource()
        URL expectedUrl = new URL(uri);
        assertThat(cs.getName(), containsString("[source=" + expectedUrl + "]"));

        // Verify the property is present
        assertEquals("TEST_VALUE", cs.getValue("TEST_KEY"));
        assertThat(cs.getProperties().keySet(), contains("TEST_KEY"));
    }

    @Test
    public void testGetConfigSourcesLoadsMultipleProperties() throws IOException {
        // Create a .env file with several key/value pairs
        String content = "FOO=bar\nHELLO=world\nNUMBER=42";
        String uri = createDotEnvFile(content);

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(testClassLoader);

        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);

        // Verify all keys are available
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("world", cs.getValue("HELLO"));
        assertEquals("42", cs.getValue("NUMBER"));
        assertThat(cs.getProperties().keySet(), containsInAnyOrder("FOO", "HELLO", "NUMBER"));
    }

    @Test
    public void testStaticDotEnvSourcesWithExplicitLocation() throws IOException {
        String uri = createDotEnvFile("STATIC_KEY=static_value");
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(uri, testClassLoader);

        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertEquals("static_value", cs.getValue("STATIC_KEY"));
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void testStaticDotEnvSourcesDefaultUsesUserDir() throws IOException {
        // Place a .env file directly under a temporary directory and make that directory the "user.dir"
        String content = "DEFAULT_KEY=default_value";
        Path envFile = tempRoot.resolve(".env");
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write(content);
        }

        // Point the JVM's user.dir to the temporary directory
        System.setProperty("user.dir", tempRoot.toAbsolutePath().toString());

        // The default constructor should now resolve the .env file automatically
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(testClassLoader);
        assertThat("A ConfigSource should be discovered via the default location", sources, hasSize(1));

        ConfigSource cs = sources.get(0);
        assertEquals("default_value", cs.getValue("DEFAULT_KEY"));
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void testDefaultConstructorWhenDotEnvIsDirectoryReturnsEmptyList() throws IOException {
        // Create a directory named ".env" (no actual file inside)
        Path dotEnvDir = tempRoot.resolve(".env");
        Files.createDirectory(dotEnvDir);

        // Point user.dir to the parent directory (tempRoot)
        System.setProperty("user.dir", tempRoot.toAbsolutePath().toString());

        // The provider should treat the location as missing and therefore return no ConfigSources
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(testClassLoader);
        assertThat("When .env is a directory, no ConfigSource should be loaded", sources, is(empty()));
    }

    @Test
    public void testConstructorWithNullLocationYieldsEmptyConfigSources() throws IOException {
        // Explicitly pass null to the constructor – this mimics the situation where getDotEnvFile returned null
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(testClassLoader);
        assertThat("Null location must result in an empty ConfigSource list", sources, is(empty()));
    }
}
