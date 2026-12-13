package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

public class EnvConfigSourceTest {

    /* -------------------------------------------------
       1. Basic functionality tests
       ------------------------------------------------- */

    @Test
    public void basicGetPropertiesReturnsAllEntries() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO", "fooValue");
        env.put("BAR_BAZ", "barBazValue");

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Map<String, String> props = source.getProperties();

        assertEquals(2, props.size());
        assertEquals("fooValue", props.get("FOO"));
        assertEquals("barBazValue", props.get("BAR_BAZ"));
    }

    @Test
    public void basicGetPropertyNamesContainsOriginalAndDottedNames() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "value");
        env.put("MY.CONFIG", "value2");

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Set<String> names = source.getPropertyNames();

        // original keys
        assertTrue(names.contains("FOO_BAR"));
        assertTrue(names.contains("MY.CONFIG"));
        // lower‑case dotted equivalents added by EnvVars constructor
        assertTrue(names.contains("foo.bar"));
        assertTrue(names.contains("my.config"));
    }

    @Test
    public void basicGetValueReturnsCorrectValue() {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_KEY", "someValue");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        assertEquals("someValue", source.getValue("SOME_KEY"));
        assertNull(source.getValue("UNKNOWN_KEY"));
    }

    /* -------------------------------------------------
       2. Edge‑case / exception tests
       ------------------------------------------------- */

    @Test
    public void duplicateLogicalNamesAreAggregatedAndBothValuesAreRetrievable() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "first");
        env.put("FOO-BAR", "second"); // same logical name as FOO_BAR

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Direct look‑ups
        assertEquals("first", source.getValue("FOO_BAR"));
        assertEquals("second", source.getValue("FOO-BAR"));

        // Normalised lookup (lower‑case with dash) should hit the second entry
        assertEquals("second", source.getValue("foo-bar"));
    }

    @Test
    public void nonAlphanumericCharactersAreHandledViaUnderscoreReplacement() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_PROP", "underscore");
        env.put("MY-PROP", "dash"); // same logical name, forces an entries map

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Lookup using dash form – resolved through the entries map
        assertEquals("dash", source.getValue("my-prop"));
        // Lookup using underscore form – resolved directly
        assertEquals("underscore", source.getValue("my_prop"));
    }

    @Test
    public void upperCaseFallbackIsUsedWhenTransformedKeyIsNotFoundInOriginalCase() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_PROP", "value");

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Request using lower‑case dash form – after replacement it matches the stored key in upper case
        assertEquals("value", source.getValue("my-prop"));
    }

    @Test(expected = AssertionError.class)
    public void getValueWithNullThrowsAssertionError() {
        Map<String, String> env = new HashMap<>();
        env.put("ANY", "value");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        source.getValue(null); // EnvName constructor asserts non‑null
    }

    @Test
    public void ordinalIsOverriddenByConfigOrdinalKey() {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "999"); // should override the constructor ordinal

        EnvConfigSource source = new EnvConfigSource(env, 100); // 100 would be the default

        // AbstractConfigSource (the parent) provides getOrdinal()
        assertEquals(999, source.getOrdinal());
    }

    @Test
    public void hasPropertyNameDetectsLogicalPresence() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_KEY", "value");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // hasPropertyName is package‑private – invoke via reflection
        java.lang.reflect.Method m = EnvConfigSource.class.getDeclaredMethod("hasPropertyName", String.class);
        m.setAccessible(true);
        boolean present = (Boolean) m.invoke(source, "SOME_KEY");
        boolean absent = (Boolean) m.invoke(source, "UNKNOWN");

        assertTrue(present);
        assertFalse(absent);
    }

    /* -------------------------------------------------
       3. Serialization round‑trip sanity check (Ser)
       ------------------------------------------------- */

    @Test
    public void serializationViaWriteReplaceCreatesNewInstance() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("A", "1");
        EnvConfigSource original = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Trigger writeReplace()
        java.lang.reflect.Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object ser = writeReplace.invoke(original);
        assertTrue(ser instanceof EnvConfigSource.Ser);

        // Resolve the serialization proxy
        java.lang.reflect.Method readResolve = EnvConfigSource.Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        EnvConfigSource deserialized = (EnvConfigSource) readResolve.invoke(ser);

        // The deserialized instance should behave like a fresh instance (empty env)
        assertTrue(deserialized.getProperties().isEmpty());
        assertTrue(deserialized.getPropertyNames().isEmpty());
    }
}
