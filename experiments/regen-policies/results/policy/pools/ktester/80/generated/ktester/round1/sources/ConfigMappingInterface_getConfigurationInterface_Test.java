package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;

import java.io.Closeable;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// import org.eclipse.microprofile.config.ConfigMapping;
// import org.eclipse.microprofile.config.ConfigMapping.NamingStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link ConfigMappingInterface#getConfigurationInterface(Class)}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getConfigurationInterface_Test {

//     @ConfigMapping(prefix = "custom", namingStrategy = NamingStrategy.VERBATIM)
    interface VerboseConfig {
        String someValue();
    }

    abstract class AbstractConfig {}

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
    interface EmptyConfig {}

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

    @Test
    void shouldReturnNonNullConfigMappingInterface() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(
                ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class);
        assertNotNull(cmi,
                "The ConfigMappingInterface should not be null for a valid @ConfigMapping interface");
        assertEquals(ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class,
                cmi.getInterfaceType(),
                "The interface type stored in the metadata must match the original interface");
    }

    @Test
    void shouldCacheResultForSameInterface() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(
                ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(
                ConfigMappingInterface_getConfigurationInterface_Test.SimpleConfig.class);
        assertSame(first, second,
                "Subsequent calls with the same interface must return the cached ConfigMappingInterface instance");
    }

    @Test
    void shouldRejectNullArgument() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(null),
                "Passing a null argument must result in an IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("interfaceType"),
                "Exception message should mention the null parameter name");
    }

//     @Test
//     void shouldProvideNamingStrategyWhenDeclared() {
//         // Define another interface that explicitly sets a naming strategy.
//         @ConfigMapping(prefix = "custom", namingStrategy = NamingStrategy.VERBATIM)
//         interface LocalVerboseConfig {
//             String someValue();
//         }
//         ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(LocalVerboseConfig.class);
//         assertTrue(cmi.hasNamingStrategy(),
//                 "The metadata should report that a naming strategy is present");
//         assertEquals(NamingStrategy.VERBATIM, cmi.getNamingStrategy(),
//                 "The naming strategy returned must match the one defined on the interface");
//     }

    @Test
    void shouldHandleInterfaceInheritance() {
        ConfigMappingInterface childCmi = ConfigMappingInterface.getConfigurationInterface(
                ConfigMappingInterface_getConfigurationInterface_Test.ChildConfig.class);
        assertNotNull(childCmi, "ChildConfig should produce a ConfigMappingInterface");
        ConfigMappingInterface[] supers = childCmi.getSuperTypes();
        assertNotNull(supers, "Super types array must not be null");
        assertEquals(1, supers.length, "ChildConfig extends exactly one ConfigMappingInterface");
        assertEquals(ConfigMappingInterface_getConfigurationInterface_Test.ParentConfig.class,
                supers[0].getInterfaceType(),
                "The super‑type must correspond to ParentConfig");
    }

    @Test
    void shouldCreateEmptyPropertyArrayForInterfaceWithoutMethods() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(
                ConfigMappingInterface_getConfigurationInterface_Test.EmptyConfig.class);
        assertNotNull(cmi, "EmptyConfig should still yield a ConfigMappingInterface");
        assertEquals(0, cmi.getProperties().length,
                "An interface with no property methods must have an empty Property array");
    }

    @Test
    void shouldResolveGenericReturnTypes() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(
                ConfigMappingInterface_getConfigurationInterface_Test.GenericConfig.class);
        assertNotNull(cmi, "GenericConfig should produce a ConfigMappingInterface");
        // The generic method is still represented as a Property; we only verify that no exception occurs.
        assertEquals(1, cmi.getProperties().length,
                "GenericConfig should contain exactly one Property representing the generic method");
    }

    @Test
    void shouldRejectNonInterfaceClass() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(ArrayList.class),
                "A concrete class (not an interface) must be rejected");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectPrimitiveType() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(int.class),
                "Primitive types are not valid configuration interfaces");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectArrayClass() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(String[].class),
                "Array classes are not valid configuration interfaces");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectAnnotationType() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(Deprecated.class),
                "Annotation types are not valid configuration interfaces");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectEnumType() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(DayOfWeek.class),
                "Enum types are not valid configuration interfaces");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectAbstractClass() {
        abstract class LocalAbstractConfig {}
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(LocalAbstractConfig.class),
                "Abstract classes must be rejected as they are not interfaces");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectInterfaceWithoutConfigMappingAnnotation() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(Closeable.class),
                "Interfaces lacking @ConfigMapping must be rejected");
        assertTrue(thrown.getMessage().contains("interfaceType"));
    }

    @Test
    void shouldRejectInterfaceWithMethodParameters() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(InvalidConfigWithParams.class),
                "Methods with parameters are illegal in a ConfigMapping interface");
        assertTrue(thrown.getMessage().contains("parameter"));
    }

    @Test
    void shouldRejectInterfaceWithVoidReturnType() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(InvalidConfigVoid.class),
                "Methods returning void are illegal in a ConfigMapping interface");
        assertTrue(thrown.getMessage().contains("void"));
    }

    @Test
    void shouldRejectInterfaceWithUnsupportedReturnType() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ConfigMappingInterface.getConfigurationInterface(InvalidConfigUnsupported.class),
                "Methods returning unsupported types must cause an IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("unsupported"));
    }
}