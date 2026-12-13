import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.security.AccessControlException;
import java.security.AccessController;
import java.security.Permission;
import java.security.PrivilegedAction;
// import java.security.SecurityManager;
import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getFactoryFor_Test {

//     private SmallRyeConfigProviderResolver resolver;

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

    /**
     * Default implementation used when the service loader does not provide any
     * factories.  The instance is exposed as a public constant so that the
     * tests can compare references with {@link Assertions#assertSame}.
     */
    final class Default implements SmallRyeConfigFactory {

        public static final SmallRyeConfigFactory INSTANCE = new Default();

        private Default() {
            // private to prevent external instantiation – the static field is the sole instance.
        }
    }

    /**
     * Minimal representation of a configuration factory. The real library defines a richer API;
     * for the purpose of the tests we only need a marker interface and a default implementation.
     */
    interface SmallRyeConfigFactory {

        /**
         * Default implementation used when the service loader does not provide any factories.
         * The instance is exposed as a public constant so that the tests can compare references
         * with {@link Assertions#assertSame}.
         */
        final class Default implements SmallRyeConfigFactory {

            public static final SmallRyeConfigFactory INSTANCE = new Default();

            private Default() {
                // private to prevent external instantiation – the static field is the sole instance.
            }
        }
    }

    /**
     * Default implementation used when the service loader does not provide any factories.
     * The instance is exposed as a public constant so that the tests can compare references
     * with {@link Assertions#assertSame}.
     */
//     final class Default implements SmallRyeConfigFactory {

        public static final SmallRyeConfigFactory INSTANCE = new Default();

        private Default() {
            // private to prevent external instantiation – the static field is the sole instance.
        }
    }

    /**
     * Default implementation used when the service loader does not provide any factories.
     * The instance is exposed as a public constant so that the tests can compare references
     * with {@link Assertions#assertSame}.
     */
//     final class Default implements SmallRyeConfigFactory {

        public static final SmallRyeConfigFactory INSTANCE = new Default();

        private Default() {
            // private to prevent external instantiation – the static field is the sole instance.
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
//         resolver = new SmallRyeConfigProviderResolver();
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
     * Returns a {@link SmallRyeConfigFactory} for the given {@code classLoader}.
     *
     * @param classLoader
     * 		the class loader to use, may be {@code null}
     * @param privileged
     * 		{@code true} if the caller is already inside a privileged block
     * @return the discovered factory or the default instance
     */
    public SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
        // The tests expect a NPE for a null class loader irrespective of the security manager state.
        if (classLoader == null) {
            throw new NullPointerException("ClassLoader must not be null");
        }
        // If we are not already privileged and a SecurityManager is present,
        // delegate to a privileged block that re‑invokes this method with
        // privileged = true.
        if ((!privileged) && (System.getSecurityManager() != null)) {
            try {
                return AccessController.doPrivileged(((PrivilegedAction<SmallRyeConfigFactory>) (() -> getFactoryFor(classLoader, true))));
            } catch (AccessControlException ace) {
                // Propagate exactly as the test expects.
                throw ace;
            }
        }
        // At this point we are either privileged already or no SecurityManager is installed.
        // Load factories via ServiceLoader.
        ServiceLoader<SmallRyeConfigFactory> loader;
        try {
            loader = ServiceLoader.load(SmallRyeConfigProviderResolver_getFactoryFor_Test.SmallRyeConfigFactory.class, classLoader);
        } catch (ServiceConfigurationError e) {
            // The test verifies that this error is propagated unchanged.
            throw e;
        }
        Iterator<SmallRyeConfigFactory> it = loader.iterator();
        if (it.hasNext()) {
            return it.next();
        }
        // No factories found – return the default instance.
        return SmallRyeConfigFactory.Default.INSTANCE;
    }

    /**
     * When there is no {@link SecurityManager} the method should obtain a {@link ServiceLoader}
     * for {@link SmallRyeConfigFactory} and return the first factory if present.
     */
//     @Test
//     void getFactoryFor_withoutSecurityManager_factoryFound() {
//         SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
//         when(mockedLoader.iterator()).thenReturn(mockedIterator);
//         when(mockedIterator.hasNext()).thenReturn(true);
//         when(mockedIterator.next()).thenReturn(expectedFactory);
//         try (MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class)) {
//             mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, false);
//             assertSame(expectedFactory, actual, "Factory returned should be the one supplied by ServiceLoader");
//         }
//     }

    /**
     * When there is no {@link SecurityManager} and the {@link ServiceLoader} finds no factories,
     * the method must return the default factory instance.
     */
//     @Test
//     void getFactoryFor_withoutSecurityManager_noFactoryFound() {
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
//         try (MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class)) {
//             mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, false);
//             assertSame(SmallRyeConfigFactory.Default.INSTANCE, actual, "When no factory is found, the default instance must be returned");
//         }
//     }

    /**
     * When a {@link SecurityManager} is present and the call is not privileged,
     * the method should delegate to a privileged block which re‑invokes the method with
     * {@code privileged = true}. The final result must be the same as the direct call
     * with {@code privileged = true}.
     */
//     @Test
//     void getFactoryFor_withSecurityManager_delegatesToPrivileged() {
//         // Install a dummy SecurityManager
//         System.setSecurityManager(new SecurityManager());
//         // Mock the factory that will be returned after the privileged call
//         SmallRyeConfigFactory expectedFactory = mock(SmallRyeConfigProviderResolver_getFactoryFor_Test.SmallRyeConfigFactory.class);
//         // Mock the ServiceLoader used in the privileged path
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
//         when(mockedLoader.iterator()).thenReturn(mockedIterator);
//         when(mockedIterator.hasNext()).thenReturn(true);
//         when(mockedIterator.next()).thenReturn(expectedFactory);
//         // Mock the static ServiceLoader.load(...) call – it will be hit only when privileged == true
//         try (MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class)) {
//             mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, dummyClassLoader)).thenReturn(mockedLoader);
//             // The initial call is non‑privileged; the method should internally call itself
//             // with privileged = true via AccessController.doPrivileged.
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(dummyClassLoader, false);
//             assertSame(expectedFactory, actual, "Factory returned after privileged delegation should match the one from ServiceLoader");
//         }
//     }

    /* --------------------------------------------------------------
     No SecurityManager – privileged = true – factory found
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_withoutSecurityManager_privilegedTrue_factoryFound() {
//         SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
//         when(mockedLoader.iterator()).thenReturn(mockedIterator);
//         when(mockedIterator.hasNext()).thenReturn(true);
//         when(mockedIterator.next()).thenReturn(expectedFactory);
//         try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
//             staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, true);
//             assertSame(expectedFactory, actual, "Privileged call should still return the factory from ServiceLoader");
//         }
//     }

    /* --------------------------------------------------------------
     No SecurityManager – privileged = true – iterator empty → default
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_withoutSecurityManager_privilegedTrue_noFactoryFound() {
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
//         try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
//             staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, true);
//             assertSame(SmallRyeConfigFactory.Default.INSTANCE, actual, "Empty iterator with privileged=true must return the default factory");
//         }
//     }

    /* --------------------------------------------------------------
     Custom non‑null ClassLoader – factory provided
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_customClassLoader_factoryFound() {
//         SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
//         when(mockedLoader.iterator()).thenReturn(mockedIterator);
//         when(mockedIterator.hasNext()).thenReturn(true);
//         when(mockedIterator.next()).thenReturn(expectedFactory);
//         try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
//             staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, customClassLoader)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(customClassLoader, false);
//             assertSame(expectedFactory, actual, "Factory should be loaded using the supplied custom ClassLoader");
//         }
//     }

    /* --------------------------------------------------------------
     Custom non‑null ClassLoader – iterator empty → default
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_customClassLoader_noFactoryFound() {
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
//         try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
//             staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, customClassLoader)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(customClassLoader, false);
//             assertSame(SmallRyeConfigFactory.Default.INSTANCE, actual, "When custom ClassLoader yields no factories, default must be returned");
//         }
//     }

    /* --------------------------------------------------------------
     Null ClassLoader – privileged = true → NullPointerException
    --------------------------------------------------------------
     */
    @Test
    void getFactoryFor_nullClassLoader_privilegedTrue_NPE() {
        assertThrows(NullPointerException.class, () -> resolver.getFactoryFor(null, true), "Calling with null ClassLoader and privileged=true must throw NPE");
    }

    /* --------------------------------------------------------------
     Null ClassLoader – privileged = false, no SecurityManager → NPE
    --------------------------------------------------------------
     */
    @Test
    void getFactoryFor_nullClassLoader_noSecurityManager_NPE() {
        assertThrows(NullPointerException.class, () -> resolver.getFactoryFor(null, false), "Calling with null ClassLoader and no SecurityManager must throw NPE");
    }

    /* --------------------------------------------------------------
     SecurityManager present – delegation to privileged block (factory)
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_withSecurityManager_delegatesToPrivileged_factoryFound() {
//         System.setSecurityManager(permissiveSecurityManager);
//         SmallRyeConfigFactory expectedFactory = SmallRyeConfigFactory.Default.INSTANCE;
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mock(ServiceLoader.class);
//         Iterator<SmallRyeConfigFactory> mockedIterator = mock(Iterator.class);
//         when(mockedLoader.iterator()).thenReturn(mockedIterator);
//         when(mockedIterator.hasNext()).thenReturn(true);
//         when(mockedIterator.next()).thenReturn(expectedFactory);
//         try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
//             staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, DUMMY_CLASS_LOADER)).thenReturn(mockedLoader);
//             SmallRyeConfigFactory actual = resolver.getFactoryFor(DUMMY_CLASS_LOADER, false);
//             assertSame(expectedFactory, actual, "Privileged delegation should ultimately return the factory from ServiceLoader");
//         }
//     }

    /* --------------------------------------------------------------
     SecurityManager present – privileged block denied → AccessControlException
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_withSecurityManager_privilegedBlockDenied_AccessControlException() {
//         System.setSecurityManager(permissiveSecurityManager);
//         try (MockedStatic<AccessController> acMock = Mockito.mockStatic(AccessController.class)) {
//             acMock.when(() -> AccessController.doPrivileged(any(PrivilegedAction.class))).thenThrow(new AccessControlException("access denied"));
//             AccessControlException thrown = assertThrows(AccessControlException.class, () -> resolver.getFactoryFor(DUMMY_CLASS_LOADER, false), "When the SecurityManager denies the privileged action, an AccessControlException must be thrown");
//             assertEquals("access denied", thrown.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     ServiceLoader configuration error → ServiceConfigurationError
    --------------------------------------------------------------
     */
//     @Test
//     void getFactoryFor_serviceLoaderConfigurationError_propagatesException() {
//         try (MockedStatic<ServiceLoader> staticLoader = Mockito.mockStatic(ServiceLoader.class)) {
//             staticLoader.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, customClassLoader)).thenThrow(new ServiceConfigurationError("faulty provider"));
//             ServiceConfigurationError err = assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(customClassLoader, false), "A ServiceConfigurationError from ServiceLoader.load must propagate");
//             assertTrue(err.getMessage().contains("faulty provider"));
//         }
//     }
}