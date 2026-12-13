package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSourceTest {

    /* -------------------------------------------------
     *  Public method signatures extracted from the class
     * -------------------------------------------------
     * 1. DefaultValuesConfigSource(Map<String,String> properties)
     * 2. DefaultValuesConfigSource(Map<String,String> properties, String name, int ordinal)
     * 3. Set<String> getPropertyNames()
     * 4. String getValue(String propertyName)
     * -------------------------------------------------
     *  Package‑private helpers (also tested)
     * -------------------------------------------------
     * 5. void addDefaults(Map<String,String> properties)
     * 6. void addDefault(String name, String value)
     * -------------------------------------------------
     */

    /*** Basic constructor tests ***/
    @Test
    public void constructor_shouldPopulatePropertiesAndDetectProfiledNames() {
        Map<String, String> input = new HashMap<>();
        input.put("simple.prop", "value1");
        input.put("%profiled.prop", "value2");   // starts with '%'
        input.put("wild*card.prop", "wildValue"); // contains '*'

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // simple property must be stored in the regular map
        assertEquals("value1", source.getValue("simple.prop"));
        // profiled property must be stored, but getValue will return null for profiled names
        // because the source does not have any profiled name flag (it does – hasProfiledName == true)
        // Since the constructor detected a profiled name, hasProfiledName is true,
        // therefore getValue should return the value.
        assertEquals("value2", source.getValue("%profiled.prop"));
        // wildcard entry must be reachable via getValue as well (exact match)
        assertEquals("wildValue", source.getValue("wild*card.prop"));
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullMap_shouldThrowNPE() {
        new DefaultValuesConfigSource(null);
    }

    @Test
    public void constructor_withCustomNameAndOrdinal_shouldPreserveSuperProperties() {
        Map<String, String> input = Collections.singletonMap("a", "b");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input, "MySource", 123);

        // The super class stores name and ordinal; we cannot access them directly,
        // but we can verify that the source still works as expected.
        assertEquals("b", source.getValue("a"));
        // The name and ordinal do not affect behaviour of getValue / getPropertyNames.
        assertThat(source.getName(), is("MySource"));
        assertThat(source.getOrdinal(), is(123));
    }

    /*** getPropertyNames() ***/
    @Test
    public void getPropertyNames_shouldReturnOnlyNonWildcardKeys() {
        Map<String, String> input = new HashMap<>();
        input.put("regular", "1");
        input.put("wild*card", "2");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        Set<String> names = source.getPropertyNames();
        assertThat(names, containsInAnyOrder("regular"));
        assertFalse(names.contains("wild*card"));
    }

    /*** getValue(String) basic behaviour ***/
    @Test
    public void getValue_regularProperty_returnsValue() {
        Map<String, String> input = Collections.singletonMap("prop", "val");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);
        assertEquals("val", source.getValue("prop"));
    }

    @Test
    public void getValue_unknownProperty_returnsNull() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        assertNull(source.getValue("non.existent"));
    }

    /*** getValue edge cases ***/
    @Test
    public void getValue_profiledNameWhenNoProfiledNamesExist_returnsNull() {
        // No property name starts with '%', so hasProfiledName == false
        Map<String, String> input = Collections.singletonMap("regular", "v");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);
        assertNull(source.getValue("%some.profiled"));
    }

    @Test
    public void getValue_profiledNameWhenProfiledNamesExist_returnsValue() {
        Map<String, String> input = Collections.singletonMap("%my.prop", "profiledValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);
        assertEquals("profiledValue", source.getValue("%my.prop"));
    }

    @Test(expected = NullPointerException.class)
    public void getValue_nullArgument_throwsNPE() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.getValue(null);
    }

    @Test
    public void getValue_emptyString_returnsNullWhenNoProfiledNames() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        assertNull(source.getValue(""));
    }

    /*** Wildcard handling ***/
    @Test
    public void getValue_wildcardEntry_isReturnedViaWildcardMap() {
        Map<String, String> input = Collections.singletonMap("wild*card.key", "wildValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);
        assertEquals("wildValue", source.getValue("wild*card.key"));
    }

    /*** addDefault and addDefaults ***/
    @Test
    public void addDefault_regularProperty_putIfAbsent() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.addDefault("key", "first");
        // second call with same key should NOT overwrite
        source.addDefault("key", "second");
        assertEquals("first", source.getValue("key"));
    }

    @Test
    public void addDefault_wildcardProperty_putIfAbsent() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.addDefault("wild*card", "first");
        source.addDefault("wild*card", "second");
        assertEquals("first", source.getValue("wild*card"));
    }

    @Test
    public void addDefaults_delegatesToAddDefault_forEachEntry() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        Map<String, String> toAdd = new HashMap<>();
        toAdd.put("a", "1");
        toAdd.put("b*card", "2");
        source.addDefaults(toAdd);

        assertEquals("1", source.getValue("a"));
        assertEquals("2", source.getValue("b*card"));
    }

    /*** Edge case for addDefaults with empty map ***/
    @Test
    public void addDefaults_emptyMap_doesNotChangeState() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.addDefaults(Collections.emptyMap());
        assertTrue(source.getPropertyNames().isEmpty());
    }

    /*** Verify that hasProfiledName flag behaves correctly after addDefault ***/
    @Test
    public void addDefault_profiledNameDoesNotFlipFlag_unlessConstructorDetected() {
        // Constructor sees no profiled name, so flag is false
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.addDefault("%new.profiled", "value");
        // getValue should still return null because flag remains false
        assertNull(source.getValue("%new.profiled"));
    }
}
