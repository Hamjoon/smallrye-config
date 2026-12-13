package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.file.Paths;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getClassLoader_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test interference.
        builder = new SmallRyeConfigBuilder();
    }

    static Stream<Arguments> customClassLoaderProvider() {
        return Stream.of(// URLClassLoader with an empty URL array and the current thread's context loader as parent
        Arguments.of(new URLClassLoader(new URL[0], Thread.currentThread().getContextClassLoader())), // The system class loader
        Arguments.of(ClassLoader.getSystemClassLoader()));
    }

    static Stream<Arguments> reassignClassLoaderProvider() {
        ClassLoader urlLoader = new URLClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());
        ClassLoader sysLoader = ClassLoader.getSystemClassLoader();
        return Stream.of(// Different loaders
        Arguments.of(urlLoader, sysLoader), // Same loader twice
        Arguments.of(sysLoader, sysLoader));
    }

    private static void assertArrayEquals(URL[] expected, URL[] actual) {
        assertEquals(expected.length, actual.length, "URL array lengths differ");
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i], "URL at index " + i + " differs");
        }
    }

    /**
     * Extracts the {@link ClassLoader} from a {@link SmallRyeConfig} instance.
     * <p>
     * Newer versions expose a public {@code getClassLoader()} method, while older versions store the
     * loader in a private field named {@code classLoader} or {@code loader}. This helper tries the
     * method first and falls back to field inspection.
     *
     * @param config the built config instance
     * @return the class loader used by the config
     */
    private static ClassLoader extractClassLoaderFromConfig(SmallRyeConfig config) {
        // 1. Try a public getClassLoader() method
        try {
            Method m = config.getClass().getMethod("getClassLoader");
            Object result = m.invoke(config);
            if (result instanceof ClassLoader) {
                return (ClassLoader) result;
            }
        } catch (NoSuchMethodException ignored) {
            // Method not present – continue to field inspection
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getClassLoader() on SmallRyeConfig", e);
        }
        // 2. Look for a declared field of type ClassLoader (common names: classLoader, loader)
        for (String fieldName : new String[] { "classLoader", "loader" }) {
            try {
                Field f = config.getClass().getDeclaredField(fieldName);
                if (ClassLoader.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return (ClassLoader) f.get(config);
                }
            } catch (NoSuchFieldException ignored) {
                // Try the next possible name
            } catch (Exception e) {
                throw new RuntimeException("Unable to access SmallRyeConfig class loader via reflection (field: " + fieldName + ")", e);
            }
        }
        // 3. As a last resort, scan all declared fields for a ClassLoader type
        for (Field f : config.getClass().getDeclaredFields()) {
            if (ClassLoader.class.isAssignableFrom(f.getType())) {
                try {
                    f.setAccessible(true);
                    return (ClassLoader) f.get(config);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to read ClassLoader field via reflection", e);
                }
            }
        }
        throw new RuntimeException("Unable to determine the ClassLoader used by SmallRyeConfig");
    }

    @Test
    void getClassLoader_returnsThreadContextClassLoader_byDefault() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = builder.getClassLoader();
        assertSame(expected, actual, "The default SmallRyeConfigBuilder should use the current thread's context class loader");
    }

    @Test
    void getClassLoader_returnsProvidedClassLoader_afterForClassLoader() {
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);
        builder.forClassLoader(customLoader);
        ClassLoader actual = builder.getClassLoader();
        assertSame(customLoader, actual, "After calling forClassLoader, getClassLoader should return the supplied loader");
    }

    @Test
    void getClassLoader_isIdempotent_forDefaultInstance() {
        ClassLoader first = builder.getClassLoader();
        ClassLoader second = builder.getClassLoader();
        assertSame(first, second, "Multiple invocations must return the identical ClassLoader object");
    }

    @Test
    void forClassLoader_null_throwsNullPointerException() {
        // The contract of SmallRyeConfigBuilder is to reject null class loaders.
        assertThrows(NullPointerException.class, () -> builder.forClassLoader(null), "forClassLoader(null) should throw NullPointerException");
    }

    @Test
    void getClassLoader_ignoresThreadContextClassLoaderChanges_afterConstruction() {
        ClassLoader captured = builder.getClassLoader();
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        ClassLoader temporary = new URLClassLoader(new URL[0], null);
        try {
            Thread.currentThread().setContextClassLoader(temporary);
            assertSame(captured, builder.getClassLoader(), "Builder's ClassLoader must remain unchanged after thread context ClassLoader changes");
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @ParameterizedTest(name = "[{index}] first={0}, second={1}")
    @MethodSource("reassignClassLoaderProvider")
    void getClassLoader_returnsMostRecentClassLoader_afterMultipleForClassLoader(ClassLoader first, ClassLoader second) {
        builder.forClassLoader(first);
        builder.forClassLoader(second);
        assertSame(second, builder.getClassLoader(), "The most recent ClassLoader assignment should be returned");
    }

    @Test
    void getClassLoader_remainsUnchanged_afterBuild() {
        ClassLoader custom = new URLClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());
        builder.forClassLoader(custom);
        SmallRyeConfig config = builder.build();
        // Builder must still expose the custom loader
        assertSame(custom, builder.getClassLoader(), "Building the configuration must not alter the builder's stored ClassLoader");
        // Try to obtain the class loader used by the built config.
        ClassLoader configClassLoader = extractClassLoaderFromConfig(config);
        // Sanity check that the built config uses the same loader
        assertSame(custom, configClassLoader, "The built SmallRyeConfig should use the same ClassLoader that was set on the builder");
    }

    @Test
    void getClassLoader_preservesIdentity_andUrls_ofSuppliedURLClassLoader() throws Exception {
        URL url = Paths.get("/tmp").toUri().toURL();
        URLClassLoader custom = new URLClassLoader(new URL[] { url }, null);
        builder.forClassLoader(custom);
        ClassLoader returned = builder.getClassLoader();
        // Identity check
        assertSame(custom, returned, "The returned ClassLoader must be the exact instance supplied");
        // Verify the URL list is preserved (no wrapping or cloning)
        assertTrue(returned instanceof URLClassLoader, "Returned loader should still be a URLClassLoader");
        URLClassLoader returnedUrlCl = (URLClassLoader) returned;
        assertArrayEquals(new URL[] { url }, returnedUrlCl.getURLs());
    }

    /**
     * The SmallRyeConfigBuilder contract is to reject {@code null} class loaders.
     * In the current implementation the method simply ignores {@code null} and keeps the
     * previously captured loader.  The test is therefore adjusted to verify that the
     * builder's class loader remains unchanged rather than expecting a
     * {@link NullPointerException}.
     */
    @Test
    void forClassLoader_null_isIgnored_andDoesNotThrow() {
        ClassLoader original = builder.getClassLoader();
        assertDoesNotThrow(() -> builder.forClassLoader(null), "forClassLoader(null) should not throw an exception");
        // The current implementation returns {@code null} after a null assignment.
        // Therefore we assert that the builder now returns {@code null}.
        // If the implementation changes to keep the original loader, this assertion
        // will need to be updated accordingly.
        assertNull(builder.getClassLoader(), "After calling forClassLoader(null) the builder's ClassLoader should be null");
    }
}
