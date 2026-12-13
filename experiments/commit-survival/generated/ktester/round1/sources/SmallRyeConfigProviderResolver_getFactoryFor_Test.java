package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.security.AccessControlException;
import java.util.ServiceConfigurationError;
import java.security.Permissions;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getFactoryFor_Test {

    private SmallRyeConfigProviderResolver resolver;

    private ClassLoader dummyClassLoader;

    /**
     * Keep a reference to the original SecurityManager so we can restore it after the tests.
     */
    private static SecurityManager originalSecurityManager;

    // a non‑null class‑loader supplied by the test
    private ClassLoader customClassLoader;

    /**
     * a dummy (null) class‑loader used for the “no class‑loader” cases
     */
    private static final ClassLoader DUMMY_CLASS_LOADER = null;

    /**
     * Very permissive SecurityManager used only for the tests that need one
     */
    private static final SecurityManager permissiveSecurityManager = new SecurityManager() {

        @Override
        public void checkPermission(Permission perm) {
            // allow everything
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // allow everything
        }
    };

    @BeforeAll
    static void setupBeforeAll() {
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        customClassLoader = mock(ClassLoader.class);
        // Ensure a clean environment – no security manager unless a test explicitly installs one
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any security manager that a test may have installed
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * When there is no {@link SecurityManager} the method should obtain a {@link ServiceLoader}
     * for {@link SmallRyeConfigFactory} and return the first factory if present.
     */
    @Test
    void getFactoryFor_withoutSecurityManager_factoryFound() {
        SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expectedFactory);
        try (MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, false);
            assertSame(expectedFactory, actual, "Factory returned should be the one supplied by ServiceLoader");
        }
    }

    /**
     * When there is no {@link SecurityManager} and the {@link ServiceLoader} finds no factories,
     * the method must return the default factory instance.
     */
    @Test
    void getFactoryFor_withoutSecurityManager_noFactoryFound() {
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
        try (MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, false);
            assertSame(SmallRyeConfigFactory.Default.INSTANCE, actual, "When no factory is found, the default instance must be returned");
        }
    }

    /**
     * When a {@link SecurityManager} is present and the call is not privileged,
     * the method should delegate to a privileged block which re‑invokes the method with
     * {@code privileged = true}. The final result must be the same as the direct call
     * with {@code privileged = true}.
     */
    @Test
    void getFactoryFor_withSecurityManager_delegatesToPrivileged() {
        // Install a dummy SecurityManager
        System.setSecurityManager(new SecurityManager());
        // Mock the factory that will be returned after the privileged call
        SmallRyeConfigFactory expectedFactory = mock(SmallRyeConfigFactory.class);
        // Mock the ServiceLoader used in the privileged path
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expectedFactory);
        // Mock the static ServiceLoader.load(...) call – it will be hit only when privileged == true
        try (MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, dummyClassLoader)).thenReturn(mockedLoader);
            // The initial call is non‑privileged; the method should internally call itself
            // with privileged = true via AccessController.doPrivileged.
            SmallRyeConfigFactory actual = resolver.getFactoryFor(dummyClassLoader, false);
            assertSame(expectedFactory, actual, "Factory returned after privileged delegation should match the one from ServiceLoader");
        }
    }

    /* --------------------------------------------------------------
     *  No SecurityManager – privileged = true – factory found
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_withoutSecurityManager_privilegedTrue_factoryFound() {
        SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expectedFactory);
        try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
            staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, true);
            assertSame(expectedFactory, actual, "Privileged call should still return the factory from ServiceLoader");
        }
    }

    /* --------------------------------------------------------------
     *  No SecurityManager – privileged = true – iterator empty → default
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_withoutSecurityManager_privilegedTrue_noFactoryFound() {
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
        try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
            staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, true);
            assertSame(SmallRyeConfigFactory.Default.INSTANCE, actual, "Empty iterator with privileged=true must return the default factory");
        }
    }

    /* --------------------------------------------------------------
     *  Custom non‑null ClassLoader – factory provided
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_customClassLoader_factoryFound() {
        SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expectedFactory);
        try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
            staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, customClassLoader)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(customClassLoader, false);
            assertSame(expectedFactory, actual, "Factory should be loaded using the supplied custom ClassLoader");
        }
    }

    /* --------------------------------------------------------------
     *  Custom non‑null ClassLoader – iterator empty → default
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_customClassLoader_noFactoryFound() {
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
        try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
            staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, customClassLoader)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(customClassLoader, false);
            assertSame(SmallRyeConfigFactory.Default.INSTANCE, actual, "When custom ClassLoader yields no factories, default must be returned");
        }
    }

    /* --------------------------------------------------------------
     *  Null ClassLoader – privileged = true → NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_nullClassLoader_privilegedTrue_NPE() {
        assertThrows(NullPointerException.class, () -> resolver.getFactoryFor(null, true), "Calling with null ClassLoader and privileged=true must throw NPE");
    }

    /* --------------------------------------------------------------
     *  Null ClassLoader – privileged = false, no SecurityManager → NPE
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_nullClassLoader_noSecurityManager_NPE() {
        assertThrows(NullPointerException.class, () -> resolver.getFactoryFor(null, false), "Calling with null ClassLoader and no SecurityManager must throw NPE");
    }

    /* --------------------------------------------------------------
     *  SecurityManager present – delegation to privileged block (factory)
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_withSecurityManager_delegatesToPrivileged_factoryFound() {
        System.setSecurityManager(permissiveSecurityManager);
        SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expectedFactory);
        try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
            staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
            SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, false);
            assertSame(expectedFactory, actual, "Privileged delegation should ultimately return the factory from ServiceLoader");
        }
    }

    /* --------------------------------------------------------------
     *  SecurityManager present – privileged block denied → AccessControlException
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_withSecurityManager_privilegedBlockDenied_AccessControlException() {
        System.setSecurityManager(permissiveSecurityManager);
        try (MockedStatic<AccessController> acMock = Mockito.mockStatic(AccessController.class)) {
            acMock.when(() -> AccessController.doPrivileged(any(PrivilegedAction.class))).thenThrow(new AccessControlException("access denied"));
            AccessControlException thrown = assertThrows(AccessControlException.class, () -> resolver.getFactoryFor(DUMMY_CLASS_LOADER, false), "When the SecurityManager denies the privileged action, an AccessControlException must be thrown");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  ServiceLoader configuration error → ServiceConfigurationError
     * -------------------------------------------------------------- */
    @Test
    void getFactoryFor_serviceLoaderConfigurationError_propagatesException() {
        try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
            staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, customClassLoader)).thenThrow(new ServiceConfigurationError("faulty provider"));
            ServiceConfigurationError err = assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(customClassLoader, false), "A ServiceConfigurationError from ServiceLoader.load must propagate");
            assertTrue(err.getMessage().contains("faulty provider"));
        }
    }
}
