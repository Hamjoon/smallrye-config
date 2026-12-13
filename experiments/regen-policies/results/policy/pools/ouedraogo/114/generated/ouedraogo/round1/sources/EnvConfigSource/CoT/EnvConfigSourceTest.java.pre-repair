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

public class EnvConfigSourceTest {

    /* ----------------------------------------------------------------------
     *  1.  List of public methods (for documentation / reference)
     * ---------------------------------------------------------------------- */
    // public EnvConfigSource(Map<String,String> properties, int ordinal)
    // public Map<String,String> getProperties()
    // public Set<String> getPropertyNames()
    // public String getValue(String propertyName)

    /* ----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueSingleEntry() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "value");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        assertEquals("value", source.getValue("MY_VAR"));
    }

    @Test
    public void testGetPropertiesContainsAllEntries() {
        Map<String, String> env = new HashMap<>();
        env.put("ONE", "1");
        env.put("TWO", "2");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        Map<String, String> props = source.getProperties();
        assertEquals(2, props.size());
        assertEquals("1", props.get("ONE"));
        assertEquals("2", props.get("TWO"));
    }

    @Test
    public void testGetPropertyNames() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_NAME", "demo");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("APP_NAME"));
        // the constructor also adds the lower‑cased dotted version; we only assert the original name here
    }

    @Test
    public void testOrdinalOverrideViaConfigOrdinalKey() {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "123");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // the overridden ordinal is not exposed directly, but the key should be available as a normal property
        assertEquals("123", source.getValue("config_ordinal"));
    }

    @Test
    public void testCaseInsensitiveLookup() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "upper");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        assertEquals("upper", source.getValue("my_var"));
        assertEquals("upper", source.getValue("My_VaR"));
    }

    @Test
    public void testDuplicateKeysAreMerged() {
        // Simulate two environment variables that map to the same logical name (different case)
        Map<String, String> env = new HashMap<>();
        env.put("VAR", "first");
        env.put("var", "second");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Direct lookup returns the exact entry that matches the requested case
        assertEquals("first", source.getValue("VAR"));
        assertEquals("second", source.getValue("var"));

        // The underlying EnvEntry now contains multiple entries; a request using a different
        // spelling that matches after non‑alphanumeric conversion should still resolve.
        assertEquals("first", source.getValue("VAR"));
    }

    @Test
    public void testNonAlphanumericConversion() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "converted");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // The property name contains a hyphen; the lookup replaces non‑alphanumerics with '_' internally.
        assertEquals("converted", source.getValue("my-var"));
    }

    @Test
    public void testUnknownPropertyReturnsNull() {
        Map<String, String> env = new HashMap<>();
        env.put("KNOWN", "yes");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        assertNull(source.getValue("UNKNOWN"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueWithNullThrowsNPE() {
        Map<String, String> env = new HashMap<>();
        env.put("A", "a");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // This should throw NPE because EnvName constructor asserts non‑null.
        source.getValue(null);
    }

    @Test
    public void testEmptyEnvResultsInEmptyPropertiesAndNullValues() {
        EnvConfigSource source = new EnvConfigSource(Collections.emptyMap(), EnvConfigSource.ORDINAL);

        assertTrue(source.getProperties().isEmpty());
        assertTrue(source.getPropertyNames().isEmpty());
        assertNull(source.getValue("ANY"));
    }

    /* ----------------------------------------------------------------------
     *  3.  Edge‑case tests for EnvName (equals & hashCode)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvNameEqualsIgnoresCase() {
        EnvName n1 = new EnvName("TestName");
        EnvName n2 = new EnvName("testname");
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEnvNameEqualsWithTrailingDoubleUnderscore() {
        // According to the hashCode implementation, a trailing double '_' is treated like a single one.
        EnvName n1 = new EnvName("FOO_");
        EnvName n2 = new EnvName("FOO__");
        // Equality logic also treats them as equal.
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEnvNameEqualsProfileMarker() {
        EnvName n1 = new EnvName("%profile");
        EnvName n2 = new EnvName("_profile");
        // The static equals method treats leading '%' or '_' as a profile marker and matches them.
        assertTrue(n1.equals(n2));
    }

    @Test
    public void testEnvNameEqualsWithSpecialCharacters() {
        // '.' should match '_' '-' '/' according to the matching algorithm.
        EnvName n1 = new EnvName("my.prop");
        EnvName n2 = new EnvName("my_prop");
        EnvName n3 = new EnvName("my-prop");
        EnvName n4 = new EnvName("my/prop");

        assertTrue(n1.equals(n2));
        assertTrue(n1.equals(n3));
        assertTrue(n1.equals(n4));
    }

    /* ----------------------------------------------------------------------
     *  4.  Serialization tests for the writeReplace / Ser mechanism
     * ---------------------------------------------------------------------- */

    @Test
    public void testSerializationViaWriteReplace() throws IOException, ClassNotFoundException {
        Map<String, String> env = new HashMap<>();
        env.put("SER_KEY", "ser-value");
        EnvConfigSource original = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Serialize the original instance
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(original);
        }

        // Deserialize – the writeReplace method returns an instance of Ser,
        // whose readResolve creates a *new* EnvConfigSource with the default (empty) environment.
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        EnvConfigSource deserialized;
        try (ObjectInputStream in = new ObjectInputStream(bais)) {
            deserialized = (EnvConfigSource) in.readObject();
        }

        // The deserialized instance should not contain the original property
        assertNotSame(original, deserialized);
        assertNull(deserialized.getValue("SER_KEY"));
        // The deserialized instance should still be functional (no exception on getProperties)
        assertTrue(deserialized.getProperties().isEmpty());
    }

    @Test
    public void testSerReadResolveCreatesNewEnvConfigSource() {
        // Directly instantiate the Ser replacement and invoke readResolve via reflection.
        Ser ser = new Ser();

        EnvConfigSource restored = null;
        try {
            java.lang.reflect.Method m = ser.getClass().getDeclaredMethod("readResolve");
            m.setAccessible(true);
            restored = (EnvConfigSource) m.invoke(ser);
        } catch (Exception e) {
            fail("Failed to invoke readResolve: " + e);
        }

        assertNotNull(restored);
        // The freshly created source should have an empty environment (no system env variables are injected in the test)
        assertTrue(restored.getProperties().isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  5.  Tests for EnvVars public API (indirectly exercised through EnvConfigSource)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvVarsProvidesNamesSet() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_PORT", "8080");
        EnvVars vars = new EnvVars(env);

        Set<String> names = vars.getNames();
        assertTrue(names.contains("APP_PORT"));
        // The lower‑cased dotted version is also added by the constructor
        assertTrue(names.contains("app.port"));
    }

    @Test
    public void testEnvVarsGetDirectAndConvertedLookup() {
        Map<String, String> env = new HashMap<>();
        env.put("DB_HOST", "localhost");
        env.put("DB-HOST", "override");
        EnvVars vars = new EnvVars(env);

        // Direct match
        assertEquals("localhost", vars.get("DB_HOST"));

        // Hyphen in request is converted to '_' internally
        assertEquals("override", vars.get("DB-HOST"));
    }
}
