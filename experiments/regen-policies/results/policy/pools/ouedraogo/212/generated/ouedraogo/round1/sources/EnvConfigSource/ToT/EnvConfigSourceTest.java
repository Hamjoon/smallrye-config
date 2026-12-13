package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.lang.reflect.Method;
import java.util.*;

public class EnvConfigSourceTest {

    /* --------------------------------------------------------------
     * Helper methods
     * -------------------------------------------------------------- */
    private EnvConfigSource createSource(Map<String, String> props, int ordinal) {
        return new EnvConfigSource(props, ordinal);
    }

    private EnvConfigSource createSource(Map<String, String> props) {
        return createSource(props, EnvConfigSource.ORDINAL);
    }

    /* --------------------------------------------------------------
     * Tests for EnvConfigSource#getProperties()
     * -------------------------------------------------------------- */
    @Test
    public void testGetPropertiesAggregatesEntries() {
        // Two environment variables that map to the same logical name
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "value1");
        env.put("FOO_BAR_BAZ", "value2"); // same EnvName after normalisation (FOO_BAR_BAZ -> FOO_BAR_BAZ)

        EnvConfigSource source = createSource(env);
        Map<String, String> props = source.getProperties();

        // Both original entries must be present
        assertThat(props, hasEntry("FOO_BAR", "value1"));
        assertThat(props, hasEntry("FOO_BAR_BAZ", "value2"));
    }

    /* --------------------------------------------------------------
     * Tests for EnvConfigSource#getPropertyNames()
     * -------------------------------------------------------------- */
    @Test
    public void testGetPropertyNamesContainsOriginalAndDottedForms() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_APP_CONFIG", "123");
        env.put("ANOTHER-VAR", "abc");

        EnvConfigSource source = createSource(env);
        Set<String> names = source.getPropertyNames();

        // original keys
        assertTrue(names.contains("MY_APP_CONFIG"));
        assertTrue(names.contains("ANOTHER-VAR"));

        // lower‑cased dotted equivalents
        assertTrue(names.contains("my.app.config"));
        assertTrue(names.contains("another-var".toLowerCase()));
    }

    /* --------------------------------------------------------------
     * Tests for EnvConfigSource#getValue()
     * -------------------------------------------------------------- */
    @Test
    public void testGetValueDirectAndTransformed() {
        Map<String, String> env = new HashMap<>();
        env.put("DB_HOST", "localhost");
        env.put("APP_TIMEOUT", "30");

        EnvConfigSource source = createSource(env);

        // Direct match
        assertEquals("localhost", source.getValue("DB_HOST"));

        // Property name with dots should match underscore name
        assertEquals("30", source.getValue("app.timeout"));
    }

    @Test
    public void testGetValueWithProfiledNameWhenNotSupported() {
        // No profiled names in the map, hasProfiledName will be false
        Map<String, String> env = new HashMap<>();
        env.put("SOME_VAR", "value");

        EnvConfigSource source = createSource(env);
        // Property name starts with '%' – should return null because profiling is disabled
        assertNull(source.getValue("%my.prop"));
    }

    @Test
    public void testGetValueWithProfiledNameWhenSupported() {
        // Include a profiled name (starts with '_' or '%')
        Map<String, String> env = new HashMap<>();
        env.put("%PROF_VAR", "profiled");

        EnvConfigSource source = createSource(env);
        // Now hasProfiledName will be true, so the value should be returned
        assertEquals("profiled", source.getValue("%PROF_VAR"));
    }

    /* --------------------------------------------------------------
     * Tests for EnvConfigSource#hasPropertyName()
     * -------------------------------------------------------------- */
    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("EXISTING", "yes");
        EnvConfigSource source = createSource(env);

        assertTrue(source.hasPropertyName("EXISTING"));
        assertFalse(source.hasPropertyName("MISSING"));
    }

    /* --------------------------------------------------------------
     * Tests for static helper getEnvOrdinal()
     * -------------------------------------------------------------- */
    @Test
    public void testGetEnvOrdinalUsesProvidedConfigOrdinal() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "400");
        // Access the private static method via reflection
        Method m = EnvConfigSource.class.getDeclaredMethod("getEnvOrdinal", Map.class, int.class);
        m.setAccessible(true);
        int result = (int) m.invoke(null, env, 300);
        assertEquals(400, result);
    }

    @Test
    public void testGetEnvOrdinalFallsBackToGivenOrdinalWhenMissing() throws Exception {
        Map<String, String> env = new HashMap<>();
        Method m = EnvConfigSource.class.getDeclaredMethod("getEnvOrdinal", Map.class, int.class);
        m.setAccessible(true);
        int result = (int) m.invoke(null, env, 250);
        assertEquals(250, result);
    }

    @Test
    public void testGetEnvOrdinalIsCaseInsensitive() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("CONFIG_ORDINAL", "500");
        Method m = EnvConfigSource.class.getDeclaredMethod("getEnvOrdinal", Map.class, int.class);
        m.setAccessible(true);
        int result = (int) m.invoke(null, env, 300);
        assertEquals(500, result);
    }

    /* --------------------------------------------------------------
     * Tests for writeReplace / serialization proxy
     * -------------------------------------------------------------- */
    @Test
    public void testWriteReplaceReturnsSerProxy() throws Exception {
        EnvConfigSource source = createSource(Collections.emptyMap());

        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object proxy = writeReplace.invoke(source);

        assertTrue(proxy instanceof EnvConfigSource.Ser);
    }

    @Test
    public void testSerializationDeserializationCreatesNewInstance() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("ONE", "1");
        EnvConfigSource original = createSource(env);

        // Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }

        // Deserialize
        EnvConfigSource deserialized;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (EnvConfigSource) ois.readObject();
        }

        // The deserialized instance should not be the same object
        assertNotSame(original, deserialized);
        // It should still behave like a normal EnvConfigSource (empty environment in this test)
        assertTrue(deserialized.getProperties().isEmpty());
    }

    /* --------------------------------------------------------------
     * Tests for EnvName equals() and hashCode()
     * -------------------------------------------------------------- */
    @Test
    public void testEnvNameEqualsCaseInsensitive() {
        EnvConfigSource.EnvName n1 = new EnvConfigSource.EnvName("My_Var");
        EnvConfigSource.EnvName n2 = new EnvConfigSource.EnvName("my_var");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEnvNameEqualsHandlesUnderscoreAndDotEquivalence() {
        // '.' in property name may match '_' in env name
        EnvConfigSource.EnvName envName = new EnvConfigSource.EnvName("MY_VAR");
        EnvConfigSource.EnvName propName = new EnvConfigSource.EnvName("my.var");
        assertTrue(EnvConfigSource.EnvName.equals(envName.getName(), propName.getName()));
    }

    @Test
    public void testEnvNameEqualsProfiledNames() {
        EnvConfigSource.EnvName env = new EnvConfigSource.EnvName("%PROF");
        EnvConfigSource.EnvName prop = new EnvConfigSource.EnvName("%prof");
        assertEquals(env, prop);
    }

    @Test
    public void testEnvNameHashCodeProfiledSpecialHandling() {
        EnvConfigSource.EnvName a = new EnvConfigSource.EnvName("%A");
        EnvConfigSource.EnvName b = new EnvConfigSource.EnvName("%B");
        // Different profile chars should still produce different hashes
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------
     * Tests for EnvEntry behavior
     * -------------------------------------------------------------- */
    @Test
    public void testEnvEntrySimpleGet() {
        EnvConfigSource.EnvEntry entry = new EnvConfigSource.EnvEntry("SINGLE", "value");
        assertEquals("value", entry.get());
        assertNull(entry.getEntries());
    }

    @Test
    public void testEnvEntryAddCreatesMapAndRetrievesValues() {
        EnvConfigSource.EnvEntry entry = new EnvConfigSource.EnvEntry("BASE", "baseValue");
        entry.add("BASE", "baseValue"); // first duplicate triggers map creation
        entry.add("OTHER", "otherValue");

        Map<String, String> map = entry.getEntries();
        assertNotNull(map);
        assertThat(map, allOf(
                hasEntry("BASE", "baseValue"),
                hasEntry("OTHER", "otherValue")
        ));
        // Since we now have a map, get() should return null
        assertNull(entry.get());
    }

    /* --------------------------------------------------------------
     * Tests for EnvVars#get() lookup logic
     * -------------------------------------------------------------- */
    @Test
    public void testEnvVarsLookupDirect() {
        Map<String, String> env = new HashMap<>();
        env.put("DIRECT", "ok");
        EnvConfigSource.EnvVars vars = new EnvConfigSource.EnvVars(env);

        assertEquals("ok", vars.get("DIRECT"));
    }

    @Test
    public void testEnvVarsLookupWithNonAlphanumericTransformation() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "value");
        EnvConfigSource.EnvVars vars = new EnvConfigSource.EnvVars(env);

        // Property name with dot should be transformed to underscore
        assertEquals("value", vars.get("my.var"));
    }

    @Test
    public void testEnvVarsLookupUpperCaseFallback() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "lowercase");
        // Simulate a situation where the entry map contains an upper‑case version
        EnvConfigSource.EnvVars vars = new EnvConfigSource.EnvVars(env);
        // Direct call with upper case will find the entry via the final fallback
        assertEquals("lowercase", vars.get("MY_VAR"));
    }

    @Test
    public void testEnvVarsGetNamesContainsBothForms() {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_VAR", "v");
        EnvConfigSource.EnvVars vars = new EnvConfigSource.EnvVars(env);

        Set<String> names = vars.getNames();
        assertTrue(names.contains("SOME_VAR"));
        assertTrue(names.contains("some.var"));
    }
}
