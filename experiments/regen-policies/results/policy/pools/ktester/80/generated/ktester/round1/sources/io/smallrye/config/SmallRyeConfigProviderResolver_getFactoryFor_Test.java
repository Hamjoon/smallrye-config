package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.AccessController;
import java.security.PrivilegedAction;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.security.AccessControlException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static io.smallrye.config.ConfigSourceInterceptor.EMPTY;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getFactoryFor_Test {

    /**
     * The resolver under test.
     */
    private SmallRyeConfigProviderResolver resolver;

    /**
     * Holds the original security manager so we can restore it after the suite runs.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Simple custom factory used for verification.
     */
    private static class CustomFactory extends SmallRyeConfigFactory {
        // No additional behaviour needed for the tests.
    }

    /**
     * Second custom factory used for the MULTIPLE scenario.
     */
    private static class SecondFactory extends SmallRyeConfigFactory {
        // No additional behaviour needed for the tests.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager (may be null) for later restoration.
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        // Ensure we start each test without a security manager unless the test explicitly sets one.
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any security manager that a test might have installed.
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager – this is important for the JVM
        // state after the tests have finished.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Creates a mock {@link ServiceLoader} that behaves according to the supplied scenario.
     *
     * @param scenario the desired behaviour
     * @return a mock ServiceLoader
     */
//     private static ServiceLoader<SmallRyeConfigFactory> mockServiceLoader(ServiceLoaderScenario scenario) {
//         @SuppressWarnings("unchecked")
//         ServiceLoader<SmallRyeConfigFactory> loader = mock(ServiceLoader.class);
//         Iterator<SmallRyeConfigFactory> iterator;
//         switch(scenario) {
//             case PROVIDER_PRESENT:
//                 iterator = Collections.singletonList((SmallRyeConfigFactory) new CustomFactory()).iterator();
//                 break;
//             case EMPTY:
//                 iterator = Collections.emptyIterator();
//                 break;
//             case MULTIPLE:
//                 List<SmallRyeConfigFactory> list = Arrays.asList(new CustomFactory(), new SecondFactory());
//                 iterator = list.iterator();
//                 break;
//             case ITERATOR_THROWS:
//                 iterator = mock(Iterator.class);
//                 when(iterator.hasNext()).thenThrow(new ServiceConfigurationError("iterator failure"));
//                 break;
//             case NEXT_THROWS:
//                 iterator = mock(Iterator.class);
//                 when(iterator.hasNext()).thenReturn(true);
//                 when(iterator.next()).thenThrow(new ServiceConfigurationError("next failure"));
//                 break;
//             default:
//                 throw new IllegalArgumentException("Unsupported scenario");
//         }
//         when(loader.iterator()).thenReturn(iterator);
//         return loader;
//     }

    private static Stream<Arguments> happyPathProvider() {
        return Stream.of(// No SecurityManager, not privileged, provider present
        Arguments.of(false, false, ServiceLoaderScenario.PROVIDER_PRESENT, CustomFactory.class, null), // No SecurityManager, not privileged, empty loader
        Arguments.of(false, false, ServiceLoaderScenario.EMPTY, SmallRyeConfigFactory.Default.INSTANCE.getClass(), null), // No SecurityManager, privileged true, provider present
        Arguments.of(false, true, ServiceLoaderScenario.PROVIDER_PRESENT, CustomFactory.class, null), // No SecurityManager, privileged true, empty loader
        Arguments.of(false, true, ServiceLoaderScenario.EMPTY, SmallRyeConfigFactory.Default.INSTANCE.getClass(), null), // SecurityManager present, not privileged, provider present (privileged path)
        Arguments.of(true, false, ServiceLoaderScenario.PROVIDER_PRESENT, CustomFactory.class, null), // SecurityManager present, not privileged, empty loader (privileged path)
        Arguments.of(true, false, ServiceLoaderScenario.EMPTY, SmallRyeConfigFactory.Default.INSTANCE.getClass(), null), // SecurityManager present, privileged true, provider present
        Arguments.of(true, true, ServiceLoaderScenario.PROVIDER_PRESENT, CustomFactory.class, null), // SecurityManager present, privileged true, empty loader
        Arguments.of(true, true, ServiceLoaderScenario.EMPTY, SmallRyeConfigFactory.Default.INSTANCE.getClass(), null), // No SecurityManager, not privileged, multiple factories – first selected
        Arguments.of(false, false, ServiceLoaderScenario.MULTIPLE, CustomFactory.class, null));
    }

    /**
     * When no {@link SecurityManager} is present the method should directly use the
     * {@link ServiceLoader} to obtain a factory. Because the test classpath does not
     * contain a provider, the default factory must be returned.
     */
    @Test
    void getFactoryFor_withoutSecurityManager_returnsDefaultFactory() {
        // GIVEN
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        // WHEN
        SmallRyeConfigFactory factory = resolver.getFactoryFor(cl, false);
        // THEN
        assertNotNull(factory, "Factory must never be null");
        assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "When no provider is found the default factory should be returned");
    }

    /**
     * When a {@link SecurityManager} is present and the call is not privileged,
     * the method must re‑enter itself via {@link AccessController#doPrivileged}
     * with {@code privileged = true}. The final result should still be the default
     * factory because the classpath contains no providers.
     */
    @Test
    void getFactoryFor_withSecurityManagerAndNotPrivileged_usesPrivilegedPath() {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        // WHEN
        SmallRyeConfigFactory factory = resolver.getFactoryFor(cl, false);
        // THEN
        assertNotNull(factory, "Factory must never be null");
        assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "Even when the privileged path is taken, the default factory should be returned");
    }

    /**
     * Directly invoking the method with {@code privileged = true} bypasses the
     * {@link AccessController} check. This test confirms that the method behaves
     * correctly when the privileged flag is already set.
     */
    @Test
    void getFactoryFor_withPrivilegedFlagTrue_returnsDefaultFactory() {
        // GIVEN
        System.setSecurityManager(null);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        // WHEN
        SmallRyeConfigFactory factory = resolver.getFactoryFor(cl, true);
        // THEN
        assertNotNull(factory, "Factory must never be null");
        assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "When privileged flag is true, the method should directly return the default factory");
    }

    /**
     * Verify that the method really delegates to {@link ServiceLoader} by checking
     * that the iterator is consulted. We use a custom {@link ClassLoader} that
     * returns a synthetic {@link ServiceLoader} containing a mock factory.
     *
     * This test is a bit more involved but stays within the public API surface:
     * we create a temporary {@link ServiceLoader} instance manually and expose it
     * via a thread‑local that our custom class loader will return.
     */
    @Test
    void getFactoryFor_serviceLoaderFindsProvider_returnsFirstProvider() {
        // GIVEN
        SmallRyeConfigFactory mockFactory = mock(SmallRyeConfigFactory.class);
        ServiceLoader<SmallRyeConfigFactory> mockLoader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> iterator = Collections.singletonList(mockFactory).iterator();
        when(mockLoader.iterator()).thenReturn(iterator);
        try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
            slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenReturn(mockLoader);
            // WHEN
            SmallRyeConfigFactory result = resolver.getFactoryFor(Thread.currentThread().getContextClassLoader(), false);
            // THEN
            assertSame(mockFactory, result, "The first provider returned by ServiceLoader should be used");
        }
    }

//     @ParameterizedTest(name = "[{index}] SM={0} privileged={1} scenario={2}")
//     @MethodSource("happyPathProvider")
//     void getFactoryFor_happyPaths(boolean securityManagerPresent, boolean privileged, ServiceLoaderScenario scenario, Class<?> expectedFactoryClass, Class<? extends Throwable> expectedException) {
//         if (securityManagerPresent) {
//             System.setSecurityManager(new SecurityManager());
//         }
//         ServiceLoader<SmallRyeConfigFactory> mockedLoader = mockServiceLoader(scenario);
//         try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
//             slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenReturn(mockedLoader);
//             SmallRyeConfigFactory result = resolver.getFactoryFor(null, privileged);
//             assertNotNull(result, "Result must never be null");
//             assertEquals(expectedFactoryClass, result.getClass(), () -> "Expected factory type " + expectedFactoryClass.getSimpleName());
//         }
//     }

    @Test
    void getFactoryFor_securityManagerPrivilegedFalse_AccessControllerThrows() {
        System.setSecurityManager(new SecurityManager());
        try (MockedStatic<AccessController> acMock = mockStatic(AccessController.class)) {
            acMock.when(() -> AccessController.doPrivileged(any(PrivilegedAction.class))).thenThrow(new AccessControlException("access denied"));
            try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
                slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenReturn(mock(ServiceLoader.class));
                assertThrows(AccessControlException.class, () -> resolver.getFactoryFor(Thread.currentThread().getContextClassLoader(), false), "AccessControlException must propagate");
            }
        }
    }

    @Test
    void getFactoryFor_securityManagerPrivilegedTrue_ServiceLoaderIteratorThrows() {
        System.setSecurityManager(new SecurityManager());
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mockServiceLoader(ServiceLoaderScenario.ITERATOR_THROWS);
        try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
            slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(Thread.currentThread().getContextClassLoader(), true), "ServiceConfigurationError from iterator.hasNext() must propagate");
        }
    }

    @Test
    void getFactoryFor_securityManagerPrivilegedTrue_ServiceLoaderNextThrows() {
        System.setSecurityManager(new SecurityManager());
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mockServiceLoader(ServiceLoaderScenario.NEXT_THROWS);
        try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
            slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(Thread.currentThread().getContextClassLoader(), true), "ServiceConfigurationError from iterator.next() must propagate");
        }
    }

    @Test
    void getFactoryFor_securityManagerPrivilegedFalse_RecursiveCallLeadsToServiceConfigurationError() {
        System.setSecurityManager(new SecurityManager());
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mockServiceLoader(ServiceLoaderScenario.NEXT_THROWS);
        try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
            slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(Thread.currentThread().getContextClassLoader(), false), "Error from recursive privileged call must bubble up");
        }
    }

    @Test
    void getFactoryFor_nullClassLoader_usesContextClassLoader() {
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = mockServiceLoader(ServiceLoaderScenario.PROVIDER_PRESENT);
        try (MockedStatic<ServiceLoader> slMock = mockStatic(ServiceLoader.class)) {
            slMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigFactory.class), any(ClassLoader.class))).thenAnswer(invocation -> {
                ClassLoader passed = invocation.getArgument(1);
                assertSame(Thread.currentThread().getContextClassLoader(), passed, "When classLoader is null the resolver should fall back to the context class loader");
                return mockedLoader;
            });
            SmallRyeConfigFactory result = resolver.getFactoryFor(null, false);
            assertNotNull(result);
            assertTrue(result instanceof CustomFactory, "Expected the custom factory from the mocked ServiceLoader");
        }
    }
}