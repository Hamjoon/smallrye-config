package io.smallrye.config;

import static io.smallrye.config.DotEnvConfigSourceProvider.dotEnvSources;
import static io.smallrye.config.SecuritySupport.getContextClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.util.Properties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.mockito.Mockito;
import java.nio.file.StandardOpenOption;
// import org.eclipse.microprofile.config.spi.ConfigException;

class DotEnvConfigSourceProvider_dotEnvSources_2_Test {

    @AfterEach
    void teardownAfterEach() {
        // Reset any thread‑context class‑loader changes made by a test.
        Thread.currentThread().setContextClassLoader(getContextClassLoader());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure any custom SecurityManager is removed.
        System.setSecurityManager(null);
    }

    /**
     * Writes a simple .env file (Java {@link Properties} format) to {@code target}.
     * Optional {@code extraLines} are appended verbatim – useful for comments,
     * malformed lines, etc.
     */
    private static void writeEnvFile(Path target, Map<String, String> entries, List<String> extraLines) throws IOException {
        Properties p = new Properties();
        entries.forEach(p::setProperty);
        try (FileOutputStream out = new FileOutputStream(target.toFile())) {
            p.store(out, null);
        }
        if (extraLines != null && !extraLines.isEmpty()) {
            Files.write(target, extraLines, java.nio.charset.StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        }
    }

    /**
     * Creates a {@link ClassLoader} that loads resources from the supplied directory.
     */
    private static ClassLoader classLoaderFromDir(Path dir) throws IOException {
        URL[] urls = new URL[] { dir.toUri().toURL() };
        return new java.net.URLClassLoader(urls, null);
    }

    /**
     * Returns a {@link URL} whose {@link URLConnection#getInputStream()} throws the
     * supplied {@link IOException}.  Used to test the provider's exception‑wrapping
     * behaviour.
     */
    private static URL urlThrowingIOException(IOException toThrow) {
        return new URL("test", null, -1, "/", new URLStreamHandler() {

            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {

                    @Override
                    public void connect() {
                        // no‑op
                    }

                    @Override
                    public java.io.InputStream getInputStream() throws IOException {
                        throw toThrow;
                    }
                };
            }
        });
    }

    @Test
    void dotEnvSourcesBasic(@TempDir Path tempDir) throws Exception {
        // create a simple .env file
        Properties env = new Properties();
        env.setProperty("MY_PROP", "1234");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
        // values are case‑insensitive and also available with dot notation
        assertEquals("1234", config.getRawValue("my.prop"));
        assertEquals("1234", config.getRawValue("MY_PROP"));
        // verify that the .env source has the expected ordinal (295)
        for (ConfigSource cs : config.getConfigSources()) {
            if (cs.getName().endsWith(".env]")) {
                assertEquals(295, cs.getOrdinal());
            }
        }
    }

    @Test
    void dotEnvSourcesProfiles(@TempDir Path tempDir) throws Exception {
        // main .env
        Properties main = new Properties();
        main.setProperty("MY_PROP_MAIN", "main");
        main.setProperty("MY_PROP_COMMON", "main");
        main.setProperty("MY_PROP_PROFILE", "main");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            main.store(out, null);
        }
        // .env-common
        Properties common = new Properties();
        common.setProperty("MY_PROP_COMMON", "common");
        common.setProperty("MY_PROP_PROFILE", "common");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-common").toFile())) {
            common.store(out, null);
        }
        // .env-dev
        Properties dev = new Properties();
        dev.setProperty("MY_PROP_DEV", "dev");
        dev.setProperty("MY_PROP_PROFILE", "dev");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-dev").toFile())) {
            dev.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withProfile("common,dev").withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
        // main values
        assertEquals("main", config.getRawValue("my.prop.main"));
        assertEquals("main", config.getRawValue("MY_PROP_MAIN"));
        // overridden by .env-common
        assertEquals("common", config.getRawValue("my.prop.common"));
        assertEquals("common", config.getRawValue("MY_PROP_COMMON"));
        // overridden by .env-dev (most specific)
        assertEquals("dev", config.getRawValue("my.prop.profile"));
        assertEquals("dev", config.getRawValue("MY_PROP_PROFILE"));
    }

    @Test
    void dotEnvSourcesConvertNames(@TempDir Path tempDir) throws Exception {
        Properties env = new Properties();
        env.setProperty("MY-PROP", "1234");
        env.setProperty("FOO_BAR_BAZ", "5678");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
        // hyphen becomes dot, underscore becomes dot as well
        assertEquals("1234", config.getRawValue("my.prop"));
        assertEquals("5678", config.getRawValue("foo.bar.baz"));
    }

    @Test
    void dotEnvSourcesMissingFile() {
        // Using the provider without a location – it should ignore missing files by default
        new SmallRyeConfigBuilder().withSources(new DotEnvConfigSourceProvider()).build();
        assertTrue(true, "Builder should succeed when missing file is ignored");
        // When failOnMissingFile() is forced to true, building must fail
        SmallRyeConfigBuilder failingBuilder = new SmallRyeConfigBuilder().withSources(new DotEnvConfigSourceProvider() {

            @Override
            protected boolean failOnMissingFile() {
                return true;
            }
        });
        assertThrows(IllegalArgumentException.class, failingBuilder::build);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validLocationWithExplicitClassLoader(@TempDir Path tempDir) throws Exception {
        // arrange – create a .env file with two entries
        Map<String, String> data = Map.of("ONE", "1", "TWO", "2");
        Path envFile = tempDir.resolve(".env");
        writeEnvFile(envFile, data, null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        // act
        List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), loader);
        // assert – exactly one source, name contains the location and properties match
        assertEquals(1, sources.size(), "Exactly one ConfigSource should be returned");
        ConfigSource cs = sources.get(0);
        assertTrue(cs.getName().contains(envFile.toString()), "ConfigSource name should contain the file location");
        assertEquals("1", cs.getValue("ONE"));
        assertEquals("2", cs.getValue("TWO"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullLocationFallsBackToDefault(@TempDir Path tempDir) throws Exception {
        // create a .env file in a temporary class‑path directory
        Path defaultEnv = tempDir.resolve(".env");
        writeEnvFile(defaultEnv, Map.of("DEFAULT_KEY", "defaultValue"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        // act – null location
        List<ConfigSource> sources = dotEnvSources(null, loader);
        // assert – one source with the default key
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("defaultValue", cs.getValue("DEFAULT_KEY"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyStringLocationTreatedAsNull(@TempDir Path tempDir) throws Exception {
        // same setup as previous test
        Path defaultEnv = tempDir.resolve(".env");
        writeEnvFile(defaultEnv, Map.of("EMPTY_KEY", "emptyValue"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        List<ConfigSource> sources = dotEnvSources("", loader);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("emptyValue", cs.getValue("EMPTY_KEY"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nonExistentLocationReturnsEmpty() {
        ClassLoader loader = getContextClassLoader();
        List<ConfigSource> sources = dotEnvSources("nonexistent/path/.env", loader);
        assertTrue(sources.isEmpty(), "No ConfigSource should be returned for a missing file");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullClassLoaderFallsBackToThreadContext(@TempDir Path tempDir) throws Exception {
        // write a .env file in the temporary directory
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Map.of("CTX_KEY", "ctxValue"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        // temporarily replace the thread‑context loader
        Thread.currentThread().setContextClassLoader(loader);
        List<ConfigSource> sources = dotEnvSources(env.toUri().toString(), null);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("ctxValue", cs.getValue("CTX_KEY"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unsupportedFileExtensionIsIgnored(@TempDir Path tempDir) throws Exception {
        Path txtFile = tempDir.resolve("config.txt");
        Files.writeString(txtFile, "IGNORED=YES");
        ClassLoader loader = classLoaderFromDir(tempDir);
        List<ConfigSource> sources = dotEnvSources(txtFile.toUri().toString(), loader);
        assertTrue(sources.isEmpty(), "Files with unsupported extensions must be ignored");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void directoryWithMultipleEnvFilesLoadsAll(@TempDir Path tempDir) throws Exception {
        // create three .env files
        writeEnvFile(tempDir.resolve(".env"), Map.of("A", "1"), null);
        writeEnvFile(tempDir.resolve(".env-dev"), Map.of("B", "2"), null);
        writeEnvFile(tempDir.resolve(".env-prod"), Map.of("C", "3"), null);
        // also a non‑env file that must be ignored
        Files.writeString(tempDir.resolve("ignore.txt"), "X=Y");
        ClassLoader loader = classLoaderFromDir(tempDir);
        List<ConfigSource> sources = dotEnvSources(tempDir.toUri().toString(), loader);
        // three env files → three ConfigSources
        assertEquals(3, sources.size());
        // verify each key is present in some source
        assertTrue(sources.stream().anyMatch(cs -> "1".equals(cs.getValue("A"))));
        assertTrue(sources.stream().anyMatch(cs -> "2".equals(cs.getValue("B"))));
        assertTrue(sources.stream().anyMatch(cs -> "3".equals(cs.getValue("C"))));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void ioExceptionDuringReadIsWrapped() {
        IOException ioEx = new IOException("simulated read failure");
        URL badUrl = urlThrowingIOException(ioEx);
        // The provider expects a String location, so we pass the URL string.
        ConfigException thrown = assertThrows(ConfigException.class, () -> dotEnvSources(badUrl.toString(), getContextClassLoader()));
        assertEquals(ioEx, thrown.getCause(), "Cause should be the original IOException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void parserIgnoresCommentsAndBlankLines(@TempDir Path tempDir) throws Exception {
        List<String> extra = List.of("", "# this is a comment", "   ", "KEY1 = value1   ", "   KEY2=   value2", "KEY3=value with = sign");
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Collections.emptyMap(), extra);
        ClassLoader loader = classLoaderFromDir(tempDir);
        List<ConfigSource> sources = dotEnvSources(env.toUri().toString(), loader);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("value1", cs.getValue("KEY1"));
        assertEquals("value2", cs.getValue("KEY2"));
        assertEquals("value with = sign", cs.getValue("KEY3"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void duplicateKeysLastWins(@TempDir Path tempDir) throws Exception {
        List<String> extra = List.of("DUP=first", "DUP=second", "DUP=third");
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Collections.emptyMap(), extra);
        ClassLoader loader = classLoaderFromDir(tempDir);
        ConfigSource cs = dotEnvSources(env.toUri().toString(), loader).get(0);
        assertEquals("third", cs.getValue("DUP"), "The last occurrence should win");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void valuesContainingEqualsAreHandledCorrectly(@TempDir Path tempDir) throws Exception {
        List<String> extra = List.of("URL=https://example.com?param=1&param=2");
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Collections.emptyMap(), extra);
        ClassLoader loader = classLoaderFromDir(tempDir);
        ConfigSource cs = dotEnvSources(env.toUri().toString(), loader).get(0);
        assertEquals("https://example.com?param=1&param=2", cs.getValue("URL"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unicodeCharactersArePreserved(@TempDir Path tempDir) throws Exception {
        List<String> extra = List.of("ключ=значение");
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Collections.emptyMap(), extra);
        ClassLoader loader = classLoaderFromDir(tempDir);
        ConfigSource cs = dotEnvSources(env.toUri().toString(), loader).get(0);
        assertEquals("значение", cs.getValue("ключ"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void locationStringIsTrimmed(@TempDir Path tempDir) throws Exception {
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Map.of("TRIM", "ok"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        String location = "   " + env.toUri().toString() + "   ";
        ConfigSource cs = dotEnvSources(location, loader).get(0);
        assertEquals("ok", cs.getValue("TRIM"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void absolutePathLocationWorks(@TempDir Path tempDir) throws Exception {
        Path env = tempDir.resolve("absolute.env");
        writeEnvFile(env, Map.of("ABS", "yes"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        // use the absolute file system path (no URI scheme)
        String absolutePath = env.toAbsolutePath().toString();
        ConfigSource cs = dotEnvSources(absolutePath, loader).get(0);
        assertEquals("yes", cs.getValue("ABS"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void onlyTopLevelEnvFilesAreLoaded(@TempDir Path tempDir) throws Exception {
        // top‑level file
        writeEnvFile(tempDir.resolve(".env"), Map.of("TOP", "1"), null);
        // sub‑directory with another .env (should be ignored)
        Path sub = Files.createDirectory(tempDir.resolve("sub"));
        writeEnvFile(sub.resolve(".env"), Map.of("SUB", "2"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        List<ConfigSource> sources = dotEnvSources(tempDir.toUri().toString(), loader);
        assertEquals(1, sources.size(), "Only the top‑level .env should be loaded");
        assertEquals("1", sources.get(0).getValue("TOP"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void classLoaderUnableToFindResourceReturnsEmpty() throws Exception {
        // create a .env file but use an empty URLClassLoader
        Path dummy = Files.createTempFile("unused", ".env");
        ClassLoader emptyLoader = new java.net.URLClassLoader(new URL[0]);
        List<ConfigSource> sources = dotEnvSources(dummy.toUri().toString(), emptyLoader);
        assertTrue(sources.isEmpty(), "Empty list expected when resources cannot be located");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fileNamedDotEnvWithoutExtensionIsLoaded(@TempDir Path tempDir) throws Exception {
        // name exactly ".env"
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Map.of("NOEXT", "value"), null);
        ClassLoader loader = classLoaderFromDir(tempDir);
        ConfigSource cs = dotEnvSources(env.toUri().toString(), loader).get(0);
        assertEquals("value", cs.getValue("NOEXT"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void malformedLinesAreIgnored(@TempDir Path tempDir) throws Exception {
        List<String> extra = List.of("GOOD=ok", "MALFORMED_LINE");
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Collections.emptyMap(), extra);
        ClassLoader loader = classLoaderFromDir(tempDir);
        ConfigSource cs = dotEnvSources(env.toUri().toString(), loader).get(0);
        assertEquals("ok", cs.getValue("GOOD"));
        assertNull(cs.getValue("MALFORMED_LINE"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullClassLoaderAndNoThreadContextThrowsNPE(@TempDir Path tempDir) throws Exception {
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Map.of("X", "Y"), null);
        // ensure thread‑context loader is null for the duration of the test
        Thread.currentThread().setContextClassLoader(null);
        assertThrows(NullPointerException.class, () -> dotEnvSources(env.toUri().toString(), null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void illegalPathCharactersCauseInvalidPathException() {
        String illegal = "src/test/resources/invalid<>?.env";
        assertThrows(InvalidPathException.class, () -> dotEnvSources(illegal, getContextClassLoader()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void malformedUrlThrowsIllegalArgumentException() {
        String badUrl = "ht!tp:/\\invalid-url";
        assertThrows(IllegalArgumentException.class, () -> dotEnvSources(badUrl, getContextClassLoader()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void securityManagerDeniesRead(@TempDir Path tempDir) throws Exception {
        Path env = tempDir.resolve(".env");
        writeEnvFile(env, Map.of("SEC", "blocked"), null);
        // Install a permissive SecurityManager that denies read access
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("read denied");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        assertThrows(SecurityException.class, () -> dotEnvSources(env.toUri().toString(), getContextClassLoader()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void classLoaderThrowsIOExceptionIsWrapped() {
        ClassLoader faulty = new java.net.URLClassLoader(new URL[0]) {

            @Override
            public java.util.Enumeration<URL> getResources(String name) throws IOException {
                throw new IOException("simulated IO failure");
            }
        };
        // Use a valid location – the failure occurs before the file is read
        String location = "any-location";
        ConfigException ex = assertThrows(ConfigException.class, () -> dotEnvSources(location, faulty));
        assertTrue(ex.getCause() instanceof IOException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unreadableDirectoryResultsInConfigException(@TempDir Path tempDir) throws Exception {
        Path dir = Files.createDirectory(tempDir.resolve("unreadable"));
        // remove read permission (POSIX only – guard with try/catch)
        try {
            Set<PosixFilePermission> perms = Collections.emptySet();
            Files.setPosixFilePermissions(dir, perms);
        } catch (UnsupportedOperationException e) {
            // Skip the test on non‑POSIX platforms
            return;
        }
        ClassLoader loader = classLoaderFromDir(tempDir);
        ConfigException ex = assertThrows(ConfigException.class, () -> dotEnvSources(dir.toUri().toString(), loader));
        assertTrue(ex.getCause() instanceof IOException);
    }
}