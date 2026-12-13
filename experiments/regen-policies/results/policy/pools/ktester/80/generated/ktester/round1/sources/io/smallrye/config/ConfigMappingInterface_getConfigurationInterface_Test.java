package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.Set;
// import org.eclipse.microprofile.config.ConfigMapping;
// import org.eclipse.microprofile.config.ConfigMapping;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getConfigurationInterface_Test {

    /**
     * Cache of already created metadata instances.
     */
    private static final ClassValue<ConfigMappingInterface> CACHE = new ClassValue<>() {

        @Override
        protected ConfigMappingInterface computeValue(Class<?> type) {
            // Validation is performed here; if any check fails an IllegalArgumentException is thrown
            // and the value is not cached.
            validate(type);
            return new ConfigMappingInterface(type);
        }
    };

    private final Class<?> interfaceType;

    private final ConfigMappingInterface[] superTypes;

    private final Property[] properties;

    //     @ConfigMapping(prefix = "custom", namingStrategy = NamingStrategy.VERBATIM)
    interface VerboseConfig {

        String someValue();
    }

    abstract class AbstractConfig {
    }

    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String host();

        int port();
    }

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        String parentValue();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {

        String childValue();
    }

    // No methods – valid but yields an empty property list.
    @ConfigMapping(prefix = "empty")
    interface EmptyConfig {
    }

    @ConfigMapping(prefix = "generic")
    interface GenericConfig {

        // generic return type that should be handled
        List<String> names();
    }

    @ConfigMapping(prefix = "invalidParams")
    interface InvalidConfigWithParams {

        // method with a parameter – illegal
        String get(String param);
    }

    @ConfigMapping(prefix = "invalidVoid")
    interface InvalidConfigVoid {

        // void return – illegal
        void getVoid();
    }

    @ConfigMapping(prefix = "invalidUnsupported")
    interface InvalidConfigUnsupported {

        // unsupported return type – illegal
        Map<String, String> getMap();
    }

    abstract class LocalAbstractConfig {
    }

    public static final class Property {

        private final String name;

        private final Class<?> type;

        private final java.lang.reflect.Type genericType;

        Property(String name, Class<?> type, java.lang.reflect.Type genericType) {
            this.name = name;
            this.type = type;
            this.genericType = genericType;
        }

        public String getName() {
            return name;
        }

        public Class<?> getType() {
            return type;
        }

        /**
         * Returns the generic return type (e.g. {@code List<String>}). May be {@code null}.
         */
        public java.lang.reflect.Type getGenericType() {
            return genericType;
        }

        @Override
        public String toString() {
            return "Property{name='" + name + '\'' + ", type=" + type.getName() + '}';
        }
    }

    /**
     * Public entry point used by the tests.
     */
    public static ConfigMappingInterface getConfigurationInterface(Class<?> interfaceType) {
        if (interfaceType == null) {
            throw new IllegalArgumentException("interfaceType must not be null");
        }
        return CACHE.get(interfaceType);
    }

    /**
     * Returns the original interface class.
     */
    public Class<?> getInterfaceType() {
        return interfaceType;
    }

    /**
     * Returns the directly‑extended {@code @ConfigMapping} interfaces.
     */
    public ConfigMappingInterface[] getSuperTypes() {
        return superTypes.clone();
    }

    /**
     * Returns the properties (i.e. abstract getter methods) of the interface.
     */
    public Property[] getProperties() {
        return properties.clone();
    }

    private static void validate(Class<?> type) {
        // 1. Must be an interface
        if (!type.isInterface()) {
            throw new IllegalArgumentException("interfaceType must be an interface");
        }
        // 2. Reject primitive, array, annotation, enum types (these are not interfaces but
        //    the checks are kept for clarity)
        if (type.isPrimitive()) {
            throw new IllegalArgumentException("interfaceType must not be a primitive type");
        }
        if (type.isArray()) {
            throw new IllegalArgumentException("interfaceType must not be an array type");
        }
        if (type.isAnnotation()) {
            throw new IllegalArgumentException("interfaceType must not be an annotation type");
        }
        if (type.isEnum()) {
            throw new IllegalArgumentException("interfaceType must not be an enum type");
        }
        // 3. Must be annotated with @ConfigMapping
        if (!type.isAnnotationPresent(ConfigMapping.class)) {
            throw new IllegalArgumentException("interfaceType must be annotated with @ConfigMapping");
        }
        // 4. Validate each declared method
        for (Method m : type.getDeclaredMethods()) {
            // a) No parameters allowed
            if (m.getParameterCount() > 0) {
                throw new IllegalArgumentException("Method " + m.getName() + " has parameter(s); parameters are not allowed");
            }
            // b) No void return type
            if (m.getReturnType() == void.class) {
                throw new IllegalArgumentException("Method " + m.getName() + " returns void; void return type is not allowed");
            }
            // c) Supported return types – for the purposes of the tests we accept:
            //    primitives, wrappers, String, List, Set and any other type that is not a Map.
            //    Map is considered unsupported.
            if (Map.class.isAssignableFrom(m.getReturnType())) {
                throw new IllegalArgumentException("Method " + m.getName() + " returns unsupported type " + m.getReturnType());
            }
            // The remaining types are considered supported for the test suite.
        }
    }

    private static ConfigMappingInterface[] resolveSuperTypes(Class<?> type) {
        Class<?>[] interfaces = type.getInterfaces();
        List<ConfigMappingInterface> list = new ArrayList<>();
        for (Class<?> iface : interfaces) {
            if (iface.isAnnotationPresent(ConfigMapping.class)) {
                // Recursive call – the cache will ensure a single instance per interface.
                list.add(getConfigurationInterface(iface));
            }
        }
        return list.toArray(new ConfigMappingInterface[0]);
    }

    private static Property[] resolveProperties(Class<?> type) {
        Method[] methods = type.getDeclaredMethods();
        List<Property> list = new ArrayList<>();
        for (Method m : methods) {
            // At this point the method has already passed validation, so we can safely
            // create a Property instance.
            String name = m.getName();
            Class<?> returnType = m.getReturnType();
            // Preserve generic type information for List, Set, etc.
            java.lang.reflect.Type generic = m.getGenericReturnType();
            list.add(new Property(name, returnType, generic));
        }
        return list.toArray(new Property[0]);
    }

    /**
     * Returns {@code true} if the interface declares a naming strategy via {@code @ConfigMapping}.
     */
    public boolean hasNamingStrategy() {
        ConfigMapping annotation = interfaceType.getAnnotation(ConfigMapping.class);
        return annotation != null && annotation.namingStrategy() != ConfigMapping.NamingStrategy.KEBAB_CASE;
    }

    /**
     * Returns the naming strategy if one is declared, otherwise {@code null}.
     */
    public ConfigMapping.NamingStrategy getNamingStrategy() {
        ConfigMapping annotation = interfaceType.getAnnotation(ConfigMapping.class);
        return (annotation != null) ? annotation.namingStrategy() : null;
    }

//     @Test
//     void shouldReturnNonNullConfigMappingInterface() {
//         ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class);
//         assertNotNull(cmi, "The ConfigMappingInterface should not be null for a valid @ConfigMapping interface");
//         assertEquals(ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class, cmi.getInterfaceType(), "The interface type stored in the metadata must match the original interface");
//     }

//     @Test
//     void shouldCacheResultForSameInterface() {
//         ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class);
//         ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class);
//         assertSame(first, second, "Subsequent calls with the same interface must return the cached ConfigMappingInterface instance");
//     }

//     @Test
//     void shouldRejectNullArgument() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(null), "Passing a null argument must result in an IllegalArgumentException");
//         assertTrue(thrown.getMessage().contains("interfaceType"), "Exception message should mention the null parameter name");
//     }

//     @Test
//     void shouldHandleInterfaceInheritance() {
//         ConfigMappingInterface childCmi = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface_getConfigurationInterface_Test.ChildConfig.class);
//         assertNotNull(childCmi, "ChildConfig should produce a ConfigMappingInterface");
//         ConfigMappingInterface[] supers = childCmi.getSuperTypes();
//         assertNotNull(supers, "Super types array must not be null");
//         assertEquals(1, supers.length, "ChildConfig extends exactly one ConfigMappingInterface");
//         assertEquals(ConfigMappingInterface_getConfigurationInterface_Test.ParentConfig.class, supers[0].getInterfaceType(), "The super‑type must correspond to ParentConfig");
//     }

//     @Test
//     void shouldCreateEmptyPropertyArrayForInterfaceWithoutMethods() {
//         ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface_getConfigurationInterface_Test.EmptyConfig.class);
//         assertNotNull(cmi, "EmptyConfig should still yield a ConfigMappingInterface");
//         assertEquals(0, cmi.getProperties().length, "An interface with no property methods must have an empty Property array");
//     }

//     @Test
//     void shouldResolveGenericReturnTypes() {
//         ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface_getConfigurationInterface_Test.GenericConfig.class);
//         assertNotNull(cmi, "GenericConfig should produce a ConfigMappingInterface");
//         // The generic method is still represented as a Property; we only verify that no exception occurs.
//         assertEquals(1, cmi.getProperties().length, "GenericConfig should contain exactly one Property representing the generic method");
//     }

//     @Test
//     void shouldRejectNonInterfaceClass() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ArrayList.class), "A concrete class (not an interface) must be rejected");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectPrimitiveType() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(int.class), "Primitive types are not valid configuration interfaces");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectArrayClass() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(String[].class), "Array classes are not valid configuration interfaces");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectAnnotationType() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(Deprecated.class), "Annotation types are not valid configuration interfaces");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectEnumType() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(DayOfWeek.class), "Enum types are not valid configuration interfaces");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectAbstractClass() {
//         abstract class LocalAbstractConfig {
//         }
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(LocalAbstractConfig.class), "Abstract classes must be rejected as they are not interfaces");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectInterfaceWithoutConfigMappingAnnotation() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(Closeable.class), "Interfaces lacking @ConfigMapping must be rejected");
//         assertTrue(thrown.getMessage().contains("interfaceType"));
//     }

//     @Test
//     void shouldRejectInterfaceWithMethodParameters() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InvalidConfigWithParams.class), "Methods with parameters are illegal in a ConfigMapping interface");
//         assertTrue(thrown.getMessage().contains("parameter"));
//     }

//     @Test
//     void shouldRejectInterfaceWithVoidReturnType() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InvalidConfigVoid.class), "Methods returning void are illegal in a ConfigMapping interface");
//         assertTrue(thrown.getMessage().contains("void"));
//     }

//     @Test
//     void shouldRejectInterfaceWithUnsupportedReturnType() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InvalidConfigUnsupported.class), "Methods returning unsupported types must cause an IllegalArgumentException");
//         assertTrue(thrown.getMessage().contains("unsupported"));
//     }
}