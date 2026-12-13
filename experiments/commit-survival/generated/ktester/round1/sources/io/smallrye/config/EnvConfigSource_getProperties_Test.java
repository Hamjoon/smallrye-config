package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getProperties_Test {

    /**
     * Instance under test – created per‑test to keep tests independent.
     */
    private EnvConfigSource envConfigSource;

    @BeforeEach
    void setupBeforeEach() {
        // The concrete instance is created inside each test method
        // because the constructor arguments differ per scenario.
        envConfigSource = null;
        // constructor arguments differ per scenario.
        envConfigSource = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        envConfigSource = null;
        envConfigSource = null;
    }

    /**
     * Sets a private field via reflection. Used to tamper with the internal
     * {@code envVars} field for negative‑test scenarios.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     * Utility to read private fields (used only in the unmodifiable test)
     * -------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), Collections.emptyMap(), "Empty environment should yield empty map"), Arguments.of(Map.of("MY_VAR", "value"), Map.of("MY_VAR", "value"), "Single entry should be returned unchanged"), Arguments.of(Map.of("MY_VAR", "value1", "my.var", "value2"), Map.of("MY_VAR", "value1", "my.var", "value2"), "Duplicate logical names should both appear"));
    }

    /**
     * Verify that a single property is returned unchanged.
     */
    @Test
    void getProperties_singleEntry() {
        // given
        Map<String, String> props = Map.of("my.prop", "myValue");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        assertEquals(1, result.size(), "Result map should contain exactly one entry");
        assertEquals("myValue", result.get("my.prop"), "The value should match the original property");
    }

    /**
     * Verify that when the same logical environment variable is supplied
     * with different spellings (e.g. different case), {@code getProperties()}
     * returns *all* supplied spellings.
     *
     * The {@code EnvVars} implementation groups entries that share the same
     * {@code EnvName}. When a duplicate is detected it stores the additional
     * name/value pair in an internal {@code envEntries} map.  In that case
     * {@code getProperties()} copies the whole {@code envEntries} map into the
     * result.
     */
    @Test
    void getProperties_duplicateLogicalEntry() {
        // given: two entries that map to the same logical environment variable
        Map<String, String> props = new HashMap<>();
        props.put("FOO_BAR", "first");
        // same logical name, different spelling/case
        props.put("foo.bar", "second");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        // Both spellings must be present because they are stored in the duplicate map.
        assertEquals(2, result.size(), "Result map should contain both spellings of the duplicate entry");
        assertEquals("first", result.get("FOO_BAR"));
        assertEquals("second", result.get("foo.bar"));
    }

    /**
     * Verify that a mixture of simple and duplicate entries is handled correctly.
     */
    @Test
    void getProperties_mixedEntries() {
        // given
        Map<String, String> props = new HashMap<>();
        props.put("simple", "svalue");
        props.put("DUPLICATE", "first");
        props.put("duplicate", "second");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        // Simple entry appears once.
        assertEquals("svalue", result.get("simple"));
        // Duplicate entry appears with both spellings.
        assertEquals("first", result.get("DUPLICATE"));
        assertEquals("second", result.get("duplicate"));
        // Total size reflects 3 distinct keys.
        assertEquals(3, result.size());
    }

    @Test
    void getProperties_emptyEnvironment() {
        // given: an empty map
        Map<String, String> props = Collections.emptyMap();
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        assertTrue(result.isEmpty(), "Result should be empty for an empty environment");
    }

    @Test
    void getProperties_singleVariable() {
        // given
        Map<String, String> props = Map.of("MY_VAR", "value");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        assertEquals(1, result.size());
        assertEquals("value", result.get("MY_VAR"));
    }

    @Test
    void getProperties_duplicateLogicalNames_twoEntries() {
        // given: two entries that map to the same logical name (EnvName normalises)
        Map<String, String> props = new HashMap<>();
        props.put("MY_VAR", "value1");
        // same logical name, different spelling
        props.put("my.var", "value2");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        // Both original spellings must be present
        assertEquals(2, result.size());
        assertEquals("value1", result.get("MY_VAR"));
        assertEquals("value2", result.get("my.var"));
    }

    @Test
    void getProperties_multipleDistinctVariables() {
        // given
        Map<String, String> props = new HashMap<>();
        props.put("VAR1", "val1");
        props.put("VAR2", "val2");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        assertEquals(2, result.size());
        assertEquals("val1", result.get("VAR1"));
        assertEquals("val2", result.get("VAR2"));
    }

    @Test
    void getProperties_threeDuplicateLogicalNames() {
        // given
        Map<String, String> props = new HashMap<>();
        props.put("MY_VAR", "value1");
        props.put("my.var", "value2");
        // all map to same EnvName
        props.put("MY-VAR", "value3");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        assertEquals(3, result.size());
        assertEquals("value1", result.get("MY_VAR"));
        assertEquals("value2", result.get("my.var"));
        assertEquals("value3", result.get("MY-VAR"));
    }

    @Test
    void getProperties_entryWithNullValue() {
        // given: a variable whose value is null
        Map<String, String> props = new HashMap<>();
        props.put("NULL_VAR", null);
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when
        Map<String, String> result = envConfigSource.getProperties();
        // then
        assertEquals(1, result.size());
        assertTrue(result.containsKey("NULL_VAR"));
        assertNull(result.get("NULL_VAR"));
    }

    @Test
    void getProperties_returnedMapIndependence() {
        // given
        Map<String, String> props = Map.of("A", "1", "B", "2");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // when: first call
        Map<String, String> first = envConfigSource.getProperties();
        // mutate the returned map
        first.remove("A");
        // then: mutation must not affect the source
        Map<String, String> second = envConfigSource.getProperties();
        assertEquals(2, second.size(), "Second call must still contain both entries");
        assertEquals("1", second.get("A"));
        assertEquals("2", second.get("B"));
    }

    @Test
    void getProperties_envVarsIsNull_throwsNPE() throws Exception {
        // given a normal instance
        envConfigSource = new EnvConfigSource(Collections.emptyMap(), EnvConfigSource.ORDINAL);
        // force envVars to null via reflection
        setPrivateField(envConfigSource, "envVars", null);
        // when / then
        assertThrows(NullPointerException.class, () -> envConfigSource.getProperties(), "Calling getProperties() with envVars == null should throw NPE");
    }

    @Test
    void getProperties_envMapIsNull_throwsNPE(@Mock EnvConfigSource.EnvVars mockEnvVars) {
        // given a mock whose getEnv() returns null
        when(mockEnvVars.getEnv()).thenReturn(null);
        envConfigSource = new EnvConfigSource(Collections.emptyMap(), EnvConfigSource.ORDINAL);
        setPrivateField(envConfigSource, "envVars", mockEnvVars);
        // when / then
        assertThrows(NullPointerException.class, () -> envConfigSource.getProperties(), "Null env map should cause NPE");
    }

    @Test
    void getProperties_nullEnvEntryInMap_throwsNPE(@Mock EnvConfigSource.EnvVars mockEnvVars) {
        // given a map containing a null entry value
        Map<EnvConfigSource.EnvName, EnvConfigSource.EnvEntry> brokenMap = new HashMap<>();
        brokenMap.put(new EnvConfigSource.EnvName("KEY"), null);
        when(mockEnvVars.getEnv()).thenReturn(brokenMap);
        envConfigSource = new EnvConfigSource(Collections.emptyMap(), EnvConfigSource.ORDINAL);
        setPrivateField(envConfigSource, "envVars", mockEnvVars);
        // when / then
        assertThrows(NullPointerException.class, () -> envConfigSource.getProperties(), "Null EnvEntry should cause NPE when accessed");
    }

    @Test
    void getProperties_unmodifiableEntriesMap_throwsUnsupportedOperationException() {
        // given: two entries that become a duplicate logical name, creating an internal entries map
        Map<String, String> props = new HashMap<>();
        props.put("FOO_BAR", "first");
        props.put("foo.bar", "second");
        envConfigSource = new EnvConfigSource(props, EnvConfigSource.ORDINAL);
        // locate the EnvEntry that holds the duplicate map via reflection
        EnvConfigSource.EnvVars envVars = (EnvConfigSource.EnvVars) getPrivateField(envConfigSource, "envVars");
        // only one entry
        EnvConfigSource.EnvEntry entry = envVars.getEnv().values().iterator().next();
        // replace its mutable map with an unmodifiable one
        Map<String, String> unmodifiable = Collections.unmodifiableMap(entry.getEntries());
        setPrivateField(entry, "envEntries", unmodifiable);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> envConfigSource.getProperties(), "Putting an unmodifiable map into properties should throw");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicScenariosProvider")
    void getProperties_basicScenarios(Map<String, String> input, Map<String, String> expected, String description) {
        envConfigSource = new EnvConfigSource(input, EnvConfigSource.ORDINAL);
        Map<String, String> result = envConfigSource.getProperties();
        assertEquals(expected, result);
    }
}