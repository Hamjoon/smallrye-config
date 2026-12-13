package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigMapping_2_Test {

    private SmallRyeConfig config;

    /**
     * A class without a {@code @ConfigMapping} / {@code @ConfigProperties}
     * annotation – used to trigger the *mapping not found* branch.
     */
    static class NoMapping {
    }

    // Types referenced only for the "null mappings" scenario.
    static class ConfigM {
    }

    /* --------------------------------------------------------------------- */
    static class ConfigB {
    }

    /* --------------------------------------------------------------------- */
    @ConfigMapping(prefix = "my")
    interface MyConfig {

        String name();

        List<Integer> numbers();
    }

    @ConfigMapping(prefix = "a")
    interface ConfigA {

        String foo();
    }

    @ConfigMapping(prefix = "valid")
    interface ConfigC {

        String value();
    }

    @ConfigMapping(prefix = "plain.prefix")
    interface ConfigD {

        String data();
    }

    @ConfigMapping(prefix = "mapper.prefix")
    interface ConfigE {

        String data();
    }

    @ConfigMapping(prefix = "valid.prefix")
    interface ConfigF {

        String data();
    }

    @ConfigMapping(prefix = "null.mapper.prefix")
    interface ConfigG {

        String data();
    }

    @ConfigMapping(prefix = "wrong.type.prefix")
    interface ConfigH {

        String data();
    }

    @ConfigMapping(prefix = "exception.mapper.prefix")
    interface ConfigJ {

        String data();
    }

    @ConfigMapping(prefix = "")
    interface ConfigK {

        String data();
    }

    @ConfigMapping(prefix = "   ")
    interface ConfigL {

        String data();
    }

    @ConfigMapping(prefix = "some.prefix")
    interface ConfigMMapping {

        String data();
    }

    @ConfigMapping(prefix = "valid.prefix")
    interface ConfigN {

        String data();
    }

    @ConfigMapping(prefix = "valid.prefix")
    interface ConfigO {

        String data();
    }

    @ConfigMapping(prefix = "null.value.prefix")
    interface ConfigP {

        String data();
    }

    @BeforeEach
    void setupBeforeEach() {
        /* Build a configuration that contains the properties required by the
         * {@link MyConfig} mapping. The builder automatically discovers the
         * mapping because the interface is annotated with {@code @ConfigMapping}.
         */
        config = new SmallRyeConfigBuilder().withSources(config("my.name", "hello"), config("my.numbers", "1,2,3")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        var f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Very small {@link ConfigSource} implementation used by the tests.
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getConfigMapping_happyPath() {
        MyConfig mapping = config.getConfigMapping(MyConfig.class, "my");
        assertNotNull(mapping);
        assertEquals("hello", mapping.name());
        List<Integer> expected = List.of(1, 2, 3);
        assertEquals(expected, mapping.numbers());
    }

    @Test
    void getConfigMapping_mappingNotFound() {
        assertThrows(RuntimeException.class, () -> config.getConfigMapping(ConfigB.class, "any"));
    }

    @Test
    void getConfigMapping_prefixNotFound() {
        assertThrows(RuntimeException.class, () -> config.getConfigMapping(MyConfig.class, "unknown"));
    }

    @Test
    void getConfigMapping_prefixIsNull_delegatesToSingleArg() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("a.foo", "bar")).build();
        SmallRyeConfig spy = Mockito.spy(real);
        ConfigA expected = spy.getConfigMapping(ConfigA.class);
        ConfigA result = spy.getConfigMapping(ConfigA.class, null);
        assertSame(expected, result, "When prefix is null the method must delegate to getConfigMapping(Class)");
    }

    @Test
    void getConfigMapping_typeNotPresentInMappings_throwsMappingNotFound() throws Exception {
        SmallRyeConfig emptyMappingsConfig = new SmallRyeConfigBuilder().build();
        setPrivateField(emptyMappingsConfig, "mappings", Collections.emptyMap());
        assertThrows(RuntimeException.class, () -> emptyMappingsConfig.getConfigMapping(ConfigB.class, "some.prefix"));
    }

    @Test
    void getConfigMapping_prefixMissing_throwsMappingPrefixNotFound() throws Exception {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("valid.value", "x")).build();
        assertThrows(RuntimeException.class, () -> cfg.getConfigMapping(ConfigC.class, "missing.prefix"));
    }

    @Test
    void getConfigMapping_plainConfigMappingObject_isReturned() throws Exception {
        ConfigMappingObject plainObject = Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("plain.prefix", plainObject);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigD.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        Object result = cfg.getConfigMapping(ConfigD.class, "plain.prefix");
        assertSame(plainObject, result);
    }

    @Test
    void getConfigMapping_ConfigMappingClassMapper_mapInvoked() throws Exception {
        ConfigE mappedInstance = Mockito.mock(ConfigE.class);
        ConfigMappingClassMapper mapper = Mockito.mock(ConfigMappingClassMapper.class);
        Mockito.when(mapper.map()).thenReturn(mappedInstance);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("mapper.prefix", (ConfigMappingObject) mapper);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigE.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        ConfigE result = cfg.getConfigMapping(ConfigE.class, "mapper.prefix");
        assertSame(mappedInstance, result);
        Mockito.verify(mapper).map();
    }

    @Test
    void getConfigMapping_validationFailure_propagatesException() throws Exception {
        ConfigMappingObject mappingObject = Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("valid.prefix", mappingObject);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigF.class), inner);
        ConfigValidator validator = Mockito.mock(ConfigValidator.class);
        // ConfigValidationException expects an array of Problem instances
        Mockito.doThrow(new ConfigValidationException(new ConfigValidationException.Problem[0])).when(validator).validateMapping(Mockito.any(), Mockito.anyString(), Mockito.any());
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", validator);
        assertThrows(ConfigValidationException.class, () -> cfg.getConfigMapping(ConfigF.class, "valid.prefix"));
    }

    @Test
    void getConfigMapping_mapperReturnsNull_returnsNull() throws Exception {
        ConfigMappingClassMapper mapper = Mockito.mock(ConfigMappingClassMapper.class);
        Mockito.when(mapper.map()).thenReturn(null);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("null.mapper.prefix", (ConfigMappingObject) mapper);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigG.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        ConfigG result = cfg.getConfigMapping(ConfigG.class, "null.mapper.prefix");
        assertNull(result);
    }

    @Test
    void getConfigMapping_mapperReturnsWrongType_throwsClassCastException() throws Exception {
        Object wrong = new Object();
        ConfigMappingClassMapper mapper = Mockito.mock(ConfigMappingClassMapper.class);
        Mockito.when(mapper.map()).thenReturn(wrong);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("wrong.type.prefix", (ConfigMappingObject) mapper);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigH.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        assertThrows(ClassCastException.class, () -> cfg.getConfigMapping(ConfigH.class, "wrong.type.prefix"));
    }

    @Test
    void getConfigMapping_mapperThrowsRuntimeException_propagates() throws Exception {
        ConfigMappingClassMapper mapper = Mockito.mock(ConfigMappingClassMapper.class);
        Mockito.when(mapper.map()).thenThrow(new IllegalStateException("boom"));
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("exception.mapper.prefix", (ConfigMappingObject) mapper);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigJ.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getConfigMapping(ConfigJ.class, "exception.mapper.prefix"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getConfigMapping_emptyStringPrefix_isHandledLikeAnyOtherKey() throws Exception {
        ConfigMappingObject mappingObject = Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("", mappingObject);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigK.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        Object result = cfg.getConfigMapping(ConfigK.class, "");
        assertSame(mappingObject, result);
    }

    @Test
    void getConfigMapping_nullType_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getConfigMapping(null, "any.prefix"));
    }

    @Test
    void getConfigMapping_whitespacePrefix_notFound() {
        assertThrows(RuntimeException.class, () -> config.getConfigMapping(ConfigL.class, "   "));
    }

    @Test
    void getConfigMapping_nullMappingsField_throwsNullPointerException() throws Exception {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", null);
        assertThrows(NullPointerException.class, () -> cfg.getConfigMapping(ConfigM.class, "some.prefix"));
    }

    @Test
    void getConfigMapping_nullConfigValidator_throwsNullPointerException() throws Exception {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("valid.prefix", "value")).build();
        setPrivateField(cfg, "configValidator", null);
        assertThrows(NullPointerException.class, () -> cfg.getConfigMapping(ConfigN.class, "valid.prefix"));
    }

    @Test
    void getConfigMapping_validatorThrowsUncheckedException_propagates() throws Exception {
        ConfigMappingObject mappingObject = Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("valid.prefix", mappingObject);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigO.class), inner);
        ConfigValidator validator = Mockito.mock(ConfigValidator.class);
        Mockito.doThrow(new IllegalArgumentException("bad arg")).when(validator).validateMapping(Mockito.any(), Mockito.anyString(), Mockito.any());
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", validator);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cfg.getConfigMapping(ConfigO.class, "valid.prefix"));
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void getConfigMapping_nullValueInMapping_throwsPrefixNotFound() throws Exception {
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("null.value.prefix", null);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = new HashMap<>();
        mappings.put(ConfigMappingLoader.getConfigMappingClass(ConfigP.class), inner);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        setPrivateField(cfg, "mappings", mappings);
        setPrivateField(cfg, "configValidator", Mockito.mock(ConfigValidator.class));
        assertThrows(RuntimeException.class, () -> cfg.getConfigMapping(ConfigP.class, "null.value.prefix"));
    }

    @Test
    void getConfigMapping_nullTypeAndNullPrefix_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getConfigMapping(null, null));
    }
}
