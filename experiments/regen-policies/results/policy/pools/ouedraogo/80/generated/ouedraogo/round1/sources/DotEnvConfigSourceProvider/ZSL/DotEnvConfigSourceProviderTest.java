package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.*;
import java.util.List;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private Path tempFile;
    private Path tempDir;
    private ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

    @Before
    public void setUp() throws IOException {
        // create a temporary .env file with a couple of entries
        tempFile = Files.createTempFile("test", ".env");
        Files.write(tempFile, ("FOO=bar\nBAZ=qux\n").getBytes());

        // create a temporary directory (used for getDotEnvFile negative test)
        tempDir = Files.createTempDirectory("testDir");
    }

    @After
    public void tearDown() throws IOException {
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
        if (tempDir != null) {
            Files.deleteIfExists(tempDir);
        }
    }

    /**
     * Verify that the provider reports a single empty‑string extension.
     */
    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertThat("extensions array must contain exactly one element", extensions, arrayWithSize(1));
        assertThat("the only supported extension must be the empty string", extensions[0], is(""));
    }

    /**
     * Directly invoke the protected {@code loadConfigSource} method and ensure that the
     * returned {@link ConfigSource} contains the data from the supplied URL and that its
     * name is decorated with the source URL.
     */
    @Test
    public void testLoadConfigSourceCreatesEnvConfigSource() throws Exception {
        URL url = tempFile.toUri().toURL();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Use reflection to call the protected method
        Method loadMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);
        ConfigSource configSource = (ConfigSource) loadMethod.invoke(provider, url, 123);

        assertNotNull("ConfigSource must not be null", configSource);
        assertThat(configSource.getName(), containsString(url.toString()));
        assertThat(configSource.getValue("FOO"), is("bar"));
        assertThat(configSource.getValue("BAZ"), is("qux"));
    }

    /**
     * Verify that {@code getConfigSources} loads a single {@link ConfigSource}
     * from the location supplied to the constructor.
     */
    @Test
    public void testGetConfigSourcesLoadsFile() {
        String location = tempFile.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);

        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertThat("Exactly one ConfigSource should be loaded", sources, hasSize(1));

        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("FOO"), is("bar"));
        assertThat(cs.getValue("BAZ"), is("qux"));
        assertThat(cs.getName(), containsString(location));
    }

    /**
     * The static helper that receives only a {@link ClassLoader} should delegate to the
     * default constructor and therefore not throw any exception even when no real
     * {@code .env} file exists in the working directory.
     */
    @Test
    public void testDotEnvSourcesDefaultDoesNotThrow() {
        // This call may return an empty list if no .env file is present; the important part
        // is that it does not raise an exception.
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(classLoader);
        assertNotNull("Result list must never be null", sources);
    }

    /**
     * Verify the overload of {@code dotEnvSources} that accepts an explicit location.
     */
    @Test
    public void testDotEnvSourcesWithExplicitLocation() {
        String location = tempFile.toUri().toString();
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, classLoader);
        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("FOO"), is("bar"));
        assertThat(cs.getName(), containsString(location));
    }

    /**
     * Test the private static {@code getDotEnvFile} method via reflection.
     * <ul>
     *   <li>When the supplied path points to a regular file, the method must return a
     *       non‑null URI string ending with the file name.</li>
     *   <li>When the supplied path points to a directory, the method must return {@code null}.</li>
     * </ul>
     */
    @Test
    public void testGetDotEnvFileBehavior() throws Exception {
        // Prepare a file name that lives in the current working directory
        Path cwd = Paths.get(System.getProperty("user.dir"));
        Path fileInCwd = cwd.resolve("tempDotEnvFile.env");
        Files.write(fileInCwd, "HELLO=world".getBytes());

        // Prepare a directory name in the current working directory
        Path dirInCwd = cwd.resolve("tempDotEnvDir");
        Files.createDirectory(dirInCwd);

        try {
            Method getDotEnvFile = DotEnvConfigSourceProvider.class
                    .getDeclaredMethod("getDotEnvFile", String.class);
            getDotEnvFile.setAccessible(true);

            // --- file case ---
            String fileResult = (String) getDotEnvFile.invoke(null, "tempDotEnvFile.env");
            assertNotNull("Result must be a URI string for a regular file", fileResult);
            assertThat(fileResult, endsWith("tempDotEnvFile.env"));

            // --- directory case ---
            String dirResult = (String) getDotEnvFile.invoke(null, "tempDotEnvDir");
            assertNull("Result must be null for a directory", dirResult);
        } finally {
            // clean up the temporary artifacts created in the CWD
            Files.deleteIfExists(fileInCwd);
            Files.deleteIfExists(dirInCwd);
        }
    }
}
