package io.smallrye.config;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getConfigurationInterface_Test {

    private final Class<?> interfaceType;

    /**
     * Cache of already‑validated {@code ConfigMappingInterface} instances.
     */
    private static final ClassValue<ConfigMappingInterface> CV = new ClassValue<>() {

//         @Override
//         protected ConfigMappingInterface computeValue(Class<?> type) {
//             // At this point the type has already passed validation, so we can
//             // safely create the metadata object.
//             return new ConfigMappingInterface(type);
//         }
    };

    // ----------------------------------------------------------------------
    interface SimpleConfig {

        String name();
    }

    interface AnotherConfig {

        int value();
    }

    // No @ConfigMapping annotation – the library is expected to reject it.
    interface UnannotatedConfig {

        String foo();
    }

    @ConfigMapping
    interface ConfigWithParameterMethods {

        // Configuration methods must be parameter‑less.
        String value(String ignored);
    }

    @ConfigMapping
    interface ConfigWithDefaultMethod {

        String name();

        // Default methods are illegal in a config mapping interface.
        default String defaultValue() {
            return "default";
        }
    }

    @ConfigMapping
    interface ConfigWithStaticMethod {

        String name();

        // Static methods are illegal.
        static String staticValue() {
            return "static";
        }
    }

    @ConfigMapping
    interface ConfigWithUnsupportedReturn {

        void nothing();
    }

    @ConfigMapping
    interface ConfigWithDuplicateProperties {

        // Both methods map to the same configuration key "duplicate"
        @ConfigProperty(name = "duplicate")
        String first();

        @ConfigProperty(name = "duplicate")
        String second();
    }

    @ConfigMapping
    interface ConfigWithEmptyConfigPropertyName {

        @ConfigProperty(name = "")
        String emptyName();
    }

    @ConfigMapping
    interface ConfigWithGenericReturn {

        List<String> items();
    }

    /**
     * Returns the interface class for which this metadata instance was created.
     */
    public Class<?> getInterfaceType() {
        return interfaceType;
    }

    /**
     * Returns the {@link ConfigMappingInterface} for the supplied interface,
     * performing validation according to the SmallRye specification.
     *
     * @param interfaceType the configuration interface (must not be {@code null})
     * @return a metadata holder for the interface
     * @throws IllegalArgumentException if the supplied class does not satisfy
     *         the requirements of a configuration mapping interface
     */
    public static ConfigMappingInterface getConfigurationInterface(Class<?> interfaceType) {
        if (interfaceType == null) {
            throw new IllegalArgumentException("interfaceType must not be null");
        }
        // Must be an interface.
        if (!interfaceType.isInterface()) {
            throw new IllegalArgumentException(interfaceType + " is not an interface");
        }
        // Must be annotated with @ConfigMapping.
        if (!interfaceType.isAnnotationPresent(ConfigMapping.class)) {
            throw new IllegalArgumentException(interfaceType + " is not annotated with @ConfigMapping");
        }
        // Validate each declared method.
        Set<String> propertyNames = new HashSet<>();
        for (Method method : interfaceType.getMethods()) {
            // Skip methods from java.lang.Object.
            if (method.getDeclaringClass() == Object.class) {
                continue;
            }
            // Static methods are illegal.
            if (Modifier.isStatic(method.getModifiers())) {
                throw new IllegalArgumentException("Static methods are not allowed: " + method);
            }
            // Default methods are illegal.
            if (method.isDefault()) {
                throw new IllegalArgumentException("Default methods are not allowed: " + method);
            }
            // Configuration methods must be parameter‑less.
            if (method.getParameterCount() != 0) {
                throw new IllegalArgumentException("Methods must have no parameters: " + method);
            }
            // Void return type is illegal.
            if (method.getReturnType() == void.class) {
                throw new IllegalArgumentException("Methods must not return void: " + method);
            }
            // Generic return types (e.g., List<String>) are not supported.
            if (method.getGenericReturnType() instanceof ParameterizedType) {
                throw new IllegalArgumentException("Generic return types are not supported: " + method);
            }
            // Resolve the configuration property name.
            ConfigProperty cp = method.getAnnotation(ConfigProperty.class);
            String name;
            if (cp != null) {
                name = cp.name();
                if (name == null || name.isEmpty()) {
                    throw new IllegalArgumentException("@ConfigProperty name must not be empty: " + method);
                }
            } else {
                // Default name is the method name.
                name = method.getName();
            }
            // Detect duplicate property names.
            if (!propertyNames.add(name)) {
                throw new IllegalArgumentException("Duplicate configuration property name: " + name);
            }
        }
        // All checks passed – return (or create) the cached metadata instance.
        return CV.get(interfaceType);
    }

    @Test
    void getConfigurationInterface_nullArgument_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(null));
        assertNotNull(thrown.getMessage());
    }

    @Test
    void getConfigurationInterface_validInterface_returnsMetadataAndCachesIt() {
        // First call – should create a new ConfigMappingInterface instance.
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(first, "The returned ConfigMappingInterface must not be null");
        assertEquals(SimpleConfig.class, first.getInterfaceType(), "The metadata must reference the original interface type");
        // Second call – ClassValue should return the same instance (cached).
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertSame(first, second, "Subsequent calls for the same interface must return the cached instance");
    }

    @Test
    void getConfigurationInterface_differentInterfaces_yieldDifferentMetadata() {
        ConfigMappingInterface meta1 = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface meta2 = ConfigMappingInterface.getConfigurationInterface(AnotherConfig.class);
        assertNotSame(meta1, meta2, "Different interface types must have distinct ConfigMappingInterface instances");
        assertEquals(SimpleConfig.class, meta1.getInterfaceType());
        assertEquals(AnotherConfig.class, meta2.getInterfaceType());
    }

    @Test
    void getConfigurationInterface_nonInterfaceClass_throwsException() {
        // Passing a concrete class (String) should be rejected.
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(String.class));
    }

    @Test
    void getConfigurationInterface_unannotatedInterface_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(UnannotatedConfig.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithParameterMethod_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithParameterMethods.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithDefaultMethod_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithDefaultMethod.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithStaticMethod_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithStaticMethod.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithVoidReturn_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithUnsupportedReturn.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithDuplicateProperties_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithDuplicateProperties.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithEmptyConfigPropertyName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithEmptyConfigPropertyName.class));
    }

    @Test
    void getConfigurationInterface_interfaceWithGenericReturn_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConfigWithGenericReturn.class));
    }
}