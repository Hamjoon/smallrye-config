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
import static org.hamcrest.Matchers.*;

public class EnvConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    /** Invoke a package‑private method via reflection. */
    private static Object invoke(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    /* ----------------------------------------------------------------------
     * 1.  Public constructor – ordinal handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorUsesOrdinalFromProperties() {
        Map<String, String> props = new HashMap<>();
        props.put("config_ordinal", "500");          // lower‑case key
        EnvConfigSource source = new EnvConfigSource(props, 100);
        // AbstractConfigSource exposes getOrdinal()
        assertEquals(500, source.getOrdinal());
    }

    @Test
    public void testConstructorUsesUpperCaseOrdinalWhenLowerCaseMissing() {
        Map<String, String> props = new HashMap<>();
        props.put("CONFIG_ORDINAL", "600");          // upper‑case key
        EnvConfigSource source = new EnvConfigSource(props, 100);
        assertEquals(600, source.getOrdinal());
    }

    @Test
    public void testConstructorFallsBackToProvidedOrdinal() {
        Map<String, String> props = new HashMap<>();
        EnvConfigSource source = new EnvConfigSource(props, 300);
        assertEquals(300, source.getOrdinal());
    }

    /* ----------------------------------------------------------------------
     * 2.  getProperties()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesSingleEntry() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_VAR", "value1");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        Map<String, String> props = source.getProperties();

        assertEquals(1, props.size());
        assertEquals("value1", props.get("MY_VAR"));
    }

    @Test
    public void testGetPropertiesMultipleEntriesWithSameBaseName() {
        // Two environment variables that resolve to the same EnvName (dot vs underscore)
        Map<String, String> map = new HashMap<>();
        map.put("FOO_BAR", "underscore");
        map.put("FOO.BAR", "dot");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        Map<String, String> props = source.getProperties();

        // Both original keys must be present
        assertEquals(2, props.size());
        assertEquals("underscore", props.get("FOO_BAR"));
        assertEquals("dot", props.get("FOO.BAR"));
    }

    /* ----------------------------------------------------------------------
     * 3.  getPropertyNames()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertyNamesIncludesDottedVariants() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_VAR", "v");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        Set<String> names = source.getPropertyNames();

        // original name
        assertThat(names, hasItem("MY_VAR"));
        // lower‑case dotted variant added by EnvVars constructor
        assertThat(names, hasItem("my.var"));
    }

    /* ----------------------------------------------------------------------
     * 4.  getValue(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueDirectMatch() {
        Map<String, String> map = new HashMap<>();
        map.put("SOME_VAR", "direct");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        assertEquals("direct", source.getValue("SOME_VAR"));
    }

    @Test
    public void testGetValueMatchesWithUnderscoreConversion() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_VAR", "converted");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        // property name uses a dash, which should be treated the same as underscore
        assertEquals("converted", source.getValue("my-var"));
    }

    @Test
    public void testGetValueMatchesAfterNonAlphanumericReplacement() {
        Map<String, String> map = new HashMap<>();
        map.put("COMPLEX_NAME", "complex");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        // property name contains a dot, which will be replaced by '_' internally
        assertEquals("complex", source.getValue("complex.name"));
    }

    @Test
    public void testGetValueReturnsNullWhenMissing() {
        Map<String, String> map = new HashMap<>();
        map.put("EXISTING", "yes");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        assertNull(source.getValue("NON_EXISTENT"));
    }

    /* ----------------------------------------------------------------------
     * 5.  EnvName equals / hashCode edge cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvNameEqualsCaseInsensitiveAndSpecialChars() {
        EnvName name1 = new EnvName("TEST_VAR");
        EnvName name2 = new EnvName("test-var");
        EnvName name3 = new EnvName("TeSt.VaR");

        assertTrue(name1.equals(name2));
        assertTrue(name2.equals(name3));
        assertEquals(name1.hashCode(), name2.hashCode());
        assertEquals(name2.hashCode(), name3.hashCode());
    }

    @Test
    public void testEnvNameEqualsProfileWildcard() {
        // Profile wildcard handling: trailing '_' or '%' should match
        EnvName name1 = new EnvName("myprofile_");
        EnvName name2 = new EnvName("myprofile%");
        assertTrue(name1.equals(name2));
    }

    /* ----------------------------------------------------------------------
     * 6.  EnvEntry add() – multiple values handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvEntryAddCreatesEntriesMap() {
        // Direct construction is allowed because the test class is in the same package
        EnvEntry entry = new EnvEntry("BASE", "val1");
        // initially envEntries is null, get() should return the single value
        assertEquals("val1", entry.get());

        // add a second entry; this should initialise envEntries and keep the original
        entry.add("BASE_2", "val2");
        assertNull(entry.get()); // because now we have a map

        Map<String, String> entries = entry.getEntries();
        assertEquals(2, entries.size());
        assertEquals("val1", entries.get("BASE"));
        assertEquals("val2", entries.get("BASE_2"));
    }

    /* ----------------------------------------------------------------------
     * 7.  Serialization proxy (writeReplace / readResolve)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteReplaceReturnsSerProxy() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("A", "1");
        EnvConfigSource source = new EnvConfigSource(map, 300);

        Object proxy = invoke(source, "writeReplace");
        assertTrue(proxy instanceof Ser);
    }

    @Test
    public void testSerReadResolveCreatesNewEnvConfigSource() throws Exception {
        // Obtain the proxy via writeReplace
        Map<String, String> map = new HashMap<>();
        map.put("X", "y");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        Ser proxy = (Ser) invoke(source, "writeReplace");

        // Call readResolve via reflection
        Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(proxy);
        assertTrue(resolved instanceof EnvConfigSource);
        EnvConfigSource newSource = (EnvConfigSource) resolved;

        // The new instance should contain the system environment (not the custom map),
        // but at minimum it must have the correct name and ordinal fallback.
        assertEquals(EnvConfigSource.NAME, newSource.getName());
        assertEquals(EnvConfigSource.ORDINAL, newSource.getOrdinal());
    }

    /* ----------------------------------------------------------------------
     * 8.  hasPropertyName (package‑private) – basic verification via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testHasPropertyNameDetectsExistingEnvName() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("EXISTING", "value");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        boolean present = (boolean) invoke(source, "hasPropertyName", String.class, "EXISTING");
        assertTrue(present);
        boolean absent = (boolean) invoke(source, "hasPropertyName", String.class, "MISSING");
        assertFalse(absent);
    }
}
