package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.eclipse.microprofile.config.inject.ConfigProperties;

class ConfigMappingLoader_getConfigMappingsMetadata_Test {

    interface Environment {

        String host();

        int port();
    }

    interface Log {

        boolean enabled();
    }

    interface Ssl {

        java.util.Optional<String> keystore();
    }

    interface App {

        String name();
    }

    interface ServerParentNested {
    }

    interface ServerChildNested {
    }

    interface CommonConfig {

        java.util.Optional<String> commonTest();

        UserConfig user();
    }

    interface GlobalConfig extends CommonConfig {

        java.util.Optional<String> globalTest();
    }

    interface UserConfig {

        java.util.Optional<String> name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        java.util.Optional<String> keystore();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        java.util.Optional<String> keystore();
    }

//     interface App {

        String name();
    }

//     interface ServerParentNested {
    }

//     interface ServerParentNested {
    }

//     interface ServerChildNested {
    }

//     interface ServerChildNested {
    }

//     interface CommonConfig {

        java.util.Optional<String> commonTest();

        UserConfig user();
    }

//     interface GlobalConfig extends CommonConfig {

        java.util.Optional<String> globalTest();
    }

//     interface UserConfig {

        java.util.Optional<String> name();
    }

//     interface CommonConfig {

        java.util.Optional<String> commonTest();

        UserConfig user();
    }

//     interface GlobalConfig extends CommonConfig {

        java.util.Optional<String> globalTest();
    }

//     interface UserConfig {

        java.util.Optional<String> name();
    }

    /* -------------------------------------------------------------
     *  Simple @ConfigMapping interface (no nested, no super‑type)
     * ------------------------------------------------------------- */
    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    /* -------------------------------------------------------------
     *  Class annotated with @ConfigProperties – treated as ConfigMappingClass
     * ------------------------------------------------------------- */
    @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
    }

    /* -------------------------------------------------------------
     *  Interface with nested types
     * ------------------------------------------------------------- */
    public interface ServerNested {

        java.util.Map<String, Environment> environments();

        Log log();

        java.util.Optional<Ssl> ssl();

        java.util.List<App> apps();

        interface Environment {

            String host();

            int port();
        }

        interface Log {

            boolean enabled();
        }

        interface Ssl {

            java.util.Optional<String> keystore();
        }

        interface App {

            String name();
        }
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        java.util.Optional<String> keystore();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        java.util.Optional<String> keystore();
    }

//     interface App {

        String name();
    }

    /* -------------------------------------------------------------
     *  Interface that extends another @ConfigMapping interface (super‑type)
     * ------------------------------------------------------------- */
    interface ServerParent {

        ServerParentNested parentNested();

        interface ServerParentNested {
        }
    }

//     interface ServerParentNested {
    }

//     interface ServerParentNested {
    }

    interface ServerChild extends ServerParent {

        ServerChildNested childNested();

        interface ServerChildNested {
        }
    }

//     interface ServerChildNested {
    }

//     interface ServerChildNested {
    }

    /* -------------------------------------------------------------
     *  Complex hierarchy with multiple nested interfaces
     * ------------------------------------------------------------- */
    interface MyConfig {

        GlobalConfig global();

        interface CommonConfig {

            java.util.Optional<String> commonTest();

            UserConfig user();
        }

        interface GlobalConfig extends CommonConfig {

            java.util.Optional<String> globalTest();
        }

        interface UserConfig {

            java.util.Optional<String> name();
        }
    }

//     interface CommonConfig {

        java.util.Optional<String> commonTest();

        UserConfig user();
    }

//     interface GlobalConfig extends CommonConfig {

        java.util.Optional<String> globalTest();
    }

//     interface UserConfig {

        java.util.Optional<String> name();
    }

//     interface CommonConfig {

        java.util.Optional<String> commonTest();

        UserConfig user();
    }

//     interface GlobalConfig extends CommonConfig {

        java.util.Optional<String> globalTest();
    }

//     interface UserConfig {

        java.util.Optional<String> name();
    }

    /* -------------------------------------------------------------
     *  Simple @ConfigMapping interface (no nested, no super‑type)
     * ------------------------------------------------------------- */
    @Test
    void simpleConfigMappingInterface() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(Server.class);
        List<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toList());
        // The list must contain exactly the Server interface (no nested types)
        assertEquals(1, types.size(), "Expected only the Server interface");
        assertTrue(types.contains(Server.class), "Server interface should be present");
    }

    /* -------------------------------------------------------------
     *  Interface with nested types
     * ------------------------------------------------------------- */
    @Test
    void interfaceWithNestedTypes() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerNested.class);
        Set<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toSet());
        // Expected types: the root interface and its four nested interfaces
        assertTrue(types.contains(ServerNested.class), "Root interface missing");
        assertTrue(types.contains(ServerNested.Environment.class), "Nested Environment missing");
        assertTrue(types.contains(ServerNested.Log.class), "Nested Log missing");
        assertTrue(types.contains(ServerNested.Ssl.class), "Nested Ssl missing");
        assertTrue(types.contains(ServerNested.App.class), "Nested App missing");
        assertEquals(5, types.size(), "Exactly five interfaces should be discovered");
    }

    /* -------------------------------------------------------------
     *  Interface that extends another @ConfigMapping interface (super‑type)
     * ------------------------------------------------------------- */
    @Test
    void interfaceWithSuperTypeAndNested() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerChild.class);
        Set<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toSet());
        // Expected: child, child nested, parent, parent nested
        assertTrue(types.contains(ServerChild.class), "Child interface missing");
        assertTrue(types.contains(ServerChild.ServerChildNested.class), "Child nested missing");
        assertTrue(types.contains(ServerParent.class), "Parent interface missing");
        assertTrue(types.contains(ServerParent.ServerParentNested.class), "Parent nested missing");
        assertEquals(4, types.size(), "Exactly four interfaces should be discovered");
    }

    /* -------------------------------------------------------------
     *  Complex hierarchy with multiple nested interfaces
     * ------------------------------------------------------------- */
    @Test
    void complexNestedHierarchy() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(MyConfig.class);
        Set<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toSet());
        // All interfaces defined inside MyConfig must be present
        assertTrue(types.contains(MyConfig.class), "MyConfig root missing");
        assertTrue(types.contains(MyConfig.GlobalConfig.class), "GlobalConfig missing");
        assertTrue(types.contains(MyConfig.CommonConfig.class), "CommonConfig missing");
        assertTrue(types.contains(MyConfig.UserConfig.class), "UserConfig missing");
        assertEquals(4, types.size(), "Exactly four interfaces should be discovered");
    }

    /* -------------------------------------------------------------
     *  Class annotated with @ConfigProperties – treated as ConfigMappingClass
     * ------------------------------------------------------------- */
    @Test
    void classBasedConfigMapping() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerProperties.class);
        Set<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toSet());
        // For a class, the metadata type is the class itself (ConfigMappingClass)
        assertTrue(types.contains(ServerProperties.class), "ServerProperties class metadata missing");
        // The loader may also return additional synthetic metadata entries; we only assert that at least the class is present.
        assertTrue(types.size() >= 1, "At least the ServerProperties class should be present");
    }

    /* -------------------------------------------------------------
     *  Verify that the returned list is immutable (copyOf)
     * ------------------------------------------------------------- */
    @Test
    void returnedListIsImmutable() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(Server.class);
        assertThrows(UnsupportedOperationException.class, () -> metadata.add(null), "The list returned by getConfigMappingsMetadata should be immutable");
    }
}