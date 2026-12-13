package io.smallrye.config;

import static io.smallrye.config.ConfigMappingLoader.ensureLoaded;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
/* Import the inner class that represents the generated implementation */
import io.smallrye.config.ConfigMappingLoader.ConfigMappingImplementation;
// import org.eclipse.microprofile.config.ConfigMapping;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_ensureLoaded_Test {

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
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

    @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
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
        }
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    /**
     * A simple, valid {@code @ConfigMapping} interface used for the
     * {@code ensureLoaded_normalCase} and caching tests.
     */
    @ConfigMapping(prefix = "valid")
    public interface ValidConfigMapping {

        String name();

        int timeout();
    }

    /**
     * An abstract class annotated with {@code @ConfigMapping}. The loader
     * must reject this because it cannot generate a concrete implementation.
     */
    @ConfigMapping(prefix = "abstract")
    public abstract static class AbstractConfigMapping {

        public abstract String value();
    }

    /**
     * Verify that calling {@code ensureLoaded} twice for the same type returns the same
     * {@link ConfigMappingImplementation} instance (i.e. the cache works).
     */
    @Test
    void cacheReturnsSameImplementation() {
        ConfigMappingImplementation first = ensureLoaded(Server.class);
        ConfigMappingImplementation second = ensureLoaded(Server.class);
        assertSame(first, second, "ensureLoaded should return the cached implementation");
    }

    /**
     * The implementation class generated for a {@code @ConfigMapping} interface must have a public
     * no‑argument constructor so that the configuration system can instantiate it.
     */
    @Test
    void implementationHasPublicNoArgsConstructor() throws Exception {
        ConfigMappingImplementation impl = ensureLoaded(Server.class);
        Class<?> implClass = impl.implementation();
        // The class should be concrete (not abstract) and have a public no‑args constructor.
        assertFalse(implClass.isInterface(), "Implementation should not be an interface");
        assertFalse(java.lang.reflect.Modifier.isAbstract(implClass.getModifiers()), "Implementation should not be abstract");
        // Verify constructor existence and accessibility.
        assertDoesNotThrow(() -> implClass.getDeclaredConstructor(), "Implementation class must have a public no‑args constructor");
    }

    /**
     * Passing a type that is not a {@code @ConfigMapping} (e.g. a class annotated with
     * {@code @ConfigProperties}) must result in an {@link IllegalArgumentException}.
     */
    @Test
    void rejectNonConfigMappingTypes() {
        assertThrows(IllegalArgumentException.class, () -> ensureLoaded(ServerProperties.class), "Non‑@ConfigMapping types should cause IllegalArgumentException");
    }

    /**
     * Ensure that a nested configuration interface hierarchy is correctly loaded and cached.
     */
    @Test
    void nestedConfigMappingIsLoaded() {
        // Load the top‑level interface; this should also load all nested interfaces.
        ConfigMappingImplementation top = ensureLoaded(ServerNested.class);
        assertNotNull(top, "Top‑level implementation must not be null");
        // Verify that nested metadata can be discovered via the public API.
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerNested.class);
        assertTrue(metadata.stream().anyMatch(m -> m.getInterfaceType() == ServerNested.Environment.class), "Nested Environment should be discovered");
        assertTrue(metadata.stream().anyMatch(m -> m.getInterfaceType() == ServerNested.Log.class), "Nested Log should be discovered");
        assertTrue(metadata.stream().anyMatch(m -> m.getInterfaceType() == ServerNested.Ssl.class), "Nested Ssl should be discovered");
        assertTrue(metadata.stream().anyMatch(m -> m.getInterfaceType() == ServerNested.App.class), "Nested App should be discovered");
    }

    /**
     * Normal case – a valid {@code @ConfigMapping} interface should load successfully.
     */
    @Test
    @DisplayName("ensureLoaded – normal case (valid @ConfigMapping)")
    void ensureLoaded_normalCase() {
        ConfigMappingImplementation impl = ensureLoaded(ValidConfigMapping.class);
        assertNotNull(impl, "Implementation must not be null for a valid config‑mapping");
        // The implementation class itself must be non‑null.
        assertNotNull(impl.implementation(), "Generated implementation class must be non‑null");
    }

    /**
     * Caching – two successive calls with the same type must return the exact same instance.
     */
    @Test
    @DisplayName("ensureLoaded – caching behaviour")
    void ensureLoaded_caching() {
        ConfigMappingImplementation first = ensureLoaded(ValidConfigMapping.class);
        ConfigMappingImplementation second = ensureLoaded(ValidConfigMapping.class);
        assertSame(first, second, "Second call should return the cached ConfigMappingImplementation");
    }

    /**
     * Passing {@code null} should result in a {@link NullPointerException}.
     */
    @Test
    @DisplayName("ensureLoaded – null input")
    void ensureLoaded_nullInput() {
        assertThrows(NullPointerException.class, () -> ensureLoaded(null), "Null argument must cause NullPointerException");
    }

    /**
     * Supplying a class that is not a {@code @ConfigMapping} (e.g. {@code String}) must be rejected.
     */
    @Test
    @DisplayName("ensureLoaded – invalid (non‑config‑mapping) class")
    void ensureLoaded_invalidClass_nonMapping() {
        assertThrows(IllegalArgumentException.class, () -> ensureLoaded(String.class), "Non‑config‑mapping class should cause IllegalArgumentException");
    }

    /**
     * Supplying an abstract class annotated with {@code @ConfigMapping} must be rejected.
     */
    @Test
    @DisplayName("ensureLoaded – abstract @ConfigMapping class")
    void ensureLoaded_invalidClass_abstract() {
        assertThrows(IllegalArgumentException.class, () -> ensureLoaded(AbstractConfigMapping.class), "Abstract @ConfigMapping class should cause IllegalArgumentException");
    }

    /**
     * Primitive types are not valid config‑mapping keys and must be rejected.
     */
    @Test
    @DisplayName("ensureLoaded – primitive type")
    void ensureLoaded_primitiveType() {
        assertThrows(IllegalArgumentException.class, () -> ensureLoaded(int.class), "Primitive types must cause IllegalArgumentException");
    }

    /**
     * Array types are not supported as config‑mapping interfaces.
     */
    @Test
    @DisplayName("ensureLoaded – array type")
    void ensureLoaded_arrayType() {
        assertThrows(IllegalArgumentException.class, () -> ensureLoaded(String[].class), "Array types must cause IllegalArgumentException");
    }
}