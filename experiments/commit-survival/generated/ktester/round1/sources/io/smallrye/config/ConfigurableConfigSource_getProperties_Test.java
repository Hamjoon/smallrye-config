package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getProperties_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    ConfigSourceFactory // dependency required by the constructor
    factory;

    // ----- system under test ------------------------------------------------
    ConfigurableConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // The ConfigurableConfigSource only stores the factory; we can safely pass the mock.
        configSource = new ConfigurableConfigSource(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse between tests.
        configSource = null;
    }

    // -----------------------------------------------------------------------
    @Test
    void getProperties_returnsANewEmptyMapEachCall() {
        // given – the ConfigurableConfigSource has been instantiated in @BeforeEach
        // when
        Map<String, String> firstCall = configSource.getProperties();
        Map<String, String> secondCall = configSource.getProperties();
        // then
        assertNotNull(firstCall, "The map returned by getProperties() must not be null");
        assertNotNull(secondCall, "The map returned by getProperties() must not be null");
        assertTrue(firstCall.isEmpty(), "The map should be empty on first call");
        assertTrue(secondCall.isEmpty(), "The map should be empty on second call");
        // Ensure that each call returns a distinct instance (mutating one must not affect the other)
        firstCall.put("key", "value");
        assertFalse(firstCall.isEmpty(), "After mutation, the first map should contain the entry");
        assertTrue(secondCall.isEmpty(), "The second map must remain empty, proving a new map is created each call");
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("getProperties() returns a new empty HashMap on each call")
    void getProperties_returnsNewEmptyHashMapEachCall() {
        // when
        Map<String, String> map = configSource.getProperties();
        // then
        assertNotNull(map, "The map must never be null");
        assertTrue(map.isEmpty(), "The map should be empty on first call");
        assertInstanceOf(HashMap.class, map, "The concrete implementation must be java.util.HashMap");
    }

    @Test
    @DisplayName("Returned map is mutable – adding an entry succeeds")
    void getProperties_returnedMapIsMutable() {
        // when
        Map<String, String> map = configSource.getProperties();
        map.put("key", "value");
        // then
        assertEquals(1, map.size(), "Map size should be 1 after adding an entry");
        assertEquals("value", map.get("key"), "Stored value must be retrievable");
    }

    @Test
    @DisplayName("Two consecutive calls return distinct HashMap instances")
    void getProperties_returnsDistinctInstancesAcrossCalls() {
        // when
        Map<String, String> first = configSource.getProperties();
        Map<String, String> second = configSource.getProperties();
        // then
        assertNotSame(first, second, "Each invocation must produce a new HashMap instance");
        assertTrue(first.isEmpty(), "First map should be empty");
        assertTrue(second.isEmpty(), "Second map should be empty");
    }

    @Test
    @DisplayName("Modifying map from first call does not affect map from second call")
    void getProperties_modificationsAreIsolatedBetweenCalls() {
        // when
        Map<String, String> first = configSource.getProperties();
        Map<String, String> second = configSource.getProperties();
        // mutate first map
        first.put("foo", "bar");
        // then
        assertEquals(1, first.size(), "First map should contain the added entry");
        assertTrue(second.isEmpty(), "Second map must remain empty, proving isolation between calls");
    }

    @Test
    @DisplayName("Null safety – getProperties() never returns null")
    void getProperties_neverReturnsNull() {
        // when
        Map<String, String> map = configSource.getProperties();
        // then
        assertNotNull(map, "Method must never return null");
    }
}
