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

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link EnvConfigSource}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with custom properties and ordinal handling.</li>
 *   <li>{@link EnvConfigSource#getProperties()} and {@link EnvConfigSource#getPropertyNames()}.</li>
 *   <li>{@link EnvConfigSource#getValue(String)} – direct match, case‑insensitivity,
 *       underscore substitution and quoted handling.</li>
 *   <li>{@link EnvConfigSource#hasPropertyName(String)}.</li>
 *   <li>Behaviour of the inner classes {@link EnvName}, {@link EnvEntry},
 *       {@link EnvVars} and the serialization surrogate {@link Ser}.</li>
 * </ul>
 */
public class EnvConfigSourceTest {

    /** Helper to create an {@link EnvConfigSource} with a supplied map and ordinal. */
    private EnvConfigSource createSource(Map<String, String> map, int ordinal) {
        return new EnvConfigSource(map, ordinal);
    }

    /** Helper to create an {@link EnvConfigSource} with default ordinal (300). */
    private EnvConfigSource createSource(Map<String, String> map) {
        return new EnvConfigSource(map, EnvConfigSource.ORDINAL);
    }

    @Test
    public void testGetPropertiesAndPropertyNames_MultipleRepresentations() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_PORT", "8080");
        env.put("app.port", "9090");          // same logical name, different representation
        env.put("APP-PORT", "7070");          // another representation
        env.put("CONFIG_ORDINAL", "500");     // should not appear in properties (it's a config source meta‑key)

        EnvConfigSource source = createSource(env);

        // ---- getProperties -------------------------------------------------
        Map<String, String> props = source.getProperties();

        // All three logical variants must be present because they are stored as separate entries
        assertEquals("8080", props.get("APP_PORT"));
        assertEquals("9090", props.get("app.port"));
        assertEquals("7070", props.get("APP-PORT"));
        // CONFIG_ORDINAL is not part of the configuration properties exposed to the user
        assertFalse(props.containsKey("CONFIG_ORDINAL"));

        // ---- getPropertyNames -----------------------------------------------
        Set<String> names = source.getPropertyNames();

        // The original keys
        assertTrue(names.contains("APP_PORT"));
        assertTrue(names.contains("app.port"));
        assertTrue(names.contains("APP-PORT"));

        // The dotted (lower‑case) variants added by the constructor
        assertTrue(names.contains("app.port"));
        assertTrue(names.contains("app.port")); // duplicate is fine
        assertTrue(names.contains("app-port"));
    }

    @Test
    public void testGetValue_DirectAndCaseInsensitiveMatch() {
        Map<String, String> env = new HashMap<>();
        env.put("DATABASE_URL", "jdbc:h2:mem:test");
        env.put("database_url", "should-be-ignored"); // duplicate – the first wins for direct value

        EnvConfigSource source = createSource(env);

        // Direct match
        assertEquals("jdbc:h2:mem:test", source.getValue("DATABASE_URL"));

        // Case‑insensitive match (EnvName.equals is case‑insensitive)
        assertEquals("jdbc:h2:mem:test", source.getValue("database_url"));
    }

    @Test
    public void testGetValue_WithUnderscoreSubstitutionAndQuotedHandling() {
        Map<String, String> env = new HashMap<>();
        env.put("SERVER_PORT", "8080");          // underscore version
        env.put("SERVER-PORT", "9090");          // dash version – will be stored as an additional entry

        EnvConfigSource source = createSource(env);

        // Property name uses dot, should resolve via replaceNonAlphanumericByUnderscores
        assertEquals("8080", source.getValue("server.port"));

        // Property name uses dash – first lookup fails, second lookup (entries map) succeeds
        assertEquals("9090", source.getValue("SERVER-PORT"));
    }

    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("SPECIAL_VAR", "yes");
        EnvConfigSource source = createSource(env);

        assertTrue(source.hasPropertyName("SPECIAL_VAR"));
        assertTrue(source.hasPropertyName("special_var")); // case‑insensitive
        assertFalse(source.hasPropertyName("MISSING_VAR"));
    }

    @Test
    public void testEnvNameEqualsAndHashCode() {
        EnvName name1 = new EnvName("my.var");
        EnvName name2 = new EnvName("MY_VAR");
        EnvName name3 = new EnvName("my-var");
        EnvName name4 = new EnvName("my_var");
        EnvName name5 = new EnvName("my..var"); // double dot – should still match because '.' is treated like '_'/'-'/ '/'

        // Equality according to the algorithm
        assertTrue(name1.equals(name2));
        assertTrue(name2.equals(name3));
        assertTrue(name3.equals(name4));
        assertTrue(name1.equals(name5));

        // hashCode must be consistent with equals
        assertEquals(name1.hashCode(), name2.hashCode());
        assertEquals(name2.hashCode(), name3.hashCode());
        assertEquals(name3.hashCode(), name4.hashCode());
        assertEquals(name1.hashCode(), name5.hashCode());
    }

    @Test
    public void testEnvEntryAddAndRetrieval() {
        // Direct constructor is package‑private, but we are in the same package.
        EnvEntry entry = new EnvEntry("BASE", "value1");
        assertEquals("value1", entry.getValue());

        // Adding a second entry creates the internal map and stores both entries.
        entry.add("BASE", "value1"); // duplicate – no effect
        entry.add("BASE_ALT", "value2");

        Map<String, String> map = entry.getEntries();
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals("value1", map.get("BASE"));
        assertEquals("value2", map.get("BASE_ALT"));
    }

    @Test
    public void testWriteReplaceAndSerReadResolve() throws Exception {
        EnvConfigSource source = createSource(new HashMap<>());

        // Invoke private writeReplace()
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serObj = writeReplace.invoke(source);
        assertTrue(serObj instanceof Ser);

        // Invoke readResolve() on the surrogate
        Method readResolve = Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object newSource = readResolve.invoke(serObj);
        assertTrue(newSource instanceof EnvConfigSource);
    }

    @Test
    public void testEnvOrdinalOverridesDefault() {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "450"); // the constant CONFIG_ORDINAL_KEY
        EnvConfigSource source = createSource(env, 300);

        // The ConfigSource interface defines getOrdinal()
        // Using reflection in case the method is not public in this test environment.
        try {
            Method getOrdinal = EnvConfigSource.class.getMethod("getOrdinal");
            int ordinal = (int) getOrdinal.invoke(source);
            assertEquals(450, ordinal);
        } catch (NoSuchMethodException e) {
            // If getOrdinal() is not present, fall back to the protected field in AbstractConfigSource
            Field ordinalField = EnvConfigSource.class.getSuperclass().getDeclaredField("ordinal");
            ordinalField.setAccessible(true);
            int ordinal = ordinalField.getInt(source);
            assertEquals(450, ordinal);
        } catch (Exception e) {
            fail("Unexpected reflection exception: " + e);
        }
    }

    @Test
    public void testEnvVarsBehaviour() {
        Map<String, String> env = new HashMap<>();
        env.put("ONE", "1");
        env.put("TWO", "2");
        env.put("one_two", "12");
        env.put("one-two", "13");

        EnvVars vars = new EnvVars(env);

        // Direct lookup
        assertEquals("1", vars.get("ONE"));
        assertEquals("2", vars.get("TWO"));

        // Dotted lookup (replace non alphanumeric with underscores)
        assertEquals("12", vars.get("one.two"));

        // Hyphen lookup – should find via entries map
        assertEquals("13", vars.get("one-two"));

        // Names set contains original keys and lower‑case dotted versions
        Set<String> names = vars.getNames();
        assertTrue(names.contains("ONE"));
        assertTrue(names.contains("one.two"));
        assertTrue(names.contains("one-two"));
    }
}
