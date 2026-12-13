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

public class EnvConfigSourceTest {

    /**
     * Helper to create a map of environment variables.
     */
    private Map<String, String> envMap(Object... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], (String) keyValues[i + 1]);
        }
        return map;
    }

    @Test
    public void testEnvNameEqualityAndHashCode() {
        // "FOO_" and "FOO__" should be considered equal (trailing double '_' is treated as single)
        EnvName n1 = new EnvName("FOO_");
        EnvName n2 = new EnvName("FOO__");

        assertTrue("EnvName equality failed for trailing double underscore", n1.equals(n2));
        assertEquals("EnvName hashCode mismatch for trailing double underscore", n1.hashCode(), n2.hashCode());

        // profile character handling: "%profile" matches "%profile"
        EnvName p1 = new EnvName("%profile");
        EnvName p2 = new EnvName("%profile");
        assertTrue(p1.equals(p2));
        assertEquals(p1.hashCode(), p2.hashCode());

        // dot vs dash vs underscore vs slash equivalence
        EnvName dot = new EnvName("my.prop");
        EnvName dash = new EnvName("my-prop");
        EnvName underscore = new EnvName("my_prop");
        EnvName slash = new EnvName("my/prop");
        assertTrue(dot.equals(dash));
        assertTrue(dot.equals(underscore));
        assertTrue(dot.equals(slash));
    }

    @Test
    public void testEnvEntryAddAndGet() {
        EnvEntry entry = new EnvEntry("A", "1");
        // initially there are no additional entries, get() returns the single value
        assertEquals("1", entry.get());

        // add a second entry – now the original value is stored inside the map
        entry.add("B", "2");
        assertNull("After adding a second entry, get() must return null", entry.get());

        Map<String, String> entries = entry.getEntries();
        assertNotNull(entries);
        assertEquals(2, entries.size());
        assertEquals("1", entries.get("A"));
        assertEquals("2", entries.get("B"));
    }

    @Test
    public void testEnvVarsGetAndNames() {
        Map<String, String> props = envMap(
                "MY_VAR", "val1",
                "my-var", "val2",
                "CONFIG_ORDINAL", "100"
        );

        EnvVars vars = new EnvVars(props);

        // direct match (case‑insensitive)
        assertEquals("val1", vars.get("MY_VAR"));
        assertEquals("val2", vars.get("my-var"));

        // lookup using underscore (non‑alphanumeric replacement)
        assertEquals("val2", vars.get("my_var")); // should resolve to "my-var"

        // lookup using upper‑case version of the transformed name
        assertEquals("val1", vars.get("MY_VAR")); // already tested, just confirming case‑insensitivity

        // the names set must contain the original keys and the lower‑cased dotted versions
        Set<String> names = vars.getNames();
        assertTrue(names.contains("MY_VAR"));
        assertTrue(names.contains("my-var"));
        // the dotted version (util method replaces non‑alphanumerics with '.')
        assertTrue(names.contains("my.var")); // "my-var" → "my.var"
    }

    @Test
    public void testEnvConfigSourcePropertiesAndNames() {
        Map<String, String> props = envMap(
                "FOO_BAR", "first",
                "foo-bar", "second",   // same logical name as FOO_BAR
                "SOME.CONFIG", "dot"
        );

        EnvConfigSource source = new EnvConfigSource(props, 300);

        // getProperties should contain both entries because they are stored in the same EnvEntry
        Map<String, String> allProps = source.getProperties();
        assertEquals("first", allProps.get("FOO_BAR"));
        assertEquals("second", allProps.get("foo-bar"));
        assertEquals("dot", allProps.get("SOME.CONFIG"));

        // getPropertyNames must contain original keys and dotted lower‑cased variants
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("FOO_BAR"));
        assertTrue(names.contains("foo-bar"));
        assertTrue(names.contains("SOME.CONFIG"));
        // lower‑cased dotted version of "FOO_BAR" → "foo.bar"
        assertTrue(names.contains("foo.bar"));
    }

    @Test
    public void testHasPropertyName() {
        Map<String, String> props = envMap(
                "APP_PORT", "8080",
                "app-port", "9090"
        );
        EnvConfigSource source = new EnvConfigSource(props, 300);

        // both forms should be recognised as existing property names
        assertTrue(source.hasPropertyName("APP_PORT"));
        assertTrue(source.hasPropertyName("app-port"));
        // different case but same logical name
        assertTrue(source.hasPropertyName("app_port"));
        // non‑existent name
        assertFalse(source.hasPropertyName("missing"));
    }

    @Test
    public void testWriteReplaceSerialization() throws Exception {
        // Create a source with a simple map
        Map<String, String> props = envMap("ONE", "1");
        EnvConfigSource original = new EnvConfigSource(props, 300);

        // Invoke private writeReplace via reflection
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serObj = writeReplace.invoke(original);
        assertTrue(serObj instanceof Ser);

        // Serialize the Ser object and then deserialize (which triggers readResolve)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(serObj);
        }

        EnvConfigSource deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = in.readObject(); // should be an EnvConfigSource because of readResolve
            assertTrue(read instanceof EnvConfigSource);
            deserialized = (EnvConfigSource) read;
        }

        // The deserialized instance should contain the same property
        assertEquals("1", deserialized.getValue("ONE"));
    }
}
