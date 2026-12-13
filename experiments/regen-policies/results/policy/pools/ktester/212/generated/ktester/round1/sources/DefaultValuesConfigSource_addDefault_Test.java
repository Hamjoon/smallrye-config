package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_addDefault_Test {

    private DefaultValuesConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with an empty map – the constructor populates
        // the internal maps but we start with a clean state.
        configSource = new DefaultValuesConfigSource(Collections.emptyMap());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests.
        configSource = null;
    }

    @Test
    @DisplayName("addDefault stores a non‑wildcard property and makes it retrievable")
    void testAddDefaultNonWildcard() {
        // given
        String name = "my.prop";
        String value = "myValue";
        // when
        configSource.addDefault(name, value);
        // then
        // The property should be present in the set of known property names
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(name), "Property name should be registered");
        // And the value should be returned by getValue
        assertEquals(value, configSource.getValue(name), "Value retrieved via getValue must match the one added");
    }

    @Test
    @DisplayName("addDefault stores a wildcard property and exposes it via getPropertyNames")
    void testAddDefaultWildcard() {
        // given
        String wildcard = "my.*.value";
        String value = "wildcardValue";
        // when
        configSource.addDefault(wildcard, value);
        // then
        // The wildcard entry itself should be part of the property name set
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(wildcard), "Wildcard property name should be registered in the property name set");
        // The concrete property that matches the wildcard should resolve to the stored value.
        // The matching algorithm is defined in AbstractConfigSource – we use a simple
        // concrete example that fits the pattern.
        String matchingProp = "my.test.value";
        assertEquals(value, configSource.getValue(matchingProp), "A concrete property matching the wildcard should resolve to the default value");
    }

    @Test
    @DisplayName("addDefault does not overwrite an existing non‑wildcard property")
    void testAddDefaultDoesNotOverwriteExisting() {
        // given
        String name = "existing.prop";
        String firstValue = "first";
        String secondValue = "second";
        // Populate the source with an initial entry via the constructor map
        Map<String, String> initial = new HashMap<>();
        initial.put(name, firstValue);
        configSource = new DefaultValuesConfigSource(initial);
        // when – attempt to add the same property with a different value
        configSource.addDefault(name, secondValue);
        // then – the original value must remain unchanged
        assertEquals(firstValue, configSource.getValue(name), "Existing property value must not be overwritten by addDefault");
    }

    @Test
    @DisplayName("addDefault does not overwrite an existing wildcard property")
    void testAddDefaultDoesNotOverwriteExistingWildcard() {
        // given
        String wildcard = "my.*.prop";
        String firstValue = "firstWildcard";
        String secondValue = "secondWildcard";
        // Initialise with a wildcard entry
        Map<String, String> initial = new HashMap<>();
        initial.put(wildcard, firstValue);
        configSource = new DefaultValuesConfigSource(initial);
        // when – attempt to add the same wildcard with a different value
        configSource.addDefault(wildcard, secondValue);
        // then – the original wildcard value must stay the same
        String matchingProp = "my.test.prop";
        assertEquals(firstValue, configSource.getValue(matchingProp), "Existing wildcard value must not be overwritten by addDefault");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<String, String> getPropertiesMap() throws ReflectiveOperationException {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("properties");
        f.setAccessible(true);
        return (Map<String, String>) f.get(configSource);
    }

    @SuppressWarnings("unchecked")
    private Map<PropertyName, String> getWildcardsMap() throws ReflectiveOperationException {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        f.setAccessible(true);
        return (Map<PropertyName, String>) f.get(configSource);
    }

    @Test
    @DisplayName("addDefault with null name throws NullPointerException")
    void testAddDefaultNullName() {
        // given
        String name = null;
        String value = "30";
        // when / then
        assertThrows(NullPointerException.class, () -> configSource.addDefault(name, value), "Calling addDefault with a null name should throw NPE");
    }

    @Test
    @DisplayName("addDefault with null value stores null in properties")
    void testAddDefaultNullValue() throws ReflectiveOperationException {
        // given
        String name = "app.timeout";
        String value = null;
        // when
        configSource.addDefault(name, value);
        // then – value can be retrieved (null) and the entry exists in the internal map
        assertTrue(configSource.getPropertyNames().contains(name), "Property name must be registered");
        assertNull(configSource.getValue(name), "Stored value should be null");
        // Verify internal map state via reflection
        Map<String, String> props = getPropertiesMap();
        assertTrue(props.containsKey(name), "Internal properties map must contain the key");
        assertNull(props.get(name), "Internal properties map must store null as the value");
    }

    @Test
    @DisplayName("addDefault with empty name is treated as a normal property")
    void testAddDefaultEmptyName() throws ReflectiveOperationException {
        // given
        String name = "";
        String value = "empty";
        // when
        configSource.addDefault(name, value);
        // then
        assertTrue(configSource.getPropertyNames().contains(name), "Empty name should be registered");
        assertEquals(value, configSource.getValue(name), "Value for empty name must be retrievable");
        // Ensure it went to the non‑wildcard map
        Map<String, String> props = getPropertiesMap();
        assertTrue(props.containsKey(name), "Empty key must be stored in properties map");
        assertFalse(getWildcardsMap().containsKey(new PropertyName(name)), "Empty key must not be stored in wildcards map");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' value=''{1}''")
    @CsvSource({ "app.timeout,30", "service.port,8080" })
    @DisplayName("addDefault stores non‑wildcard entries and does not affect wildcards map")
    void testAddDefaultNonWildcardDoesNotTouchWildcards(String name, String value) throws ReflectiveOperationException {
        // when
        configSource.addDefault(name, value);
        // then
        assertEquals(value, configSource.getValue(name));
        assertTrue(configSource.getPropertyNames().contains(name));
        // Wildcards map must stay empty
        assertTrue(getWildcardsMap().isEmpty(), "Adding a non‑wildcard property must not populate the wildcards map");
    }

    @Test
    @DisplayName("addDefault with multiple wildcards stores entry in wildcards map")
    void testAddDefaultMultipleWildcards() throws ReflectiveOperationException {
        // given
        String name = "*.*";
        String value = "multi";
        // when
        configSource.addDefault(name, value);
        // then – the wildcard name appears in the property name set
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(name), "Wildcard name should be present in the property name set");
        // A concrete property that matches the pattern should resolve to the stored value.
        // The matching algorithm in AbstractConfigSource treats '*' as any token,
        // so "a.b" matches "*.*".
        assertEquals(value, configSource.getValue("a.b"), "Concrete property matching multiple wildcards should resolve to the stored value");
        // Verify internal wildcards map via reflection
        Map<PropertyName, String> wildcards = getWildcardsMap();
        assertTrue(wildcards.containsKey(new PropertyName(name)), "Internal wildcards map must contain the PropertyName key");
        assertEquals(value, wildcards.get(new PropertyName(name)));
    }

    @Test
    @DisplayName("duplicate non‑wildcard addDefault does not overwrite existing value")
    void testDuplicateNonWildcardNoOverwrite() {
        // given
        String name = "app.timeout";
        String first = "30";
        String second = "60";
        // first insertion
        configSource.addDefault(name, first);
        // second insertion with a different value
        configSource.addDefault(name, second);
        // then
        assertEquals(first, configSource.getValue(name), "Second call must not overwrite the value stored by the first call");
    }

    @Test
    @DisplayName("duplicate wildcard addDefault does not overwrite existing value")
    void testDuplicateWildcardNoOverwrite() {
        // given
        String name = "service.*.url";
        String first = "http://first";
        String second = "http://second";
        // first insertion
        configSource.addDefault(name, first);
        // second insertion with a different value
        configSource.addDefault(name, second);
        // then – a concrete property that matches the wildcard must still resolve to the first value
        assertEquals(first, configSource.getValue("service.prod.url"), "Second call must not overwrite the wildcard value stored by the first call");
    }
}
