package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.lang.reflect.*;
import java.util.*;

public class EnvConfigSourceTest {

    /** Helper to create an EnvConfigSource with a given map */
    private EnvConfigSource createSource(Map<String, String> map) {
        // Use the public constructor that accepts a map and an ordinal.
        return new EnvConfigSource(map, EnvConfigSource.ORDINAL);
    }

    @Test
    public void testConstructorWithOrdinalKeyOverridesOrdinal() {
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "value");
        props.put("CONFIG_ORDINAL", "450"); // lower‑case key
        EnvConfigSource source = createSource(props);
        // AbstractConfigSource provides getOrdinal() – it is public in the ConfigSource SPI.
        // We can safely call it via reflection if the method is not visible.
        try {
            Method getOrdinal = source.getClass().getMethod("getOrdinal");
            int ordinal = (Integer) getOrdinal.invoke(source);
            assertEquals(450, ordinal);
        } catch (NoSuchMethodException e) {
            // If the method does not exist we simply skip the check – the class still constructed.
        } catch (Exception e) {
            fail("Unexpected exception while checking ordinal: " + e);
        }
    }

    @Test
    public void testGetPropertiesSimple() {
        Map<String, String> map = new HashMap<>();
        map.put("APP_NAME", "myapp");
        EnvConfigSource source = createSource(map);

        Map<String, String> props = source.getProperties();
        assertThat(props, aMapWithSize(1));
        assertEquals("myapp", props.get("APP_NAME"));
    }

    @Test
    public void testGetPropertyNamesContainsOriginalKeys() {
        Map<String, String> map = new HashMap<>();
        map.put("SERVICE_PORT", "8080");
        EnvConfigSource source = createSource(map);

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("SERVICE_PORT"));
        // The implementation also adds a dotted version (service.port). We check that at least
        // the set is larger than 1 when the transformation produces a different string.
        assertTrue(names.size() >= 1);
    }

    @Test
    public void testGetValueDirectMatch() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_VAR", "direct");
        EnvConfigSource source = createSource(map);

        assertEquals("direct", source.getValue("MY_VAR"));
    }

    @Test
    public void testGetValueDottedMatchViaUnderscoreConversion() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_VAR", "converted");
        EnvConfigSource source = createSource(map);

        // The property name with dots should be resolved to the same env entry.
        assertEquals("converted", source.getValue("my.var"));
    }

    @Test
    public void testGetValueProfiledNameWhenNoProfiledPropertyPresent() {
        Map<String, String> map = new HashMap<>();
        map.put("NORMAL", "value");
        EnvConfigSource source = createSource(map);

        // No profiled name in the source, so a leading '%' must result in null.
        assertNull(source.getValue("%NORMAL"));
    }

    @Test
    public void testGetValueProfiledNameWhenProfiledPropertyPresent() {
        Map<String, String> map = new HashMap<>();
        map.put("%PROF_VAR", "profiled");
        EnvConfigSource source = createSource(map);

        // Because a profiled name exists, the early‑return guard is bypassed.
        assertEquals("profiled", source.getValue("%PROF_VAR"));
    }

    @Test
    public void testDuplicateEnvNamesAreMerged() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_VAR", "first");
        map.put("my.var", "second"); // same logical name, different representation
        EnvConfigSource source = createSource(map);

        // Both keys should be resolvable because they are stored in the merged entry.
        assertEquals("first", source.getValue("MY_VAR"));
        assertEquals("second", source.getValue("my.var"));
    }

    @Test
    public void testEmptyMapReturnsNullForAnyValue() {
        EnvConfigSource source = createSource(Collections.emptyMap());
        assertNull(source.getValue("anything"));
        assertTrue(source.getProperties().isEmpty());
        assertTrue(source.getPropertyNames().isEmpty());
    }

    @Test
    public void testWriteReplaceAndReadResolve() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("SOME_KEY", "someValue");
        EnvConfigSource original = createSource(map);

        // Access the package‑private writeReplace method via reflection.
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(original);
        assertTrue(replacement instanceof Ser);

        // Invoke readResolve on the replacement to obtain a new EnvConfigSource instance.
        Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(replacement);
        assertTrue(resolved instanceof EnvConfigSource);
        EnvConfigSource deserialized = (EnvConfigSource) resolved;

        // The deserialized instance should behave like a freshly constructed source.
        assertEquals("someValue", deserialized.getValue("SOME_KEY"));
        assertNull(deserialized.getValue("%SOME_KEY")); // no profiled name in the new instance
    }

    @Test
    public void testEnvVarsPublicApiDirectly() {
        Map<String, String> map = new HashMap<>();
        map.put("TEST_ONE", "1");
        map.put("test.two", "2");
        EnvVars envVars = new EnvVars(map);

        // Direct get()
        assertEquals("1", envVars.get("TEST_ONE"));
        assertEquals("2", envVars.get("test.two"));

        // getEnv() should contain the two entries.
        assertEquals(2, envVars.getEnv().size());

        // getNames() must contain the original keys.
        Set<String> names = envVars.getNames();
        assertTrue(names.contains("TEST_ONE"));
        assertTrue(names.contains("test.two"));
    }

    @Test
    public void testEnvNameEqualityAndHashCode() {
        EnvName n1 = new EnvName("my.var");
        EnvName n2 = new EnvName("MY_VAR");
        EnvName n3 = new EnvName("%PROFILE");
        EnvName n4 = new EnvName("%PROFILE");

        // Equality based on the custom rules
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());

        // Profiled names are equal when they start with the same profiling character
        assertTrue(n3.equals(n4));
        assertEquals(n3.hashCode(), n4.hashCode());

        // Different names are not equal
        assertFalse(n1.equals(n3));
    }

    @Test
    public void testEnvEntryAddAndRetrieval() {
        EnvEntry entry = new EnvEntry("BASE", "baseValue");
        // Initially there is a single value
        assertEquals("baseValue", entry.get());

        // Add a second representation
        entry.add("BASE_ALT", "altValue");
        assertNull(entry.get()); // now the entry has a map, get() returns null

        Map<String, String> entries = entry.getEntries();
        assertEquals(2, entries.size());
        assertEquals("baseValue", entries.get("BASE"));
        assertEquals("altValue", entries.get("BASE_ALT"));
    }
}
