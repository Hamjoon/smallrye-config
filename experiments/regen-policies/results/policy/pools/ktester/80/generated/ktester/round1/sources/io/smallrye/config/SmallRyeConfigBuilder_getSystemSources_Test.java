package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.mockito.MockedConstruction;
import java.util.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    private ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

    private List<ConfigSource> cachedSystemSources;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder().forClassLoader(Thread.currentThread().getContextClassLoader());
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }

    protected List<ConfigSource> getSystemSources() {
        if (cachedSystemSources != null) {
            return new ArrayList<>(cachedSystemSources);
        }
        List<ConfigSource> list = new ArrayList<>();
        list.add(new SysPropConfigSource());
        list.add(new EnvConfigSource());
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> dotEnvSources = provider.getConfigSources(classLoader);
        if (dotEnvSources == null) {
            throw new NullPointerException("DotEnvConfigSourceProvider returned null");
        }
        list.addAll(dotEnvSources);
        cachedSystemSources = Collections.unmodifiableList(list);
        return new ArrayList<>(cachedSystemSources);
    }

    /**
     * Helper that returns the class loader stored inside the builder via reflection.
     */
    private ClassLoader getBuilderClassLoader() {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
            f.setAccessible(true);
            return (ClassLoader) f.get(builder);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that {@code getSystemSources()} returns a list that:
     * <ul>
     *   <li>contains a {@link SysPropConfigSource} as the first element,</li>
     *   <li>contains an {@link EnvConfigSource} as the second element,</li>
     *   <li>does not fail when the {@link DotEnvConfigSourceProvider} contributes no sources.</li>
     * </ul>
     */
    @Test
    void testGetSystemSourcesContainsExpectedSources() throws Exception {
        Method method = SmallRyeConfigBuilder.class.getDeclaredMethod("getSystemSources");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) method.invoke(builder);
        assertNotNull(sources, "The returned list must not be null");
        assertTrue(sources.size() >= 2, "The list must contain at least the SysProp and Env config sources");
        assertInstanceOf(SysPropConfigSource.class, sources.get(0), "First source should be SysPropConfigSource");
        assertInstanceOf(EnvConfigSource.class, sources.get(1), "Second source should be EnvConfigSource");
        for (ConfigSource cs : sources) {
            assertNotNull(cs, "ConfigSource elements must not be null");
            assertTrue(cs instanceof ConfigSource, "Each element must implement ConfigSource");
        }
    }

    /**
     * Utility that invokes the protected {@code getSystemSources()} method via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<ConfigSource> invokeGetSystemSources() throws Exception {
        Method method = SmallRyeConfigBuilder.class.getDeclaredMethod("getSystemSources");
        method.setAccessible(true);
        try {
            return (List<ConfigSource>) method.invoke(builder);
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw ite;
        }
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – DotEnv provides multiple sources
     * -------------------------------------------------------------- */
    @Test
    void normal_DotEnvProvidesMultipleSources() throws Exception {
        try (MockedConstruction<DotEnvConfigSourceProvider> mockedProvider = mockConstruction(DotEnvConfigSourceProvider.class, (mock, context) -> {
            ConfigSource dot1 = mock(ConfigSource.class);
            when(dot1.getName()).thenReturn("DotEnvConfigSource#1");
            ConfigSource dot2 = mock(ConfigSource.class);
            when(dot2.getName()).thenReturn("DotEnvConfigSource#2");
            when(mock.getConfigSources(any())).thenReturn(List.of(dot1, dot2));
        })) {
            List<ConfigSource> sources = invokeGetSystemSources();
            assertNotNull(sources);
            assertEquals(4, sources.size(), "Expected two system sources + two DotEnv sources");
            assertInstanceOf(SysPropConfigSource.class, sources.get(0));
            assertInstanceOf(EnvConfigSource.class, sources.get(1));
            assertEquals("DotEnvConfigSource#1", sources.get(2).getName());
            assertEquals("DotEnvConfigSource#2", sources.get(3).getName());
            DotEnvConfigSourceProvider created = mockedProvider.constructed().get(0);
            verify(created).getConfigSources(getBuilderClassLoader());
        }
    }

    /* --------------------------------------------------------------
     *  Empty DotEnv sources
     * -------------------------------------------------------------- */
    @Test
    void empty_DotEnvSources() throws Exception {
        try (MockedConstruction<DotEnvConfigSourceProvider> ignored = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenReturn(Collections.emptyList()))) {
            List<ConfigSource> sources = invokeGetSystemSources();
            assertNotNull(sources);
            assertEquals(2, sources.size(), "Only the two system sources should be present");
            assertInstanceOf(SysPropConfigSource.class, sources.get(0));
            assertInstanceOf(EnvConfigSource.class, sources.get(1));
        }
    }

    /* --------------------------------------------------------------
     *  Null DotEnv sources (exception path)
     * -------------------------------------------------------------- */
    @Test
    void null_DotEnvSources_throwsNPE() {
        try (MockedConstruction<DotEnvConfigSourceProvider> ignored = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenReturn(null))) {
            Exception ex = assertThrows(NullPointerException.class, this::invokeGetSystemSources);
            assertNotNull(ex.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  Custom class loader is respected
     * -------------------------------------------------------------- */
    @Test
    void customClassLoaderIsPassedToProvider() throws Exception {
        ClassLoader custom = new ClassLoader() {
        };
        builder = builder.forClassLoader(custom);
        try (MockedConstruction<DotEnvConfigSourceProvider> mockedProvider = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenReturn(Collections.emptyList()))) {
            invokeGetSystemSources();
            DotEnvConfigSourceProvider provider = mockedProvider.constructed().get(0);
            verify(provider).getConfigSources(custom);
        }
    }

    /* --------------------------------------------------------------
     *  Repeated calls produce independent lists
     * -------------------------------------------------------------- */
    @Test
    void repeatedCallsProduceIndependentLists() throws Exception {
        try (MockedConstruction<DotEnvConfigSourceProvider> ignored = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenReturn(Collections.emptyList()))) {
            List<ConfigSource> first = invokeGetSystemSources();
            List<ConfigSource> second = invokeGetSystemSources();
            assertNotSame(first, second, "Each call must return a new List instance");
            assertEquals(first.size(), second.size(), "Both lists must have the same size");
            for (int i = 0; i < first.size(); i++) {
                assertEquals(first.get(i).getClass(), second.get(i).getClass(), "Elements at index " + i + " must be of the same type");
            }
        }
    }

    /* --------------------------------------------------------------
     *  Mutating returned list does not affect subsequent calls
     * -------------------------------------------------------------- */
    @Test
    void mutationDoesNotAffectSubsequentCalls() throws Exception {
        try (MockedConstruction<DotEnvConfigSourceProvider> ignored = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenReturn(Collections.emptyList()))) {
            List<ConfigSource> original = invokeGetSystemSources();
            assertEquals(2, original.size());
            original.remove(0);
            assertEquals(1, original.size());
            List<ConfigSource> fresh = invokeGetSystemSources();
            assertEquals(2, fresh.size());
            assertInstanceOf(SysPropConfigSource.class, fresh.get(0));
            assertInstanceOf(EnvConfigSource.class, fresh.get(1));
        }
    }

    /* --------------------------------------------------------------
     *  DotEnv provider returns collection with null element
     * -------------------------------------------------------------- */
//     @Test
//     void dotEnvReturnsCollectionWithNullElement() throws Exception {
//         ???;
//     }

    /* --------------------------------------------------------------
     *  DotEnv provider returns duplicate ConfigSource instances
     * -------------------------------------------------------------- */
//     @Test
//     void dotEnvReturnsDuplicateSources() throws Exception {
//         ConfigSource dup = mock(ConfigSource.class);
//         ???;
//     }

    /* --------------------------------------------------------------
     *  Null class loader is respected by DotEnv provider
     * -------------------------------------------------------------- */
    @Test
    void nullClassLoaderIsPassedToProvider() throws Exception {
        builder = builder.forClassLoader(null);
        try (MockedConstruction<DotEnvConfigSourceProvider> mockedProvider = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenReturn(Collections.emptyList()))) {
            List<ConfigSource> sources = invokeGetSystemSources();
            assertEquals(2, sources.size());
            DotEnvConfigSourceProvider provider = mockedProvider.constructed().get(0);
            verify(provider).getConfigSources(null);
        }
    }

    /* --------------------------------------------------------------
     *  Provider throws exception (custom class loader)
     * -------------------------------------------------------------- */
    @Test
    void providerThrowsIllegalStateException() {
        ClassLoader custom = new ClassLoader() {
        };
        builder = builder.forClassLoader(custom);
        try (MockedConstruction<DotEnvConfigSourceProvider> ignored = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenThrow(new IllegalStateException("boom")))) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, this::invokeGetSystemSources);
            assertEquals("boom", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  Provider throws RuntimeException when class loader is null
     * -------------------------------------------------------------- */
    @Test
    void providerThrowsRuntimeExceptionOnNullClassLoader() {
        builder = builder.forClassLoader(null);
        try (MockedConstruction<DotEnvConfigSourceProvider> ignored = mockConstruction(DotEnvConfigSourceProvider.class, (mock, ctx) -> when(mock.getConfigSources(any())).thenThrow(new RuntimeException("runtime")))) {
            RuntimeException ex = assertThrows(RuntimeException.class, this::invokeGetSystemSources);
            assertEquals("runtime", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  SysPropConfigSource constructor throws SecurityException
     * -------------------------------------------------------------- */
    @Test
    void sysPropConstructorThrowsSecurityException() {
        try (MockedConstruction<SysPropConfigSource> mockedSys = mockConstruction(SysPropConfigSource.class, (mock, ctx) -> {
            throw new SecurityException("no sys props");
        })) {
            SecurityException ex = assertThrows(SecurityException.class, this::invokeGetSystemSources);
            assertEquals("no sys props", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  EnvConfigSource constructor throws SecurityException
     * -------------------------------------------------------------- */
    @Test
    void envConstructorThrowsSecurityException() {
        try (MockedConstruction<SysPropConfigSource> sysMock = mockConstruction(SysPropConfigSource.class);
            MockedConstruction<EnvConfigSource> envMock = mockConstruction(EnvConfigSource.class, (mock, ctx) -> {
                throw new SecurityException("no env");
            })) {
            SecurityException ex = assertThrows(SecurityException.class, this::invokeGetSystemSources);
            assertEquals("no env", ex.getMessage());
        }
    }
}