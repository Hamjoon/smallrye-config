package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getProperties_Test {

    // ------------------------------------------------------------------------
    @Mock
    ConfigSourceFactory // mocked dependency
    factoryMock;

    // class under test
    ConfigurableConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (MockitoExtension already does this, but explicit init is safe)
        MockitoAnnotations.openMocks(this);
        // Create the instance under test using the mocked factory.
        configSource = new ConfigurableConfigSource(factoryMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help GC and avoid accidental reuse.
        configSource = null;
    }

    // ------------------------------------------------------------------------
    @Test
    @DisplayName("getProperties() should return an empty map")
    void testGetPropertiesReturnsEmptyMap() {
        Map<String, String> props = configSource.getProperties();
        assertNotNull(props, "The returned map must not be null");
        assertTrue(props.isEmpty(), "The returned map should be empty");
    }

    @Test
    @DisplayName("getProperties() should return a new map instance on each call")
    void testGetPropertiesReturnsNewInstance() {
        Map<String, String> firstCall = configSource.getProperties();
        Map<String, String> secondCall = configSource.getProperties();
        assertNotSame(firstCall, secondCall, "Each call to getProperties() must return a distinct map instance");
    }

    @Test
    @DisplayName("Modifying the returned map does not affect subsequent calls")
    void testReturnedMapIsIndependent() {
        Map<String, String> first = configSource.getProperties();
        first.put("key", "value");
        // The map we just modified should contain the entry
        assertEquals("value", first.get("key"));
        // A fresh call must not see the previously added entry
        Map<String, String> second = configSource.getProperties();
        assertFalse(second.containsKey("key"), "A new map returned by getProperties() must not contain entries added to a previous map");
    }

    @Test
    @DisplayName("Factory dependency is not interacted with during getProperties()")
    void testFactoryNotUsed() {
        // Call the method under test
        configSource.getProperties();
        // Verify that no interaction with the factory occurred
        verifyNoInteractions(factoryMock);
    }

    @Test
    @DisplayName("Returned object is a concrete java.util.HashMap")
    void testReturnedObjectIsHashMap() {
        Map<String, String> map = configSource.getProperties();
        assertTrue(map instanceof HashMap, "The implementation should return a concrete HashMap, not just a generic Map");
    }

    @ParameterizedTest(name = "Collection view ''{0}'' of the returned map must be empty")
    @ValueSource(strings = { "keySet", "values", "entrySet" })
    @DisplayName("Collection views of the freshly created map are empty")
    void testCollectionViewsEmpty(String viewName) {
        Map<String, String> map = configSource.getProperties();
        switch(viewName) {
            case "keySet":
                assertTrue(map.keySet().isEmpty(), "keySet() of a newly created map must be empty");
                break;
            case "values":
                assertTrue(map.values().isEmpty(), "values() of a newly created map must be empty");
                break;
            case "entrySet":
                assertTrue(map.entrySet().isEmpty(), "entrySet() of a newly created map must be empty");
                break;
            default:
                fail("Unsupported view name: " + viewName);
        }
    }

    @Test
    @DisplayName("toString() of the empty map equals \"{}\"")
    void testToStringRepresentation() {
        Map<String, String> map = configSource.getProperties();
        assertEquals("{}", map.toString(), "The default string representation of an empty HashMap should be \"{}\"");
    }

    @Test
    @DisplayName("Returned map is mutable – after put the size becomes 1 and contains the entry")
    void testReturnedMapIsMutable() {
        Map<String, String> map = configSource.getProperties();
        assertTrue(map.isEmpty(), "Map should start empty");
        map.put("myKey", "myValue");
        assertEquals(1, map.size(), "Map size should be 1 after a single put");
        assertEquals("myValue", map.get("myKey"), "Map must contain the value that was put under the given key");
    }

    @Test
    @DisplayName("Modifying first map and clearing it does not affect a second map")
    void testIndependenceAfterModificationAndClear() {
        Map<String, String> first = configSource.getProperties();
        first.put("a", "1");
        first.clear();
        Map<String, String> second = configSource.getProperties();
        assertTrue(second.isEmpty(), "Second map must remain empty even after the first map was modified and cleared");
    }

    @Test
    @DisplayName("Calls from different threads return distinct map instances")
    void testThreadIsolation() throws Exception {
        final int THREAD_COUNT = 2;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        List<Map<String, String>> results = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    // ensure both threads call getProperties() almost simultaneously
                    startLatch.await();
                    results.add(configSource.getProperties());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    fail("Thread was interrupted", e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release both threads
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        assertEquals(THREAD_COUNT, results.size(), "Both threads should have added a map to the results list");
        assertNotSame(results.get(0), results.get(1), "Each thread must receive a distinct map instance");
    }
}
