package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.AccessController;
import java.security.PrivilegedAction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.ArgumentMatchers.any;
import java.net.URL;
import java.io.IOException;
import java.net.URLClassLoader;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getFactoryFor_Test {

    private SmallRyeConfigProviderResolver resolver;

    private ClassLoader testClassLoader;

    /**
     * Simple test implementation of {@link SmallRyeConfigFactory}.
     */
    static class TestFactory extends SmallRyeConfigFactory {

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
            // For the purposes of these tests the actual config is irrelevant.
            return null;
        }
    }

    /**
     * First factory when multiple providers are present.
     */
    static class FirstTestFactory extends SmallRyeConfigFactory {

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
            return null;
        }
    }

    /**
     * Second factory – should be ignored because the resolver only uses the first.
     */
    static class SecondTestFactory extends SmallRyeConfigFactory {

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
            return null;
        }
    }

    @Nested
    @DisplayName("SecurityManager is null – ServiceLoader finds a factory")
    class NoSecurityManagerFactoryFound {

        @Test
        void returnsFirstProviderWhenClassLoaderIsNull() {
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new TestFactory())) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(null, false);
                assertTrue(factory instanceof TestFactory, "Expected the TestFactory to be returned when ServiceLoader finds it");
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager is null – ServiceLoader finds no factory")
    class NoSecurityManagerNoFactory {

        @Test
        void returnsDefaultWhenIteratorIsEmpty() {
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories()) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(null, false);
                assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "Expected the default factory when ServiceLoader returns no providers");
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager present – privileged flag false – ServiceLoader finds a factory")
    class SecurityManagerPrivilegedFalseFactoryFound {

        @Test
        void privilegedBlockDelegatesAndReturnsFactory() {
            // just makes getSecurityManager() non‑null
            System.setSecurityManager(new SecurityManager());
            try (MockedStatic<AccessController> ac = mockDoPrivileged(null);
                MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new TestFactory())) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(new URLClassLoader(new URL[0]), false);
                assertTrue(factory instanceof TestFactory, "Factory should be the TestFactory discovered inside the privileged block");
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager present – privileged flag false – ServiceLoader finds no factory")
    class SecurityManagerPrivilegedFalseNoFactory {

        @Test
        void privilegedBlockReturnsDefaultWhenNoProvider() {
            System.setSecurityManager(new SecurityManager());
            try (MockedStatic<AccessController> ac = mockDoPrivileged(null);
                MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories()) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(new URLClassLoader(new URL[0]), false);
                assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "When no providers are found, the default factory must be returned even after privileged recursion");
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager present – privileged flag true – ServiceLoader finds a factory")
    class SecurityManagerPrivilegedTrueFactoryFound {

        @Test
        void skipsPrivilegedBlockAndReturnsFactory() {
            System.setSecurityManager(new SecurityManager());
            try (MockedStatic<AccessController> ac = mockDoPrivileged(null);
                MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new TestFactory())) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(new URLClassLoader(new URL[0]), true);
                assertTrue(factory instanceof TestFactory, "With privileged=true the method should directly return the discovered factory");
                // Verify that doPrivileged was never invoked
                ac.verifyNoInteractions();
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager present – privileged flag true – ServiceLoader finds no factory")
    class SecurityManagerPrivilegedTrueNoFactory {

        @Test
        void skipsPrivilegedBlockAndReturnsDefault() {
            System.setSecurityManager(new SecurityManager());
            try (MockedStatic<AccessController> ac = mockDoPrivileged(null);
                MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories()) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(new URLClassLoader(new URL[0]), true);
                assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "When privileged=true and no providers exist, the default must be returned");
                ac.verifyNoInteractions();
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager is null – privileged flag true – ServiceLoader finds a factory")
    class NoSecurityManagerPrivilegedTrueFactoryFound {

        @Test
        void returnsFactoryDirectly() {
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new TestFactory())) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(null, true);
                assertTrue(factory instanceof TestFactory, "Even with privileged=true, the method should return the discovered factory");
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager is null – privileged flag true – ServiceLoader finds no factory")
    class NoSecurityManagerPrivilegedTrueNoFactory {

        @Test
        void returnsDefaultWhenEmpty() {
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories()) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(null, true);
                assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "Default factory expected when iterator is empty");
            }
        }
    }

    @Nested
    @DisplayName("ServiceLoader returns multiple factories – only first is used")
    class MultipleFactoriesOnlyFirstUsed {

        @Test
        void returnsFirstProviderEvenIfMoreAreAvailable() {
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new FirstTestFactory(), new SecondTestFactory())) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(null, false);
                assertTrue(factory instanceof FirstTestFactory, "The resolver must return the first factory returned by ServiceLoader");
            }
        }
    }

    @Nested
    @DisplayName("Privileged recursion does not occur when privileged flag already true")
    class NoPrivilegedRecursionWhenAlreadyPrivileged {

        @Test
        void doPrivilegedIsNotInvoked() {
            System.setSecurityManager(new SecurityManager());
            try (MockedStatic<AccessController> ac = mockDoPrivileged(null);
                MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new TestFactory())) {
                SmallRyeConfigFactory factory = resolver.getFactoryFor(new URLClassLoader(new URL[0]), true);
                assertTrue(factory instanceof TestFactory);
                // Verify that AccessController.doPrivileged was never called
                ac.verifyNoInteractions();
            }
        }
    }

    @Nested
    @DisplayName("SecurityManager present – privileged false – AccessController.doPrivileged throws SecurityException")
    class PrivilegedBlockThrowsSecurityException {

        @Test
        void exceptionPropagates() {
            System.setSecurityManager(new SecurityManager());
            try (MockedStatic<AccessController> ac = mockDoPrivileged(new SecurityException("Denied"));
                MockedStatic<ServiceLoader> sl = mockServiceLoaderWithFactories(new TestFactory())) {
                SecurityException thrown = assertThrows(SecurityException.class, () -> resolver.getFactoryFor(new URLClassLoader(new URL[0]), false), "SecurityException from doPrivileged must propagate");
                assertEquals("Denied", thrown.getMessage());
            }
        }
    }

    @Nested
    @DisplayName("ServiceLoader.load throws ServiceConfigurationError due to malformed provider")
    class ServiceLoaderLoadThrowsServiceConfigurationError {

        @Test
        void errorPropagates() {
            ServiceConfigurationError error = new ServiceConfigurationError("bad provider");
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderLoadThrows(error)) {
                ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(null, true), "ServiceConfigurationError should be propagated");
                assertSame(error, thrown);
            }
        }
    }

    @Nested
    @DisplayName("ServiceLoader.load throws NullPointerException when classLoader is null")
    class ServiceLoaderLoadThrowsNPE {

        @Test
        void npePropagatesWhenPrivilegedTrue() {
            NullPointerException npe = new NullPointerException("null classloader");
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderLoadThrows(npe)) {
                NullPointerException thrown = assertThrows(NullPointerException.class, () -> resolver.getFactoryFor(null, true), "NullPointerException should be propagated");
                assertSame(npe, thrown);
            }
        }
    }

    @Nested
    @DisplayName("Custom ClassLoader throws SecurityException during ServiceLoader resource lookup")
    class ClassLoaderThrowsSecurityException {

        @Test
        void securityExceptionPropagates() {
            ClassLoader badLoader = new ClassLoader() {

                @Override
                public Enumeration<URL> getResources(String name) throws IOException {
                    throw new SecurityException("Access denied");
                }
            };
            SecurityException se = new SecurityException("Access denied");
            try (MockedStatic<ServiceLoader> sl = mockServiceLoaderLoadThrows(se)) {
                SecurityException thrown = assertThrows(SecurityException.class, () -> resolver.getFactoryFor(badLoader, true), "SecurityException from classloader should propagate");
                assertSame(se, thrown);
            }
        }
    }

    @Nested
    @DisplayName("ServiceLoader iterator.next throws ServiceConfigurationError because provider constructor fails")
    class IteratorNextThrowsServiceConfigurationError {

        @Test
        void errorPropagateDuringIteration() {
            // Mock ServiceLoader whose iterator throws on next()
            ServiceLoader<SmallRyeConfigFactory> mockedLoader = Mockito.mock(ServiceLoader.class);
            Iterator<SmallRyeConfigFactory> badIterator = Mockito.mock(Iterator.class);
            Mockito.when(badIterator.hasNext()).thenReturn(true);
            ServiceConfigurationError sce = new ServiceConfigurationError("constructor failure");
            Mockito.when(badIterator.next()).thenThrow(sce);
            Mockito.when(mockedLoader.iterator()).thenReturn(badIterator);
            try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
                sl.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, any())).thenReturn(mockedLoader);
                ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> resolver.getFactoryFor(null, true), "ServiceConfigurationError from iterator.next() must propagate");
                assertSame(sce, thrown);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        // the test's own classloader
        testClassLoader = this.getClass().getClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    /**
     * Mocks {@link ServiceLoader#load(Class, ClassLoader)} to return a {@link ServiceLoader}
     * whose {@code iterator()} yields the supplied factories.
     *
     * @param factories factories that the iterator should return (in order)
     * @return a {@link MockedStatic} that must be closed by the caller
     */
    private MockedStatic<ServiceLoader> mockServiceLoaderWithFactories(SmallRyeConfigFactory... factories) {
        ServiceLoader<SmallRyeConfigFactory> mockedLoader = Mockito.mock(ServiceLoader.class);
        Iterator<SmallRyeConfigFactory> iterator = Arrays.asList(factories).iterator();
        Mockito.when(mockedLoader.iterator()).thenReturn(iterator);
        MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class);
        mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, any())).thenAnswer(invocation -> mockedLoader);
        return mockedStatic;
    }

    /**
     * Mocks {@link ServiceLoader#load(Class, ClassLoader)} to throw the given {@code throwable}
     * when invoked.
     */
    private MockedStatic<ServiceLoader> mockServiceLoaderLoadThrows(Throwable throwable) {
        MockedStatic<ServiceLoader> mockedStatic = Mockito.mockStatic(ServiceLoader.class);
        mockedStatic.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, any())).thenThrow(throwable);
        return mockedStatic;
    }

    /**
     * Mocks {@link AccessController#doPrivileged(PrivilegedAction)} to either:
     * <ul>
     *   <li>execute the action (default behaviour), or</li>
     *   <li>throw a supplied exception.</li>
     * </ul>
     *
     * @param toThrow exception to throw when the method is called; {@code null} means “run normally”.
     * @return the {@link MockedStatic} that must be closed by the caller.
     */
    private MockedStatic<AccessController> mockDoPrivileged(Throwable toThrow) {
        MockedStatic<AccessController> mocked = Mockito.mockStatic(AccessController.class);
        if (toThrow == null) {
            mocked.when(() -> AccessController.doPrivileged(Mockito.<PrivilegedAction<?>>any())).thenAnswer(invocation -> {
                PrivilegedAction<?> action = invocation.getArgument(0);
                return action.run();
            });
        } else {
            mocked.when(() -> AccessController.doPrivileged(Mockito.<PrivilegedAction<?>>any())).thenThrow(toThrow);
        }
        return mocked;
    }

    /**
     * When the {@link ServiceLoader} cannot find any {@link SmallRyeConfigFactory}
     * implementation, the resolver must fall back to {@code SmallRyeConfigFactory.Default.INSTANCE}.
     */
    @Test
    void getFactoryFor_noProvider_returnsDefault() {
        // The default test classloader does not have a META-INF/services entry for
        // SmallRyeConfigFactory, therefore the iterator will be empty.
        SmallRyeConfigFactory factory = resolver.getFactoryFor(testClassLoader, false);
        assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "Expected the default factory when no provider is discovered");
    }

    /**
     * When a {@link SecurityManager} is installed and the call is not privileged,
     * the method should execute a privileged block which internally calls the same
     * method with {@code privileged = true}. The result must still be the default
     * factory because no providers are available.
     */
    @Test
    void getFactoryFor_withSecurityManager_delegatesPrivileged() {
        System.setSecurityManager(new SecurityManager() {
        });
        SmallRyeConfigFactory factory = resolver.getFactoryFor(testClassLoader, false);
        assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "With a SecurityManager present, the method should still return the default factory");
    }

    /**
     * When the call is already privileged, the method must *not* attempt to re‑enter
     * a privileged block. This test simply verifies that the method works without
     * throwing an exception when {@code privileged = true}.
     */
    @Test
    void getFactoryFor_alreadyPrivileged_returnsDefault() {
        SmallRyeConfigFactory factory = resolver.getFactoryFor(testClassLoader, true);
        assertSame(SmallRyeConfigFactory.Default.INSTANCE, factory, "When already privileged, the method should return the default factory");
    }
}
