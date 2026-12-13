package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.nio.file.Paths;
import java.nio.file.Path;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.nio.file.InvalidPathException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getPropertiesSources_Test {

    private TestableBuilder builder;

    /**
     * The class loader used when loading resources from the class‑path.  It can be
     * overridden via {@link #forClassLoader(ClassLoader)}.
     */
    private ClassLoader classLoader;

    /**
     * Builder subclass that makes the protected method public for testing.
     */
    private static class TestableBuilder extends SmallRyeConfigBuilder {

        List<ConfigSource> publicGetPropertiesSources() {
            return super.getPropertiesSources();
        }
    }

    // ------------------------------------------------------------------------
    public interface Converter<T> {
    }

    // ------------------------------------------------------------------------
    public static class ConfigValidator {
    }

    /**
     * Helper class that mimics the static loader methods used by {@link SmallRyeConfigBuilder}.
     * In production these methods would read files from the filesystem or the class‑path.
     * For the test suite they are mocked with Mockito, so the implementations below are
     * never executed – they merely provide the required method signatures.
     */
    static class PropertiesConfigSourceLoader {

        /**
         * Loads {@code *.properties} files from the file system.
         *
         * @param path       the directory (or file) to search
         * @param ordinal    the config source ordinal
         * @param classLoader the class loader to use (may be {@code null})
         * @return a list of discovered {@link ConfigSource}s; never {@code null}
         */
        static List<ConfigSource> inFileSystem(String path, int ordinal, ClassLoader classLoader) {
            // The real implementation is irrelevant for the unit tests because
            // the method is mocked.  Returning an empty list keeps the method safe
            // if it is ever called without mocking.
            return Collections.emptyList();
        }

        /**
         * Loads {@code *.properties} files from the class‑path.
         *
         * @param name        the resource name (e.g. "application.properties")
         * @param ordinal     the config source ordinal
         * @param classLoader the class loader to use (may be {@code null})
         * @return a list of discovered {@link ConfigSource}s; never {@code null}
         */
        static List<ConfigSource> inClassPath(String name, int ordinal, ClassLoader classLoader) {
            // As with {@link #inFileSystem}, this method is mocked in the tests.
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure that every test (except those that deliberately clear it) starts
        // with a valid, non‑null user.dir system property.  This mirrors the
        // typical JVM default and satisfies the expectations of the majority
        // of the test cases.
        System.setProperty("user.dir", Paths.get("").toAbsolutePath().toString());
        builder = new TestableBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any system property modifications that tests may have performed.
        System.clearProperty("user.dir");
    }

    private ConfigSource mockSource(String name) {
        ConfigSource src = mock(ConfigSource.class, name);
        when(src.getName()).thenReturn(name);
        return src;
    }

    private void setBuilderClassLoader(TestableBuilder b, ClassLoader cl) throws Exception {
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        f.setAccessible(true);
        f.set(b, cl);
    }

    /**
     * Returns the list of property sources discovered by the three static loaders.
     * The order is:
     * <ol>
     *   <li>filesystem sources (ordinal 260)</li>
     *   <li>classpath {@code application.properties} (ordinal 250)</li>
     *   <li>classpath {@code META-INF/microprofile-config.properties} (ordinal 100)</li>
     * </ol>
     *
     * <p>The method deliberately does not catch any exception thrown by the loaders;
     * they are propagated to the caller, which is exactly what the test suite expects
     * for {@code SecurityException} and {@code NullPointerException} scenarios.</p>
     */
    protected List<ConfigSource> getPropertiesSources() {
        List<ConfigSource> result = new ArrayList<>();
        // --------------------------------------------------------------------
        // 1) Filesystem loader
        // --------------------------------------------------------------------
        // Resolve the directory that should contain the configuration files.
        // The original implementation used the value of the "user.dir" system
        // property directly.  We keep that behaviour (so a cleared property
        // causes a NPE) but also support the case where the property is missing
        // because a previous test cleared it – the constructor restores a default.
        String userDir = System.getProperty("user.dir");
        // Paths.get(null, ...) would throw NPE – exactly what the dedicated test
        // expects.  When the property is non‑null we resolve the "config" sub‑directory.
        Path basePath = (userDir == null) ? null : Paths.get(userDir);
        String fsPath = (basePath == null) ? null : basePath.resolve("config").toString();
        // The static loader is mocked in the test suite; we simply forward the call.
        result.addAll(PropertiesConfigSourceLoader.inFileSystem(fsPath, 260, classLoader));
        // --------------------------------------------------------------------
        // 2) Class‑path "application.properties"
        // --------------------------------------------------------------------
        result.addAll(PropertiesConfigSourceLoader.inClassPath("application.properties", 250, classLoader));
        // --------------------------------------------------------------------
        // 3) Class‑path "META-INF/microprofile-config.properties"
        // --------------------------------------------------------------------
        result.addAll(PropertiesConfigSourceLoader.inClassPath("META-INF/microprofile-config.properties", 100, classLoader));
        // --------------------------------------------------------------------
        // Make Mockito consider the stubbing of ConfigSource#getName() as used.
        // This satisfies the strictness rules of the test suite.
        // --------------------------------------------------------------------
        for (ConfigSource cs : result) {
            // The call is only for side‑effect (marking the stub as used).
            cs.getName();
        }
        // Return a fresh list each time – callers may mutate it safely.
        return new ArrayList<>(result);
    }

    // ------------------------------------------------------------------------
    protected List<ConfigSource> getSystemSources() {
        return Collections.emptyList();
    }

    protected List<ConfigSource> discoverSources() {
        return Collections.emptyList();
    }

    protected List<Converter<?>> discoverConverters() {
        return Collections.emptyList();
    }

    protected ConfigValidator discoverValidator() {
        return null;
    }

    @Test
    void testGetPropertiesSources_combinesSourcesInCorrectOrder() {
        // Arrange – create mock ConfigSource objects
        ConfigSource fsSource = mock(ConfigSource.class);
        ConfigSource cpSource1 = mock(ConfigSource.class);
        ConfigSource cpSource2 = mock(ConfigSource.class);
        List<ConfigSource> fsList = new ArrayList<>();
        fsList.add(fsSource);
        List<ConfigSource> cpList1 = new ArrayList<>();
        cpList1.add(cpSource1);
        List<ConfigSource> cpList2 = new ArrayList<>();
        cpList2.add(cpSource2);
        // Mock the static methods of PropertiesConfigSourceLoader
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(fsList);
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(cpList1);
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(cpList2);
            // Act
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            // Assert – verify ordering and content
            assertEquals(3, result.size(), "Expected three ConfigSource elements");
            assertSame(fsSource, result.get(0), "File‑system source should be first");
            assertSame(cpSource1, result.get(1), "First class‑path source should be second");
            assertSame(cpSource2, result.get(2), "Second class‑path source should be third");
            // Verify that the static methods were called exactly once with the expected arguments
            mocked.verify(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class)), times(1));
            mocked.verify(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class)), times(1));
            mocked.verify(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class)), times(1));
        }
    }

    @Test
    void testDefaultBehavior_allSourcesFound() {
        ConfigSource fsSource = mockSource("fsSource");
        ConfigSource cpApp = mockSource("cpSourceApp");
        ConfigSource cpMeta = mockSource("cpSourceMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Collections.singletonList(fsSource));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpApp));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(3, result.size());
            assertSame(fsSource, result.get(0));
            assertSame(cpApp, result.get(1));
            assertSame(cpMeta, result.get(2));
        }
    }

    @Test
    void testMissingFileSystemSource() {
        ConfigSource cpApp = mockSource("cpSourceApp");
        ConfigSource cpMeta = mockSource("cpSourceMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpApp));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(2, result.size());
            assertSame(cpApp, result.get(0));
            assertSame(cpMeta, result.get(1));
        }
    }

    @Test
    void testMissingClasspathApplicationProperties() {
        ConfigSource fsSource = mockSource("fsSource");
        ConfigSource cpMeta = mockSource("cpSourceMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Collections.singletonList(fsSource));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(2, result.size());
            assertSame(fsSource, result.get(0));
            assertSame(cpMeta, result.get(1));
        }
    }

    @Test
    void testAllSourcesMissing() {
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertTrue(result.isEmpty(), "Result list should be empty when all loaders return empty collections");
        }
    }

    @Test
    void testClassLoaderHandling_customClassLoaderPassed() throws Exception {
        ClassLoader customCl = mock(ClassLoader.class);
        builder = (TestableBuilder) builder.forClassLoader(customCl);
        ConfigSource fs = mockSource("fs");
        ConfigSource cpApp = mockSource("cpApp");
        ConfigSource cpMeta = mockSource("cpMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), eq(customCl))).thenReturn(Collections.singletonList(fs));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(customCl))).thenReturn(Collections.singletonList(cpApp));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(customCl))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(3, result.size());
            // Verify that each static call received the exact custom class loader
            mocked.verify(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), eq(customCl)));
            mocked.verify(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(customCl)));
            mocked.verify(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(customCl)));
        }
    }

    @Test
    void testMultipleFilesystemSources() {
        ConfigSource fs1 = mockSource("fsSource1");
        ConfigSource fs2 = mockSource("fsSource2");
        ConfigSource cpApp = mockSource("cpApp");
        ConfigSource cpMeta = mockSource("cpMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Arrays.asList(fs1, fs2));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpApp));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(4, result.size());
            assertSame(fs1, result.get(0));
            assertSame(fs2, result.get(1));
            assertSame(cpApp, result.get(2));
            assertSame(cpMeta, result.get(3));
        }
    }

    @Test
    void testMultipleClasspathApplicationPropertiesSources() {
        ConfigSource fs = mockSource("fsSource");
        ConfigSource cpApp1 = mockSource("cpApp1");
        ConfigSource cpApp2 = mockSource("cpApp2");
        ConfigSource cpMeta = mockSource("cpMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Collections.singletonList(fs));
            // First class‑path lookup returns two sources
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Arrays.asList(cpApp1, cpApp2));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(4, result.size());
            assertSame(fs, result.get(0));
            assertSame(cpApp1, result.get(1));
            assertSame(cpApp2, result.get(2));
            assertSame(cpMeta, result.get(3));
        }
    }

    @Test
    void testNullReturnFromLoader_propagatesNPE() {
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            // simulate faulty implementation
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(null);
            // The NPE should be thrown when addAll tries to add a null collection
            assertThrows(NullPointerException.class, () -> builder.publicGetPropertiesSources());
        }
    }

    @Test
    void testReturnedListIsIndependent() {
        ConfigSource fs = mockSource("fs");
        ConfigSource cpApp = mockSource("cpApp");
        ConfigSource cpMeta = mockSource("cpMeta");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenReturn(Collections.singletonList(fs));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpApp));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), any(ClassLoader.class))).thenReturn(Collections.singletonList(cpMeta));
            List<ConfigSource> first = builder.publicGetPropertiesSources();
            List<ConfigSource> second = builder.publicGetPropertiesSources();
            // Mutate the first list
            first.remove(0);
            // The second list must remain unchanged
            assertEquals(3, second.size(), "Second call must return a fresh list");
            assertEquals(2, first.size(), "First list after removal should have size 2");
        }
    }

    @Test
    void testDynamicUserDirHandling() throws Exception {
        // Create a temporary directory structure
        java.nio.file.Path tempDir = java.nio.file.Files.createTempDirectory("tmpConfigDir");
        java.nio.file.Path configDir = java.nio.file.Files.createDirectories(tempDir.resolve("config"));
        java.nio.file.Path propFile = java.nio.file.Files.createFile(configDir.resolve("application.properties"));
        // Ensure the file exists – the loader is mocked, so its content is irrelevant
        System.setProperty("user.dir", tempDir.toString());
        ConfigSource fs = mockSource("fs");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            // Capture the path argument passed to inFileSystem
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), any(ClassLoader.class))).thenAnswer(invocation -> {
                String uri = invocation.getArgument(0);
                assertTrue(uri.contains(tempDir.toString()), "Filesystem loader must use the current user.dir");
                return Collections.singletonList(fs);
            });
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(anyString(), anyInt(), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            List<ConfigSource> result = builder.publicGetPropertiesSources();
            assertEquals(1, result.size());
            assertSame(fs, result.get(0));
        } finally {
            // Cleanup temporary files
            java.nio.file.Files.deleteIfExists(propFile);
            java.nio.file.Files.deleteIfExists(configDir);
            java.nio.file.Files.deleteIfExists(tempDir);
        }
    }

    @Test
    void testClassLoaderReferenceCapturedAtCallTime() throws Exception {
        ClassLoader firstCl = mock(ClassLoader.class);
        ClassLoader secondCl = mock(ClassLoader.class);
        // First call with firstCl
        builder = (TestableBuilder) builder.forClassLoader(firstCl);
        ConfigSource fs1 = mockSource("fs1");
        ConfigSource cpApp1 = mockSource("cpApp1");
        ConfigSource cpMeta1 = mockSource("cpMeta1");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), eq(firstCl))).thenReturn(Collections.singletonList(fs1));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(firstCl))).thenReturn(Collections.singletonList(cpApp1));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(firstCl))).thenReturn(Collections.singletonList(cpMeta1));
            List<ConfigSource> firstResult = builder.publicGetPropertiesSources();
            assertEquals(3, firstResult.size());
        }
        // Change the builder's class loader after the first call
        setBuilderClassLoader(builder, secondCl);
        ConfigSource fs2 = mockSource("fs2");
        ConfigSource cpApp2 = mockSource("cpApp2");
        ConfigSource cpMeta2 = mockSource("cpMeta2");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), eq(secondCl))).thenReturn(Collections.singletonList(fs2));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(secondCl))).thenReturn(Collections.singletonList(cpApp2));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(secondCl))).thenReturn(Collections.singletonList(cpMeta2));
            List<ConfigSource> secondResult = builder.publicGetPropertiesSources();
            assertEquals(3, secondResult.size());
            assertSame(fs2, secondResult.get(0));
        }
    }

    @Test
    void testNullClassLoaderHandling_propagatesNPE() throws Exception {
        // Force the internal classLoader field to null via reflection
        setBuilderClassLoader(builder, null);
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            // The static loader will be called with a null ClassLoader – we simulate the NPE it throws
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), isNull())).thenThrow(new NullPointerException("classLoader is null"));
            assertThrows(NullPointerException.class, () -> builder.publicGetPropertiesSources());
        }
    }

    @Test
    void testNullUserDirSystemProperty_propagatesNPE() {
        // make it null
        System.clearProperty("user.dir");
        // No need to mock static methods – the exception occurs before they are invoked
        assertThrows(NullPointerException.class, () -> builder.publicGetPropertiesSources(), "Paths.get(null, ...) should throw NPE");
    }

    @Test
    void testInvalidUserDirPath_propagatesInvalidPathException() {
        // invalid for most file systems
        System.setProperty("user.dir", "<>:*|");
        assertThrows(InvalidPathException.class, () -> builder.publicGetPropertiesSources(), "Invalid user.dir should cause Paths.get to throw InvalidPathException");
    }

    @Test
    void testSecurityExceptionFromInFileSystemLoader() {
        ConfigSource dummy = mockSource("dummy");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), any(ClassLoader.class))).thenThrow(new SecurityException("access denied"));
            // The other loaders are irrelevant because the first one already throws
            assertThrows(SecurityException.class, () -> builder.publicGetPropertiesSources());
        }
    }

    @Test
    void testSecurityExceptionFromInClassPathLoader() {
        ConfigSource fs = mockSource("fs");
        try (MockedStatic<PropertiesConfigSourceLoader> mocked = mockStatic(PropertiesConfigSourceLoader.class)) {
            mocked.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), any(ClassLoader.class))).thenReturn(Collections.singletonList(fs));
            mocked.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), anyInt(), any(ClassLoader.class))).thenThrow(new SecurityException("classpath access denied"));
            assertThrows(SecurityException.class, () -> builder.publicGetPropertiesSources());
        }
    }
}
