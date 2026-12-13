package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMapping_Test {

    class NotAConfigMapping {
    }

    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    @ConfigMapping(prefix = "server")
    public interface ServerNested {

        Map<String, Environment> environments();

        Log log();

        Optional<Ssl> ssl();

        List<App> apps();

        interface Environment {

            String host();

            int port();
        }

        interface Log {

            String level();
        }

        interface Ssl {

            boolean enabled();
        }

        interface App {

            String name();

            String version();
        }
    }

    interface Environment {

        String host();

        int port();
    }

    interface Log {

        String level();
    }

    interface Ssl {

        boolean enabled();
    }

    interface App {

        String name();

        String version();
    }

    @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
    }

    /**
     * No @ConfigMapping / @ConfigProperties annotation – should be rejected.
     */
    public interface NoAnnotationConfig {

        String foo();
    }

    /**
     * Interface with a method that has parameters – illegal for config mappings.
     */
    @ConfigMapping(prefix = "invalid")
    public interface InvalidSignatureConfig {

        String validGetter();

        // Illegal: method with a parameter.
        String withParam(String param);
    }

    /**
     * Simple, correctly annotated config mapping interface.
     */
    @ConfigMapping(prefix = "simple")
    public interface SimpleConfig {

        String name();

        int size();
    }

    /**
     * Child interface that inherits from SimpleConfig and adds another property.
     */
    @ConfigMapping(prefix = "child")
    public interface ChildConfig extends SimpleConfig {

        boolean enabled();
    }

    /**
     * Interface containing a default method – default methods must be ignored.
     */
    @ConfigMapping(prefix = "default")
    public interface DefaultMethodConfig {

        String value();

        default String defaultGreeting() {
            return "hello";
        }
    }

    /**
     * Package‑private (non‑public) config mapping interface – should cause IllegalArgumentException.
     */
    @ConfigMapping(prefix = "nonpublic")
    interface NonPublicConfig {

        String hidden();
    }

    @Test
    void getConfigMapping_simpleInterface() {
        // The @ConfigMapping interface defined below.
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Server.class);
        assertNotNull(mapping, "Mapping must not be null for a valid @ConfigMapping interface");
        assertEquals(Server.class, mapping.getInterfaceType(), "Returned ConfigMappingInterface should wrap the original interface type");
    }

    @Test
    void getConfigMapping_nestedInterfaces() {
        ConfigMappingInterface root = ConfigMappingLoader.getConfigMapping(ServerNested.class);
        assertNotNull(root, "Root mapping must not be null");
        List<ConfigMappingInterface> nested = root.getNested();
        assertEquals(4, nested.size(), "ServerNested must expose exactly four nested mappings");
        // Collect the interface types of the nested mappings for easier assertions.
        List<Class<?>> nestedTypes = nested.stream().map(ConfigMappingInterface::getInterfaceType).toList();
        assertTrue(nestedTypes.contains(ServerNested.Environment.class), "Nested type Environment missing");
        assertTrue(nestedTypes.contains(ServerNested.Log.class), "Nested type Log missing");
        assertTrue(nestedTypes.contains(ServerNested.Ssl.class), "Nested type Ssl missing");
        assertTrue(nestedTypes.contains(ServerNested.App.class), "Nested type App missing");
    }

    @Test
    void getConfigMapping_invalidClassThrows() {
        // A plain class that is *not* annotated with @ConfigMapping or @ConfigProperties.
        class NotAConfigMapping {
        }
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NotAConfigMapping.class), "Calling getConfigMapping on a non‑config‑mapping type must throw IllegalArgumentException");
    }

    @Test
    void testGetConfigMapping_NullInput() {
        // Null argument must result in NPE (the method does not accept null).
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMapping(null), "Calling getConfigMapping with null should throw NullPointerException");
    }

    @Test
    void testGetConfigMapping_NonInterface() {
        // java.lang.String is a concrete class, not an interface.
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(String.class), "Providing a non‑interface class must throw IllegalArgumentException");
    }

    @Test
    void testGetConfigMapping_InterfaceWithoutConfigPropertiesAnnotation() {
        // Interface has no @ConfigMapping nor @ConfigProperties annotation.
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NoAnnotationConfig.class), "Interface without required annotation must be rejected");
    }

    @Test
    void testGetConfigMapping_InterfaceWithInvalidMethodSignature() {
        // Interface contains a method with parameters – illegal for config mappings.
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(InvalidSignatureConfig.class), "Interface with method having parameters must cause IllegalArgumentException");
    }

    @Test
    void testGetConfigMapping_ValidInterface_Simple() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
        assertNotNull(mapping, "Valid simple config mapping must produce a non‑null ConfigMappingInterface");
        assertEquals(SimpleConfig.class, mapping.getInterfaceType(), "Returned mapping should wrap the SimpleConfig interface");
    }

    @Test
    void testGetConfigMapping_ValidInterface_WithInheritance() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ChildConfig.class);
        assertNotNull(mapping, "ChildConfig (inherits from SimpleConfig) must produce a non‑null mapping");
        assertEquals(ChildConfig.class, mapping.getInterfaceType(), "Returned mapping should wrap the ChildConfig interface");
        // Verify that inherited methods are present (e.g., host()).
        assertDoesNotThrow(() -> mapping.getClass().getMethod("host"), "Inherited getter 'host' should be available on the proxy");
    }

    @Test
    void testGetConfigMapping_ValidInterface_WithDefaultMethod() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(DefaultMethodConfig.class);
        assertNotNull(mapping, "Interface with default method must still be loadable");
        assertEquals(DefaultMethodConfig.class, mapping.getInterfaceType(), "Returned mapping should wrap the DefaultMethodConfig interface");
        // The default method itself should not be part of the mapping metadata.
        assertThrows(NoSuchMethodException.class, () -> mapping.getClass().getMethod("defaultGreeting"), "Default methods must be ignored by the loader");
    }

    @Test
    void testGetConfigMapping_CachingBehavior() throws Exception {
        // First call – forces generation of the implementation class.
        ConfigMappingInterface first = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
        assertNotNull(first, "First call must return a mapping");
        // Second call – should reuse the cached implementation class.
        ConfigMappingInterface second = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
        assertNotNull(second, "Second call must also return a mapping");
        // Use reflection to access the package‑private static method getConfigMappingClass.
        Method getClassMethod = ConfigMappingLoader.class.getDeclaredMethod("getConfigMappingClass", Class.class);
        getClassMethod.setAccessible(true);
        Class<?> implClassFirst = (Class<?>) getClassMethod.invoke(null, SimpleConfig.class);
        Class<?> implClassSecond = (Class<?>) getClassMethod.invoke(null, SimpleConfig.class);
        assertSame(implClassFirst, implClassSecond, "Implementation class must be cached – subsequent calls should return the same Class object");
    }

    @Test
    void testGetConfigMapping_NonPublicInterface() {
        // Package‑private interface – loader should reject it.
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NonPublicConfig.class), "Non‑public interfaces must cause IllegalArgumentException");
    }
}
