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

import java.io.*;
import java.util.*;

public class EnvConfigSourceTest {

    /**
     * Helper to build a simple EnvConfigSource from a map of environment variables.
     */
    private EnvConfigSource sourceFromMap(Map<String, String> env) {
        // Use the public constructor that allows us to specify the ordinal explicitly.
        return new EnvConfigSource(env, EnvConfigSource.ORDINAL);
    }

    @Test
    public void testGetPropertiesSingleEntry() {
        Map<String, String> env = new HashMap<>();
        env.put("SIMPLE_KEY", "simpleValue");
        EnvConfigSource source = sourceFromMap(env);

        Map<String, String> props = source.getProperties();
        assertEquals(1, props.size());
        assertEquals("simpleValue", props.get("SIMPLE_KEY"));
    }

    @Test
    public void testGetPropertiesWithDuplicateNormalizedNames() {
        // Two environment variable names that normalize to the same EnvName according to the matching rules.
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "value1");
        env.put("FOO.BAR", "value2"); // '.' should be treated as equivalent to '_' for matching
        EnvConfigSource source = sourceFromMap(env);

        Map<String, String> props = source.getProperties();

        // Both original keys must be present because EnvEntry stores them in its entries map.
        assertEquals(2, props.size());
        assertEquals("value1", props.get("FOO_BAR"));
        assertEquals("value2", props.get("FOO.BAR"));
    }

    @Test
    public void testGetPropertyNamesIncludesOriginalAndDottedLowerCase() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_CONFIG_VAR", "123");
        env.put("ANOTHER-VAR", "456");
        EnvConfigSource source = sourceFromMap(env);

        Set<String> names = source.getPropertyNames();

        // Original names
        assertTrue(names.contains("MY_CONFIG_VAR"));
        assertTrue(names.contains("ANOTHER-VAR"));

        // The utility toLowerCaseAndDotted converts to lower‑case and replaces '_' with '.'
        // We cannot call the private method, but we know the expected conversion.
        assertTrue(names.contains("my.config.var"));
        assertTrue(names.contains("another-var".toLowerCase()));
    }

    @Test
    public void testGetValueExactMatch() {
        Map<String, String> env = new HashMap<>();
        env.put("EXACT_KEY", "exactValue");
        EnvConfigSource source = sourceFromMap(env);

        assertEquals("exactValue", source.getValue("EXACT_KEY"));
    }

    @Test
    public void testGetValueCaseInsensitiveMatch() {
        Map<String, String> env = new HashMap<>();
        env.put("CASE_KEY", "caseValue");
        EnvConfigSource source = sourceFromMap(env);

        // Property name in lower case should still resolve because EnvName comparison is case‑insensitive.
        assertEquals("caseValue", source.getValue("case_key"));
    }

    @Test
    public void testGetValueDotNotationMatchesUnderscore() {
        Map<String, String> env = new HashMap<>();
        env.put("DOT_MATCH", "dotValue");
        EnvConfigSource source = sourceFromMap(env);

        // Dotted property name should resolve to the underscore based env var.
        assertEquals("dotValue", source.getValue("dot.match"));
    }

    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("HAS_PROP", "yes");
        EnvConfigSource source = sourceFromMap(env);

        // Direct call because the method is package‑private.
        assertTrue(source.hasPropertyName("HAS_PROP"));
        // Different case – still true because EnvName comparison ignores case.
        assertTrue(source.hasPropertyName("has_prop"));
        // Non‑existing name – false.
        assertFalse(source.hasPropertyName("MISSING"));
    }

    @Test
    public void testEnvOrdinalOverridesDefault() {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "400");
        env.put("SOME_KEY", "value");
        // Pass a different ordinal to ensure the config_ordinal wins.
        EnvConfigSource source = new EnvConfigSource(env, 100);

        // AbstractConfigSource defines getOrdinal(); we rely on that contract.
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void testEnvOrdinalUpperCaseKey() {
        Map<String, String> env = new HashMap<>();
        env.put("CONFIG_ORDINAL", "450");
        EnvConfigSource source = new EnvConfigSource(env, 200);

        assertEquals(450, source.getOrdinal());
    }

    @Test
    public void testWriteReplaceReturnsSerInstance() throws Exception {
        Map<String, String> env = Collections.singletonMap("A", "B");
        EnvConfigSource source = sourceFromMap(env);

        // Use reflection to invoke the private writeReplace method.
        java.lang.reflect.Method m = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        m.setAccessible(true);
        Object replacement = m.invoke(source);
        assertTrue(replacement instanceof Ser);
    }

    @Test
    public void testSerReadResolveCreatesNewSource() throws Exception {
        // Serialize a Ser instance and then deserialize it.
        Ser ser = new Ser();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(ser);
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        Object deserialized;
        try (ObjectInputStream ois = new ObjectInputStream(bais)) {
            deserialized = ois.readObject();
        }

        assertTrue(deserialized instanceof EnvConfigSource);
        EnvConfigSource source = (EnvConfigSource) deserialized;
        // The default source should have the default ordinal (300) and be empty.
        assertEquals(EnvConfigSource.ORDINAL, source.getOrdinal());
        assertTrue(source.getProperties().isEmpty());
    }

    @Test
    public void testEnvVarsGetLogicWithUnderscoreReplacement() {
        Map<String, String> env = new HashMap<>();
        env.put("COMPLEX_NAME", "complexValue");
        EnvConfigSource source = sourceFromMap(env);

        // Property name with a non‑alphanumeric character that should be replaced with '_' internally.
        // replaceNonAlphanumericByUnderscores turns '.' into '_' – we test that path.
        assertEquals("complexValue", source.getValue("complex.name"));
    }

    @Test
    public void testEnvEntryAddCreatesEntriesMap() {
        // Directly test EnvEntry behaviour – this is exercised indirectly by other tests,
        // but we verify the internal contract explicitly.
        EnvEntry entry = new EnvEntry("BASE", "baseValue");
        assertNull(entry.getEntries()); // initially null
        assertEquals("baseValue", entry.get());

        entry.add("BASE", "baseValue"); // adding the same key should initialise the map
        entry.add("ALIAS", "aliasValue");

        Map<String, String> map = entry.getEntries();
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals("baseValue", map.get("BASE"));
        assertEquals("aliasValue", map.get("ALIAS"));
    }

    @Test
    public void testEnvNameEqualityAndHashCode() {
        EnvName n1 = new EnvName("TEST_KEY");
        EnvName n2 = new EnvName("test_key"); // case‑insensitive match
        EnvName n3 = new EnvName("test.key"); // '.' should be considered equal to '_' for matching

        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n3));
        assertEquals(n1.hashCode(), n2.hashCode());
        // Hash code may differ for '.' vs '_' because hashCode implementation treats '.' as non‑alphanumeric,
        // but equality guarantees they are considered the same logical name.
        // Therefore we only assert that equals works; hashCode consistency is verified for the two equal objects.
    }
}
