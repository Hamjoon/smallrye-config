package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// added import
import java.util.ConcurrentModificationException;

class DefaultValuesConfigSource_getPropertyNames_Test {

    private Map<String, String> inputProperties;

    private DefaultValuesConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        inputProperties = new HashMap<>();
        configSource = new DefaultValuesConfigSource(inputProperties);
    }

    @AfterEach
    void teardownAfterEach() {
        configSource = null;
        inputProperties = null;
    }

    @Test
    void getPropertyNames_returnsEmptySetWhenNoPropertiesProvided() {
        Set<String> propertyNames = configSource.getPropertyNames();
        assertNotNull(propertyNames, "The returned set should never be null");
        assertTrue(propertyNames.isEmpty(), "The set should be empty when no properties are supplied");
    }

    @Test
    void getPropertyNames_returnsAllKeysFromProvidedMap() {
        inputProperties.put("foo", "bar");
        inputProperties.put("baz", "qux");
        inputProperties.put("hello", "world");
        configSource = new DefaultValuesConfigSource(inputProperties);
        Set<String> propertyNames = configSource.getPropertyNames();
        assertNotNull(propertyNames);
        assertEquals(3, propertyNames.size(), "The set should contain exactly the three keys added");
        assertTrue(propertyNames.containsAll(Set.of("foo", "baz", "hello")), "The set should contain all keys that were supplied to the constructor");
    }

    @Test
    void getPropertyNames_isLiveViewOfUnderlyingKeySet() {
        inputProperties.put("initial", "value");
        configSource = new DefaultValuesConfigSource(inputProperties);
        Set<String> propertyNames = configSource.getPropertyNames();
        inputProperties.put("newKey", "newValue");
        assertFalse(propertyNames.contains("newKey"), "The returned set should be a snapshot of the keys at construction time");
        assertEquals(1, propertyNames.size(), "Only the key present at construction time should be visible");
    }

    @Test
    @DisplayName("Empty properties – getPropertyNames() returns an empty Set")
    void emptyProperties_returnsEmptySet() {
        Set<String> names = configSource.getPropertyNames();
        assertNotNull(names);
        assertTrue(names.isEmpty(), "Expected empty Set when no defaults are added");
    }

    @Test
    @DisplayName("Single property – addDefault makes the key appear in the Set")
    void singleProperty_isPresentAfterAddDefault() {
        configSource.addDefault("app.name", "MyApp");
        Set<String> names = configSource.getPropertyNames();
        assertEquals(Set.of("app.name"), names, "Set should contain exactly the added key");
    }

    @Test
    @DisplayName("Multiple properties – addDefaults adds all keys regardless of order")
    void multipleProperties_areAllPresent() {
        Map<String, String> many = Map.of("db.url", "jdbc:h2:mem:test", "db.user", "sa", "db.password", "secret");
        configSource.addDefaults(many);
        Set<String> names = configSource.getPropertyNames();
        assertEquals(Set.of("db.url", "db.user", "db.password"), names, "Set should contain all keys added via addDefaults");
    }

    @Test
    @DisplayName("Live view behavior – adding after obtaining Set reflects in the same Set")
    void liveView_reflectsLaterAdditions() {
        Set<String> view = configSource.getPropertyNames();
        configSource.addDefault("service.timeout", "30s");
        configSource.addDefault("service.retries", "3");
        assertTrue(view.containsAll(Set.of("service.timeout", "service.retries")), "The previously obtained Set must reflect newly added defaults");
    }

    @Test
    @DisplayName("Modification through returned Set – removal propagates to internal map")
    void removalThroughReturnedSetAffectsInternalMap() {
        configSource.addDefault("feature.enabled", "true");
        Set<String> view = configSource.getPropertyNames();
        assertTrue(view.remove("feature.enabled"), "Removal should succeed");
        assertFalse(configSource.getPropertyNames().contains("feature.enabled"), "Subsequent calls must not contain the removed key");
    }

    @Test
    @DisplayName("Null key handling – addDefault(null, ...) throws IllegalArgumentException")
    void addDefault_nullKey_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configSource.addDefault(null, "value"), "Adding a null key must throw IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }

    @Test
    @DisplayName("Duplicate key replacement – same key added twice appears only once")
    void duplicateKey_isReplacedNotDuplicated() {
        configSource.addDefault("app.name", "MyApp");
        configSource.addDefault("app.name", "YourApp");
        Set<String> names = configSource.getPropertyNames();
        assertEquals(1, names.size(), "Key should appear only once");
        assertTrue(names.contains("app.name"));
        assertEquals("YourApp", configSource.getValue("app.name"));
    }

    @Test
    @DisplayName("Empty string key is accepted")
    void emptyStringKey_isAccepted() {
        configSource.addDefault("", "emptyKeyValue");
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(""), "Set must contain the empty string key");
    }

    @Test
    @DisplayName("Whitespace key is accepted")
    void whitespaceKey_isAccepted() {
        String wsKey = "   ";
        configSource.addDefault(wsKey, "whitespaceValue");
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(wsKey), "Set must contain the whitespace key");
    }

    @Test
    @DisplayName("Set identity consistency – repeated calls return the same Set instance")
    void getPropertyNames_returnsSameInstance() {
        Set<String> first = configSource.getPropertyNames();
        Set<String> second = configSource.getPropertyNames();
        assertSame(first, second, "Both calls should return the identical Set object");
    }

    @Test
    @DisplayName("Unsupported add via returned Set – throws UnsupportedOperationException")
    void addViaReturnedSet_throwsUnsupportedOperationException() {
        Set<String> view = configSource.getPropertyNames();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> view.add("new.key"), "Adding directly to the Set view must throw UnsupportedOperationException");
        assertNotNull(ex.getMessage());
    }

    @Test
    @DisplayName("Null internal map – getPropertyNames() throws NullPointerException")
    void nullInternalMap_throwsNPE() throws Exception {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(configSource, null);
        assertThrows(NullPointerException.class, () -> configSource.getPropertyNames(), "Calling getPropertyNames() when internal map is null must throw NPE");
    }

    @Test
    @DisplayName("Concurrent modification during iteration – fails fast")
    void concurrentModificationDuringIteration_throwsCME() {
        configSource.addDefault("a", "1");
        configSource.addDefault("b", "2");
        Set<String> view = configSource.getPropertyNames();
        Iterator<String> it = view.iterator();
        assertTrue(it.hasNext());
        it.next();
        configSource.addDefault("c", "3");
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must be fail‑fast and throw CME after concurrent modification");
    }
}
