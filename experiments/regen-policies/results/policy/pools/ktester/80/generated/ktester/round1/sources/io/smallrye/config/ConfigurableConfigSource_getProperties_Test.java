package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getProperties_Test {

    /**
     * The class under test
     */
    private ConfigurableConfigSource configurableConfigSource;

    /**
     * Mocked dependency required by the constructor
     */
    @Mock
    private ConfigSourceFactory factoryMock;

    /**
     * Holds the auto‑closeable returned by {@link MockitoAnnotations#openMocks(Object)}
     */
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Create the object under test with the mocked factory.
        // The real class is expected to have a constructor that accepts a ConfigSourceFactory.
        configurableConfigSource = new ConfigurableConfigSource(factoryMock);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources and reset the mock for the next test.
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void getProperties_shouldReturnEmptyMutableMap() {
        // GIVEN – the ConfigurableConfigSource has been constructed in @BeforeEach
        // WHEN
        Map<String, String> properties = configurableConfigSource.getProperties();
        // THEN
        assertNotNull(properties, "The returned map must not be null");
        assertTrue(properties.isEmpty(), "The returned map should be empty");
        // Verify that the map is mutable (i.e., we can put a value without an exception)
        assertDoesNotThrow(() -> properties.put("test.key", "value"), "The returned map should be mutable");
        assertEquals("value", properties.get("test.key"));
    }

    /**
     * New instance per call – each invocation must produce a fresh HashMap object.
     */
    @Test
    void getProperties_returnsNewInstanceEachCall() {
        Map<String, String> first = configurableConfigSource.getProperties();
        Map<String, String> second = configurableConfigSource.getProperties();
        assertNotSame(first, second, "Each call should return a distinct Map instance");
        // Both must be empty initially
        assertTrue(first.isEmpty() && second.isEmpty(), "Both maps should be empty on creation");
    }

    /**
     * Modification isolation – changes to a map from one call must not affect maps from subsequent calls.
     */
    @Test
    void getProperties_modificationIsolation() {
        Map<String, String> first = configurableConfigSource.getProperties();
        first.put("key1", "value1");
        Map<String, String> second = configurableConfigSource.getProperties();
        assertTrue(first.containsKey("key1"), "First map should contain the inserted entry");
        assertFalse(second.containsKey("key1"), "Second map must not see modifications made to the first map");
        assertTrue(second.isEmpty(), "Second map should be empty");
    }

    /**
     * Returned type – the concrete implementation must be {@link java.util.HashMap}.
     */
    @Test
    void getProperties_returnsHashMapInstance() {
        Map<String, String> properties = configurableConfigSource.getProperties();
        assertTrue(properties instanceof HashMap, "The concrete type of the returned map should be java.util.HashMap");
    }

    /**
     * Non‑null return – the contract guarantees a non‑null map.
     */
    @Test
    void getProperties_neverReturnsNull() {
        assertNotNull(configurableConfigSource.getProperties(), "getProperties() must never return null");
    }

    /**
     * Concurrent calls – when invoked from multiple threads, each thread receives an independent mutable map.
     */
    @Test
    void getProperties_concurrentCallsProduceIndependentMaps() throws Exception {
        // Use a thread pool to invoke getProperties() concurrently.
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Map<String, String>> task = () -> configurableConfigSource.getProperties();
            Future<Map<String, String>> future1 = executor.submit(task);
            Future<Map<String, String>> future2 = executor.submit(task);
            Map<String, String> map1 = future1.get(2, TimeUnit.SECONDS);
            Map<String, String> map2 = future2.get(2, TimeUnit.SECONDS);
            // Verify both maps are non‑null, empty and distinct.
            assertAll(() -> assertNotNull(map1, "First concurrent map must not be null"), () -> assertNotNull(map2, "Second concurrent map must not be null"), () -> assertTrue(map1.isEmpty(), "First concurrent map should be empty"), () -> assertTrue(map2.isEmpty(), "Second concurrent map should be empty"), () -> assertNotSame(map1, map2, "Concurrent calls must return distinct map instances"));
            // Verify mutability in each thread's map.
            assertAll(() -> assertDoesNotThrow(() -> map1.put("a", "1"), "First map should be mutable"), () -> assertDoesNotThrow(() -> map2.put("b", "2"), "Second map should be mutable"));
            // Ensure modifications are isolated.
            assertAll(() -> assertEquals("1", map1.get("a")), () -> assertNull(map1.get("b")), () -> assertEquals("2", map2.get("b")), () -> assertNull(map2.get("a")));
        } finally {
            executor.shutdownNow();
        }
    }
}
