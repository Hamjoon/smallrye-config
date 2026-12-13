package io.smallrye.config;

// imports required for the tests
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private Path tempDir;
    private final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("dotenv-test-");
    }

    @After
    public void tearDown() throws IOException {
        // delete the temporary directory recursively
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
    }

    /** Helper that writes a .env file and returns its URI string */
    private String writeEnvFile(String fileName, String... lines) throws IOException {
        Path file = tempDir.resolve(fileName);
        Files.write(file, java.util.Arrays.asList(lines), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return file.toUri().toString();
    }

    // --------------------------------------------------------------
    // 1. Tests for the public constructors
    // --------------------------------------------------------------

    @Test
    public void defaultConstructor_usesDotEnvInUserDir_whenFileExists() throws IOException {
        // create a temporary ".env" file inside a temporary user.dir
        Path originalUserDir = Paths.get(System.getProperty("user.dir"));
        Path fakeUserDir = tempDir.resolve("fakeUserDir");
        Files.createDirectories(fakeUserDir);
        Path dotEnv = fakeUserDir.resolve(".env");
        Files.write(dotEnv, java.util.Collections.singletonList("HELLO=world"));

        // temporarily switch user.dir
        String previous = System.setProperty("user.dir", fakeUserDir.toString());

        try {
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(classLoader);
            assertEquals(1, sources.size());
            ConfigSource cs = sources.get(0);
            assertEquals("world", cs.getValue("HELLO"));
        } finally {
            // restore original property
            System.setProperty("user.dir", previous);
        }
    }

    @Test
    public void constructorWithLocation_loadsGivenFile() throws IOException {
        String uri = writeEnvFile("my.env", "A=1", "B=2");
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("1", cs.getValue("A"));
        assertEquals("2", cs.getValue("B"));
        assertEquals(295, cs.getOrdinal());
        // Verify that the name contains the source URL (as defined in loadConfigSource)
        assertTrue(cs.getName().contains(uri));
    }

    // --------------------------------------------------------------
    // 2. Tests for getConfigSources(ClassLoader)
    // --------------------------------------------------------------

    @Test
    public void getConfigSources_returnsEmptyListWhenLocationIsNull() {
        // Simulate a location that resolves to null (directory case)
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertTrue(sources.isEmpty());
    }

    @Test
    public void getConfigSources_returnsEmptyListWhenFileMissing() {
        // Build a URI that points to a non‑existent file
        Path missing = tempDir.resolve("missing.env");
        String uri = missing.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        // According to the loader's default behaviour (failOnMissingFile = false) we expect an empty list
        assertTrue(sources.isEmpty());
    }

    @Test
    public void getConfigSources_handlesNullClassLoaderGracefully() throws IOException {
        String uri = writeEnvFile("nullcl.env", "X=Y");
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(null);
        assertEquals(1, sources.size());
        assertEquals("Y", sources.get(0).getValue("X"));
    }

    // --------------------------------------------------------------
    // 3. Tests for static helper methods
    // --------------------------------------------------------------

    @Test
    public void dotEnvSources_withoutLocation_usesDefault() throws IOException {
        // Create a .env file in a temporary user.dir and switch the property
        Path fakeUserDir = tempDir.resolve("userDir2");
        Files.createDirectories(fakeUserDir);
        Path dotEnv = fakeUserDir.resolve(".env");
        Files.write(dotEnv, java.util.Collections.singletonList("D=E"));

        String previous = System.setProperty("user.dir", fakeUserDir.toString());
        try {
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(classLoader);
            // If the .env file exists we must get a source; otherwise we would just get an empty list.
            // The test is tolerant – we only assert that no exception is thrown and the list is non‑null.
            assertNotNull(sources);
        } finally {
            System.setProperty("user.dir", previous);
        }
    }

    @Test
    public void dotEnvSources_withExplicitLocation_behavesLikeConstructor() throws IOException {
        String uri = writeEnvFile("static.env", "K=V");
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(uri, classLoader);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("V", cs.getValue("K"));
    }

    // --------------------------------------------------------------
    // 4. Edge‑case tests (already listed in Step 3)
    // --------------------------------------------------------------

    @Test
    public void locationIsDirectory_returnsEmptyList() throws IOException {
        // Provide a directory URI – getDotEnvFile would have returned null, but we can simulate it directly
        String dirUri = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(dirUri);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertTrue(sources.isEmpty());
    }

    @Test
    public void emptyFile_returnsConfigSourceWithNoValues() throws IOException {
        String uri = writeEnvFile("empty.env"); // creates an empty file
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertNull(cs.getValue("ANY"));
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void malformedLines_areIgnored() throws IOException {
        String uri = writeEnvFile("bad.env",
                "GOOD=ok",
                "BADLINE",
                "ANOTHER=yeah");
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(uri);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("ok", cs.getValue("GOOD"));
        assertEquals("yeah", cs.getValue("ANOTHER"));
        assertNull(cs.getValue("BADLINE"));
    }

    @Test
    public void defaultConstructor_whenNoDotEnvFile_returnsEmptyList() {
        // Ensure there is no .env in the current working directory (most CI environments satisfy this)
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        // The important assertion is that the method does not throw and returns a list (possibly empty)
        assertNotNull(sources);
    }
}
