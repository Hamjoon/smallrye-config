package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;
import org.junit.Test;

import java.io.ObjectStreamException;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class EnvConfigSourceTest {

    /* -------------------------------------------------------
     *  Tests for EnvName – equals() and hashCode()
     * ------------------------------------------------------- */

    @Test
    public void testEnvNameEqualsSimpleCaseInsensitive() {
        EnvName n1 = new EnvName("FOO_BAR");
        EnvName n2 = new EnvName("foo.bar");
        assertTrue("FOO_BAR should equal foo.bar (underscore ↔ dot, case‑insensitive)", n1.equals(n2));
        assertTrue("Symmetry", n2.equals(n1));
    }

    @Test
    public void testEnvNameEqualsDashAndUnderscore() {
        EnvName n1 = new EnvName("FOO-BAR");
        EnvName n2 = new EnvName("foo_bar");
        assertTrue("FOO-BAR should equal foo_bar (dash ↔ underscore)", n1.equals(n2));
    }

    @Test
    public void testEnvNameEqualsProfiledNames() {
        // Leading '%' or '_' that is followed by an alphanumeric character is treated as a profile marker
        EnvName n1 = new EnvName("%dev.foo");
        EnvName n2 = new EnvName("%dev_foo");
        assertTrue("Profiled names should match", n1.equals(n2));

        EnvName n3 = new EnvName("_dev.foo");
        EnvName n4 = new EnvName("_dev_foo");
        assertTrue("Profiled names with '_' should match", n3.equals(n4));
    }

    @Test
    public void testEnvNameHashCodeTrailingDoubleUnderscore() {
        EnvName nameSingle = new EnvName("NAME_");
        EnvName nameDouble = new EnvName("NAME__");
        assertEquals("Hash codes must be equal when the name ends with a double underscore",
                nameSingle.hashCode(), nameDouble.hashCode());
    }

    @Test
    public void testEnvNameHashCodeSpecialFirstChar() {
        // The first character '_' or '%' followed by a letter/digit contributes a fixed value (31)
        EnvName nameWithPercent = new EnvName("%A");
        EnvName namePlain = new EnvName("A");
        assertNotEquals("Hash codes must differ – the special handling changes the hash", nameWithPercent.hashCode(), namePlain.hashCode());
    }

    /* -------------------------------------------------------
     *  Tests for EnvEntry – single and multiple values
     * ------------------------------------------------------- */

    @Test
    public void testEnvEntrySingleValue() {
        EnvEntry entry = new EnvEntry("SINGLE", "value");
        assertEquals("value", entry.get());               // no extra entries → get() returns the value
        assertNull(entry.getEntries());                    // entries map is null for a single value
    }

    @Test
    public void testEnvEntryMultipleValues() {
        EnvEntry entry = new EnvEntry("BASE", "baseVal");
        entry.add("BASE", "baseVal"); // first add creates the map and puts the original entry
        entry.add("BASE_ALT", "altVal");

        assertNull("When multiple entries exist, get() must return null", entry.get());
        assertNotNull("Entries map must be created", entry.getEntries());
        assertEquals("baseVal", entry.getEntries().get("BASE"));
        assertEquals("altVal", entry.getEntries().get("BASE_ALT"));
        assertEquals(2, entry.getEntries().size());
    }

    /* -------------------------------------------------------
     *  Tests for EnvVars – construction, name handling and lookup
     * ------------------------------------------------------- */

    @Test
    public void testEnvVarsConstructionAndNames() {
        Map<String, String> props = new HashMap<>();
        props.put("MY_VAR", "val1");
        props.put("my.var", "val2");
        EnvVars envVars = new EnvVars(props);

        Set<String> names = envVars.getNames();
        assertTrue(names.contains("MY_VAR"));
        assertTrue(names.contains("my.var"));
        // The constructor also adds the lower‑cased dotted version of the key.
        // We cannot rely on the exact transformation (depends on utility method), but we can be sure
        // that the original key is present.
        assertEquals(2, names.size());

        // Direct look‑up using the original keys
        assertEquals("val1", envVars.get("MY_VAR"));
        assertEquals("val2", envVars.get("my.var"));
    }

    @Test
    public void testEnvVarsMergingEquivalentNames() {
        // "FOO_BAR" and "FOO.BAR" are considered equivalent by EnvName.equals()
        Map<String, String> props = new HashMap<>();
        props.put("FOO_BAR", "first");
        props.put("FOO.BAR", "second");
        EnvVars envVars = new EnvVars(props);

        // There must be only one EnvEntry for the merged name
        assertEquals(1, envVars.getEnv().size());

        // Look‑up by either original name returns the appropriate value
        assertEquals("first", envVars.get("FOO_BAR"));
        assertEquals("second", envVars.get("FOO.BAR"));
    }

    @Test
    public void testEnvVarsLookupWithNonAlphanumericConversion() {
        // When an EnvEntry has multiple values, EnvVars.get() also tries several fall‑backs:
        //   1) exact name
        //   2) transformed name where non‑alphanumerics become '_' (replaceNonAlphanumericByUnderscores)
        //   3) upper‑casing of the transformed name
        Map<String, String> props = new HashMap<>();
        props.put("FOO.BAR", "dotValue");
        props.put("FOO_BAR", "underscoreValue");
        EnvVars envVars = new EnvVars(props);

        // Direct name works
        assertEquals("dotValue", envVars.get("FOO.BAR"));

        // Query with the other representation should resolve via the conversion logic
        assertEquals("underscoreValue", envVars.get("FOO.BAR")); // already tested
        // Now request using a name that is not present but would match after conversion
        assertEquals("underscoreValue", envVars.get("FOO_BAR")); // exact match
        // Upper‑casing fallback (the entry map stores the original case, but the code also checks upper case)
        assertEquals("underscoreValue", envVars.get("foo_bar"));
    }

    /* -------------------------------------------------------
     *  Tests for EnvConfigSource – public behaviour
     * ------------------------------------------------------- */

    @Test
    public void testEnvConfigSourceGetValueNormal() {
        Map<String, String> props = new HashMap<>();
        props.put("TEST_PROP", "testValue");
        EnvConfigSource source = new EnvConfigSource(props, EnvConfigSource.ORDINAL);

        assertEquals("testValue", source.getValue("TEST_PROP"));
    }

    @Test
    public void testEnvConfigSourceGetValueProfiledNameIgnoredWhenNoProfile() {
        // Empty environment → hasProfiledName will be false
        EnvConfigSource source = new EnvConfigSource(new HashMap<>(), EnvConfigSource.ORDINAL);
        assertNull("When there is no profiled name, a leading '%' must result in null", source.getValue("%SOME"));
    }

    @Test
    public void testEnvConfigSourceGetPropertiesAndNames() {
        Map<String, String> props = new HashMap<>();
        props.put("ONE", "1");
        props.put("TWO", "2");
        EnvConfigSource source = new EnvConfigSource(props, EnvConfigSource.ORDINAL);

        Map<String, String> allProps = source.getProperties();
        assertEquals(2, allProps.size());
        assertEquals("1", allProps.get("ONE"));
        assertEquals("2", allProps.get("TWO"));

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("ONE"));
        assertTrue(names.contains("TWO"));
    }

    @Test
    public void testEnvConfigSourceHasPropertyName() {
        Map<String, String> props = new HashMap<>();
        props.put("EXISTS", "yes");
        EnvConfigSource source = new EnvConfigSource(props, EnvConfigSource.ORDINAL);

        assertTrue(source.hasPropertyName("EXISTS"));
        assertFalse(source.hasPropertyName("MISSING"));
    }

    /* -------------------------------------------------------
     *  Tests for serialization proxy (Ser)
     * ------------------------------------------------------- */

    @Test
    public void testWriteReplaceReturnsSerInstance() {
        EnvConfigSource source = new EnvConfigSource(new HashMap<>(), EnvConfigSource.ORDINAL);
        Object proxy = source.writeReplace();
        assertTrue(proxy instanceof Ser);
    }

    @Test
    public void testSerReadResolveCreatesNewEnvConfigSource() throws Exception {
        // The readResolve method is package‑private; use reflection to invoke it.
        Ser ser = new Ser();
        Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(ser);
        assertTrue(resolved instanceof EnvConfigSource);
    }
}
