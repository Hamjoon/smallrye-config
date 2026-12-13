package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private static final ClassLoader CLASS_LOADER = Thread.currentThread().getContextClassLoader();

    /**
     * Helper that creates a temporary *.env file with the supplied content and returns its URI string.
     */
    private static String createTempEnvFile(String content) throws IOException {
        Path tempFile = Files.createTempFile("dotenv-test", ".env");
        Files.write(tempFile, content.getBytes());
        // Ensure the file will be deleted on JVM exit – the tests do not rely on the file after the method returns.
        tempFile.toFile().deleteOnExit();
        return tempFile.toUri().toString();
    }

    @Test
    public void testGetFileExtensionsReturnsEmptyStringArray() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        assertArrayEquals(new String[]{""}, provider.getFileExtensions());
    }

    @Test
    public void testLoadConfigSourceFromFile() throws Exception {
        // GIVEN a temporary .env file containing two key/value pairs
        String envContent = "FOO=bar\nBAZ=qux";
        String location = createTempEnvFile(envContent);

        // WHEN the provider loads the configuration sources from that location
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(CLASS_LOADER);

        // THEN exactly one ConfigSource is returned and it contains the expected properties
        assertEquals("Expected exactly one ConfigSource", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the one supplied by the provider", 295, cs.getOrdinal());
        assertEquals("Value for key FOO must be read from the file", "bar", cs.getValue("FOO"));
        assertEquals("Value for key BAZ must be read from the file", "qux", cs.getValue("BAZ"));

        // The name must contain the original URL (as required by the overridden getName())
        assertThat(cs.getName(), containsString("[source=" + location + "]"));
    }

    @Test
    public void testStaticDotEnvSourcesWithExplicitLocation() throws Exception {
        // GIVEN a temporary .env file
        String envContent = "ALPHA=beta";
        String location = createTempEnvFile(envContent);

        // WHEN the static convenience method is used
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, CLASS_LOADER);

        // THEN the result behaves exactly like the instance based API
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("beta", cs.getValue("ALPHA"));
        assertEquals(295, cs.getOrdinal());
        assertThat(cs.getName(), containsString("[source=" + location + "]"));
    }

    @Test
    public void testGetConfigSourcesWhenLocationIsNullReturnsEmptyList() {
        // GIVEN a provider constructed with a null location (simulating a missing .env file)
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);

        // WHEN getConfigSources is invoked
        List<ConfigSource> sources = provider.getConfigSources(CLASS_LOADER);

        // THEN the provider must return an empty list and must not throw
        assertTrue("Expected no ConfigSource when location is null", sources.isEmpty());
    }

    @Test
    public void testPrivateGetDotEnvFileReturnsNullForDirectory() throws Exception {
        // GIVEN a directory named "dummyDir" inside the current working directory
        Path cwd = Path.of(System.getProperty("user.dir"));
        Path dummyDir = Files.createTempDirectory(cwd, "dummyDir");
        dummyDir.toFile().deleteOnExit();

        // The filename argument is the directory name relative to user.dir
        String filename = dummyDir.getFileName().toString();

        // WHEN the private static method getDotEnvFile is invoked via reflection
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, filename);

        // THEN the result must be null because the path points to a directory
        assertNull("Expected null when the path points to a directory", result);
    }

    @Test
    public void testPrivateGetDotEnvFileReturnsUriStringForFile() throws Exception {
        // GIVEN a regular file (created in the current working directory)
        Path cwd = Path.of(System.getProperty("user.dir"));
        Path tempFile = Files.createTempFile(cwd, "dotEnvFile", ".env");
        tempFile.toFile().deleteOnExit();

        // The filename argument is the file name relative to user.dir
        String filename = tempFile.getFileName().toString();

        // WHEN the private static method getDotEnvFile is invoked via reflection
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, filename);

        // THEN the result must be a non‑null URI string that points to the created file
        assertNotNull("Expected a non‑null URI string for a regular file", result);
        URI uri = new URI(result);
        assertEquals("URI must point to the same file that was created", tempFile.toUri(), uri);
    }
}
