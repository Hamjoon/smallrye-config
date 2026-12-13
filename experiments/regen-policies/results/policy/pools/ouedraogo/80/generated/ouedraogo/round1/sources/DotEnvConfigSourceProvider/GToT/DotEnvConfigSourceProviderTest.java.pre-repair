package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProviderTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private String originalUserDir;

    @Before
    public void setUp() {
        // Preserve the original user.dir so we can restore it after the tests
        originalUserDir = System.getProperty("user.dir");
    }

    @After
    public void tearDown() {
        // Restore original user.dir
        System.setProperty("user.dir", originalUserDir);
    }

    /**
     * Helper that creates a temporary .env file with the supplied content
     * and returns its URI string (the format expected by DotEnvConfigSourceProvider).
     */
    private String createEnvFile(String content) throws IOException {
        Path file = tempFolder.newFile(".env").toPath();
        Files.write(file, content.getBytes());
        return file.toUri().toString();
    }

    /**
     * Test the constructor that receives a location string and the basic
     * getConfigSources(ClassLoader) flow when the file exists.
     */
    @Test
    public void testGetConfigSourcesWithExistingFile() throws Exception {
        String envContent = "FOO=bar\nBAZ=qux\n# comment line\nEMPTY=\n";
        String locationUri = createEnvFile(envContent);

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(locationUri);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertThat("Exactly one ConfigSource should be loaded", sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getOrdinal(), is(295));
        assertThat(cs.getName(), containsString("[source=" + locationUri + "]"));
        assertThat(cs.getValue("FOO"), is("bar"));
        assertThat(cs.getValue("BAZ"), is("qux"));
        // Empty value should be present (the EnvConfigSource treats empty after '=').
        assertThat(cs.getValue("EMPTY"), is(""));
        // Non‑existent key should return null.
        assertNull(cs.getValue("UNKNOWN"));
    }

    /**
     * Test that a non‑existent location results in an empty ConfigSource list.
     * The AbstractLocationConfigSourceLoader default behaviour is to ignore missing files.
     */
    @Test
    public void testGetConfigSourcesWithMissingFile() {
        // Build a URI that points to a file that does not exist.
        String missingUri = tempFolder.getRoot().toPath().resolve("does_not_exist.env").toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(missingUri);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertThat("No ConfigSource should be loaded for a missing file", sources, is(empty()));
    }

    /**
     * Test the static convenience method dotEnvSources(ClassLoader) which uses the default
     * constructor (i.e., looks for a ".env" file in the current working directory).
     */
    @Test
    public void testDotEnvSourcesDefaultLocation() throws Exception {
        // Create a temporary directory that will become the new user.dir
        Path newUserDir = tempFolder.newFolder("userdir").toPath();
        System.setProperty("user.dir", newUserDir.toAbsolutePath().toString());

        // Create a .env file inside that directory
        Path envFile = newUserDir.resolve(".env");
        Files.write(envFile, "KEY=VALUE".getBytes());

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());

        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("KEY"), is("VALUE"));
    }

    /**
     * Test the static method dotEnvSources(String, ClassLoader) with an explicit location.
     */
    @Test
    public void testDotEnvSourcesWithExplicitLocation() throws Exception {
        String envContent = "A=1\nB=2";
        String locationUri = createEnvFile(envContent);

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(locationUri,
                Thread.currentThread().getContextClassLoader());

        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("A"), is("1"));
        assertThat(cs.getValue("B"), is("2"));
    }

    /**
     * Edge case: when the supplied location points to a directory, the private
     * getDotEnvFile method returns null, which means the provider ends up with a
     * null location. The loader should then produce an empty list.
     */
    @Test
    public void testLocationIsDirectoryResultsInEmptyList() throws Exception {
        // Create a directory named ".env"
        Path dir = tempFolder.newFolder(".env").toPath();
        // The getDotEnvFile logic would return null for a directory; we simulate that by
        // calling the private method via reflection.
        String location = invokeGetDotEnvFile(".env");
        assertNull("getDotEnvFile should return null for a directory", location);

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertThat(sources, is(empty()));
    }

    /**
     * Verify that the overridden getFileExtensions() returns a single empty string
     * (as defined in the class). This method is protected, so we call it via a
     * subclass that exposes it publicly for the test.
     */
    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        // Use an anonymous subclass to expose the protected method
        class TestProvider extends DotEnvConfigSourceProvider {
            TestProvider() { super(); }
            String[] expose() { return getFileExtensions(); }
        }
        TestProvider testProvider = new TestProvider();
        assertArrayEquals(new String[]{""}, testProvider.expose());
    }

    /**
     * Utility method to invoke the private static getDotEnvFile(String) via reflection.
     */
    private String invokeGetDotEnvFile(String filename) throws Exception {
        java.lang.reflect.Method m = DotEnvConfigSourceProvider.class
                .getDeclaredMethod("getDotEnvFile", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, filename);
    }
}
