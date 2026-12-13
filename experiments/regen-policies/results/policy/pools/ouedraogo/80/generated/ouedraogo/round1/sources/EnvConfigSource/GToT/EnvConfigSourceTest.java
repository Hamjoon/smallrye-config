package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;
import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnvConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    /** Creates an {@link EnvConfigSource} from the supplied map using the default ordinal. */
    private EnvConfigSource createSource(Map<String, String> map) {
        return new EnvConfigSource(map, EnvConfigSource.ORDINAL);
    }

    /** Returns the private {@code hasPropertyName} method via reflection. */
    private boolean hasPropertyName(EnvConfigSource source, String name) throws Exception {
        java.lang.reflect.Method m = EnvConfigSource.class.getDeclaredMethod("hasPropertyName", String.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(source, name);
    }

    /** Returns the private {@code writeReplace} method via reflection. */
    private Object writeReplace(EnvConfigSource source) throws Exception {
        java.lang.reflect.Method m = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        m.setAccessible(true);
        return m.invoke(source);
    }

    /* ----------------------------------------------------------------------
     * Public API tests – basic functionality
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueSimple() {
        Map<String, String> env = new HashMap<>();
        env.put("SIMPLE_KEY", "simpleValue");
        EnvConfigSource source = createSource(env);

        assertEquals("simpleValue", source.getValue("SIMPLE_KEY"));
        assertEquals("simpleValue", source.getValue("simple_key")); // case‑insensitive
    }

    @Test
    public void testGetPropertiesReturnsAll() {
        Map<String, String> env = new HashMap<>();
        env.put("ONE", "1");
        env.put("TWO", "2");
        EnvConfigSource source = createSource(env);

        Map<String, String> props = source.getProperties();
        assertThat(props, allOf(
                hasEntry("ONE", "1"),
                hasEntry("TWO", "2")
        ));
        assertEquals(2, props.size());
    }

    @Test
    public void testGetPropertyNames() {
        Map<String, String> env = new HashMap<>();
        env.put("NAME_ONE", "v1");
        env.put("NAME_TWO", "v2");
        EnvConfigSource source = createSource(env);

        Set<String> names = source.getPropertyNames();
        // each original name + lower‑cased dotted version should be present
        assertTrue(names.contains("NAME_ONE"));
        assertTrue(names.contains("name.one"));
        assertTrue(names.contains("NAME_TWO"));
        assertTrue(names.contains("name.two"));
        assertEquals(4, names.size());
    }

    @Test
    public void testGetValueWithNonAlphanumericMapping() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR_BAZ", "mapped");
        EnvConfigSource source = createSource(env);

        // property name with dots should map to underscores
        assertEquals("mapped", source.getValue("foo.bar.baz"));
        // mixed case also works
        assertEquals("mapped", source.getValue("Foo.Bar.Baz"));
    }

    @Test
    public void testGetValueUnknownReturnsNull() {
        EnvConfigSource source = createSource(Collections.emptyMap());
        assertNull(source.getValue("non.existent"));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case & internal‑logic tests (via reflection)
     * ---------------------------------------------------------------------- */

    @Test
    public void testHasPropertyNameReflective() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("SPECIAL_PROP", "value");
        EnvConfigSource source = createSource(env);

        assertTrue(hasPropertyName(source, "SPECIAL_PROP"));
        assertTrue(hasPropertyName(source, "special.prop")); // matches after conversion
        assertFalse(hasPropertyName(source, "missing"));
    }

    @Test
    public void testDuplicateEnvNamesAreAggregated() {
        // Two different env vars that map to the same logical property
        Map<String, String> env = new HashMap<>();
        env.put("DUPLICATE", "first");
        env.put("duplicate", "second"); // same after case‑insensitive match
        EnvConfigSource source = createSource(env);

        // The EnvEntry will contain both entries; getValue should return the first one (the one stored as value)
        assertEquals("first", source.getValue("duplicate"));
        // The aggregated map should also contain the second entry, accessible via the original key
        EnvVars vars = new EnvVars(env);
        EnvEntry entry = vars.getEnv().get(new EnvName("duplicate"));
        assertNotNull(entry);
        assertEquals("first", entry.get()); // primary value
        assertNotNull(entry.getEntries());
        assertEquals("second", entry.getEntries().get("duplicate"));
    }

    @Test
    public void testEnvNameEqualsAndHashCode() {
        EnvName n1 = new EnvName("my.prop");
        EnvName n2 = new EnvName("MY_PROP"); // underscores vs dot, should match per rules
        EnvName n3 = new EnvName("different");

        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
        assertFalse(n1.equals(n3));
    }

    @Test
    public void testEnvNameEqualsWithProfilePlaceholder() {
        // Property ending with % or _ should be treated as a profile placeholder
        EnvName name = new EnvName("%profile");
        EnvName candidate = new EnvName("%profile");
        EnvName nonMatch = new EnvName("%other");

        assertTrue(name.equals(candidate));
        assertFalse(name.equals(nonMatch));
    }

    @Test
    public void testSerializationWriteReplace() throws Exception {
        EnvConfigSource source = createSource(Collections.singletonMap("A", "1"));
        Object replace = writeReplace(source);
        assertTrue(replace instanceof Ser);

        // Simulate deserialization: Ser.readResolve() should give a new EnvConfigSource
        java.lang.reflect.Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object deserialized = readResolve.invoke(replace);
        assertTrue(deserialized instanceof EnvConfigSource);
        EnvConfigSource newSource = (EnvConfigSource) deserialized;
        assertEquals("1", newSource.getValue("A"));
    }

    /* ----------------------------------------------------------------------
     * Ordinal handling tests (indirectly via AbstractConfigSource#getOrdinal)
     * ---------------------------------------------------------------------- */

    @Test
    public void testOrdinalFromConfigProperty() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "500"); // lower‑case key
        EnvConfigSource source = createSource(env);

        // AbstractConfigSource exposes getOrdinal()
        java.lang.reflect.Method getOrdinal = AbstractConfigSource.class.getDeclaredMethod("getOrdinal");
        getOrdinal.setAccessible(true);
        int ordinal = (Integer) getOrdinal.invoke(source);
        assertEquals(500, ordinal);
    }

    @Test
    public void testOrdinalUpperCaseKeyOverridesDefault() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("CONFIG_ORDINAL", "700"); // upper‑case key
        EnvConfigSource source = createSource(env);

        java.lang.reflect.Method getOrdinal = AbstractConfigSource.class.getDeclaredMethod("getOrdinal");
        getOrdinal.setAccessible(true);
        int ordinal = (Integer) getOrdinal.invoke(source);
        assertEquals(700, ordinal);
    }

    @Test
    public void testOrdinalFallsBackToProvidedWhenNoKey() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_VAR", "x");
        EnvConfigSource source = new EnvConfigSource(env, 999);

        java.lang.reflect.Method getOrdinal = AbstractConfigSource.class.getDeclaredMethod("getOrdinal");
        getOrdinal.setAccessible(true);
        int ordinal = (Integer) getOrdinal.invoke(source);
        assertEquals(999, ordinal);
    }
}
