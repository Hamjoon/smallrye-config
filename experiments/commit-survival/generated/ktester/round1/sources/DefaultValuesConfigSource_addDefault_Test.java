package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_addDefault_Test {

    private DefaultValuesConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the ConfigSource with an empty map so that the internal
        // properties and wildcards collections start empty.
        Map<String, String> initial = new HashMap<>();
        configSource = new DefaultValuesConfigSource(initial, "test-source", Integer.MIN_VALUE);
    }

    /**
     * Utility method that uses reflection to set a private field on the given
     * instance. It makes the field accessible, assigns the provided value,
     * and restores the original accessibility flag.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the value to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        boolean accessible = field.canAccess(target);
        field.setAccessible(true);
        field.set(target, value);
        field.setAccessible(accessible);
    }

    @Test
    void addDefault_nonWildcard_propertyIsAdded_andIsNotOverwritten() {
        // given
        String key = "my.simple.key";
        String firstValue = "first";
        String secondValue = "second";
        // when – first insertion
        configSource.addDefault(key, firstValue);
        // then – value should be present
        assertEquals(firstValue, configSource.getValue(key), "The value added for a non‑wildcard key should be returned");
        // when – attempt to overwrite with a different value
        configSource.addDefault(key, secondValue);
        // then – original value must remain (putIfAbsent semantics)
        assertEquals(firstValue, configSource.getValue(key), "A subsequent call with the same key must not replace the existing value");
    }

    @Test
    void addDefault_wildcard_isStoredAndMatched() {
        // given
        String wildcardKey = "my.*.config";
        String wildcardValue = "wildcardValue";
        String matchingKey = "my.test.config";
        String nonMatchingKey = "my.test.other";
        // when – add a wildcard entry
        configSource.addDefault(wildcardKey, wildcardValue);
        // then – a key that matches the wildcard pattern should resolve to the wildcard value
        assertEquals(wildcardValue, configSource.getValue(matchingKey), "A property name that matches the wildcard should return the wildcard value");
        // and – a key that does not match the wildcard should return null
        assertNull(configSource.getValue(nonMatchingKey), "A property name that does not match any wildcard should return null");
    }

    @Test
    void addDefault_mixedScenario_propertiesAndWildcardsCoexist() {
        // given
        String normalKey = "regular.key";
        String normalValue = "regularValue";
        String wildcardKey = "prefix.*";
        String wildcardValue = "wildValue";
        String matchingWildcardKey = "prefix.something";
        // when – add both a normal property and a wildcard
        configSource.addDefault(normalKey, normalValue);
        configSource.addDefault(wildcardKey, wildcardValue);
        // then – each behaves according to its type
        assertEquals(normalValue, configSource.getValue(normalKey), "Normal property should be returned unchanged");
        assertEquals(wildcardValue, configSource.getValue(matchingWildcardKey), "Wildcard property should be returned for matching keys");
    }

    /**
     * Simple non‑wildcard property (no '*') – verifies that the property is stored
     * in the internal {@code properties} map and can be retrieved.
     */
    @Test
    void addDefault_simpleProperty_withoutWildcard() {
        String name = "my.prop";
        String value = "12345";
        configSource.addDefault(name, value);
        assertEquals(value, configSource.getValue(name), "Property should be stored and returned for a simple key");
    }

    /**
     * Adding the same property twice must not overwrite the original value
     * (the method uses {@code Map.putIfAbsent} semantics).
     */
    @Test
    void addDefault_existingProperty_notOverwritten() {
        String name = "my.prop";
        String firstValue = "first";
        String secondValue = "second";
        configSource.addDefault(name, firstValue);
        assertEquals(firstValue, configSource.getValue(name));
        configSource.addDefault(name, secondValue);
        assertEquals(firstValue, configSource.getValue(name), "Second insertion must not replace the first value");
    }

    /**
     * Property containing a wildcard character should be stored in the
     * {@code wildcards} map and be usable for matching.
     */
    @Test
    void addDefault_wildcardProperty() {
        String name = "my.*.prop";
        String value = "wild";
        String matchingKey = "my.test.prop";
        configSource.addDefault(name, value);
        assertEquals(value, configSource.getValue(matchingKey), "Wildcard entry must be matched correctly");
    }

    /**
     * Empty property name is treated as a normal (non‑wildcard) property.
     */
    @Test
    void addDefault_emptyName() {
        String name = "";
        String value = "empty";
        configSource.addDefault(name, value);
        assertEquals(value, configSource.getValue(name), "Empty name should be stored in the properties map");
    }

    /**
     * Names containing more than one '*' are still considered wildcard entries.
     */
    @Test
    void addDefault_multipleWildcards() {
        String name = "*.*.prop";
        String value = "multi";
        String matchingKey = "a.b.prop";
        configSource.addDefault(name, value);
        assertEquals(value, configSource.getValue(matchingKey), "Wildcard with multiple asterisks must match correctly");
    }

    /**
     * Adding a property with a {@code null} value is allowed; the map stores the null.
     */
    @Test
    void addDefault_nullValue() {
        String name = "null.value";
        String value = null;
        configSource.addDefault(name, value);
        assertNull(configSource.getValue(name), "A null value should be stored and returned as null");
    }

    /**
     * Passing a {@code null} name triggers a {@link NullPointerException}
     * because the implementation calls {@code name.indexOf('*')}.
     */
    @Test
    void addDefault_nullName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> configSource.addDefault(null, "anything"), "Calling addDefault with a null name must throw NPE");
    }

    /**
     * Simulate a corrupted instance where the internal {@code properties} map is null.
     * Adding a non‑wildcard property should then throw {@link NullPointerException}.
     */
    @Test
    void addDefault_propertiesMapNull_throwsNPE() throws Exception {
        // Force the private field to null via reflection
        setPrivateField(configSource, "properties", null);
        assertThrows(NullPointerException.class, () -> configSource.addDefault("simple.prop", "val"), "When internal properties map is null, addDefault must throw NPE");
    }

    /**
     * Simulate a corrupted instance where the internal {@code wildcards} map is null.
     * Adding a wildcard property should then throw {@link NullPointerException}.
     */
    @Test
    void addDefault_wildcardsMapNull_throwsNPE() throws Exception {
        // Force the private field to null via reflection
        setPrivateField(configSource, "wildcards", null);
        assertThrows(NullPointerException.class, () -> configSource.addDefault("my.*.prop", "wild"), "When internal wildcards map is null, addDefault must throw NPE");
    }
}
