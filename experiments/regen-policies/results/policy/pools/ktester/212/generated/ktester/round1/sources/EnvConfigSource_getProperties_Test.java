package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getProperties_Test {

    /**
     * Instance used for the simple‑entry test
     */
    private EnvConfigSource singleEntrySource;

    /**
     * Instance used for the duplicate‑key (entries map) test
     */
    private EnvConfigSource duplicateKeySource;

    @BeforeEach
    void setupBeforeEach() {
        // 1️⃣  Simple case – a single environment variable
        Map<String, String> single = new HashMap<>();
        single.put("SINGLE_PROP", "singleValue");
        singleEntrySource = new EnvConfigSource(single, 300);
        // 2️⃣  Duplicate‑key case – two different keys that resolve to the same EnvName
        //    According to EnvName implementation (not shown) keys that differ only by case
        //    or by '.' vs '_' are considered equal. Using "FOO_BAR" and "foo.bar" creates an
        //    EnvEntry whose internal map contains both entries.
        Map<String, String> duplicate = new HashMap<>();
        duplicate.put("FOO_BAR", "firstValue");
        duplicate.put("foo.bar", "secondValue");
        duplicateKeySource = new EnvConfigSource(duplicate, 300);
    }

    // Example of a method source – not used currently but kept for extensibility
    static java.util.stream.Stream<Map<String, String>> emptyEnvProvider() {
        return java.util.stream.Stream.of(Collections.emptyMap());
    }

    @Test
    void getProperties_singleEntry_returnsExactlyOneMapping() {
        Map<String, String> props = singleEntrySource.getProperties();
        // The map must contain exactly the entry we supplied
        assertEquals(1, props.size(), "Expected a single property");
        assertEquals("singleValue", props.get("SINGLE_PROP"));
    }

    @Test
    void getProperties_duplicateKey_returnsAllCollectedEntries() {
        Map<String, String> props = duplicateKeySource.getProperties();
        // Because the two supplied keys map to the same EnvName, the EnvEntry stores
        // both in its internal map. getProperties() should therefore expose both.
        assertEquals(2, props.size(), "Expected two properties collected from the same EnvEntry");
        assertEquals("firstValue", props.get("FOO_BAR"));
        assertEquals("secondValue", props.get("foo.bar"));
    }

    @Test
    void getProperties_emptyEnvironment_returnsEmptyMap() {
        EnvConfigSource source = new EnvConfigSource(Collections.emptyMap(), 300);
        Map<String, String> result = source.getProperties();
        assertTrue(result.isEmpty(), "Result should be an empty map");
    }

    @Test
    void getProperties_singleEntryWithoutDuplicates() {
        Map<String, String> env = Map.of("APP_PORT", "8080");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(1, props.size());
        assertEquals("8080", props.get("APP_PORT"));
    }

    @Test
    void getProperties_multipleEntriesSharingLogicalName() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_PORT", "8080");
        env.put("APP.PORT", "9090");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(2, props.size());
        assertEquals("8080", props.get("APP_PORT"));
        assertEquals("9090", props.get("APP.PORT"));
    }

    @Test
    void getProperties_mixedSingleAndMultiEntryKeys() {
        Map<String, String> env = new HashMap<>();
        env.put("DB_HOST", "localhost");
        env.put("DB.HOST", "127.0.0.1");
        env.put("DB_PORT", "5432");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(3, props.size());
        assertEquals("localhost", props.get("DB_HOST"));
        assertEquals("127.0.0.1", props.get("DB.HOST"));
        assertEquals("5432", props.get("DB_PORT"));
    }

    @Test
    void getProperties_duplicateKeysDifferOnlyByCaseOrUnderscore() {
        Map<String, String> env = new HashMap<>();
        env.put("my.prop", "value1");
        env.put("MY_PROP", "value2");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(2, props.size());
        assertEquals("value1", props.get("my.prop"));
        assertEquals("value2", props.get("MY_PROP"));
    }

    @Test
    void getProperties_threeEntriesSharingSameLogicalName() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_PORT", "8080");
        env.put("APP.PORT", "9090");
        env.put("APP-PORT", "7070");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(3, props.size());
        assertEquals("8080", props.get("APP_PORT"));
        assertEquals("9090", props.get("APP.PORT"));
        assertEquals("7070", props.get("APP-PORT"));
    }

    @Test
    void getProperties_nullValueIsPreserved() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_PORT", null);
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(1, props.size());
        assertTrue(props.containsKey("APP_PORT"));
        assertNull(props.get("APP_PORT"));
    }

    @Test
    void getProperties_emptyStringKeyIsSupported() {
        Map<String, String> env = new HashMap<>();
        env.put("", "emptyKey");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(1, props.size());
        assertEquals("emptyKey", props.get(""));
    }

    @Test
    void getProperties_nullKeyInConstructorThrowsNPE() {
        Map<String, String> env = new HashMap<>();
        env.put(null, "value");
        assertThrows(NullPointerException.class, () -> new EnvConfigSource(env, 300));
    }

    @Test
    void getProperties_returnedMapIsIndependentCopy() {
        Map<String, String> env = new HashMap<>();
        env.put("A", "1");
        env.put("B", "2");
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> first = source.getProperties();
        assertEquals(2, first.size());
        // Mutate the returned map
        first.remove("A");
        assertEquals(1, first.size());
        // Subsequent call must return the original data unchanged
        Map<String, String> second = source.getProperties();
        assertEquals(2, second.size());
        assertEquals("1", second.get("A"));
        assertEquals("2", second.get("B"));
    }

    @Test
    void getProperties_manyDistinctEntries() {
        Map<String, String> env = new HashMap<>();
        for (int i = 0; i < 10; i++) {
            env.put("KEY" + i, "val" + i);
        }
        EnvConfigSource source = new EnvConfigSource(env, 300);
        Map<String, String> props = source.getProperties();
        assertEquals(10, props.size());
        for (int i = 0; i < 10; i++) {
            assertEquals("val" + i, props.get("KEY" + i));
        }
    }

    @Test
    void getProperties_nullEnvVarsFieldThrowsNPE() throws Exception {
        EnvConfigSource source = new EnvConfigSource(Collections.emptyMap(), 300);
        // Force the private envVars field to null via reflection
        Field f = EnvConfigSource.class.getDeclaredField("envVars");
        f.setAccessible(true);
        f.set(source, null);
        assertThrows(NullPointerException.class, source::getProperties);
    }

    @Test
    void getProperties_nullEntryValueInEnvMapThrowsNPE() throws Exception {
        // Mock EnvVars so that getEnv() returns a map containing a null entry value
        EnvConfigSource.EnvVars mockEnvVars = mock(EnvConfigSource.EnvVars.class);
        Map<Object, Object> bogusMap = new HashMap<>();
        // key is irrelevant, value is null
        bogusMap.put(new Object(), null);
        // Cast to raw Map to satisfy the generic signature
        when(mockEnvVars.getEnv()).thenReturn((Map) bogusMap);
        EnvConfigSource source = new EnvConfigSource(Collections.emptyMap(), 300);
        // Replace the internal envVars with our mock
        Field f = EnvConfigSource.class.getDeclaredField("envVars");
        f.setAccessible(true);
        f.set(source, mockEnvVars);
        assertThrows(NullPointerException.class, source::getProperties);
    }

    @Test
    void getProperties_entriesMapThrowsRuntimeException() throws Exception {
        // Mock an EnvEntry whose getEntries() returns a map that throws on iteration
        EnvConfigSource.EnvEntry mockEntry = mock(EnvConfigSource.EnvEntry.class);
        Map<String, String> faultyMap = mock(Map.class);
        // The putAll call iterates over entrySet(); make it throw
        when(faultyMap.entrySet()).thenThrow(new RuntimeException("faulty"));
        when(mockEntry.getEntries()).thenReturn(faultyMap);
        when(mockEntry.getName()).thenReturn("BAD_KEY");
        when(mockEntry.getValue()).thenReturn("bad");
        // Mock EnvVars to return a map containing the faulty entry
        EnvConfigSource.EnvVars mockEnvVars = mock(EnvConfigSource.EnvVars.class);
        Map<Object, Object> envMap = new HashMap<>();
        envMap.put(new Object(), mockEntry);
        // Cast to raw Map to satisfy the generic signature
        when(mockEnvVars.getEnv()).thenReturn((Map) envMap);
        EnvConfigSource source = new EnvConfigSource(Collections.emptyMap(), 300);
        // Inject the mock EnvVars
        Field f = EnvConfigSource.class.getDeclaredField("envVars");
        f.setAccessible(true);
        f.set(source, mockEnvVars);
        assertThrows(RuntimeException.class, source::getProperties);
    }
}
