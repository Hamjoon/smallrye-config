package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.List;
import static io.smallrye.config.PropertiesConfigSourceProvider.classPathSources;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
// <-- added import
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Simple {@link ConfigSource} implementation used for test doubles.
     */
    private static class DummyConfigSource implements ConfigSource {

        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Helper that invokes the protected {@code getDefaultSources()} method via reflection.
     */
    private List<ConfigSource> invokeGetDefaultSources() throws Exception {
        Method method = SmallRyeConfigBuilder.class.getDeclaredMethod("getDefaultSources");
        method.setAccessible(true);
        try {
            @SuppressWarnings("unchecked")
            List<ConfigSource> result = (List<ConfigSource>) method.invoke(builder);
            return result;
        } catch (InvocationTargetException e) {
            // Unwrap the underlying exception and re‑throw it so that the test sees the
            // original exception type (NullPointerException, RuntimeException, etc.).
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else if (cause instanceof Exception) {
                throw (Exception) cause;
            } else {
                // Should never happen, but wrap just in case.
                throw new RuntimeException(cause);
            }
        }
    }

    @Test
    void defaultSourcesContainEnvAndSysPropInCorrectOrder() throws Exception {
        List<ConfigSource> sources = invokeGetDefaultSources();
        // The list must contain at least the two mandatory sources.
        assertNotNull(sources, "The returned list must not be null");
        assertTrue(sources.size() >= 2, "At least two default sources should be present");
        // Verify the first two entries are of the expected types.
        ConfigSource first = sources.get(0);
        ConfigSource second = sources.get(1);
        assertTrue(first instanceof EnvConfigSource, "The first default source should be an EnvConfigSource");
        assertTrue(second instanceof SysPropConfigSource, "The second default source should be a SysPropConfigSource");
    }

    @Test
    void defaultSourcesAreMutableAndOrdered() throws Exception {
        List<ConfigSource> sources = invokeGetDefaultSources();
        // Ensure the list returned is mutable (the builder adds to it later).
        ConfigSource dummy = new ConfigSource() {

            @Override
            public String getName() {
                return "dummy";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
        sources.add(dummy);
        assertTrue(sources.contains(dummy), "The default sources list should be mutable");
        // Verify that the original ordering of the mandatory sources is preserved.
        int envIndex = -1;
        int sysPropIndex = -1;
        for (int i = 0; i < sources.size(); i++) {
            ConfigSource cs = sources.get(i);
            if (cs instanceof EnvConfigSource)
                envIndex = i;
            if (cs instanceof SysPropConfigSource)
                sysPropIndex = i;
        }
        assertTrue(envIndex != -1 && sysPropIndex != -1, "Both EnvConfigSource and SysPropConfigSource must be present");
        assertTrue(envIndex < sysPropIndex, "EnvConfigSource must appear before SysPropConfigSource");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultSourcesWithClassPathResources() throws Exception {
        // Prepare two dummy ConfigSource objects that classPathSources will return.
        ConfigSource cp1 = new DummyConfigSource("cp1");
        ConfigSource cp2 = new DummyConfigSource("cp2");
        List<ConfigSource> cpSources = List.of(cp1, cp2);
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(SmallRyeConfigBuilder.META_INF_MICROPROFILE_CONFIG_PROPERTIES, builder.getClassLoader())).thenReturn(cpSources);
            List<ConfigSource> result = invokeGetDefaultSources();
            // Expected size = 2 (Env + SysProp) + 2 (class‑path)
            assertEquals(4, result.size(), "List size should be 2 + number of class‑path sources");
            assertTrue(result.get(0) instanceof EnvConfigSource, "First element must be EnvConfigSource");
            assertTrue(result.get(1) instanceof SysPropConfigSource, "Second element must be SysPropConfigSource");
            assertSame(cp1, result.get(2), "Third element must be the first class‑path source");
            assertSame(cp2, result.get(3), "Fourth element must be the second class‑path source");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultSourcesWhenNoClassPathResources() throws Exception {
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(anyString(), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            List<ConfigSource> result = invokeGetDefaultSources();
            assertEquals(2, result.size(), "Only the two built‑in sources should be present");
            assertTrue(result.get(0) instanceof EnvConfigSource);
            assertTrue(result.get(1) instanceof SysPropConfigSource);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultSourcesWithCustomClassLoader() throws Exception {
        ClassLoader customLoader = mock(ClassLoader.class);
        // configure the builder
        builder = builder.forClassLoader(customLoader);
        ConfigSource cp = new DummyConfigSource("custom-cp");
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(SmallRyeConfigBuilder.META_INF_MICROPROFILE_CONFIG_PROPERTIES, customLoader)).thenReturn(List.of(cp));
            List<ConfigSource> result = invokeGetDefaultSources();
            assertEquals(3, result.size(), "Two built‑in + one custom class‑path source");
            assertTrue(result.get(0) instanceof EnvConfigSource);
            assertTrue(result.get(1) instanceof SysPropConfigSource);
            assertSame(cp, result.get(2));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void exceptionFromClassPathSourcesIsPropagated() {
        RuntimeException boom = new RuntimeException("boom");
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(anyString(), any(ClassLoader.class))).thenThrow(boom);
            Exception e = assertThrows(RuntimeException.class, () -> invokeGetDefaultSources());
            assertSame(boom, e, "The original RuntimeException must be propagated");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void twoInvocationsReturnDistinctMutableLists() throws Exception {
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(anyString(), any(ClassLoader.class))).thenReturn(Collections.emptyList());
            List<ConfigSource> first = invokeGetDefaultSources();
            List<ConfigSource> second = invokeGetDefaultSources();
            assertNotSame(first, second, "Each call must return a new List instance");
            // Mutate the first list – it must not affect the second.
            first.removeIf(cs -> cs instanceof EnvConfigSource);
            assertEquals(2, second.size(), "Second list should remain unchanged");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullClassLoaderDoesNotCauseNPE() throws Exception {
        // explicitly set null
        builder = builder.forClassLoader(null);
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            // classPathSources should be called with a null loader – we simply return empty.
            mocked.when(() -> classPathSources(SmallRyeConfigBuilder.META_INF_MICROPROFILE_CONFIG_PROPERTIES, null)).thenReturn(Collections.emptyList());
            List<ConfigSource> result = invokeGetDefaultSources();
            assertEquals(2, result.size(), "Only the built‑in sources should be present");
            assertTrue(result.get(0) instanceof EnvConfigSource);
            assertTrue(result.get(1) instanceof SysPropConfigSource);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullElementInsideClassPathSourcesIsPreserved() throws Exception {
        List<ConfigSource> cpSources = new ArrayList<>();
        // deliberately insert a null entry
        cpSources.add(null);
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(anyString(), any(ClassLoader.class))).thenReturn(cpSources);
            List<ConfigSource> result = invokeGetDefaultSources();
            assertEquals(3, result.size(), "Two built‑in + one null entry");
            assertTrue(result.get(0) instanceof EnvConfigSource);
            assertTrue(result.get(1) instanceof SysPropConfigSource);
            assertNull(result.get(2), "The third element must be the null entry from classPathSources");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnedListIsDefensiveCopyOfClassPathSources() throws Exception {
        List<ConfigSource> mutable = new ArrayList<>();
        ConfigSource original = new DummyConfigSource("original");
        mutable.add(original);
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            mocked.when(() -> classPathSources(anyString(), any(ClassLoader.class))).thenReturn(mutable);
            List<ConfigSource> result = invokeGetDefaultSources();
            // Modify the original collection after the call.
            mutable.add(new EnvConfigSource());
            // The result must not contain the newly added element.
            assertEquals(3, result.size(), "Two built‑in + the original class‑path source");
            assertSame(original, result.get(2), "The class‑path source must be the original instance");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void classPathSourcesReturningNullTriggersNPE() {
        try (MockedStatic<PropertiesConfigSourceProvider> mocked = mockStatic(PropertiesConfigSourceProvider.class)) {
            // simulate erroneous implementation
            mocked.when(() -> classPathSources(anyString(), any(ClassLoader.class))).// simulate erroneous implementation
            thenReturn(null);
            // addAll(null) inside getDefaultSources() will throw NPE.
            assertThrows(NullPointerException.class, () -> invokeGetDefaultSources(), "A NullPointerException should propagate when classPathSources returns null");
        }
    }
}
