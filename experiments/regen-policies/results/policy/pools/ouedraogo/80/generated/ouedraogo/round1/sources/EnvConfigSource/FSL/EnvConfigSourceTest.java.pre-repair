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
import java.util.*;

public class EnvConfigSourceTest {

    /** Helper to create a source with the given map and a custom ordinal. */
    private EnvConfigSource source(Map<String, String> map, int ordinal) {
        return new EnvConfigSource(map, ordinal);
    }

    @Test
    public void testGetPropertiesAndNames() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO", "bar");
        env.put("FOO_BAR", "baz");
        EnvConfigSource src = source(env, EnvConfigSource.ORDINAL);

        Map<String, String> props = src.getProperties();
        assertThat(props, aMapWithSize(2));
        assertEquals("bar", props.get("FOO"));
        assertEquals("baz", props.get("FOO_BAR"));

        Set<String> names = src.getPropertyNames();
        // each entry adds the original name and a dotted lower‑case version
        assertThat(names, hasSize(4));
        assertTrue(names.contains("FOO"));
        assertTrue(names.contains("FOO_BAR"));
        // the dotted version for "FOO_BAR" is expected to be "foo.bar"
        assertTrue(names.contains("foo.bar"));
        // the dotted version for "FOO" is just "foo"
        assertTrue(names.contains("foo"));
    }

    @Test
    public void testGetValueExactAndCaseInsensitiveMatch() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "123");
        EnvConfigSource src = source(env, EnvConfigSource.ORDINAL);

        assertEquals("123", src.getValue("MY_VAR"));
        // case‑insensitive match
        assertEquals("123", src.getValue("my_var"));
        // leading hyphens are not stripped by this source – should be null
        assertNull(src.getValue("-MY_VAR"));
    }

    @Test
    public void testGetValueWithUnderscoreReplacementAndHyphen() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_PROP", "value");
        env.put("ANOTHER-PROP", "other");
        EnvConfigSource src = source(env, EnvConfigSource.ORDINAL);

        // property name uses dot, env var uses underscore
        assertEquals("value", src.getValue("my.prop"));
        // hyphen in env var matches dot in property name as per matching rules
        assertEquals("other", src.getValue("another.prop"));
    }

    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("CONFIG_ITEM", "yes");
        EnvConfigSource src = source(env, EnvConfigSource.ORDINAL);

        assertTrue(src.hasPropertyName("config.item"));
        assertFalse(src.hasPropertyName("non.existent"));
    }

    @Test
    public void testEnvNameEqualityAndHashCode() {
        EnvName name1 = new EnvName("FOO_BAR");
        EnvName name2 = new EnvName("foo.bar");
        EnvName name3 = new EnvName("FOO__"); // double trailing underscore
        EnvName name4 = new EnvName("FOO_");  // single trailing underscore

        // equality according to the matching rules
        assertTrue(name1.equals(name2));
        assertEquals(name1.hashCode(), name2.hashCode());

        // double trailing underscore is treated specially in hashCode calculation
        EnvName name1Dup = new EnvName("FOO__");
        assertEquals(name3.hashCode(), name1Dup.hashCode());

        // a single trailing underscore is *not* considered equal to the double‑underscore version
        assertFalse(name3.equals(name4));
    }

    @Test
    public void testEnvEntryAddAndGet() {
        // direct usage is allowed because the test resides in the same package
        EnvEntry entry = new EnvEntry("SINGLE", "one");
        // when there is only a single value, get() returns the value
        assertEquals("one", entry.get());

        // after adding a second mapping the original value is stored in the map and get() returns null
        entry.add("SECOND", "two");
        assertNull(entry.get());

        Map<String, String> map = entry.getEntries();
        assertThat(map, aMapWithSize(2));
        assertEquals("one", map.get("SINGLE"));
        assertEquals("two", map.get("SECOND"));
    }

    @Test
    public void testEnvVarsLookupScenarios() {
        Map<String, String> env = new HashMap<>();
        // exact match
        env.put("EXACT", "one");
        // same logical name but different spelling (dot vs underscore)
        env.put("DOT_UNDERSCORE", "two");
        // duplicate logical name – we simulate by adding a second entry that resolves to the same EnvName
        env.put("DOT_UNDERSCORE_ALT", "three");

        EnvVars vars = new EnvVars(env);

        // exact match
        assertEquals("one", vars.get("exact"));

        // dot version should resolve to the underscore entry
        assertEquals("two", vars.get("dot.underscore"));

        // because a duplicate logical name exists, the EnvEntry will contain an entries map;
        // the first value is stored under the original key, the second under the alternate key.
        EnvEntry dupEntry = vars.getEnv().get(new EnvName("DOT_UNDERSCORE"));
        assertNotNull(dupEntry);
        assertNull(dupEntry.get()); // because there are multiple entries
        assertEquals("two", dupEntry.getEntries().get("DOT_UNDERSCORE"));
        assertEquals("three", dupEntry.getEntries().get("DOT_UNDERSCORE_ALT"));
    }

    @Test
    public void testSerializationProxy() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("SERIAL_TEST", "value");
        EnvConfigSource original = source(env, 500);

        // writeReplace should return the serialization proxy
        Object proxy = original.writeReplace();
        assertTrue(proxy instanceof Ser);

        // invoke readResolve via reflection (the method is package‑private)
        java.lang.reflect.Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(proxy);
        assertTrue(resolved instanceof EnvConfigSource);
        EnvConfigSource deserialized = (EnvConfigSource) resolved;

        // the deserialized instance should have the default ordinal (300) and contain no environment entries
        // because the proxy creates a fresh instance that reads the real environment.
        // We only verify that it is a functional ConfigSource.
        assertEquals(EnvConfigSource.ORDINAL, deserialized.getOrdinal());

        // The deserialized source should still be able to read the real process environment;
        // we cannot guarantee a specific variable, but we can assert that getProperties() is not null.
        assertNotNull(deserialized.getProperties());
    }
}
