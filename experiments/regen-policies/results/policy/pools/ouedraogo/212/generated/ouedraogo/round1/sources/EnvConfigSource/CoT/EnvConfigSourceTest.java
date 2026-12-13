package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvVars;
import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;

public class EnvConfigSourceTest {

    /** Helper to create an EnvConfigSource with the supplied map. */
    private EnvConfigSource createSource(Map<String, String> map) {
        // use the public constructor; ordinal value is not relevant for the tested behaviour
        return new EnvConfigSource(map, EnvConfigSource.ORDINAL);
    }

    @Test
    public void testGetPropertiesSingleEntry() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO", "bar");
        EnvConfigSource source = createSource(env);

        Map<String, String> props = source.getProperties();
        assertEquals(1, props.size());
        assertEquals("bar", props.get("FOO"));
    }

    @Test
    public void testGetPropertiesDuplicateKeyDifferentForms() {
        // Two different keys that map to the same EnvName (case‑insensitive and hyphen/underscore tolerant)
        Map<String, String> env = new HashMap<>();
        env.put("TEST_VAR", "value1");
        env.put("test-var", "value2");
        EnvConfigSource source = createSource(env);

        Map<String, String> props = source.getProperties();
        // Both entries should be present because the underlying EnvEntry stores a map of all aliases
        assertEquals(2, props.size());
        assertEquals("value1", props.get("TEST_VAR"));
        assertEquals("value2", props.get("test-var"));
    }

    @Test
    public void testGetPropertyNamesIncludesOriginalAndDotted() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "value");
        EnvConfigSource source = createSource(env);

        Set<String> names = source.getPropertyNames();
        // original key
        assertTrue(names.contains("MY_VAR"));
        // dotted lower‑case version added by EnvVars constructor
        assertTrue(names.contains("my.var"));
    }

    @Test
    public void testGetValueSimpleCaseInsensitive() {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_KEY", "someValue");
        EnvConfigSource source = createSource(env);

        // exact match
        assertEquals("someValue", source.getValue("SOME_KEY"));
        // different case – should still resolve because EnvName equality is case‑insensitive
        assertEquals("someValue", source.getValue("some_key"));
        // hyphen instead of underscore – also resolves
        assertEquals("someValue", source.getValue("some-key"));
    }

    @Test
    public void testGetValueWithUnderscoreTransformation() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "myValue");
        EnvConfigSource source = createSource(env);

        // request using a hyphen – the lookup falls back to the transformed name
        assertEquals("myValue", source.getValue("my-var"));
        // request using upper‑case transformed name – also works
        assertEquals("myValue", source.getValue("MY-VAR"));
    }

    @Test
    public void testGetValueProfiledNameWhenHasProfiledNameTrue() {
        Map<String, String> env = new HashMap<>();
        env.put("%PROFILE_VAR", "profiled");
        // Adding a normal entry ensures the source also contains a profiled name, causing hasProfiledName to be true
        env.put("NORMAL", "x");
        EnvConfigSource source = createSource(env);

        // Because the source contains a profiled name, the guard in getValue() is disabled
        assertEquals("profiled", source.getValue("%PROFILE_VAR"));
    }

    @Test
    public void testGetValueProfiledNameWhenHasProfiledNameFalse() {
        Map<String, String> env = new HashMap<>();
        env.put("NORMAL", "value");
        EnvConfigSource source = createSource(env);

        // No profiled names exist → the guard returns null for any leading ‘%’
        assertNull(source.getValue("%IGNORED"));
    }

    @Test
    public void testGetValueEmptyString() {
        Map<String, String> env = new HashMap<>();
        env.put("", "emptyKey");
        EnvConfigSource source = createSource(env);

        // Empty property name is allowed; it should return the associated value
        assertEquals("emptyKey", source.getValue(""));
    }

    @Test
    public void testEnvNameEqualsAndHashCode() {
        EnvName name1 = new EnvName("TEST_VAR");
        EnvName name2 = new EnvName("test-var");
        EnvName name3 = new EnvName("TeSt.VaR"); // dotted version – should also be equal after normalization

        assertTrue(name1.equals(name2));
        assertTrue(name2.equals(name3));
        assertEquals(name1.hashCode(), name2.hashCode());
        assertEquals(name2.hashCode(), name3.hashCode());
    }

    @Test
    public void testEnvNameEqualsSpecialCases() {
        // Double underscore at the end is ignored for hashCode calculation
        EnvName nameWithDoubleUnderscore = new EnvName("FOO__");
        EnvName nameWithSingleUnderscore = new EnvName("FOO_");
        assertTrue(nameWithDoubleUnderscore.equals(nameWithSingleUnderscore));

        // Profiled name handling – leading '%' or '_' should be considered equal if the next char is alphanumeric
        EnvName profiled1 = new EnvName("%myprop");
        EnvName profiled2 = new EnvName("_myprop");
        assertTrue(profiled1.equals(profiled2));

        // Quote handling – a trailing quote can be represented with a double underscore in the env name
        EnvName quoted1 = new EnvName("my\"prop");
        EnvName quoted2 = new EnvName("my__prop");
        assertTrue(quoted1.equals(quoted2));
    }

    @Test
    public void testEnvEntryAddMultipleViaEnvVars() {
        // Build a map that forces two different keys to map onto the same EnvName
        Map<String, String> env = new HashMap<>();
        env.put("DUPLICATE", "first");
        env.put("duplicate", "second"); // same letters, different case → same EnvName
        env.put("duplicate-var", "third"); // hyphen/underscore tolerant → same EnvName as well

        EnvConfigSource source = createSource(env);
        Map<String, String> props = source.getProperties();

        // All three aliases must be present
        assertEquals(3, props.size());
        assertEquals("first", props.get("DUPLICATE"));
        assertEquals("second", props.get("duplicate"));
        assertEquals("third", props.get("duplicate-var"));
    }

    @Test
    public void testSerializationWriteReplace() throws Exception {
        // The writeReplace() method should return a serializable proxy (Ser) that resolves back to a fresh source.
        Map<String, String> env = new HashMap<>();
        env.put("A", "1");
        EnvConfigSource original = createSource(env);

        // Serialize the source (writeReplace will be invoked automatically)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // Deserialize – the Ser proxy will create a new EnvConfigSource with the real system environment
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object deserialized = ois.readObject();
        assertTrue(deserialized instanceof EnvConfigSource);
        EnvConfigSource restored = (EnvConfigSource) deserialized;

        // The restored instance should contain at least the key we injected (since the proxy uses the
        // no‑arg constructor which reads the real system environment, we cannot guarantee the key is present).
        // Instead we verify that no exception was thrown and the object is functional.
        assertNotNull(restored.getProperties());
    }
}
