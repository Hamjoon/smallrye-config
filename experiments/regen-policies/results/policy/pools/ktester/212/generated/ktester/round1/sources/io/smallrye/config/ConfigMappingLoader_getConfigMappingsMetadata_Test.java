import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.inject.ConfigProperties;
// import org.eclipse.microprofile.config.inject.ConfigMapping;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMappingsMetadata_Test {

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

    interface ServerParentNested {
    }

//     interface ServerParentNested {
    }

    interface ServerChildNested {
    }

//     interface ServerChildNested {
    }

    /* ---------------------------------------------------------------------- */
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

//     interface ServerParentNested {
    }

//     interface ServerParentNested {
    }

//     interface ServerChildNested {
    }

//     interface ServerChildNested {
    }

    interface InterfaceOnly {
    }

    static class EnumOnly {
    }

    // Simple reusable interfaces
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

    /* ---------------------------------------------------------------------- */
    @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
    }

//     @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    /* ---------------------------------------------------------------------- */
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

    /* ---------------------------------------------------------------------- */
    interface ServerParent {

        ServerParentNested parentNested();

        interface ServerParentNested {
        }
    }

//     interface ServerParentNested {
    }

//     interface ServerParentNested {
    }

    // top‑level version – not used directly but kept for completeness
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

    // top‑level version – not used directly but kept for completeness
//     interface ServerChildNested {
    }

    /* ---------------------------------------------------------------------- */
    static class ClassWithoutMappings {
    }

//     interface InterfaceOnly {
    }

    static class ClassOnly {
    }

    static class ClassOnlyNoConfigMapping {
    }

    static class ClassWithRecursiveInterface {
    }

    interface RecursiveInterface {
    }

    interface InterfaceAndClass {
    }

    interface InterfaceFromClass {
    }

    interface InterfaceWithSuperAndNested {
    }

    interface InterfaceWithSuperOnly {
    }

    interface InterfaceWithNestedOnly {
    }

    interface InterfaceWithNullNested {
    }

    interface InterfaceWithNullSuper {
    }

    static class InvalidInterface {
    }

    static abstract class AbstractOnly {
    }

    static class ClassLevel1 {
    }

    static class ClassLevel2 {
    }

    interface InterfaceLevel1 {
    }

    interface InterfaceLevel2 {
    }

    static class CyclicClassA {
    }

    interface CyclicInterfaceB {
    }

//     @Test
//     void simpleConfigMappingInterface() {
//         // Server is a @ConfigMapping interface without nested types.
//         List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(Server.class);
//         // The list must contain exactly one element – the ConfigMappingInterface for Server.
//         assertEquals(1, metadata.size(), "Expected only the top‑level mapping");
//         ConfigMappingMetadata first = metadata.get(0);
//         assertTrue(first instanceof ConfigMappingInterface, "Metadata should be a ConfigMappingInterface");
//         assertEquals(Server.class, ((ConfigMappingInterface) first).getInterfaceType(), "The interface type stored in the metadata must be Server.class");
//     }

//     @Test
//     void interfaceWithNestedMappings() {
//         // ServerNested declares several nested configuration interfaces.
//         List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerNested.class);
//         // Expected elements: the top‑level interface + its four nested interfaces.
//         List<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toList());
//         assertTrue(types.contains(ServerNested.class), "Top‑level interface must be present");
//         assertTrue(types.contains(ServerNested.Environment.class), "Nested Environment must be present");
//         assertTrue(types.contains(ServerNested.Log.class), "Nested Log must be present");
//         assertTrue(types.contains(ServerNested.Ssl.class), "Nested Ssl must be present");
//         assertTrue(types.contains(ServerNested.App.class), "Nested App must be present");
//         // No super‑type is involved, therefore the size must be exactly 5.
//         assertEquals(5, types.size(), "Exactly five mapping types are expected");
//     }

//     @Test
//     void interfaceExtendingAnotherMappingInterface() {
//         // ServerChild extends ServerParent – both have their own nested types.
//         List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerChild.class);
//         List<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toList());
//         // Verify presence of the four relevant interfaces.
//         assertTrue(types.contains(ServerChild.class), "Child interface must be present");
//         assertTrue(types.contains(ServerChild.ServerChildNested.class), "Child's nested type must be present");
//         assertTrue(types.contains(ServerParent.class), "Parent interface must be present");
//         assertTrue(types.contains(ServerParent.ServerParentNested.class), "Parent's nested type must be present");
//         // The list should contain exactly these four entries.
//         assertEquals(4, types.size(), "Exactly four mapping types are expected");
//     }

//     @Test
//     void classAnnotatedWithConfigProperties() {
//         // ServerProperties is a concrete class @ConfigProperties.
//         // The loader should create a ConfigMappingClass for it and also the generated
//         // configuration interface (which itself is a ConfigMappingInterface).
//         List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerProperties.class);
//         // At least one ConfigMappingClass must be present.
//         long classCount = metadata.stream().filter(m -> m instanceof ConfigMappingLoader.ConfigMappingClass).count();
//         assertTrue(classCount >= 1, "A ConfigMappingClass should be generated for ServerProperties");
//         // The generated interface type is obtained via the ConfigMappingClass#getClassBytes()
//         // indirectly through the recursive call inside the method under test.
//         // We simply assert that the list also contains a ConfigMappingInterface whose
//         // interface type is not the original class (i.e., the generated one).
//         long interfaceCount = metadata.stream().filter(m -> m instanceof ConfigMappingInterface).count();
//         assertTrue(interfaceCount >= 1, "The generated configuration interface should also be present");
//     }

//     @Test
//     void NoMappingsFound() {
//         try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
//             MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
//             mi.when(() -> ConfigMappingInterface.getConfigurationInterface(ClassWithoutMappings.class)).thenReturn(null);
//             mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(ClassWithoutMappings.class)).thenReturn(null);
//             List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(ClassWithoutMappings.class);
//             assertNotNull(result);
//             assertEquals(0, result.size(), "Expected an empty immutable list");
//         }
//     }

//     @Test
//     void OnlyConfigurationInterfacePresent_NoSuper_NoNested() {
//         ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
//         when(iface.getNested()).thenReturn(Collections.emptyList());
//         when(iface.getSuperTypes()).thenReturn(Collections.emptyList());
//         try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
//             MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
//             mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceOnly.class)).thenReturn(iface);
//             mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceOnly.class)).thenReturn(null);
//             List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(InterfaceOnly.class);
//             assertEquals(1, result.size(), "Exactly one element expected");
//             assertSame(iface, result.get(0), "The element must be the mocked ConfigMappingInterface");
//         }
//     }

//     @Test
//     void ConfigurationInterface_WithSuperAndNested() {
//         // main interface
//         ConfigMappingInterface main = mock(ConfigMappingInterface.class);
//         ConfigMappingInterface nested1 = mock(ConfigMappingInterface.class);
//         ConfigMappingInterface nested2 = mock(ConfigMappingInterface.class);
//         when(main.getNested()).thenReturn(List.of(nested1, nested2));
//         // super‑type
//         ConfigMappingInterface superIface = mock(ConfigMappingInterface.class);
//         ConfigMappingInterface superNested = mock(ConfigMappingInterface.class);
//         when(superIface.getNested()).thenReturn(List.of(superNested));
//         when(superIface.getSuperTypes()).thenReturn(Collections.emptyList());
//         when(main.getSuperTypes()).thenReturn(List.of(superIface));
//         try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
//             MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
//             mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithSuperAndNested.class)).thenReturn(main);
//             mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceWithSuperAndNested.class)).thenReturn(null);
//             List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithSuperAndNested.class);
//             // expected order: main, nested1, nested2, super, superNested
//             assertEquals(5, result.size(), "Expected 5 elements");
//             assertEquals(main, result.get(0));
//             assertEquals(nested1, result.get(1));
//             assertEquals(nested2, result.get(2));
//             assertEquals(superIface, result.get(3));
//             assertEquals(superNested, result.get(4));
//         }
//     }

//     @Test
//     void OnlyConfigurationClassPresent_NoRecursiveInterface() {
//         ConfigMappingLoader.ConfigMappingClass classMeta = mock(ConfigMappingLoader.ConfigMappingClass.class);
//         try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
//             MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class);
//             MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
//             mi.when(() -> ConfigMappingInterface.getConfigurationInterface(ClassOnly.class)).thenReturn(null);
//             mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(ClassOnly.class)).thenReturn(classMeta);
//             // recursion skipped
//             loader.when(() -> ConfigMappingLoader.getConfigMapping(ClassOnly.class)).thenReturn(null);
//             List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(ClassOnly.class);
//             assertEquals(1, result.size());
//             assertSame(classMeta, result.get(0));
//         }
//     }

    @Test
    void ConfigurationClass_WithRecursiveInterface() {
        ConfigMappingLoader.ConfigMappingClass classMeta = mock(ConfigMappingLoader.ConfigMappingClass.class);
        ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
        // the interface type returned by getInterfaceType() will be RecursiveInterface.class
        when(iface.getInterfaceType()).thenReturn(RecursiveInterface.class);
        when(iface.getNested()).thenReturn(Collections.emptyList());
        when(iface.getSuperTypes()).thenReturn(Collections.emptyList());
        // RecursiveInterface itself has a ConfigMappingInterface (no nested, no super)
        ConfigMappingInterface recursiveIface = mock(ConfigMappingInterface.class);
        when(recursiveIface.getNested()).thenReturn(Collections.emptyList());
        when(recursiveIface.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            // Class → ConfigMappingClass
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(ClassWithRecursiveInterface.class)).thenReturn(classMeta);
            // Class → ConfigMapping (for recursion)
            loader.when(() -> ConfigMappingLoader.getConfigMapping(ClassWithRecursiveInterface.class)).thenReturn(iface);
            // Recursive interface handling
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(RecursiveInterface.class)).thenReturn(recursiveIface);
            // No further class metadata for the recursive interface
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(RecursiveInterface.class)).thenReturn(null);
            loader.when(() -> ConfigMappingLoader.getConfigMapping(RecursiveInterface.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(ClassWithRecursiveInterface.class);
            // Expected: classMeta + iface (from recursion) + recursiveIface
            assertEquals(3, result.size());
            assertSame(classMeta, result.get(0));
            assertSame(iface, result.get(1));
            assertSame(recursiveIface, result.get(2));
        }
    }

    @Test
    void BothConfigurationInterfaceAndClassPresent() {
        ConfigMappingInterface topIface = mock(ConfigMappingInterface.class);
        ConfigMappingInterface nested = mock(ConfigMappingInterface.class);
        ConfigMappingInterface superIface = mock(ConfigMappingInterface.class);
        ConfigMappingLoader.ConfigMappingClass classMeta = mock(ConfigMappingLoader.ConfigMappingClass.class);
        ConfigMappingInterface classGeneratedIface = mock(ConfigMappingInterface.class);
        when(topIface.getNested()).thenReturn(List.of(nested));
        when(topIface.getSuperTypes()).thenReturn(List.of(superIface));
        when(superIface.getNested()).thenReturn(Collections.emptyList());
        when(superIface.getSuperTypes()).thenReturn(Collections.emptyList());
        // The class points to an interface that also has a ConfigMappingInterface
        when(classMeta.getInterfaceType()).thenReturn(InterfaceFromClass.class);
        when(classGeneratedIface.getNested()).thenReturn(Collections.emptyList());
        when(classGeneratedIface.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            // Top‑level interface
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceAndClass.class)).thenReturn(topIface);
            // No class metadata for the top‑level type itself
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceAndClass.class)).thenReturn(null);
            // Class metadata
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceAndClass.class)).thenReturn(classMeta);
            // getConfigMapping for the class returns the generated interface metadata
            loader.when(() -> ConfigMappingLoader.getConfigMapping(InterfaceAndClass.class)).thenReturn(classGeneratedIface);
            // Recursion on the generated interface – it has no further nested/super types
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceFromClass.class)).thenReturn(classGeneratedIface);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceFromClass.class)).thenReturn(null);
            loader.when(() -> ConfigMappingLoader.getConfigMapping(InterfaceFromClass.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(InterfaceAndClass.class);
            // Order: topIface, nested, superIface, classMeta, classGeneratedIface
            assertEquals(5, result.size());
            assertEquals(topIface, result.get(0));
            assertEquals(nested, result.get(1));
            assertEquals(superIface, result.get(2));
            assertEquals(classMeta, result.get(3));
            assertEquals(classGeneratedIface, result.get(4));
        }
    }

    @Test
    void IllegalArgumentExceptionFromGenerateInterfaceName() {
        try (MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InvalidInterface.class)).thenThrow(new IllegalArgumentException("invalid type"));
            assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InvalidInterface.class), "The IllegalArgumentException should propagate");
        }
    }

    @Test
    void ConfigurationInterface_WithSuperNoNested() {
        ConfigMappingInterface main = mock(ConfigMappingInterface.class);
        ConfigMappingInterface super1 = mock(ConfigMappingInterface.class);
        ConfigMappingInterface super2 = mock(ConfigMappingInterface.class);
        when(main.getNested()).thenReturn(Collections.emptyList());
        when(main.getSuperTypes()).thenReturn(List.of(super1, super2));
        when(super1.getNested()).thenReturn(Collections.emptyList());
        when(super1.getSuperTypes()).thenReturn(Collections.emptyList());
        when(super2.getNested()).thenReturn(Collections.emptyList());
        when(super2.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithSuperOnly.class)).thenReturn(main);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceWithSuperOnly.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithSuperOnly.class);
            // Expected: main + super1 + super2
            assertEquals(3, result.size());
            assertEquals(main, result.get(0));
            assertEquals(super1, result.get(1));
            assertEquals(super2, result.get(2));
        }
    }

    @Test
    void ConfigurationInterface_WithNestedOnly() {
        ConfigMappingInterface main = mock(ConfigMappingInterface.class);
        ConfigMappingInterface n1 = mock(ConfigMappingInterface.class);
        ConfigMappingInterface n2 = mock(ConfigMappingInterface.class);
        when(main.getNested()).thenReturn(List.of(n1, n2));
        when(main.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNestedOnly.class)).thenReturn(main);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceWithNestedOnly.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithNestedOnly.class);
            // Expected: main, n1, n2
            assertEquals(3, result.size());
            assertEquals(main, result.get(0));
            assertEquals(n1, result.get(1));
            assertEquals(n2, result.get(2));
        }
    }

    @Test
    void ConfigurationClass_WithNullConfigMapping() {
        ConfigMappingLoader.ConfigMappingClass classMeta = mock(ConfigMappingLoader.ConfigMappingClass.class);
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(ClassOnlyNoConfigMapping.class)).thenReturn(null);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(ClassOnlyNoConfigMapping.class)).thenReturn(classMeta);
            // no ConfigMappingInterface, recursion skipped
            loader.when(() -> ConfigMappingLoader.getConfigMapping(ClassOnlyNoConfigMapping.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(ClassOnlyNoConfigMapping.class);
            assertEquals(1, result.size());
            assertSame(classMeta, result.get(0));
        }
    }

    @Test
    void ImmutableResultList() {
        ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
        when(iface.getNested()).thenReturn(Collections.emptyList());
        when(iface.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceOnly.class)).thenReturn(iface);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceOnly.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(InterfaceOnly.class);
            assertThrows(UnsupportedOperationException.class, () -> result.add(iface));
        }
    }

    @Test
    void MultipleRecursiveLevels() {
        // Level 1 class → InterfaceLevel1 → ClassLevel2 → InterfaceLevel2
        ConfigMappingLoader.ConfigMappingClass class1 = mock(ConfigMappingLoader.ConfigMappingClass.class);
        ConfigMappingInterface iface1 = mock(ConfigMappingInterface.class);
        ConfigMappingInterface iface2 = mock(ConfigMappingInterface.class);
        ConfigMappingLoader.ConfigMappingClass class2 = mock(ConfigMappingLoader.ConfigMappingClass.class);
        // iface1 points to InterfaceLevel1
        when(iface1.getInterfaceType()).thenReturn(InterfaceLevel1.class);
        when(iface1.getNested()).thenReturn(Collections.emptyList());
        when(iface1.getSuperTypes()).thenReturn(Collections.emptyList());
        // class2 corresponds to InterfaceLevel1's generated class
        when(class2.getInterfaceType()).thenReturn(InterfaceLevel2.class);
        // iface2 corresponds to InterfaceLevel2
        when(iface2.getInterfaceType()).thenReturn(InterfaceLevel2.class);
        when(iface2.getNested()).thenReturn(Collections.emptyList());
        when(iface2.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            // Level 1
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(ClassLevel1.class)).thenReturn(class1);
            loader.when(() -> ConfigMappingLoader.getConfigMapping(ClassLevel1.class)).thenReturn(iface1);
            // recursion on InterfaceLevel1
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceLevel1.class)).thenReturn(iface1);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceLevel1.class)).thenReturn(class2);
            loader.when(() -> ConfigMappingLoader.getConfigMapping(InterfaceLevel1.class)).thenReturn(iface2);
            // recursion on InterfaceLevel2 – no further class
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceLevel2.class)).thenReturn(iface2);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceLevel2.class)).thenReturn(null);
            loader.when(() -> ConfigMappingLoader.getConfigMapping(InterfaceLevel2.class)).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(ClassLevel1.class);
            // Expected at least: class1, iface1, class2, iface2
            assertTrue(result.size() >= 4);
            assertSame(class1, result.get(0));
            assertSame(iface1, result.get(1));
            assertSame(class2, result.get(2));
            assertSame(iface2, result.get(3));
        }
    }

    @Test
    void NullTypeArgument() {
        // The null check is performed inside ConfigMappingClass.getConfigurationClass,
        // which throws IllegalArgumentException (wrapped as NPE by the JDK in many cases).
        assertThrows(RuntimeException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(null), "Calling with null should result in an exception");
    }

    @Test
    void AbstractClassInvalid() {
        try (MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(AbstractOnly.class)).thenThrow(new IllegalArgumentException("abstract class"));
            assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(AbstractOnly.class));
        }
    }

    @Test
    void EnumInvalid() {
        try (MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(EnumOnly.class)).thenThrow(new IllegalArgumentException("enum not allowed"));
            assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(EnumOnly.class));
        }
    }

    @Test
    void NestedContainsNull() {
        ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
        // nested list contains a null element
        when(iface.getNested()).thenReturn(List.of((ConfigMappingInterface) null));
        when(iface.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNullNested.class)).thenReturn(iface);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceWithNullNested.class)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithNullNested.class), "List.copyOf should throw NPE when a null element is present");
        }
    }

    @Test
    void SuperTypesContainsNull() {
        ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
        when(iface.getNested()).thenReturn(Collections.emptyList());
        // super‑type list contains null
        when(iface.getSuperTypes()).thenReturn(List.of((ConfigMappingInterface) null));
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class)) {
            mi.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNullSuper.class)).thenReturn(iface);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(InterfaceWithNullSuper.class)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithNullSuper.class), "List.copyOf should throw NPE when a null super‑type is present");
        }
    }

    @Test
    @Disabled("Demonstrates the theoretical StackOverflowError – not executed in CI")
    void CyclicRecursion() {
        // A → B → A cycle
        ConfigMappingInterface ifaceA = mock(ConfigMappingInterface.class);
        ConfigMappingInterface ifaceB = mock(ConfigMappingInterface.class);
        when(ifaceA.getInterfaceType()).thenReturn(CyclicInterfaceB.class);
        when(ifaceB.getInterfaceType()).thenReturn(CyclicClassA.class);
        when(ifaceA.getNested()).thenReturn(Collections.emptyList());
        when(ifaceA.getSuperTypes()).thenReturn(Collections.emptyList());
        when(ifaceB.getNested()).thenReturn(Collections.emptyList());
        when(ifaceB.getSuperTypes()).thenReturn(Collections.emptyList());
        try (MockedStatic<ConfigMappingInterface> mi = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingLoader.ConfigMappingClass> mc = mockStatic(ConfigMappingLoader.ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            // Class A has no class metadata
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(CyclicClassA.class)).thenReturn(null);
            // getConfigMapping for Class A returns ifaceA (which points to Interface B)
            loader.when(() -> ConfigMappingLoader.getConfigMapping(CyclicClassA.class)).thenReturn(ifaceA);
            // Interface B has a ConfigMappingClass that points back to Class A
            ConfigMappingLoader.ConfigMappingClass classB = mock(ConfigMappingLoader.ConfigMappingClass.class);
            mc.when(() -> ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(CyclicInterfaceB.class)).thenReturn(classB);
            loader.when(() -> ConfigMappingLoader.getConfigMapping(CyclicInterfaceB.class)).thenReturn(ifaceB);
            // The recursion will never terminate → StackOverflowError
            assertThrows(StackOverflowError.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(CyclicClassA.class));
        }
    }
}