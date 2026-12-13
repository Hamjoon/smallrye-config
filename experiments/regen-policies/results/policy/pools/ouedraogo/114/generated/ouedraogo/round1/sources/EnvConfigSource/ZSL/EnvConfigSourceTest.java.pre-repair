package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnvConfigSourceTest {

    /**
     * Helper to create a map that mimics environment variables.
     */
    private Map<String, String> sampleEnv() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("SIMPLE", "simpleValue");
        map.put("MY_VAR", "value1");
        map.put("my.var", "value2"); // same logical name as MY_VAR, will be merged
        map.put("my-var", "value3"); // dash version, should resolve via fallback
        map.put("config_ordinal", "400"); // custom ordinal
        map.put("CONFIG_ORDINAL", "500"); // upper‑case should also be recognised
        return map;
    }

    @Test
    public void testEnvNameEqualsAndHashCode() {
        EnvName n1 = new EnvName("MY_VAR");
        EnvName n2 = new EnvName("my.var");
        EnvName n3 = new EnvName("my-var");
        EnvName n4 = new EnvName("my_var");
        EnvName n5 = new EnvName("MY_VAR__"); // trailing double underscore (special handling)

        // Equality based on the custom algorithm (case‑insensitive, '_' , '.' , '-' interchangeable)
        assertTrue(n1.equals(n2));
        assertTrue(n1.equals(n3));
        assertTrue(n1.equals(n4));

        // Hash codes must be consistent with equals
        assertEquals(n1.hashCode(), n2.hashCode());
        assertEquals(n1.hashCode(), n3.hashCode());
        assertEquals(n1.hashCode(), n4.hashCode());

        // Different name (trailing double underscore) should NOT be equal
        assertFalse(n1.equals(n5));
        // Hash code for the double‑underscore variant is different because the last '_' is ignored in the algorithm
        assertNotEquals(n1.hashCode(), n5.hashCode());

        // Profile marker handling – leading '_' or '%' with a following alphanumeric character
        EnvName profile1 = new EnvName("_profile");
        EnvName profile2 = new EnvName("_PROFILE");
        assertTrue(profile1.equals(profile2));
        assertEquals(profile1.hashCode(), profile2.hashCode());
    }

    @Test
    public void testEnvEntrySingleAndMultipleValues() {
        EnvEntry single = new EnvEntry("ONE", "first");
        // No add() called – envEntries stays null → get() returns the original value
        assertEquals("first", single.get());

        EnvEntry multi = new EnvEntry("BASE", "baseValue");
        multi.add("BASE", "baseValue"); // first duplicate – creates the map with the original entry
        multi.add("extra", "extraValue");

        // After adding, get() must return null because we now have a map of entries
        assertNull(multi.get());

        Map<String, String> entries = multi.getEntries();
        assertNotNull(entries);
        assertThat(entries.keySet(), containsInAnyOrder("BASE", "extra"));
        assertEquals("baseValue", entries.get("BASE"));
        assertEquals("extraValue", entries.get("extra"));
    }

    @Test
    public void testEnvVarsConstructionAndNames() {
        Map<String, String> env = sampleEnv();
        EnvVars vars = new EnvVars(env);

        // All original keys must be present
        assertTrue(vars.getNames().containsAll(env.keySet()));

        // Dotted lower‑case versions must also be present
        assertTrue(vars.getNames().contains("my.var"));
        assertTrue(vars.getNames().contains("simple"));
        assertTrue(vars.getNames().contains("my.var")); // already there

        // Verify that the internal map merged MY_VAR and my.var
        EnvEntry merged = vars.getEnv().get(new EnvName("MY_VAR"));
        assertNotNull(merged);
        assertNotNull(merged.getEntries());
        assertEquals(2, merged.getEntries().size());
        assertEquals("value1", merged.getEntries().get("MY_VAR"));
        assertEquals("value2", merged.getEntries().get("my.var"));
    }

    @Test
    public void testEnvVarsGetLogic() {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("MY_VAR", "value1");
        env.put("my.var", "value2");
        env.put("my-var", "value3");
        env.put("UPPERCASE", "upper");
        EnvVars vars = new EnvVars(env);

        // Direct match – the exact key that was stored first
        assertEquals("value1", vars.get("MY_VAR"));

        // Property name that matches the second entry (merged)
        assertEquals("value2", vars.get("my.var"));

        // Dash version should resolve via replaceNonAlphanumericByUnderscores fallback
        assertEquals("value1", vars.get("my-var"));

        // Upper‑case fallback – if the entry is not found in the map, the code looks for an upper‑case key
        assertEquals("upper", vars.get("uppercase"));
    }

    @Test
    public void testGetPropertyNamesAndValuesFromSource() {
        Map<String, String> env = sampleEnv();
        EnvConfigSource source = new EnvConfigSource(env, 300);

        // Property names include both original and dotted lower‑case forms
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("SIMPLE"));
        assertTrue(names.contains("simple"));
        assertTrue(names.contains("MY_VAR"));
        assertTrue(names.contains("my.var"));
        assertTrue(names.contains("my-var")); // because toLowerCaseAndDotted keeps dashes as is

        // getValue should delegate to EnvVars#get
        assertEquals("simpleValue", source.getValue("SIMPLE"));
        assertEquals("value2", source.getValue("my.var"));
        assertEquals("value1", source.getValue("my-var")); // fallback to MY_VAR
    }

    @Test
    public void testGetPropertiesAggregatesAllEntries() {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("ONE", "1");
        env.put("two", "2");
        env.put("TWO", "duplicate"); // same logical name, will be merged
        EnvConfigSource source = new EnvConfigSource(env, 300);

        Map<String, String> props = source.getProperties();

        // Direct entries
        assertEquals("1", props.get("ONE"));
        // Since TWO and two are merged, both entries should be present
        assertEquals("duplicate", props.get("TWO"));
        assertEquals("2", props.get("two"));
    }

    @Test
    public void testHasPropertyName() throws Exception {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("SPECIAL_NAME", "value");
        EnvConfigSource source = new EnvConfigSource(env, 300);

        // hasPropertyName is package‑private; we can invoke it via reflection
        Method hasProp = EnvConfigSource.class.getDeclaredMethod("hasPropertyName", String.class);
        hasProp.setAccessible(true);
        boolean present = (boolean) hasProp.invoke(source, "SPECIAL_NAME");
        boolean absent = (boolean) hasProp.invoke(source, "MISSING");

        assertTrue(present);
        assertFalse(absent);
    }

    @Test
    public void testGetEnvOrdinalViaReflection() throws Exception {
        Method getEnvOrdinal = EnvConfigSource.class.getDeclaredMethod("getEnvOrdinal", Map.class, int.class);
        getEnvOrdinal.setAccessible(true);

        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "450");
        int result = (int) getEnvOrdinal.invoke(null, env, 300);
        assertEquals(450, result);

        // Upper‑case key should also be honoured if lower‑case is missing
        env.clear();
        env.put("CONFIG_ORDINAL", "470");
        result = (int) getEnvOrdinal.invoke(null, env, 300);
        assertEquals(470, result);

        // No ordinal key – fallback to supplied ordinal
        env.clear();
        result = (int) getEnvOrdinal.invoke(null, env, 300);
        assertEquals(300, result);
    }

    @Test
    public void testWriteReplaceAndSerialization() throws Exception {
        Map<String, String> env = sampleEnv();
        EnvConfigSource source = new EnvConfigSource(env, 300);

        // writeReplace should return an instance of Ser
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replaceObj = writeReplace.invoke(source);
        assertTrue(replaceObj instanceof Ser);

        // Serialise the source – it will go through writeReplace -> Ser -> readResolve
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(source);
        }

        // Deserialise
        Object deserialized;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = ois.readObject();
        }

        // The deserialized object should be an EnvConfigSource (produced by Ser.readResolve)
        assertTrue(deserialized instanceof EnvConfigSource);
        EnvConfigSource deserializedSource = (EnvConfigSource) deserialized;

        // The deserialized instance uses the default constructor, thus its properties are the real system env.
        // We only verify that it is functional and does not throw when accessing a known property.
        // For safety we just check that getOrdinal returns the default ORDINAL (300) or higher.
        Method getOrdinal = EnvConfigSource.class.getSuperclass().getMethod("getOrdinal");
        int ordinal = (int) getOrdinal.invoke(deserializedSource);
        assertThat(ordinal, greaterThanOrEqualTo(300));
    }
}
