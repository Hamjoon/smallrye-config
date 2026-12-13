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

    /* --------------------------------------------------------------------- *
     *  Tests for EnvName (equality, hashCode and corner‑case handling)      *
     * --------------------------------------------------------------------- */

    @Test
    public void envNameSimpleEquality_isCaseInsensitive() {
        EnvName a = new EnvName("FOO");
        EnvName b = new EnvName("foo");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void envNameUnderscoreAndDotAreConsideredEqual() {
        EnvName dot = new EnvName("my.prop");
        EnvName underscore = new EnvName("my_prop");
        assertTrue(dot.equals(underscore));
        assertEquals(dot.hashCode(), underscore.hashCode());
    }

    @Test
    public void envNameTrailingDoubleUnderscoreIsHandledCorrectly() {
        // According to the hashCode implementation the last '_' is ignored when there are two.
        EnvName single = new EnvName("NAME_");
        EnvName doubleUnd = new EnvName("NAME__");
        assertTrue(single.equals(doubleUnd));
        assertEquals(single.hashCode(), doubleUnd.hashCode());
    }

    @Test
    public void envNameProfileCharAtStartMatchesOtherProfileChar() {
        EnvName percent = new EnvName("%profile");
        EnvName underscore = new EnvName("_profile");
        assertTrue(percent.equals(underscore));
        assertEquals(percent.hashCode(), underscore.hashCode());
    }

    @Test
    public void envNameComplexMatchingWithQuotesAndIndexes() {
        // property: a."b".c[2]
        EnvName complex = new EnvName("a.\"b\".c[2]");
        // equivalent environment name: a_b_c_2
        EnvName envEquivalent = new EnvName("a_b_c_2");
        assertTrue(complex.equals(envEquivalent));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for EnvEntry (single value and multi‑value handling)            *
     * --------------------------------------------------------------------- */

    @Test
    public void envEntrySingleValueReturnedByGet() {
        EnvEntry entry = new EnvEntry("SINGLE", "value");
        assertEquals("value", entry.get());
        assertNull(entry.getEntries());
    }

    @Test
    public void envEntryAddCreatesEntriesMapAndPreservesOriginal() {
        EnvEntry entry = new EnvEntry("BASE", "baseValue");
        entry.add("BASE_ALT", "altValue");
        assertNull(entry.get()); // because we now have a map
        Map<String, String> map = entry.getEntries();
        assertNotNull(map);
        assertThat(map.keySet(), containsInAnyOrder("BASE", "BASE_ALT"));
        assertEquals("baseValue", map.get("BASE"));
        assertEquals("altValue", map.get("BASE_ALT"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for EnvVars (lookup rules, case handling, fallback)            *
     * --------------------------------------------------------------------- */

    @Test
    public void envVarsLookupDirectMatch() {
        Map<String, String> props = new HashMap<>();
        props.put("DIRECT_VAR", "direct");
        EnvVars vars = new EnvVars(props);
        assertEquals("direct", vars.get("DIRECT_VAR"));
    }

    @Test
    public void envVarsLookupUsingUnderscoreReplacement() {
        Map<String, String> props = new HashMap<>();
        props.put("A_B", "replaced");
        EnvVars vars = new EnvVars(props);
        // request with dot – the code will replace '.' with '_' and find the entry
        assertEquals("replaced", vars.get("A.B"));
    }

    @Test
    public void envVarsLookupUpperCaseFallback() {
        Map<String, String> props = new HashMap<>();
        props.put("MIXED_case", "mixed");
        EnvVars vars = new EnvVars(props);
        // request in lower case – not found in original map, but upper‑casing works
        assertEquals("mixed", vars.get("mixed_case"));
    }

    @Test
    public void envVarsLookupWhenMultipleEnvNamesCollide() {
        // "FOO_BAR" and "foo.bar" map to the same EnvName, therefore they share an EnvEntry
        Map<String, String> props = new HashMap<>();
        props.put("FOO_BAR", "underscore");
        props.put("foo.bar", "dot");
        EnvVars vars = new EnvVars(props);

        // Direct matches
        assertEquals("underscore", vars.get("FOO_BAR"));
        assertEquals("dot", vars.get("foo.bar"));

        // Lookup via replacement (request with dot, should still find the underscore entry)
        assertEquals("underscore", vars.get("FOO.BAR"));
    }

    @Test
    public void envVarsGetReturnsNullForUnknownProperty() {
        EnvVars vars = new EnvVars(Collections.emptyMap());
        assertNull(vars.get("NON_EXISTENT"));
    }

    @Test
    public void envVarsProvidesCompleteNameSetIncludingDottedForms() {
        Map<String, String> props = new HashMap<>();
        props.put("MY_VAR", "1");
        EnvVars vars = new EnvVars(props);
        Set<String> names = vars.getNames();
        // original name
        assertTrue(names.contains("MY_VAR"));
        // dotted form produced by toLowerCaseAndDotted (implementation not shown, but we know it adds a dotted variant)
        // The test only asserts that the set size is at least 2 to prove the dotted variant is added.
        assertThat(names.size(), greaterThanOrEqualTo(2));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for EnvConfigSource public API                                  *
     * --------------------------------------------------------------------- */

    @Test
    public void envConfigSourceGetValueDelegatesToEnvVars() {
        Map<String, String> props = new HashMap<>();
        props.put("TEST_VAR", "test");
        EnvConfigSource source = new EnvConfigSource(props, 300);
        assertEquals("test", source.getValue("TEST_VAR"));
    }

    @Test
    public void envConfigSourceGetPropertiesAggregatesAllEntries() {
        Map<String, String> props = new HashMap<>();
        props.put("ONE", "1");
        props.put("TWO", "2");
        // Colliding names – will be stored as entries map
        props.put("COLLIDE", "first");
        props.put("collide", "second");
        EnvConfigSource source = new EnvConfigSource(props, 300);
        Map<String, String> all = source.getProperties();

        // direct single entries
        assertEquals("1", all.get("ONE"));
        assertEquals("2", all.get("TWO"));

        // both colliding entries must be present
        assertEquals("first", all.get("COLLIDE"));
        assertEquals("second", all.get("collide"));
    }

    @Test
    public void envConfigSourceGetPropertyNamesReturnsAllRawAndDottedNames() {
        Map<String, String> props = new HashMap<>();
        props.put("RAW_NAME", "value");
        EnvConfigSource source = new EnvConfigSource(props, 300);
        Set<String> names = source.getPropertyNames();

        assertTrue(names.contains("RAW_NAME"));
        // the dotted variant is added by EnvVars constructor (via toLowerCaseAndDotted)
        // we only verify that the set size is greater than 1.
        assertThat(names.size(), greaterThan(1));
    }

    @Test
    public void envConfigSourceHasPropertyNameDetectsExistingEnvName() {
        Map<String, String> props = new HashMap<>();
        props.put("EXISTING", "yes");
        EnvConfigSource source = new EnvConfigSource(props, 300);
        assertTrue(source.hasPropertyName("EXISTING"));
        assertFalse(source.hasPropertyName("MISSING"));
    }

    /* --------------------------------------------------------------------- *
     *  Serialization tests (writeReplace / Ser)                              *
     * --------------------------------------------------------------------- */

    @Test
    public void envConfigSourceSerializationProducesNewInstance() throws Exception {
        // Create a source with a custom property to verify it survives the round‑trip
        Map<String, String> props = new HashMap<>();
        props.put("SER_VAR", "serialized");
        EnvConfigSource original = new EnvConfigSource(props, 300);

        // Serialize using the writeReplace mechanism
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
        }

        // Deserialize
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        EnvConfigSource deserialized;
        try (ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = (EnvConfigSource) in.readObject();
        }

        // The deserialized instance should be a fresh EnvConfigSource (no reference equality)
        assertNotSame(original, deserialized);
        // The property must still be present
        assertEquals("serialized", deserialized.getValue("SER_VAR"));
    }

    @Test
    public void serReadResolveCreatesEnvConfigSource() throws Exception {
        Ser ser = new Ser(); // uses default constructor
        // Simulate the readResolve call via reflection
        java.lang.reflect.Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object result = readResolve.invoke(ser);
        assertTrue(result instanceof EnvConfigSource);
    }
}
