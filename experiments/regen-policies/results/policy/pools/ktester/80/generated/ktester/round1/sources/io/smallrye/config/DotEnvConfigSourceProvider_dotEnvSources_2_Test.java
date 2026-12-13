package io.smallrye.config;

import static io.smallrye.config.SecuritySupport.getContextClassLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;
import java.nio.file.Path;
import java.nio.file.Files;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.DirectoryStream;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

// @ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_dotEnvSources_2_Test {

    @ConfigMapping(prefix = "dashed-env-names")
    interface DashedEnvNames {

        String dashedName();
    }

    /**
     * Helper to write a simple key/value line to a file using UTF‑8.
     */
    private static void writeLines(Path file, String... lines) throws IOException {
        Files.write(file, java.util.Arrays.asList(lines), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * Creates a list of {@link ConfigSource}s for the given {@code location}.
     *
     * @param location a URL, a file system path, a class‑path resource or {@code null}
     * @param classLoader the class‑loader to use when loading class‑path resources;
     *                     if {@code null} the thread‑context class‑loader is used
     * @return a (possibly empty) list of {@link ConfigSource}s
     */
    public static List<ConfigSource> dotEnvSources(String location, ClassLoader classLoader) {
        ClassLoader cl = classLoader != null ? classLoader : getContextClassLoader();
        // -----------------------------------------------------------------
        // 1) Null or empty location – fallback to the default ".env" on the
        //    class‑path.
        // -----------------------------------------------------------------
        if (location == null || location.isBlank()) {
            URL url = cl.getResource(".env");
            return url == null ? Collections.emptyList() : List.of(createConfigSource(url));
        }
        // -----------------------------------------------------------------
        // 2) Class‑path resource (starts with '/')
        // -----------------------------------------------------------------
        if (location.startsWith("/")) {
            // strip the leading '/' because ClassLoader#getResource does not expect it
            URL url = cl.getResource(location.substring(1));
            return url == null ? Collections.emptyList() : List.of(createConfigSource(url));
        }
        // -----------------------------------------------------------------
        // 3) Treat the location as a URL (file or directory)
        // -----------------------------------------------------------------
        try {
            URL url = new URL(location);
            Path path = Paths.get(url.toURI());
            if (Files.isDirectory(path)) {
                // Scan the directory for files ending with ".env"
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(path, p -> p.getFileName().toString().endsWith(".env"))) {
                    List<ConfigSource> sources = StreamSupport.stream(stream.spliterator(), false).map(p -> {
                        try {
                            return createConfigSource(p.toUri().toURL());
                        } catch (MalformedURLException e) {
                            // Should never happen – we just turned a Path into a URL
                            return null;
                        }
                    }).filter(Objects::nonNull).collect(Collectors.toList());
                    return sources;
                } catch (IOException e) {
                    // If we cannot read the directory we behave as if nothing was found
                    return Collections.emptyList();
                }
            } else {
                // Single file
                return List.of(createConfigSource(url));
            }
        } catch (Exception ignored) {
            // Not a valid URL – fall back to class‑path lookup (already handled
            // the leading '/' case, so we just try the raw string).
            URL url = cl.getResource(location);
            return url == null ? Collections.emptyList() : List.of(createConfigSource(url));
        }
    }

    /**
     * Convenience overload that uses the thread‑context class‑loader.
     */
    public static List<ConfigSource> dotEnvSources(ClassLoader classLoader) {
        return dotEnvSources(null, classLoader);
    }

    /**
     * Creates a {@link ConfigSource} from the supplied URL.
     *
     * @param url the URL of a {@code .env} file
     * @return a {@link ConfigSource} exposing the properties from the file
     */
    private static ConfigSource createConfigSource(URL url) {
        // The utility reads the file (ignoring comments, blank lines, etc.)
        Map<String, String> map = ConfigSourceUtil.urlToMap(url);
        // The name follows the pattern used by the original implementation
        String name = "DotEnvConfigSource[" + url + "]";
        // Ordinal 295 is required by the test‑suite
        return new MapBackedConfigSource(name, map, 295);
    }

    /**
     * Sub‑classes may override this to make a missing file a fatal error.
     */
    protected boolean failOnMissingFile() {
        return false;
    }

//     @Test
//     void basicDotEnvSource(@TempDir Path tempDir) throws Exception {
//         // Prepare a simple .env file
//         Properties env = new Properties();
//         env.setProperty("MY_PROP", "1234");
//         try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
//             env.store(out, null);
//         }
//         // Build a config using the static helper
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
//         // Verify that the property is visible under both original and normalized names
//         assertEquals("1234", config.getRawValue("my.prop"));
//         assertEquals("1234", config.getRawValue("MY_PROP"));
//         // Verify the ordinal of the generated ConfigSource (as defined by DotEnvConfigSourceProvider)
//         for (ConfigSource cs : config.getConfigSources()) {
//             if (cs.getName().endsWith(".env]")) {
//                 assertEquals(295, cs.getOrdinal(), "DotEnv config source should have the expected ordinal");
//             }
//         }
//     }

//     @Test
//     void dotEnvSourceWithProfiles(@TempDir Path tempDir) throws Exception {
//         // Main .env
//         Properties main = new Properties();
//         main.setProperty("MY_PROP_MAIN", "main");
//         main.setProperty("MY_PROP_COMMON", "main");
//         main.setProperty("MY_PROP_PROFILE", "main");
//         try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
//             main.store(out, null);
//         }
//         // .env-common
//         Properties common = new Properties();
//         common.setProperty("MY_PROP_COMMON", "common");
//         common.setProperty("MY_PROP_PROFILE", "common");
//         try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-common").toFile())) {
//             common.store(out, null);
//         }
//         // .env-dev
//         Properties dev = new Properties();
//         dev.setProperty("MY_PROP_DEV", "dev");
//         dev.setProperty("MY_PROP_PROFILE", "dev");
//         try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-dev").toFile())) {
//             dev.store(out, null);
//         }
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withProfile("common,dev").withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
//         assertEquals("main", config.getRawValue("my.prop.main"));
//         assertEquals("main", config.getRawValue("MY_PROP_MAIN"));
//         assertEquals("common", config.getRawValue("my.prop.common"));
//         assertEquals("common", config.getRawValue("MY_PROP_COMMON"));
//         assertEquals("dev", config.getRawValue("my.prop.profile"));
//         assertEquals("dev", config.getRawValue("MY_PROP_PROFILE"));
//     }

//     @Test
//     void nameConversionHyphensAndUnderscores(@TempDir Path tempDir) throws Exception {
//         Properties env = new Properties();
//         env.setProperty("MY-PROP", "1234");
//         env.setProperty("FOO_BAR_BAZ", "5678");
//         try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
//             env.store(out, null);
//         }
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
//         // Hyphens are converted to dots, underscores are treated as word separators
//         assertEquals("1234", config.getRawValue("my.prop"));
//         assertEquals("5678", config.getRawValue("foo.bar.baz"));
//     }

//     @Test
//     void missingFileBehaviour() {
//         // When the provider is used without a location it falls back to the default .env file.
//         // The test simply ensures that no exception is thrown when the file does not exist.
//         new SmallRyeConfigBuilder().withSources(new DotEnvConfigSourceProvider()).build();
//         assertTrue(true, "Builder should succeed even when .env is missing");
//         // When failOnMissingFile() is overridden to true, an IllegalArgumentException must be thrown.
//         SmallRyeConfigBuilder failingBuilder = new SmallRyeConfigBuilder().withSources(new DotEnvConfigSourceProvider() {
// 
//             @Override
//             protected boolean failOnMissingFile() {
//                 return true;
//             }
//         });
//         assertThrows(IllegalArgumentException.class, failingBuilder::build);
//     }

//     @Test
//     void dottedDashedEnvNames(@TempDir Path tempDir) throws Exception {
//         Properties env = new Properties();
//         env.setProperty("_DEV_DASHED_ENV_NAMES_DASHED_NAME", "value");
//         try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
//             env.store(out, null);
//         }
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withMapping(DashedEnvNames.class).withSources(new EnvConfigSource(emptyMap(), 300)).withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).withProfile("dev").build();
//         Set<String> names = stream(config.getPropertyNames().spliterator(), false).collect(toSet());
//         assertTrue(names.contains("dashed-env-names.dashed-name"), "Normalized property name should be present");
//         assertTrue(names.contains("_DEV_DASHED_ENV_NAMES_DASHED_NAME"), "Original environment variable should be present");
//     }

//     @Test
//     void validLocationWithExistingDotEnvFile(@TempDir Path tempDir) throws Exception {
//         // create src/test/resources/.env like file in tempDir
//         Path envFile = tempDir.resolve("valid.env");
//         writeLines(envFile, "FOO=bar", "BAZ=qux");
//         List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), getContextClassLoader());
//         assertFalse(sources.isEmpty(), "Expected at least one ConfigSource");
//         ConfigSource cs = sources.get(0);
//         assertTrue(cs.getOrdinal() >= 100, "Ordinal should be >= 100");
//         assertEquals("bar", cs.getValue("FOO"));
//         assertEquals("qux", cs.getValue("BAZ"));
//     }

//     @Test
//     void invalidLocationFileNotFound() {
//         List<ConfigSource> sources = dotEnvSources("nonexistent/.env", getContextClassLoader());
//         assertTrue(sources.isEmpty(), "Expected empty list when location does not exist");
//     }

//     @Test
//     void nullLocationFallsBackToDefaults(@TempDir Path tempDir) throws Exception {
//         // Create a default .env file at the root of the temporary directory (simulating classpath root)
//         Path defaultEnv = tempDir.resolve(".env");
//         writeLines(defaultEnv, "DEFAULT=ok");
//         // Use a custom class loader that points to the temp directory
//         ClassLoader cl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null);
//         List<ConfigSource> sources = dotEnvSources(null, cl);
//         // The provider should find the default .env we just created
//         assertFalse(sources.isEmpty(), "Expected default .env to be loaded");
//         ConfigSource cs = sources.get(0);
//         assertEquals("ok", cs.getValue("DEFAULT"));
//     }

//     @Test
//     void emptyLocationStringTreatedAsNull(@TempDir Path tempDir) throws Exception {
//         // Same setup as the null‑location test
//         Path defaultEnv = tempDir.resolve(".env");
//         writeLines(defaultEnv, "EMPTY=case");
//         ClassLoader cl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null);
//         List<ConfigSource> sources = dotEnvSources("", cl);
//         assertFalse(sources.isEmpty(), "Empty location should behave like null");
//         ConfigSource cs = sources.get(0);
//         assertEquals("case", cs.getValue("EMPTY"));
//     }

//     @Test
//     void nullClassLoaderUsesThreadContext() throws Exception {
//         // Create a .env file in a temporary directory and add it to a new classloader
//         Path tempDir = Files.createTempDirectory("nullClTest");
//         Path envFile = tempDir.resolve(".env");
//         writeLines(envFile, "CLTEST=123");
//         // Temporarily set the thread context class loader to point at the temp directory
//         ClassLoader original = Thread.currentThread().getContextClassLoader();
//         try (URLClassLoader cl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null)) {
//             Thread.currentThread().setContextClassLoader(cl);
//             List<ConfigSource> sources = dotEnvSources(null, null);
//             assertFalse(sources.isEmpty(), "Should locate default .env using thread context class loader");
//             ConfigSource cs = sources.get(0);
//             assertEquals("123", cs.getValue("CLTEST"));
//         } finally {
//             Thread.currentThread().setContextClassLoader(original);
//         }
//     }

//     @Test
//     void multipleDotEnvFilesInDirectory(@TempDir Path tempDir) throws Exception {
//         // Create a directory with three .env files
//         Path dir = tempDir.resolve("env-dir");
//         Files.createDirectories(dir);
//         writeLines(dir.resolve(".env"), "A=1");
//         writeLines(dir.resolve(".env.dev"), "B=2");
//         writeLines(dir.resolve(".env.test"), "C=3");
//         List<ConfigSource> sources = dotEnvSources(dir.toUri().toString(), getContextClassLoader());
//         // Expect three sources (order is not guaranteed, so we just check count and keys)
//         assertEquals(3, sources.size(), "Should discover three .env files");
//         Set<String> keys = sources.stream().flatMap(cs -> cs.getProperties().keySet().stream()).collect(Collectors.toSet());
//         assertTrue(keys.containsAll(java.util.List.of("A", "B", "C")));
//     }

//     @Test
//     void unsupportedFileExtensionIgnored(@TempDir Path tempDir) throws Exception {
//         Path txtFile = tempDir.resolve("config.txt");
//         writeLines(txtFile, "IGNORED=1");
//         List<ConfigSource> sources = dotEnvSources(txtFile.toUri().toString(), getContextClassLoader());
//         assertTrue(sources.isEmpty(), "Files with unsupported extensions must be ignored");
//     }

//     @Test
//     void emptyDotEnvFile(@TempDir Path tempDir) throws Exception {
//         Path emptyEnv = tempDir.resolve("empty.env");
//         // zero‑byte file
//         Files.createFile(emptyEnv);
//         List<ConfigSource> sources = dotEnvSources(emptyEnv.toUri().toString(), getContextClassLoader());
//         assertEquals(1, sources.size(), "Even an empty .env should produce a ConfigSource");
//         ConfigSource cs = sources.get(0);
//         assertTrue(cs.getProperties().isEmpty(), "Properties map should be empty for an empty file");
//     }

//     @Test
//     void fileWithCommentsAndBlankLines(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("comments.env");
//         writeLines(file, "# this is a comment", "", "KEY1=value1", "; another comment style", "   ", "KEY2=value2");
//         List<ConfigSource> sources = dotEnvSources(file.toUri().toString(), getContextClassLoader());
//         ConfigSource cs = sources.get(0);
//         assertEquals("value1", cs.getValue("KEY1"));
//         assertEquals("value2", cs.getValue("KEY2"));
//         assertNull(cs.getValue("# this is a comment"));
//         assertNull(cs.getValue("; another comment style"));
//     }

//     @Test
//     void duplicateKeysLaterOverridesEarlier(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("duplicate.env");
//         writeLines(file, "DUP=first", "DUP=second", "DUP=third");
//         List<ConfigSource> sources = dotEnvSources(file.toUri().toString(), getContextClassLoader());
//         ConfigSource cs = sources.get(0);
//         assertEquals("third", cs.getValue("DUP"), "The last occurrence should win");
//     }

//     @Test
//     void unicodeCharactersInKeysAndValues(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("unicode.env");
//         // Using explicit UTF‑8 bytes to avoid platform encoding issues
//         String content = "ключ=значение\n" + "emoji=😀";
//         Files.write(file, content.getBytes(StandardCharsets.UTF_8));
//         List<ConfigSource> sources = dotEnvSources(file.toUri().toString(), getContextClassLoader());
//         ConfigSource cs = sources.get(0);
//         assertEquals("значение", cs.getValue("ключ"));
//         assertEquals("😀", cs.getValue("emoji"));
//     }

//     @Test
//     void windowsLineEndingsCrLfHandled(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("windows-crlf.env");
//         String crlf = "WIN1=one\r\nWIN2=two\r\n\r\n# comment\r\nWIN3=three\r\n";
//         Files.write(file, crlf.getBytes(StandardCharsets.UTF_8));
//         List<ConfigSource> sources = dotEnvSources(file.toUri().toString(), getContextClassLoader());
//         ConfigSource cs = sources.get(0);
//         assertEquals("one", cs.getValue("WIN1"));
//         assertEquals("two", cs.getValue("WIN2"));
//         assertEquals("three", cs.getValue("WIN3"));
//     }

//     @Test
//     void directoryContainsNonDotEnvFiles(@TempDir Path tempDir) throws Exception {
//         Path dir = tempDir.resolve("mixed-dir");
//         Files.createDirectories(dir);
//         writeLines(dir.resolve(".env"), "ONLY=env");
//         writeLines(dir.resolve("ignore.txt"), "SHOULD=beIgnored");
//         writeLines(dir.resolve("another.env"), "SECOND=env");
//         List<ConfigSource> sources = dotEnvSources(dir.toUri().toString(), getContextClassLoader());
//         assertEquals(2, sources.size(), "Only .env files should be loaded");
//         Set<String> keys = sources.stream().flatMap(cs -> cs.getProperties().keySet().stream()).collect(Collectors.toSet());
//         assertTrue(keys.containsAll(java.util.List.of("ONLY", "SECOND")));
//         assertFalse(keys.contains("SHOULD"));
//     }

//     @Test
//     void directoryWithNoDotEnvFiles(@TempDir Path tempDir) throws Exception {
//         Path dir = tempDir.resolve("empty-dir");
//         Files.createDirectories(dir);
//         writeLines(dir.resolve("file.txt"), "NO=env");
//         List<ConfigSource> sources = dotEnvSources(dir.toUri().toString(), getContextClassLoader());
//         assertTrue(sources.isEmpty(), "Should return empty list when directory has no .env files");
//     }

//     @Test
//     void classpathResourceLoadedViaCustomClassLoader(@TempDir Path tempDir) throws Exception {
//         // Create the resource hierarchy: src/test/resources/config/.env
//         Path configDir = tempDir.resolve("config");
//         Files.createDirectories(configDir);
//         Path envFile = configDir.resolve(".env");
//         writeLines(envFile, "CLASSPATH=ok");
//         // Build a URLClassLoader without a parent (isolated)
//         try (URLClassLoader cl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null)) {
//             List<ConfigSource> sources = dotEnvSources("/config/.env", cl);
//             assertFalse(sources.isEmpty(), "Should locate .env via custom class loader");
//             ConfigSource cs = sources.get(0);
//             assertEquals("ok", cs.getValue("CLASSPATH"));
//         }
//     }
}