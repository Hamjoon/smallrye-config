package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ConfigMappingInterface_getConfigurationInterface_Test {

    // Only one definition of UnannotatedConfig is needed.
    interface UnannotatedConfig {

        String foo();
    }

//     interface UnannotatedConfig {

        String foo();
    }

    // Only one definition of UnannotatedConfig is needed.
//     interface UnannotatedConfig {

        String foo();
    }

    interface LocalUnannotatedConfig {

        String foo();
    }

//     interface LocalUnannotatedConfig {

        String foo();
    }

    // Unannotated interface – should cause validation failures when used.
//     interface UnannotatedConfig {

        String foo();
    }

    // Another unannotated interface used locally inside a test method.
//     interface LocalUnannotatedConfig {

        String foo();
    }

    /**
     * Simple {@code @ConfigMapping} interface used for the tests.
     */
    @ConfigMapping(prefix = "test")
    interface SimpleConfig {

        String host();

        int port();
    }

    /**
     * Simple POJO without any config‑mapping support – used for unsupported type tests.
     */
    static class CustomObj {
    }

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        String parentProp();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {

        int childProp();
    }

    interface NonConfigInterface {

        String something();
    }

    @ConfigMapping(prefix = "invalid")
    interface ChildExtendingNonConfig extends NonConfigInterface {

        int another();
    }

    @ConfigMapping(prefix = "generic")
    interface GenericConfig<T> {

        T value();
    }

    @ConfigMapping(prefix = "duplicate")
    interface InterfaceWithDuplicateNames {

        @WithName("app.port")
        int port();

        // default naming also maps to "app.port"
        int getPort();
    }

    @ConfigMapping(prefix = "static")
    interface InterfaceWithStaticMethod {

        static String foo() {
            return "bar";
        }

        String value();
    }

    @ConfigMapping(prefix = "default")
    interface InterfaceWithDefaultMethod {

        default String hello() {
            return "world";
        }

        String value();
    }

    @ConfigMapping(prefix = "params")
    interface InterfaceWithParameters {

        String getValue(String key);
    }

    @ConfigMapping(prefix = "void")
    interface InterfaceReturningVoid {

        void doSomething();
    }

    @ConfigMapping(prefix = "unsupported")
    interface InterfaceWithUnsupportedReturn {

        java.util.Date date();
    }

    @ConfigMapping(prefix = "badname")
    interface InterfaceWithEmptyWithName {

        @WithName("")
        String empty();
    }

    @ConfigMapping(prefix = "baddefault")
    interface InterfaceWithBadDefault {

        @WithDefault("not-a-number")
        int count();
    }

    @ConfigMapping(prefix = "badarray")
    interface InterfaceWithUnsupportedArray {

        CustomObj[] values();
    }

    @ConfigMapping(prefix = "badoptional")
    interface InterfaceWithUnsupportedOptional {

        Optional<CustomObj> maybe();
    }

//     interface LocalUnannotatedConfig {

        String foo();
    }

    @Test
    void getConfigurationInterface_nullParameter_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(null));
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void getConfigurationInterface_returnsMetadata() {
        ConfigMappingInterface metadata = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(metadata, "Metadata should not be null");
        assertEquals(SimpleConfig.class, metadata.getInterfaceType(), "Returned metadata must reference the original interface type");
        assertNotNull(metadata.getProperties(), "Properties array must not be null");
        assertEquals(2, metadata.getProperties().length, "SimpleConfig defines exactly two properties");
        assertEquals(NamingStrategy.VERBATIM, metadata.getNamingStrategy(), "Default naming strategy should be VERBATIM");
    }

    @Test
    void getConfigurationInterface_isCached() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertSame(first, second, "Subsequent calls for the same class must return the cached instance");
    }

    @Test
    void getConfigurationInterface_nonInterfaceClass_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(String.class));
        assertTrue(thrown.getMessage().contains("interface"));
    }

    @Test
    void getConfigurationInterface_unannotatedInterface_throwsException() {
        interface LocalUnannotatedConfig {

            String foo();
        }
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(LocalUnannotatedConfig.class));
        assertTrue(thrown.getMessage().contains("@ConfigMapping"));
    }

    @Test
    void getConfigurationInterface_inheritance_containsSuperTypes() {
        ConfigMappingInterface childMeta = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(childMeta, "Metadata for ChildConfig must not be null");
        assertEquals(ChildConfig.class, childMeta.getInterfaceType());
        ConfigMappingInterface[] supers = childMeta.getSuperTypes();
        assertNotNull(supers, "Super types array must not be null");
        assertTrue(supers.length > 0, "ChildConfig should have at least one super type");
        boolean foundParent = false;
        for (ConfigMappingInterface sup : supers) {
            if (sup.getInterfaceType() == ParentConfig.class) {
                foundParent = true;
                break;
            }
        }
        assertTrue(foundParent, "ParentConfig must be present in the super‑type metadata");
    }

    @Test
    void getConfigurationInterface_methodWithParameters_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithParameters.class));
        assertTrue(thrown.getMessage().contains("parameters"));
    }

    @Test
    void getConfigurationInterface_staticMethod_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithStaticMethod.class));
        assertTrue(thrown.getMessage().contains("static"));
    }

    @Test
    void getConfigurationInterface_defaultMethod_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithDefaultMethod.class));
        assertTrue(thrown.getMessage().contains("default"));
    }

    @Test
    void getConfigurationInterface_voidReturn_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceReturningVoid.class));
        assertTrue(thrown.getMessage().contains("void"));
    }

    @Test
    void getConfigurationInterface_unsupportedReturnType_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithUnsupportedReturn.class));
        assertTrue(thrown.getMessage().contains("unsupported"));
    }

    @Test
    void getConfigurationInterface_duplicatePropertyNames_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithDuplicateNames.class));
        assertTrue(thrown.getMessage().contains("duplicate"));
    }

    @Test
    void getConfigurationInterface_inheritanceFromNonConfigMapping_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ChildExtendingNonConfig.class));
        assertTrue(thrown.getMessage().contains("ConfigMapping"));
    }

    @Test
    void getConfigurationInterface_genericInterface_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(GenericConfig.class));
        assertTrue(thrown.getMessage().contains("generic"));
    }

    @Test
    void getConfigurationInterface_invalidWithNameValue_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithEmptyWithName.class));
        assertTrue(thrown.getMessage().contains("WithName"));
    }

    @Test
    void getConfigurationInterface_invalidWithDefaultConversion_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithBadDefault.class));
        assertTrue(thrown.getMessage().contains("default"));
    }

    @Test
    void getConfigurationInterface_unsupportedArrayComponent_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithUnsupportedArray.class));
        assertTrue(thrown.getMessage().contains("array"));
    }

    @Test
    void getConfigurationInterface_unsupportedOptionalComponent_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithUnsupportedOptional.class));
        assertTrue(thrown.getMessage().contains("Optional"));
    }

    @Test
    void getConfigurationInterface_cachingIdentityForDifferentInterface() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        assertSame(first, second, "Repeated look‑ups for ParentConfig must return the same instance");
    }
}