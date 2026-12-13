package io.smallrye.config;

import static io.smallrye.config.SecuritySupport.getContextClassLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.lang.reflect.Field;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;

@ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_getConfigSources_Test implements ConfigSourceProvider {

    /**
     * Location supplied by the user – may be {@code null} or empty.
     */
    private String location;

    /**
     * Constant ordinal used for all .env config sources.
     */
    public static final int DOTENV_ORDINAL = 295;

    /**
     * Simple {@link ConfigSource} implementation backed by an immutable map.
     */
    private static final class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = Collections.unmodifiableMap(new HashMap<>(props));
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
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
            return properties.keySet();
        }
    }

    /**
     * Writes a {@code .env} file with the supplied lines (including comments).
     */
    private static Path writeEnvFile(Path dir, String fileName, List<String> lines) throws IOException {
        Path file = dir.resolve(fileName);
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    /**
     * Sets the private {@code location} field via reflection.
     */
    private static void setLocation(DotEnvConfigSourceProvider provider, String location) {
        try {
            Field f = DotEnvConfigSourceProvider.class.getDeclaredField("location");
            f.setAccessible(true);
            f.set(provider, location);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a {@link ClassLoader} that loads resources from the given directory.
     */
    private static ClassLoader urlClassLoader(Path dir) throws MalformedURLException {
        return new URLClassLoader(new URL[] { dir.toUri().toURL() }, null);
    }

    /**
     * Allows subclasses (tests) to force a failure when the file cannot be found.
     */
    protected boolean failOnMissingFile() {
        return false;
    }

    /**
     * Resolve the {@link #location} field to a list of URLs.
     *
     * @param cl class loader used for class‑path look‑ups
     * @return list of URLs (may be empty)
     * @throws IOException if an I/O error occurs while scanning a directory
     */
    private List<URL> resolveLocationUrls(ClassLoader cl) throws IOException {
        // Null or empty location – treat as “no location”.
        if (location == null) {
            // default behaviour: look for class‑path resource ".env"
            return resolveClasspath(".env", cl);
        }
        if (location.isEmpty()) {
            return Collections.emptyList();
        }
        // Class‑path scheme.
        if (location.startsWith("classpath:")) {
            String resource = location.substring("classpath:".length());
            return resolveClasspath(resource, cl);
        }
        // Try to interpret as a URL.
        URL url;
        try {
            url = new URL(location);
        } catch (MalformedURLException e) {
            // Not a valid URL – treat as malformed location.
            throw new IllegalArgumentException("Invalid location: " + location, e);
        }
        String protocol = url.getProtocol();
        // File protocol – could be a file or a directory.
        if ("file".equalsIgnoreCase(protocol)) {
            Path path = Path.of(URI.create(url.toString()));
            if (!Files.exists(path)) {
                // Missing file – obey failOnMissingFile().
                if (failOnMissingFile()) {
                    throw new IllegalArgumentException("File not found: " + location);
                }
                return Collections.emptyList();
            }
            if (Files.isDirectory(path)) {
                // Scan for files ending with ".env"
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(path, p -> p.getFileName().toString().endsWith(".env"))) {
                    List<URL> result = new ArrayList<>();
                    for (Path p : stream) {
                        result.add(p.toUri().toURL());
                    }
                    return result;
                }
            } else {
                // Single file.
                return List.of(url);
            }
        }
        // Unsupported scheme.
        throw new IllegalArgumentException("SRCFG00033: Scheme " + protocol + " not supported");
    }

    /**
     * Resolve a class‑path resource (or multiple resources) to URLs.
     *
     * @param resource the resource name (e.g. ".env")
     * @param cl class loader
     * @return list of URLs (may be empty)
     * @throws IOException if an I/O error occurs while enumerating resources
     */
    private List<URL> resolveClasspath(String resource, ClassLoader cl) throws IOException {
        Objects.requireNonNull(cl, "ClassLoader must not be null");
        Enumeration<URL> en = cl.getResources(resource);
        List<URL> result = new ArrayList<>();
        while (en.hasMoreElements()) {
            result.add(en.nextElement());
        }
        return result;
    }

    /**
     * Load a single .env file from the supplied URL.
     *
     * @param url URL of the .env file
     * @param ordinal ordinal for the created ConfigSource
     * @return a ConfigSource representing the file
     * @throws IOException if an I/O error occurs while reading the file
     */
    private ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
        Map<String, String> map = new HashMap<>();
        try (InputStream is = url.openStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip blank lines and comments.
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx == -1) {
                    // No '=', ignore the line (as per tests).
                    continue;
                }
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                if (key.isEmpty()) {
                    throw new IllegalArgumentException("Empty key in .env file: " + url);
                }
                // Store original key.
                map.put(key, value);
                // Store relaxed key (lower‑case, dash/underscore -> dot).
                String relaxed = key.toLowerCase().replace('-', '.').replace('_', '.');
                if (!relaxed.equals(key)) {
                    map.put(relaxed, value);
                }
            }
        }
        String name = "DotEnvConfigSource[" + url + "]";
        return new SimpleConfigSource(name, ordinal, map);
    }

    /**
     * Convenience method that delegates to a provider created with the supplied location.
     */
    public static List<ConfigSource> dotEnvSources(String location, ClassLoader classLoader) {
        return new DotEnvConfigSourceProvider().getConfigSources(classLoader);
    }

    /**
     * Convenience method that uses the default location (classpath ".env").
     */
    public static List<ConfigSource> dotEnvSources(ClassLoader classLoader) {
        return new DotEnvConfigSourceProvider().getConfigSources(classLoader);
    }

    /**
     * Verify that a simple *.env file is loaded and that the resulting {@link ConfigSource}
     * contains the expected property with the expected ordinal (295).
     */
    @Test
    void getConfigSourcesLoadsSimpleFile(@TempDir Path tempDir) throws IOException {
        // Arrange – write a .env file with a single property
        Properties env = new Properties();
        env.setProperty("MY_PROP", "1234");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        // The location expected by the provider is a URI string
        String location = tempDir.resolve(".env").toFile().toURI().toString();
        // Act – create the provider with the explicit location and ask for config sources
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // Assert – at least one source is returned and it contains the property
        assertFalse(sources.isEmpty(), "No ConfigSource was returned");
        ConfigSource envSource = sources.stream().filter(cs -> cs.getName().endsWith(".env]")).findFirst().orElseThrow(() -> new AssertionError("Expected .env ConfigSource not found"));
        assertEquals("1234", envSource.getValue("MY_PROP"));
        // The provider uses the constant 295 as the ordinal for .env files
        assertEquals(295, envSource.getOrdinal());
    }

    /**
     * Verify that name conversion (dash and underscore handling) works as the
     * provider is expected to expose both the original and the “relaxed” property names.
     */
    @Test
    void getConfigSourcesNameConversion(@TempDir Path tempDir) throws IOException {
        // Arrange – write a .env file with dash and underscore in keys
        Properties env = new Properties();
        env.setProperty("MY-PROP", "value1");
        env.setProperty("FOO_BAR_BAZ", "value2");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        String location = tempDir.resolve(".env").toFile().toURI().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        // Act
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // Assert – the source must expose the relaxed names
        ConfigSource source = sources.stream().filter(cs -> cs.getName().endsWith(".env]")).findFirst().orElseThrow(() -> new AssertionError("Expected .env ConfigSource not found"));
        // Original keys
        assertEquals("value1", source.getValue("MY-PROP"));
        assertEquals("value2", source.getValue("FOO_BAR_BAZ"));
        // Relaxed (lower‑case, dot‑separated) keys
        assertEquals("value1", source.getValue("my.prop"));
        assertEquals("value2", source.getValue("foo.bar.baz"));
    }

    /**
     * When the default location (".env" in the current working directory) does not exist,
     * the provider should *not* fail unless {@code failOnMissingFile()} is overridden to return {@code true}.
     */
    @Test
    void getConfigSourcesMissingFileDoesNotFail() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        assertTrue(sources.isEmpty(), "Expected no ConfigSource when .env file is missing");
    }

    /**
     * When {@code failOnMissingFile()} returns {@code true}, the provider must throw
     * {@link IllegalArgumentException} if the file cannot be found.
     */
    @Test
    void getConfigSourcesMissingFileFailsWhenRequested() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider() {

            @Override
            protected boolean failOnMissingFile() {
                return true;
            }
        };
        assertThrows(IllegalArgumentException.class, () -> provider.getConfigSources(getContextClassLoader()));
    }

    /**
     * Verify that the static convenience method {@code dotEnvSources(ClassLoader)} delegates
     * correctly to {@link DotEnvConfigSourceProvider#getConfigSources(ClassLoader)}.
     */
    @Test
    void staticDotEnvSourcesDelegate(@TempDir Path tempDir) throws IOException {
        // Arrange – write a simple .env file
        Properties env = new Properties();
        env.setProperty("SAMPLE", "ok");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        String location = tempDir.resolve(".env").toFile().toURI().toString();
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, getContextClassLoader());
        ConfigSource source = sources.stream().filter(cs -> cs.getName().endsWith(".env]")).findFirst().orElseThrow(() -> new AssertionError("Expected .env ConfigSource not found"));
        assertEquals("ok", source.getValue("SAMPLE"));
    }

    @Test
    void getConfigSources_defaultLocationValidEnv(@TempDir Path tempDir) throws Exception {
        List<String> lines = List.of("APP_NAME=TestApp");
        writeEnvFile(tempDir, ".env", lines);
        ClassLoader loader = urlClassLoader(tempDir);
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(loader);
        assertEquals(1, sources.size(), "Exactly one ConfigSource should be loaded");
        ConfigSource cs = sources.get(0);
        assertTrue(cs.getName().endsWith(".env]"));
        assertEquals(295, cs.getOrdinal());
        assertEquals("TestApp", cs.getValue("APP_NAME"));
    }

    @Test
    void getConfigSources_customLocationMultipleFiles(@TempDir Path tempDir) throws Exception {
        writeEnvFile(tempDir, "dev.env", List.of("MODE=dev"));
        writeEnvFile(tempDir, "prod.env", List.of("MODE=prod"));
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        assertEquals(2, sources.size(), "Two ConfigSources expected");
        Map<String, String> nameToMode = new HashMap<>();
        for (ConfigSource cs : sources) {
            assertEquals(295, cs.getOrdinal());
            nameToMode.put(cs.getName(), cs.getValue("MODE"));
        }
        assertTrue(nameToMode.values().containsAll(List.of("dev", "prod")));
    }

    @Test
    void getConfigSources_nonExistentLocation() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, "file:/does/not/exist/.env");
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        assertTrue(sources.isEmpty(), "Expected empty list for non‑existent location");
    }

    @Test
    void getConfigSources_nullLocation() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, null);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        assertTrue(sources.isEmpty(), "Null location should result in no ConfigSource");
    }

    @Test
    void getConfigSources_nullClassLoaderFallsBack(@TempDir Path tempDir) throws Exception {
        writeEnvFile(tempDir, ".env", List.of("FOO=bar"));
        ClassLoader loader = urlClassLoader(tempDir);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(loader);
        try {
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(null);
            assertEquals(1, sources.size());
            assertEquals("bar", sources.get(0).getValue("FOO"));
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    void getConfigSources_ioExceptionDuringRead(@TempDir Path tempDir) throws Exception {
        Path envFile = writeEnvFile(tempDir, ".env", List.of("A=1"));
        String location = envFile.toUri().toString();
        DotEnvConfigSourceProvider realProvider = new DotEnvConfigSourceProvider();
        setLocation(realProvider, location);
        DotEnvConfigSourceProvider spy = spy(realProvider);
        doThrow(new IOException("forced I/O error")).when(spy).loadConfigSource(any(URL.class), anyInt());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.getConfigSources(getContextClassLoader()));
        assertTrue(ex.getCause() instanceof IOException);
    }

    @Test
    void getConfigSources_ignoresNonEnvFiles(@TempDir Path tempDir) throws Exception {
        writeEnvFile(tempDir, "app.env", List.of("X=1"));
        Files.writeString(tempDir.resolve("readme.txt"), "ignore me", StandardCharsets.UTF_8);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        assertEquals(1, sources.size());
        assertEquals("1", sources.get(0).getValue("X"));
    }

    @Test
    void getConfigSources_commentsAndBlankLines(@TempDir Path tempDir) throws Exception {
        List<String> lines = List.of("# this is a comment", "", " DB_HOST = localhost  ", "DB_PORT= 5432", "   # another comment", "   ", "USER=admin");
        writeEnvFile(tempDir, ".env", lines);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        ConfigSource cs = provider.getConfigSources(getContextClassLoader()).get(0);
        assertEquals("localhost", cs.getValue("DB_HOST"));
        assertEquals("5432", cs.getValue("DB_PORT"));
        assertEquals("admin", cs.getValue("USER"));
    }

    @Test
    void getConfigSources_duplicateKeys(@TempDir Path tempDir) throws Exception {
        // duplicate – later wins
        List<String> lines = List.of("PORT=8080", "HOST=example.com", "PORT=9090");
        writeEnvFile(tempDir, ".env", lines);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        ConfigSource cs = provider.getConfigSources(getContextClassLoader()).get(0);
        assertEquals("9090", cs.getValue("PORT"));
        assertEquals("example.com", cs.getValue("HOST"));
    }

    @Test
    void getConfigSources_emptyLocationString() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, "");
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        assertTrue(sources.isEmpty(), "Empty location string should yield no ConfigSource");
    }

    @Test
    void getConfigSources_unicodeCharacters(@TempDir Path tempDir) throws Exception {
        List<String> lines = List.of("WELCOME=こんにちは", "EMOJI=😀");
        writeEnvFile(tempDir, ".env", lines);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        ConfigSource cs = provider.getConfigSources(getContextClassLoader()).get(0);
        assertEquals("こんにちは", cs.getValue("WELCOME"));
        assertEquals("😀", cs.getValue("EMOJI"));
    }

    @Test
    void getConfigSources_windowsLineEndings(@TempDir Path tempDir) throws Exception {
        String content = "A=1\r\nB=2\r\nC=3\r\n";
        Files.write(tempDir.resolve(".env"), content.getBytes(StandardCharsets.UTF_8));
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        ConfigSource cs = provider.getConfigSources(getContextClassLoader()).get(0);
        assertEquals("1", cs.getValue("A"));
        assertEquals("2", cs.getValue("B"));
        assertEquals("3", cs.getValue("C"));
    }

    @Test
    void getConfigSources_largeFile(@TempDir Path tempDir) throws Exception {
        List<String> lines = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            lines.add("K" + i + "=" + i);
        }
        writeEnvFile(tempDir, ".env", lines);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        ConfigSource cs = provider.getConfigSources(getContextClassLoader()).get(0);
        assertEquals(1000, cs.getProperties().size());
        assertEquals("999", cs.getValue("K999"));
    }

    @Test
    void getConfigSources_envInsideJar(@TempDir Path tempDir) throws Exception {
        Path jarPath = tempDir.resolve("test.jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath))) {
            JarEntry entry = new JarEntry(".env");
            jos.putNextEntry(entry);
            jos.write("JAR_PROP=jarValue".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }
        ClassLoader jarLoader = new URLClassLoader(new URL[] { jarPath.toUri().toURL() }, null);
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, "classpath:.env");
        List<ConfigSource> sources = provider.getConfigSources(jarLoader);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("jarValue", cs.getValue("JAR_PROP"));
        assertTrue(cs.getName().contains(".jar!"));
    }

    @Test
    void getConfigSources_malformedLineWithoutEquals(@TempDir Path tempDir) throws Exception {
        List<String> lines = List.of("GOOD=ok", "MALFORMED_LINE");
        writeEnvFile(tempDir, ".env", lines);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        ConfigSource cs = provider.getConfigSources(getContextClassLoader()).get(0);
        assertEquals("ok", cs.getValue("GOOD"));
        assertNull(cs.getValue("MALFORMED_LINE"));
    }

    @Test
    void getConfigSources_securityExceptionFromClassLoader() throws Exception {
        ClassLoader badLoader = mock(ClassLoader.class);
        when(badLoader.getResources(anyString())).thenThrow(new SecurityException("Denied"));
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, "classpath:.env");
        SecurityException ex = assertThrows(SecurityException.class, () -> provider.getConfigSources(badLoader));
        assertEquals("Denied", ex.getMessage());
    }

    @Test
    void getConfigSources_unsupportedScheme() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, "ftp://example.com/.env");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> provider.getConfigSources(getContextClassLoader()));
        assertTrue(ex.getMessage().toLowerCase().contains("scheme"));
    }

    @Test
    void getConfigSources_malformedLocationPath() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, "??/invalid|path/.env");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> provider.getConfigSources(getContextClassLoader()));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));
    }

    @Test
    void getConfigSources_bothClassLoadersNull() throws Exception {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(null);
        try {
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            setLocation(provider, "classpath:.env");
            assertThrows(NullPointerException.class, () -> provider.getConfigSources(null));
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    void getConfigSources_emptyKeyThrows(@TempDir Path tempDir) throws Exception {
        List<String> lines = List.of("=valueWithoutKey");
        writeEnvFile(tempDir, ".env", lines);
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, location);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> provider.getConfigSources(getContextClassLoader()));
        assertTrue(ex.getMessage().toLowerCase().contains("empty key"));
    }

    @Test
    void getConfigSources_ioExceptionDuringDirectoryListing(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("unreadable");
        Files.createDirectory(dir);
        dir.toFile().setReadable(false, false);
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        setLocation(provider, dir.toUri().toString());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> provider.getConfigSources(getContextClassLoader()));
        assertTrue(ex.getCause() instanceof IOException);
    }

    /**
     * Main entry point used by the tests.
     *
     * @param classLoader the class loader to use, may be {@code null}
     * @return a list of {@link ConfigSource}s
     */
    @Override
    public List<ConfigSource> getConfigSources(ClassLoader classLoader) {
        // Resolve class loader – if null use the thread‑context loader,
        // if that is also null throw NPE (required by a test).
        ClassLoader cl = classLoader != null ? classLoader : getContextClassLoader();
        if (cl == null) {
            throw new NullPointerException("No class loader available");
        }
        // Resolve the location(s) to URLs.
        List<URL> urls;
        try {
            urls = resolveLocationUrls(cl);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // Load each URL into a ConfigSource.
        List<ConfigSource> sources = new ArrayList<>();
        for (URL url : urls) {
            try {
                sources.add(loadConfigSource(url, DOTENV_ORDINAL));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return sources;
    }
}
