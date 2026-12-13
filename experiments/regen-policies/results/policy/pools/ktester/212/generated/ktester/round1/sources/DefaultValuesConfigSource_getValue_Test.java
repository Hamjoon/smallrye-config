package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_getValue_Test {

    private DefaultValuesConfigSource configSource;

    /* -------------------------------------------------------------
     *  Helper methods for reflection manipulation
     * ------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Stream<Arguments> emptyKeyProvider() {
        return Stream.of(Arguments.of("Empty key present in properties map", Collections.emptyMap(), true, false, "emptyKeyValue"), Arguments.of("Empty key absent in properties but present in wildcards", Collections.emptyMap(), false, true, "wildcardEmpty"));
    }

    @Test
    void getValue_returnsNullWhenProfiledNameNotPresentAndKeyStartsWithPercent() {
        // given – a config source without any profiled property names
        Map<String, String> defaults = new HashMap<>();
        defaults.put("regular.prop", "value");
        configSource = new DefaultValuesConfigSource(defaults);
        // when
        String result = configSource.getValue("%profiled.prop");
        // then
        assertNull(result, "When there is no profiled property name, a key starting with '%' should return null");
    }

    @Test
    void getValue_returnsValueForExactMatch() {
        // given
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "myValue");
        configSource = new DefaultValuesConfigSource(defaults);
        // when
        String result = configSource.getValue("my.prop");
        // then
        assertEquals("myValue", result);
    }

    @Test
    void getValue_returnsWildcardValueWhenExactMatchMissing() {
        // given – a wildcard entry
        Map<String, String> defaults = new HashMap<>();
        defaults.put("service.*", "wildcardValue");
        configSource = new DefaultValuesConfigSource(defaults);
        // when
        String result = configSource.getValue("service.database");
        // then
        assertEquals("wildcardValue", result);
    }

    @Test
    void getValue_returnsNullWhenNoMatchFound() {
        // given – empty defaults
        Map<String, String> defaults = new HashMap<>();
        configSource = new DefaultValuesConfigSource(defaults);
        // when
        String result = configSource.getValue("non.existent");
        // then
        assertNull(result);
    }

    @Test
    void getValue_handlesProfiledNameWhenPresent() {
        // given – a map that contains a profiled property (starts with '%')
        Map<String, String> defaults = new HashMap<>();
        defaults.put("%my.profiled", "profiledValue");
        defaults.put("regular", "regularValue");
        configSource = new DefaultValuesConfigSource(defaults);
        // when – request the profiled key
        String result = configSource.getValue("%my.profiled");
        // then – because a profiled name exists, the early‑return guard is disabled and the value is returned
        assertEquals("profiledValue", result);
    }

    /* -------------------------------------------------------------
     *  1. Early‑return when profiled name is not allowed
     * ------------------------------------------------------------- */
    @Test
    void getValue_earlyReturnWhenProfiledNameNotAllowed() {
        // hasProfiledName == false (no '%' keys in defaults)
        Map<String, String> defaults = new HashMap<>();
        defaults.put("regular.prop", "value");
        configSource = new DefaultValuesConfigSource(defaults);
        // property name starts with '%' and is non‑empty
        String result = configSource.getValue("%my.prop");
        assertNull(result, "When hasProfiledName is false and the key starts with '%', the method must return null");
    }

    /* -------------------------------------------------------------
     *  2. Return value from properties map
     * ------------------------------------------------------------- */
    @Test
    void getValue_returnsValueFromPropertiesMap() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.timeout", "30s");
        configSource = new DefaultValuesConfigSource(defaults);
        String result = configSource.getValue("app.timeout");
        assertEquals("30s", result, "Exact match in the properties map should be returned");
    }

    /* -------------------------------------------------------------
     *  3. Return value from wildcards when not in properties
     * ------------------------------------------------------------- */
    @Test
    void getValue_returnsValueFromWildcardsWhenAbsentFromProperties() {
        // The constructor treats keys containing '*' as wildcards
        Map<String, String> defaults = new HashMap<>();
        // wildcard entry
        defaults.put("db.*", "100");
        configSource = new DefaultValuesConfigSource(defaults);
        String result = configSource.getValue("db.connection.max");
        assertEquals("100", result, "When the exact key is missing, the wildcard value must be returned");
    }

    /* -------------------------------------------------------------
     *  4. Return null when not found in any map
     * ------------------------------------------------------------- */
    @Test
    void getValue_returnsNullWhenKeyNotFoundAnywhere() {
        configSource = new DefaultValuesConfigSource(Collections.emptyMap());
        String result = configSource.getValue("non.existent.key");
        assertNull(result, "Missing key in both maps should yield null");
    }

    /* -------------------------------------------------------------
     *  5. No early return when profiled name allowed (hasProfiledName == true)
     * ------------------------------------------------------------- */
    @Test
    void getValue_returnsValueWhenProfiledNameAllowed() {
        // Presence of a '%' key forces hasProfiledName to true
        Map<String, String> defaults = new HashMap<>();
        defaults.put("%profiled.prop", "profiledValue");
        defaults.put("regular", "regularValue");
        configSource = new DefaultValuesConfigSource(defaults);
        String result = configSource.getValue("%profiled.prop");
        assertEquals("profiledValue", result, "When hasProfiledName is true, a key starting with '%' must be looked up");
    }

    /* -------------------------------------------------------------
     *  6. Lookup with empty property name – two sub‑cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyKeyProvider")
    void getValue_emptyPropertyName(String description, Map<String, String> defaults, boolean putInProperties, boolean putInWildcards, String expected) throws Exception {
        // Build the config source with the supplied defaults (may be empty)
        configSource = new DefaultValuesConfigSource(defaults);
        // Directly manipulate the internal maps to create the exact scenario
        if (putInProperties) {
            setField(configSource, "properties", Collections.singletonMap("", "emptyKeyValue"));
        }
        if (putInWildcards) {
            // The wildcard map uses PropertyName as the key; we can reuse the constructor's handling
            // by inserting an entry with a wildcard that matches the empty string.
            // For simplicity we set the map via reflection.
            Class<?> propertyNameClass = Class.forName("io.smallrye.config.PropertyName");
            Object emptyPropName = propertyNameClass.getDeclaredConstructor(String.class).newInstance("");
            Map<?, String> wildcards = Collections.singletonMap(emptyPropName, "wildcardEmpty");
            setField(configSource, "wildcards", wildcards);
        }
        String result = configSource.getValue("");
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  7. Null property name throws NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void getValue_nullPropertyName_throwsNPE() {
        configSource = new DefaultValuesConfigSource(Collections.emptyMap());
        assertThrows(NullPointerException.class, () -> configSource.getValue(null), "Calling getValue(null) must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  8. Null properties map throws NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void getValue_nullPropertiesMap_throwsNPE() throws Exception {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("some.key", "value");
        configSource = new DefaultValuesConfigSource(defaults);
        // Force the internal properties field to null
        setField(configSource, "properties", null);
        assertThrows(NullPointerException.class, () -> configSource.getValue("some.key"), "If the internal properties map is null, a NullPointerException must be thrown");
    }

    /* -------------------------------------------------------------
     *  9. Null wildcards map throws NullPointerException when fallback is required
     * ------------------------------------------------------------- */
    @Test
    void getValue_nullWildcardsMap_throwsNPE() throws Exception {
        // No entry for the requested key in the properties map, so lookup will fall back to wildcards
        Map<String, String> defaults = new HashMap<>();
        defaults.put("present.key", "present");
        configSource = new DefaultValuesConfigSource(defaults);
        // Ensure the properties map does NOT contain the key we will request
        setField(configSource, "properties", Collections.emptyMap());
        // Nullify the wildcards map
        setField(configSource, "wildcards", null);
        assertThrows(NullPointerException.class, () -> configSource.getValue("missing.key"), "When wildcards is null and a fallback lookup occurs, a NullPointerException must be thrown");
    }

    /* -------------------------------------------------------------
     * 10. Both maps null throws NullPointerException (properties accessed first)
     * ------------------------------------------------------------- */
    @Test
    void getValue_bothMapsNull_throwsNPE() throws Exception {
        configSource = new DefaultValuesConfigSource(Collections.emptyMap());
        // Nullify both internal maps
        setField(configSource, "properties", null);
        setField(configSource, "wildcards", null);
        assertThrows(NullPointerException.class, () -> configSource.getValue("any.key"), "If both internal maps are null, the first dereference (properties.get) must throw NPE");
    }
}