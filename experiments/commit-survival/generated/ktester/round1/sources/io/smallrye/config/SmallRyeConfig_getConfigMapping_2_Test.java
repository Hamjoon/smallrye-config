import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// import org.eclipse.microprofile.config.ConfigException;
// import org.eclipse.microprofile.config.inject.ConfigMapping;
// import org.eclipse.microprofile.config.inject.WithDefault;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class SmallRyeConfig_getConfigMapping_2_Test {

    // the instance under test
//     private SmallRyeConfig config;

    // mock that records validation calls
//     private ConfigValidator validatorMock;

    class UnregisteredConfig {
    }

//     class UnregisteredConfig {
    }

    /**
     * Simple config‑mapping interface used by the tests.
     */
//     @ConfigMapping(prefix = "my")
    interface MyConfig {

        // property: my.name
        String name();

        // property: my.number (default 42)
//         @WithDefault("42")
//         int number();
    }

    /**
     * Another config‑mapping interface with a different prefix.
     */
//     @ConfigMapping(prefix = "other")
    interface OtherConfig {

        String something();
    }

    /**
     * Dummy config‑mapping interface for generic tests.
     */
//     @ConfigMapping(prefix = "dummy")
    interface DummyConfig {

        String value();
    }

    // No behaviour needed for the test.
//     static class PlainObject implements ConfigMappingObject {
    }

    /**
     * Implementation of {@link ConfigMappingClassMapper} that returns a predefined result.
     */
//     static class MapperObject implements ConfigMappingClassMapper {

        private final Object result;

        MapperObject(Object result) {
            this.result = result;
        }

//         @Override
//         public Object map() {
//             return result;
//         }
    }

//     class UnregisteredConfig {
    }

    /**
     * Creates a fresh {@link SmallRyeConfig} and injects a mock {@link ConfigValidator}.
     */
    @BeforeEach
    void setUp() {
        // Build a minimal config – we do not need any config sources for these tests.
//         config = new SmallRyeConfigBuilder().addDefaultInterceptors().build();
        // Mock the validator and inject it.
//         validatorMock = mock(ConfigValidator.class);
        setPrivateField(config, "configValidator", validatorMock);
        // Initialise the mappings map to an empty mutable map.
//         setPrivateField(config, "mappings", new HashMap<Class<?>, Map<String, ConfigMappingObject>>());
    }

    /**
     * Helper that builds a {@link SmallRyeConfig} with the given sources and mappings.
     */
//     private SmallRyeConfig buildConfig(List<MapBackedConfigSource> sources, Class<?>... mappingClasses) {
//         // ensure default interceptors are present
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().addDefaultInterceptors();
//         // add the supplied config sources
//         for (MapBackedConfigSource src : sources) {
//             builder.withSources(src);
//         }
//         // register each mapping class – the builder API provides a `withMapping` method
//         for (Class<?> mappingClass : mappingClasses) {
//             builder.withMapping(mappingClass);
//         }
//         return builder.build();
//     }

    /**
     * Helper that injects a value into a private field using reflection.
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

    /**
     * Registers a mapping for the given type/prefix pair.
     *
     * @param type
     * 		the config‑mapping interface class
     * @param prefix
     * 		the prefix under which the object is stored
     * @param obj
     * 		the {@link ConfigMappingObject} instance
     */
//     private void registerMapping(Class<?> type, String prefix, ConfigMappingObject obj) {
//         Map<Class<?>, Map<String, ConfigMappingObject>> outer = getMappings();
//         Map<String, ConfigMappingObject> inner = outer.computeIfAbsent(type, k -> new HashMap<>());
//         inner.put(prefix, obj);
//     }

//     @Test
//     void whenNoMappingRegistered_thenThrowsMappingNotFound() {
//         // No mappings are registered at all.
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultInterceptors().build();
//         // The method must fail with the mapping‑not‑found exception.
//         assertThrows(RuntimeException.class, () -> cfg.getConfigMapping(MyConfig.class, "my"));
//     }

//     @Test
//     void whenMappingExistsButPrefixDoesNotMatch_thenThrowsPrefixNotFound() {
//         // Register a mapping whose prefix is "my".
//         SmallRyeConfig cfg = buildConfig(List.of(), SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class);
//         // Ask for the same type but with a different prefix – we expect the prefix‑not‑found exception.
//         assertThrows(RuntimeException.class, () -> cfg.getConfigMapping(MyConfig.class, "different"));
//     }

//     @Test
//     void whenMappingExistsAndPrefixMatches_thenReturnsMappingInstance() {
//         // Provide the underlying properties that the mapping will read.
//         MapBackedConfigSource source = KeyValuesConfigSource.config("my.name", "hello", "my.number", "123");
//         // Build the config with the source and the mapping class.
//         SmallRyeConfig cfg = buildConfig(List.of(source), SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class);
//         // Retrieve the mapping using the exact prefix defined on the interface.
//         MyConfig mapping = cfg.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class, "my");
//         // Verify that the mapping proxy returns the expected values.
//         assertEquals("hello", mapping.name());
//         assertEquals(123, mapping.number());
//     }

//     @Test
//     void getConfigMappingViaConvenienceMethod_callsTwoArgVersion() {
//         // This test demonstrates that the one‑argument overload delegates to the two‑argument version.
//         // The behaviour is already covered by the previous tests, so we only need a light sanity check.
//         SmallRyeConfig cfg = buildConfig(List.of(KeyValuesConfigSource.config("my.name", "world")), SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class);
//         // The no‑prefix overload should resolve the prefix from the @ConfigMapping annotation.
//         MyConfig mapping = cfg.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class);
//         assertEquals("world", mapping.name());
//     }

    /**
     * -----------------------------------------------------------------------
     *  1. Prefix null handling – the method should delegate to the one‑arg overload.
     * -----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("When prefix is null, delegate to getConfigMapping(type)")
//     void whenPrefixIsNull_thenDelegatesToOneArgVersion() {
//         // Spy the config so we can stub the one‑arg method.
//         SmallRyeConfig spy = spy(config);
//         // sentinel result
//         Object sentinel = new Object();
//         doReturn(sentinel).when(spy).getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class);
//         // Call the two‑arg overload with a null prefix.
//         Object result = spy.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class, null);
//         // Verify delegation and result.
//         verify(spy, times(1)).getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.MyConfig.class);
//         assertSame(sentinel, result, "The result should be the sentinel returned by the one‑arg method");
//     }

    /**
     * -----------------------------------------------------------------------
     *  2. Type not registered – expect mapping‑not‑found exception.
     * -----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("When type is not registered, throws mappingNotFound")
//     void whenTypeNotRegistered_thenThrowsMappingNotFound() {
//         // No entry for UnregisteredConfig in the mappings map.
//         class UnregisteredConfig {
//         }
//         ConfigException ex = assertThrows(ConfigException.class, () -> config.getConfigMapping(UnregisteredConfig.class, "some.prefix"));
//         assertTrue(ex.getMessage().contains("UnregisteredConfig"), "Exception message should contain the missing type name");
//     }

    /**
     * -----------------------------------------------------------------------
     *  3. Prefix not registered for a known type – expect prefix‑not‑found exception.
     * -----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("When prefix is missing for a known type, throws mappingPrefixNotFound")
//     void whenPrefixMissingForKnownType_thenThrowsPrefixNotFound() {
//         // Register a mapping for DummyConfig with prefix "existing".
//         PlainObject dummyObj = new PlainObject();
//         Map<String, ConfigMappingObject> inner = new HashMap<>();
//         inner.put("existing", dummyObj);
//         ((Map<Class<?>, Map<String, ConfigMappingObject>>) (getMappings())).put(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, inner);
//         ConfigException ex = assertThrows(ConfigException.class, () -> config.getConfigMapping(DummyConfig.class, "missing"));
//         assertTrue(ex.getMessage().contains("missing"), "Exception message should contain the missing prefix");
//     }

    /**
     * -----------------------------------------------------------------------
     *  4. Mapping is a plain ConfigMappingObject – should be returned after validation.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Plain ConfigMappingObject is returned unchanged")
    void whenMappingIsPlainObject_thenReturnedAfterValidation() {
        PlainObject plain = new PlainObject();
        registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "plain.prefix", plain);
        Object result = config.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "plain.prefix");
        // Verify validator was called with the raw object.
        verify(validatorMock, times(1)).validateMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "plain.prefix", plain);
        assertSame(plain, result, "The plain object should be returned directly");
    }

    /**
     * -----------------------------------------------------------------------
     *  5. Mapping implements ConfigMappingClassMapper – its map() result should be returned.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("ConfigMappingClassMapper.map() result is returned")
    void whenMappingIsClassMapper_thenMapResultReturned() {
        Object mappedResult = new Object();
        MapperObject mapper = new MapperObject(mappedResult);
        registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "mapper.prefix", mapper);
        Object result = config.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "mapper.prefix");
        // Verify validator received the mapped result, not the mapper itself.
        verify(validatorMock, times(1)).validateMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "mapper.prefix", mappedResult);
        assertSame(mappedResult, result, "The result of map() should be returned");
    }

    /**
     * -----------------------------------------------------------------------
     *  6. Validator is invoked exactly once with correct arguments.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Validator.validateMapping is invoked once with correct parameters")
    void validatorIsInvokedOnce() {
        PlainObject obj = new PlainObject();
        registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "valid.prefix", obj);
        config.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "valid.prefix");
        // In‑order verification to ensure no other interactions.
        InOrder inOrder = inOrder(validatorMock);
        inOrder.verify(validatorMock).validateMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "valid.prefix", obj);
        inOrder.verifyNoMoreInteractions();
    }

    /**
     * -----------------------------------------------------------------------
     *  7. Validator throws an exception – it must propagate.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Exception from validator propagates")
    void whenValidatorThrows_thenExceptionPropagates() {
        PlainObject obj = new PlainObject();
        registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "bad.prefix", obj);
        doThrow(new IllegalStateException("validation failed")).when(validatorMock).validateMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "bad.prefix", obj);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getConfigMapping(DummyConfig.class, "bad.prefix"));
        assertEquals("validation failed", ex.getMessage());
    }

    /**
     * -----------------------------------------------------------------------
     *  8. Result is cast to the requested generic type.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Returned object is cast to the requested type")
    void resultIsCastedToRequestedType() {
        // Create an object that implements DummyConfig.
        DummyConfig impl = new DummyConfig() {

            @Override
            public String value() {
                return "impl";
            }
        };
        registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "iface.prefix", impl);
        DummyConfig result = config.getConfigMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "iface.prefix");
        assertSame(impl, result);
        assertEquals("impl", result.value());
    }

    /**
     * -----------------------------------------------------------------------
     *  9. Null type argument – expect NPE.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Null type argument causes NullPointerException")
    void whenTypeIsNull_thenThrowsNPE() {
        assertThrows(NullPointerException.class, () -> config.getConfigMapping(null, "any.prefix"));
    }

    /**
     * -----------------------------------------------------------------------
     * 10. Mapping object type mismatch – ClassCastException after validation.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Type mismatch after validation results in ClassCastException")
    void whenMappingObjectTypeMismatch_thenClassCastException() {
        // Register a plain object that does NOT implement DummyConfig.
        PlainObject obj = new PlainObject();
        registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "mismatched.prefix", obj);
        // Validation succeeds (no exception from mock).
        assertThrows(ClassCastException.class, () -> config.getConfigMapping(DummyConfig.class, "mismatched.prefix"));
    }

    /**
     * -----------------------------------------------------------------------
     * 11. Mapper throws exception – it must propagate unchanged.
     * -----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Exception thrown by mapper.map() propagates")
//     void whenMapperThrows_thenExceptionPropagates() {
//         ConfigMappingClassMapper badMapper = mock(ConfigMappingClassMapper.class);
//         when(badMapper.map()).thenThrow(new IllegalStateException("mapper failed"));
//         registerMapping(SmallRyeConfig_getConfigMapping_2_Test.DummyConfig.class, "exception.prefix", badMapper);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getConfigMapping(DummyConfig.class, "exception.prefix"));
//         assertEquals("mapper failed", ex.getMessage());
//     }

    /**
     * -----------------------------------------------------------------------
     * 12. Invalid (non‑config‑mapping) type – getConfigMappingClass should reject it.
     * -----------------------------------------------------------------------
     */
    @Test
    @DisplayName("Non‑config‑mapping type causes IllegalArgumentException")
    void whenInvalidType_thenIllegalArgumentException() {
        // String.class is not a @ConfigMapping interface.
        assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(String.class, "any.prefix"));
    }

    /**
     * Returns the internal mappings map (used only by the test class).
     */
//     @SuppressWarnings("unchecked")
//     private Map<Class<?>, Map<String, ConfigMappingObject>> getMappings() {
//         try {
//             Field f = SmallRyeConfig.class.getDeclaredField("mappings");
//             f.setAccessible(true);
//             return ((Map<Class<?>, Map<String, ConfigMappingObject>>) (f.get(config)));
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }
}