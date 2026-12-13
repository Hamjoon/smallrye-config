package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getPropertyNames_Test {

    // Mocked dependency required by ConfigurableConfigSource constructor
    @Mock
    ConfigSourceFactory mockFactory;

    // Instance under test
    ConfigurableConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the ConfigurableConfigSource with the mocked factory
        configSource = new ConfigurableConfigSource(mockFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockFactory);
    }

    @Test
    @DisplayName("getPropertyNames() should return a non‑null empty Set")
    void testGetPropertyNamesReturnsEmptySet() {
        // When
        Set<String> propertyNames = configSource.getPropertyNames();
        // Then
        assertNotNull(propertyNames, "The returned Set should not be null");
        assertTrue(propertyNames.isEmpty(), "The returned Set should be empty");
    }

    @Test
    @DisplayName("Each call returns a distinct Set instance")
    void testDistinctInstancesOnEachCall() {
        Set<String> first = configSource.getPropertyNames();
        Set<String> second = configSource.getPropertyNames();
        assertNotSame(first, second, "Two consecutive calls must return different Set objects");
    }

    @Test
    @DisplayName("Returned Set is mutable and modifications do not affect future calls")
    void testMutabilityAndIsolation() {
        Set<String> mutable = configSource.getPropertyNames();
        assertTrue(mutable.add("temp.key"), "Should be able to add an element to the Set");
        // Verify the element is present in the mutable instance
        assertTrue(mutable.contains("temp.key"), "Mutable Set should contain the added element");
        // A fresh call must still be empty
        Set<String> fresh = configSource.getPropertyNames();
        assertTrue(fresh.isEmpty(), "A new Set from getPropertyNames() must be empty");
        assertFalse(fresh.contains("temp.key"), "New Set must not contain elements added to previous Set");
    }

    @Test
    @DisplayName("Returned Set is an instance of java.util.HashSet")
    void testConcreteImplementation() {
        Set<String> set = configSource.getPropertyNames();
        assertTrue(set instanceof HashSet, "The concrete class should be java.util.HashSet");
    }

    @Test
    @DisplayName("contains() always returns false for any key")
    void testContainsAlwaysFalse() {
        Set<String> set = configSource.getPropertyNames();
        assertFalse(set.contains("any.key"), "Empty Set should not contain any key");
    }

    @Test
    @DisplayName("equals() true when compared to another empty Set")
    void testEqualsEmptySet() {
        Set<String> set = configSource.getPropertyNames();
        Set<String> empty = new HashSet<>();
        assertEquals(empty, set, "Empty Set should be equal to another empty HashSet");
    }

    @Test
    @DisplayName("hashCode matches that of a standard empty Set")
    void testHashCodeMatchesEmptySet() {
        Set<String> set = configSource.getPropertyNames();
        Set<String> empty = new HashSet<>();
        assertEquals(empty.hashCode(), set.hashCode(), "Hash code of the returned Set should match an empty HashSet");
    }

    @Test
    @DisplayName("Iterator reports no elements")
    void testIteratorEmpty() {
        Set<String> set = configSource.getPropertyNames();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator of an empty Set should have no next element");
    }

    @Test
    @DisplayName("toArray() returns an empty array")
    void testToArrayEmpty() {
        Set<String> set = configSource.getPropertyNames();
        Object[] array = set.toArray();
        assertEquals(0, array.length, "toArray() on an empty Set should produce an array of length 0");
    }

    @Test
    @DisplayName("remove() on non‑existent key returns false and does not affect future calls")
    void testRemoveNonExistentKey() {
        Set<String> set = configSource.getPropertyNames();
        boolean removed = set.remove("missing.key");
        assertFalse(removed, "Removing a non‑existent key should return false");
        // Subsequent call must still be empty
        Set<String> fresh = configSource.getPropertyNames();
        assertTrue(fresh.isEmpty(), "Future calls must still return an empty Set");
    }

    @Test
    @DisplayName("clear() leaves the Set empty and does not affect future calls")
    void testClearOperation() {
        Set<String> set = configSource.getPropertyNames();
        // Even though the Set is already empty, clear() should be a no‑op and keep it empty
        set.clear();
        assertTrue(set.isEmpty(), "Set should remain empty after clear()");
        // Verify a new call is still an empty Set
        Set<String> fresh = configSource.getPropertyNames();
        assertTrue(fresh.isEmpty(), "New Set after clear() should still be empty");
    }

    @Test
    @DisplayName("addAll() on the returned Set does not affect future calls")
    void testAddAllIsolation() {
        Set<String> set = configSource.getPropertyNames();
        List<String> toAdd = Arrays.asList("a", "b", "c");
        assertTrue(set.addAll(toAdd), "addAll should succeed on the mutable Set");
        assertTrue(set.containsAll(toAdd), "Set should contain all added elements");
        // A fresh Set must still be empty
        Set<String> fresh = configSource.getPropertyNames();
        assertTrue(fresh.isEmpty(), "Subsequent call must return a fresh empty Set");
    }
}
