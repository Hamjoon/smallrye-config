package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import java.util.Set;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;

class SmallRyeConfig_getConfigMapping_2_Test {

    // fresh instance for each test
    private SmallRyeConfig config;

    @ConfigMapping(prefix = "my")
    interface MyMapping {

        String name();

        // a collection property to verify list handling (optional)
        List<String> values();
    }

    @ConfigMapping(prefix = "other")
    interface OtherMapping {

        String dummy();
    }

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        // no methods required – we only need the type token
    }

    @ConfigMapping(prefix = "other")
    interface OtherConfig {
    }

    // Not annotated – will never be registered by the builder
    static class UnregisteredConfig {
    }

    /**
     * Simple utility that creates a {@link ConfigSource} from an alternating list of
     * key/value strings. This replaces the missing {@code KeyValuesConfigSource}
     * test helper that exists in the original SmallRye test suite.
     */
    static final class KeyValuesConfigSource {

        private KeyValuesConfigSource() {
        }

//         static ConfigSource config(String... keyValues) {
//             if (keyValues.length % 2 != 0) {
//                 throw new IllegalArgumentException("Key/value arguments must be in pairs");
//             }
//             Map<String, String> map = new HashMap<>();
//             for (int i = 0; i < keyValues.length; i += 2) {
//                 map.put(keyValues[i], keyValues[i + 1]);
//             }
//             return new ConfigSource() {
// 
//                 @Override
//                 public Map<String, String> getProperties() {
//                     return Collections.unmodifiableMap(map);
//                 }
// 
//                 @Override
//                 public String getValue(String propertyName) {
//                     return map.get(propertyName);
//                 }
// 
//                 @Override
//                 public String getName() {
//                     return "KeyValuesConfigSource";
//                 }
// 
//                 @Override
//                 public int getOrdinal() {
//                     // default ordinal for test sources
//                     return 100;
//                 }
//             };
//         }
    }

    /**
     * Creates a fresh {@link SmallRyeConfig} instance before each test.
     * The instance is built with an empty configuration source – the
     * internal {@code mappings} map will be replaced via reflection in the
     * individual test cases.
     */
    @BeforeEach
    void setUp() {
        // Build a config with no user‑supplied sources – we will inject the mappings manually.
        config = new SmallRyeConfigBuilder().build();
    }

    /**
     * Returns the key used by {@code SmallRyeConfig} for a mapping type.
     * It is the result of {@code ConfigMappingLoader.getConfigMappingClass(type)}.
     */
    private Class<?> getMappingKey(Class<?> type) throws Exception {
        Method m = ConfigMappingLoader.class.getDeclaredMethod("getConfigMappingClass", Class.class);
        m.setAccessible(true);
        return (Class<?>) m.invoke(null, type);
    }

    /**
     * Replaces the internal {@code mappings} field with the supplied map.
     */
    private void setInternalMappings(Map<Class<?>, Map<String, Object>> newMappings) throws Exception {
        Field f = SmallRyeConfig.class.getDeclaredField("mappings");
        f.setAccessible(true);
        f.set(config, newMappings);
    }

    /**
     * When the mapping exists and the supplied prefix matches the one used during
     * construction, the method must return the mapping instance.
     */
    @Test
    void getConfigMapping_successfulLookup() {
        // a source that provides the properties required by MyMapping
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.name", "myName", "my.values[0]", "v1", "my.values[1]", "v2")).build();
        MyMapping mapping = cfg.getConfigMapping(MyMapping.class, "my");
        assertNotNull(mapping);
        assertEquals("myName", mapping.name());
        List<String> values = mapping.values();
        assertEquals(2, values.size());
        assertEquals("v1", values.get(0));
        assertEquals("v2", values.get(1));
    }

    /**
     * If the mapping class is known but the supplied prefix does not exist,
     * the method must throw {@code ConfigMessages.msg.mappingPrefixNotFound}.
     */
    @Test
    void getConfigMapping_prefixNotFound() {
        MyConfig myConfigInstance = mock(MyConfig.class);
        Class<?> key = getMappingKey(MyConfig.class);
        Map<String, Object> inner = new HashMap<>();
        inner.put("existing.prefix", myConfigInstance);
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(key, inner);
        setInternalMappings(outer);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(MyConfig.class, "missing.prefix"));
        assertTrue(ex.getMessage().contains("mappingPrefixNotFound"), "Exception message must contain 'mappingPrefixNotFound'");
    }

    /**
     * If the mapping class has never been registered, the method must throw
     * {@code ConfigMessages.msg.mappingNotFound}.
     */
    @Test
    void getConfigMapping_mappingNotFound() {
        // No entry for UnregisteredConfig in the outer map.
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        setInternalMappings(outer);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(UnregisteredConfig.class, "any.prefix"));
        assertTrue(ex.getMessage().contains("mappingNotFound"), "Exception message must contain 'mappingNotFound'");
    }

    @Test
    void getConfigMapping_prefixNull_delegatesToSingleArgMethod() throws Exception {
        // Prepare a spy so we can stub the single‑argument overload.
        SmallRyeConfig spy = spy(config);
        MyConfig expected = mock(MyConfig.class);
        // Stub the delegation method.
        doReturn(expected).when(spy).getConfigMapping(MyConfig.class);
        // Invoke the two‑argument method with a null prefix.
        MyConfig actual = spy.getConfigMapping(MyConfig.class, null);
        assertSame(expected, actual, "The method should delegate to getConfigMapping(Class) and return its result");
        // Verify that the delegation really happened.
        verify(spy, times(1)).getConfigMapping(MyConfig.class);
    }

    @Test
    void getConfigMapping_nullType_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getConfigMapping(null, "any.prefix"));
        assertTrue(ex.getMessage().contains("type"), "NPE message should mention 'type'");
    }

    @Test
    void getConfigMapping_emptyPrefix() throws Exception {
        MyConfig instance = mock(MyConfig.class);
        Class<?> key = getMappingKey(MyConfig.class);
        Map<String, Object> inner = new HashMap<>();
        // empty string as prefix
        inner.put("", instance);
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(key, inner);
        setInternalMappings(outer);
        MyConfig result = config.getConfigMapping(MyConfig.class, "");
        assertSame(instance, result, "Empty string prefix must be resolved correctly");
    }

    @Test
    void getConfigMapping_specialCharactersInPrefix() throws Exception {
        String specialPrefix = "my prefix.with-dots_and_underscores";
        MyConfig instance = mock(MyConfig.class);
        Class<?> key = getMappingKey(MyConfig.class);
        Map<String, Object> inner = new HashMap<>();
        inner.put(specialPrefix, instance);
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(key, inner);
        setInternalMappings(outer);
        MyConfig result = config.getConfigMapping(MyConfig.class, specialPrefix);
        assertSame(instance, result, "Prefix containing spaces, dots, hyphens and underscores must be handled");
    }

    @Test
    void getConfigMapping_typeMismatch_throwsClassCastException() throws Exception {
        OtherConfig otherInstance = mock(OtherConfig.class);
        // outer map keyed by MyConfig's mapping class
        Class<?> key = getMappingKey(MyConfig.class);
        Map<String, Object> inner = new HashMap<>();
        // store a different type
        inner.put("mismatch.prefix", otherInstance);
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(key, inner);
        setInternalMappings(outer);
        ClassCastException ex = assertThrows(ClassCastException.class, () -> config.getConfigMapping(MyConfig.class, "mismatch.prefix"));
        assertTrue(ex.getMessage().contains(MyConfig.class.getSimpleName()), "Exception message should contain the requested type name");
    }

    @Test
    void getConfigMapping_nullMappingObjectTreatedAsMissing() throws Exception {
        Class<?> key = getMappingKey(MyConfig.class);
        Map<String, Object> inner = new HashMap<>();
        // explicit null value
        inner.put("null.value.prefix", null);
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(key, inner);
        setInternalMappings(outer);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(MyConfig.class, "null.value.prefix"));
        assertTrue(ex.getMessage().contains("mappingPrefixNotFound"), "Null value should be treated as missing prefix");
    }

    @Test
    void getConfigMapping_typePresentEmptyInnerMap() throws Exception {
        Class<?> key = getMappingKey(MyConfig.class);
        // no prefixes at all
        Map<String, Object> emptyInner = new HashMap<>();
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(key, emptyInner);
        setInternalMappings(outer);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(MyConfig.class, "nonexistent"));
        assertTrue(ex.getMessage().contains("mappingPrefixNotFound"), "When inner map is empty, any prefix must result in mappingPrefixNotFound");
    }

    @Test
    void getConfigMapping_nullTypeAndNullPrefix_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getConfigMapping(null, null));
        assertTrue(ex.getMessage().contains("type"), "NPE should be caused by dereferencing a null type");
    }
}