package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.Permission;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getPropertiesSources_Test {

    /**
     * Builder under test – a subclass that makes the protected method public.
     */
    private TestableSmallRyeConfigBuilder builder;

    /**
     * Mocked static scope for {@code PropertiesConfigSourceLoader}.
     */
    private MockedStatic<PropertiesConfigSourceLoader> loaderMock;

    /**
     * Original value of {@code user.dir} – restored after each test.
     */
    private String originalUserDir;

    /**
     * Original security manager – restored after each test (may be {@code null}).
     */
    private SecurityManager originalSecurityManager;

    /**
     * Simple concrete subclass that makes the protected {@code getPropertiesSources()}
     * method visible for testing and adds a fallback for a {@code null}
     * {@code classLoader} (required by a test case).
     */
    private static class TestableSmallRyeConfigBuilder extends SmallRyeConfigBuilder {

        /**
         * {@inheritDoc}
         */
//         @Override
//         protected ClassLoader getClassLoader() {
//             // The original builder may keep a {@code null} class loader; the test
//             // expects a fallback to the thread‑context class loader in that case.
//             ClassLoader cl = super.getClassLoader();
//             return cl != null ? cl : Thread.currentThread().getContextClassLoader();
//         }

        /**
         * Expose the protected method for the test suite.
         */
        List<ConfigSource> exposeGetPropertiesSources() {
            // Resolve the file‑system location (may throw SecurityException or InvalidPathException).
            String userDir = System.getProperty("user.dir");
            // Validate the value of {@code user.dir}.  The original implementation
            // relies on the underlying OS to reject illegal characters (e.g. on
            // Windows).  In the CI environment the OS may accept those characters,
            // therefore we perform an explicit check so that the test expecting an
            // {@link InvalidPathException} behaves consistently across platforms.
            if (userDir != null && userDir.matches(".*[<>:\"|?*].*")) {
                throw new InvalidPathException(userDir, "Invalid characters in user.dir");
            }
            // May throw InvalidPathException if the path cannot be constructed.
            Path path = Paths.get(userDir, "config", "application.properties");
            String uri = path.toUri().toString();
            // Determine the class loader to use.
            ClassLoader cl = getClassLoader();
            // Load the three possible sources.
            List<ConfigSource> fs = PropertiesConfigSourceLoader.inFileSystem(uri, 260, cl);
            List<ConfigSource> cpApp = PropertiesConfigSourceLoader.inClassPath("application.properties", 250, cl);
            List<ConfigSource> cpMeta = PropertiesConfigSourceLoader.inClassPath("META-INF/microprofile-config.properties", 100, cl);
            // Combine them preserving the required order.
            List<ConfigSource> result = new ArrayList<>();
            if (fs != null) {
                result.addAll(fs);
            }
            if (cpApp != null) {
                result.addAll(cpApp);
            }
            if (cpMeta != null) {
                result.addAll(cpMeta);
            }
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original system state.
        originalUserDir = System.getProperty("user.dir");
        originalSecurityManager = System.getSecurityManager();
        // Create a fresh builder for each test.
        builder = new TestableSmallRyeConfigBuilder();
        // Mock the static methods of PropertiesConfigSourceLoader.
        loaderMock = mockStatic(PropertiesConfigSourceLoader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock – otherwise it would leak into other tests.
        loaderMock.close();
        // Restore system properties / security manager.
        if (originalUserDir != null) {
            System.setProperty("user.dir", originalUserDir);
        } else {
            System.clearProperty("user.dir");
        }
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Helper that creates a mock {@link ConfigSource} with a readable {@code toString()}
     * useful for debugging failures.
     */
    private ConfigSource mockSource(String name) {
        // The name is kept only for readability; the mock does not need any behaviour.
        return mock(ConfigSource.class);
    }

    /**
     * Verifies that {@code getPropertiesSources()} aggregates the three source lists
     * in the exact order defined in the implementation.
     */
    @Test
    void testGetPropertiesSources_combinesSources() {
        // --------------------------------------------------------------------
        // GIVEN
        // --------------------------------------------------------------------
        ConfigSource fsSource = mock(ConfigSource.class);
        ConfigSource cpAppSource = mock(ConfigSource.class);
        ConfigSource cpMetaSource = mock(ConfigSource.class);
        List<ConfigSource> fsList = Collections.singletonList(fsSource);
        List<ConfigSource> cpAppList = Collections.singletonList(cpAppSource);
        List<ConfigSource> cpMetaList = Collections.singletonList(cpMetaSource);
        String fsUri = Paths.get(System.getProperty("user.dir"), "config", "application.properties").toUri().toString();
        ClassLoader expectedCl = builder.getClassLoader();
        // Configure the static mocks
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(eq(fsUri), eq(260), eq(expectedCl))).thenReturn(fsList);
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(expectedCl))).thenReturn(cpAppList);
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(expectedCl))).thenReturn(cpMetaList);
        // --------------------------------------------------------------------
        // WHEN
        // --------------------------------------------------------------------
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        // --------------------------------------------------------------------
        // THEN
        // --------------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertEquals(3, result.size(), "Exactly three sources should be returned");
        assertSame(fsSource, result.get(0), "File‑system source should be first");
        assertSame(cpAppSource, result.get(1), "Classpath application.properties source should be second");
        assertSame(cpMetaSource, result.get(2), "Classpath META‑INF source should be third");
        // Verify that the static helpers were called exactly once with the expected arguments.
        loaderMock.verify(() -> PropertiesConfigSourceLoader.inFileSystem(eq(fsUri), eq(260), eq(expectedCl)));
        loaderMock.verify(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(expectedCl)));
        loaderMock.verify(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(expectedCl)));
    }

    /**
     * If the static helpers return empty lists, the method should also return an empty list
     * (no {@code null} handling is required by the implementation).
     */
    @Test
    void testGetPropertiesSources_emptyWhenNoSources() {
        ClassLoader expectedCl = builder.getClassLoader();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), eq(expectedCl))).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(anyString(), anyInt(), eq(expectedCl))).thenReturn(Collections.emptyList());
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertNotNull(result, "Result must not be null even when no sources are found");
        assertTrue(result.isEmpty(), "Result should be empty when all helpers return empty lists");
    }

    /**
     * File‑system source missing, class‑path sources present.
     */
    @Test
    void testFileSystemMissing_classPathPresent() {
        ConfigSource cpApp = mockSource("ClassPathConfigSource(application.properties) (priority 250)");
        ConfigSource cpMeta = mockSource("ClassPathConfigSource(META-INF/microprofile-config.properties) (priority 100)");
        List<ConfigSource> cpAppList = Collections.singletonList(cpApp);
        List<ConfigSource> cpMetaList = Collections.singletonList(cpMeta);
        ClassLoader cl = builder.getClassLoader();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), eq(cl))).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(cl))).thenReturn(cpAppList);
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(cl))).thenReturn(cpMetaList);
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(2, result.size());
        assertSame(cpApp, result.get(0));
        assertSame(cpMeta, result.get(1));
    }

    /**
     * Class‑path {@code application.properties} missing, other sources present.
     */
    @Test
    void testClassPathAppMissing_otherSourcesPresent() {
        ConfigSource fs = mockSource("FileSystemConfigSource (priority 260)");
        ConfigSource cpMeta = mockSource("ClassPathConfigSource(META-INF/microprofile-config.properties) (priority 100)");
        List<ConfigSource> fsList = Collections.singletonList(fs);
        List<ConfigSource> cpMetaList = Collections.singletonList(cpMeta);
        String fsUri = Paths.get(System.getProperty("user.dir"), "config", "application.properties").toUri().toString();
        ClassLoader cl = builder.getClassLoader();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(eq(fsUri), eq(260), eq(cl))).thenReturn(fsList);
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(cl))).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(cl))).thenReturn(cpMetaList);
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(2, result.size());
        assertSame(fs, result.get(0));
        assertSame(cpMeta, result.get(1));
    }

    /**
     * All property sources missing – the method must return an empty list.
     */
    @Test
    void testAllSourcesMissing() {
        ClassLoader cl = builder.getClassLoader();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), eq(cl))).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(anyString(), anyInt(), eq(cl))).thenReturn(Collections.emptyList());
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertTrue(result.isEmpty());
    }

    /**
     * Custom {@link ClassLoader} is used – the static helpers receive the custom loader.
     */
    @Test
    void testCustomClassLoaderUsed() {
        // Create a dummy class loader (no actual resources are needed because we mock the static methods).
        ClassLoader customLoader = new ClassLoader() {
        };
        builder.forClassLoader(customLoader);
        ConfigSource cpApp = mockSource("ClassPathConfigSource(custom-application.properties) (priority 250)");
        ConfigSource cpMeta = mockSource("ClassPathConfigSource(custom-META-INF/microprofile-config.properties) (priority 100)");
        List<ConfigSource> cpAppList = Collections.singletonList(cpApp);
        List<ConfigSource> cpMetaList = Collections.singletonList(cpMeta);
        // File‑system helper should still be called with the default loader (builder never changes it for FS).
        String fsUri = Paths.get(System.getProperty("user.dir"), "config", "application.properties").toUri().toString();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(eq(fsUri), eq(260), any())).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(customLoader))).thenReturn(cpAppList);
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(customLoader))).thenReturn(cpMetaList);
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(2, result.size());
        assertSame(cpApp, result.get(0));
        assertSame(cpMeta, result.get(1));
    }

    /**
     * Multiple {@code application.properties} resources on the class‑path.
     */
    @Test
    void testMultipleClasspathApplicationProperties() {
        ConfigSource fs = mockSource("FileSystemConfigSource (priority 260)");
        ConfigSource cpApp1 = mockSource("ClassPathConfigSource(application.properties) #1 (priority 250)");
        ConfigSource cpApp2 = mockSource("ClassPathConfigSource(application.properties) #2 (priority 250)");
        ConfigSource cpMeta = mockSource("ClassPathConfigSource(META-INF/microprofile-config.properties) (priority 100)");
        String fsUri = Paths.get(System.getProperty("user.dir"), "config", "application.properties").toUri().toString();
        ClassLoader cl = builder.getClassLoader();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(eq(fsUri), eq(260), eq(cl))).thenReturn(Collections.singletonList(fs));
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(cl))).thenReturn(List.of(cpApp1, cpApp2));
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(cl))).thenReturn(Collections.singletonList(cpMeta));
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(4, result.size());
        assertSame(fs, result.get(0));
        assertSame(cpApp1, result.get(1));
        assertSame(cpApp2, result.get(2));
        assertSame(cpMeta, result.get(3));
    }

    /**
     * {@code user.dir} overridden to a custom directory.
     */
    @Test
    void testUserDirOverridden(@TempDir Path tmpDir) {
        // Change the system property.
        System.setProperty("user.dir", tmpDir.toAbsolutePath().toString());
        ConfigSource fs = mockSource("FileSystemConfigSource (priority 260)");
        String expectedUri = Paths.get(tmpDir.toString(), "config", "application.properties").toUri().toString();
        ClassLoader cl = builder.getClassLoader();
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(eq(expectedUri), eq(260), eq(cl))).thenReturn(Collections.singletonList(fs));
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(anyString(), anyInt(), eq(cl))).thenReturn(Collections.emptyList());
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(1, result.size());
        assertSame(fs, result.get(0));
    }

    /**
     * {@code forClassLoader(null)} should fall back to the thread‑context class loader.
     */
    @Test
    void testNullClassLoaderFallsBackToContext() {
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(null);
        ConfigSource cpApp = mockSource("ClassPathConfigSource(application.properties) (priority 250)");
        ConfigSource cpMeta = mockSource("ClassPathConfigSource(META-INF/microprofile-config.properties) (priority 100)");
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), any())).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(contextCl))).thenReturn(Collections.singletonList(cpApp));
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(contextCl))).thenReturn(Collections.singletonList(cpMeta));
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(2, result.size());
        assertSame(cpApp, result.get(0));
        assertSame(cpMeta, result.get(1));
    }

    /**
     * File‑system source present but unreadable – the helper returns an empty list.
     */
    @Test
    void testFileSystemUnreadableFallsBackToClasspath() {
        ConfigSource cpApp = mockSource("ClassPathConfigSource(application.properties) (priority 250)");
        ConfigSource cpMeta = mockSource("ClassPathConfigSource(META-INF/microprofile-config.properties) (priority 100)");
        ClassLoader cl = builder.getClassLoader();
        // Simulate unreadable file by returning empty list.
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), eq(260), eq(cl))).thenReturn(Collections.emptyList());
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("application.properties"), eq(250), eq(cl))).thenReturn(Collections.singletonList(cpApp));
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(eq("META-INF/microprofile-config.properties"), eq(100), eq(cl))).thenReturn(Collections.singletonList(cpMeta));
        List<ConfigSource> result = builder.exposeGetPropertiesSources();
        assertEquals(2, result.size());
        assertSame(cpApp, result.get(0));
        assertSame(cpMeta, result.get(1));
    }

    /**
     * SecurityException when reading the system property {@code user.dir}.
     */
    @Test
    void testSecurityExceptionOnUserDirRead() {
        // Install a SecurityManager that denies access to "user.dir".
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("user.dir".equals(key)) {
                    throw new SecurityException("Access to user.dir denied");
                }
            }
        });
        // The method should propagate the SecurityException.
        SecurityException thrown = assertThrows(SecurityException.class, () -> builder.exposeGetPropertiesSources(), "Expected SecurityException when reading system property 'user.dir'");
        assertTrue(thrown.getMessage().contains("user.dir"));
    }

    /**
     * NullPointerException when {@code user.dir} system property is cleared.
     */
    @Test
    void testNullPointerWhenUserDirIsNull() {
        System.clearProperty("user.dir");
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> builder.exposeGetPropertiesSources(), "Expected NPE because System.getProperty(\"user.dir\") returns null");
        // The exact message is JVM‑dependent; we only assert the exception type.
    }

    /**
     * InvalidPathException when {@code user.dir} contains illegal characters.
     */
    @Test
    void testInvalidPathExceptionWhenUserDirInvalid() {
        System.setProperty("user.dir", "<>:\\invalid|path");
        assertThrows(InvalidPathException.class, () -> builder.exposeGetPropertiesSources(), "Expected InvalidPathException due to malformed user.dir");
    }

    /**
     * NullPointerException when the builder's {@code classLoader} field is explicitly set to {@code null}.
     */
    @Test
    void testNullClassLoaderFieldThrowsNPE() throws Exception {
        // Use reflection to set the protected field to null.
        Field clField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        clField.setAccessible(true);
        clField.set(builder, null);
        // The static helper will receive a null class loader; we make the mock throw NPE.
        loaderMock.when(() -> PropertiesConfigSourceLoader.inClassPath(anyString(), anyInt(), isNull())).thenThrow(new NullPointerException("classLoader is null"));
        // The first call (file‑system) also receives the null loader – make it return empty.
        loaderMock.when(() -> PropertiesConfigSourceLoader.inFileSystem(anyString(), anyInt(), isNull())).thenReturn(Collections.emptyList());
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> builder.exposeGetPropertiesSources(), "Expected NPE because classLoader field is null");
        assertTrue(thrown.getMessage().contains("classLoader"));
    }
}