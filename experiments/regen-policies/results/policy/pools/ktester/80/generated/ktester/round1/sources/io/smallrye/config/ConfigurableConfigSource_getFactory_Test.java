package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getFactory_Test {

    /**
     * Mocked factory that will be passed to the {@link ConfigurableConfigSource} constructor.
     */
    @Mock
    ConfigSourceFactory mockFactory;

    /**
     * Instance under test.
     */
    ConfigurableConfigSource configurableConfigSource;

    /**
     * Holds the auto‑closeable mock context created by {@link MockitoAnnotations}.
     */
    private AutoCloseable mocks;

    /**
     * Simple subclass that does not override {@code getFactory()}.
     */
    static class SubConfigurableConfigSource extends ConfigurableConfigSource {

        SubConfigurableConfigSource(ConfigSourceFactory factory) {
            super(factory);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // The mockFactory is already created by the @Mock annotation.
        // Create the object under test with the mocked factory.
        configurableConfigSource = new ConfigurableConfigSource(mockFactory);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito mock context to avoid memory‑leaks in repeated test runs.
        if (mocks != null) {
            mocks.close();
        }
        // Clear references – not strictly required but keeps the test tidy.
        configurableConfigSource = null;
        mockFactory = null;
    }

    @Test
    @DisplayName("getFactory() should return the factory supplied via the constructor")
    void testGetFactoryReturnsSuppliedFactory() {
        // When
        ConfigSourceFactory returnedFactory = configurableConfigSource.getFactory();
        // Then
        assertNotNull(returnedFactory, "Factory must not be null");
        assertSame(mockFactory, returnedFactory, "The factory returned by getFactory() must be the same instance that was injected");
    }

    @Test
    @DisplayName("getFactory() consistently returns the same instance")
    void testGetFactoryIsIdempotent() {
        // When
        ConfigSourceFactory firstCall = configurableConfigSource.getFactory();
        ConfigSourceFactory secondCall = configurableConfigSource.getFactory();
        // Then
        assertSame(firstCall, secondCall, "Multiple invocations of getFactory() should return the identical instance");
    }

    @Test
    @DisplayName("getFactory() returns null when constructed with a null factory")
    void testGetFactoryReturnsNullWhenFactoryIsNull() {
        // Create a ConfigurableConfigSource with a null factory (constructor assumed to allow it)
        ConfigurableConfigSource sourceWithNull = new ConfigurableConfigSource(null);
        assertNull(sourceWithNull.getFactory(), "When the ConfigurableConfigSource is constructed with a null factory, getFactory() must return null");
    }

    @Test
    @DisplayName("Different ConfigurableConfigSource instances have distinct factories")
    void testDistinctFactoriesPerInstance() {
        // Two distinct mock factories
        ConfigSourceFactory factoryA = mock(ConfigSourceFactory.class);
        ConfigSourceFactory factoryB = mock(ConfigSourceFactory.class);
        ConfigurableConfigSource sourceA = new ConfigurableConfigSource(factoryA);
        ConfigurableConfigSource sourceB = new ConfigurableConfigSource(factoryB);
        assertSame(factoryA, sourceA.getFactory(), "Source A should return its own factory instance");
        assertSame(factoryB, sourceB.getFactory(), "Source B should return its own factory instance");
        assertNotSame(sourceA.getFactory(), sourceB.getFactory(), "Factories of two different ConfigurableConfigSource objects must not be the same reference");
    }

    @Test
    @DisplayName("Calling getFactory() does not interact with the factory mock")
    void testGetFactoryHasNoSideEffectsOnFactoryMock() {
        // Act
        ConfigSourceFactory returned = configurableConfigSource.getFactory();
        // Assert – the mock should have zero interactions
        assertSame(mockFactory, returned, "Returned factory must be the mock we supplied");
        verifyNoInteractions(mockFactory);
    }

    @Test
    @DisplayName("Subclass inherits getFactory() correctly")
    void testSubclassInheritance() {
        ConfigSourceFactory subFactory = mock(ConfigSourceFactory.class);
        SubConfigurableConfigSource subSource = new SubConfigurableConfigSource(subFactory);
        assertSame(subFactory, subSource.getFactory(), "Subclass should inherit getFactory() and return the factory supplied to its constructor");
    }

    @Test
    @DisplayName("Concurrent calls to getFactory() return the identical reference")
    void testGetFactoryThreadSafety() throws InterruptedException, ExecutionException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<ConfigSourceFactory>> tasks = new ArrayList<>();
        // Each task simply calls getFactory()
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> configurableConfigSource.getFactory());
        }
        // Invoke all tasks concurrently
        List<Future<ConfigSourceFactory>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // All results must be the same instance (the mockFactory)
        for (Future<ConfigSourceFactory> future : futures) {
            ConfigSourceFactory result = future.get();
            assertSame(mockFactory, result, "All concurrent invocations of getFactory() must return the same factory instance");
        }
    }
}
