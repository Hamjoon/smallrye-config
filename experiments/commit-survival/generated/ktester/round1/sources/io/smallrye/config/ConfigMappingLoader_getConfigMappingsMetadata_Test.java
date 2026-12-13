package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMappingsMetadata_Test {

    interface SuperNested {
    }

    interface ServerParentNested {
        // No members – just a marker nested interface.
    }

//     interface ServerParentNested {
        // No members – just a marker nested interface.
    }

    interface ChildNested {
        // No members – just a marker nested interface.
    }

//     interface ChildNested {
        // No members – just a marker nested interface.
    }

    interface ServerChildNested {
        // No members – just a marker nested interface.
    }

    interface Environment {

        String host();

        int port();
    }

    interface Log {

        boolean enabled();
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

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

    interface NestedA {
    }

    interface NestedB {
    }

//     interface NestedA {
    }

//     interface NestedB {
    }

    interface SuperSuper {
    }

//     interface ChildNested {
    }

//     interface ChildNested {
    }

    interface NestedOne {
    }

    interface NestedTwo {
    }

//     interface NestedOne {
    }

//     interface NestedTwo {
    }

    /* --------------------------------------------------------------------- */
//     interface ServerParentNested {
        // No members – just a marker nested interface.
    }

//     interface ServerChildNested {
        // No members – just a marker nested interface.
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface NestedA {
    }

//     interface NestedB {
    }

//     interface SuperNested {
    }

//     interface ChildNested {
    }

//     interface NestedOne {
    }

//     interface NestedTwo {
    }

//     interface SuperSuper {
    }

//     interface ServerParentNested {
        // No members – just a marker nested interface.
    }

//     interface ServerParentNested {
        // No members – just a marker nested interface.
    }

//     interface ChildNested {
        // No members – just a marker nested interface.
    }

//     interface ChildNested {
        // No members – just a marker nested interface.
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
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

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface NestedA {
    }

//     interface NestedB {
    }

//     interface NestedA {
    }

//     interface NestedB {
    }

//     interface SuperSuper {
    }

//     interface SuperSuper {
    }

//     interface ChildNested {
    }

//     interface ChildNested {
    }

//     interface NestedOne {
    }

//     interface NestedTwo {
    }

//     interface NestedOne {
    }

//     interface NestedTwo {
    }

    // Simple POJO – not a config‑mapping type.
    static class PlainPojo {

        String foo;

        int bar;
    }

    interface InterfaceOnly {
    }

    @ConfigMapping(prefix = "test")
    interface InterfaceWithNested {

        NestedA a();

        NestedB b();

        interface NestedA {
        }

        interface NestedB {
        }
    }

//     interface NestedA {
    }

//     interface NestedB {
    }

//     interface NestedA {
    }

//     interface NestedB {
    }

    @ConfigMapping(prefix = "super")
    interface SuperInterface {

        SuperSuper superNested();

        interface SuperSuper {
        }
    }

//     interface SuperSuper {
    }

//     interface SuperSuper {
    }

    @ConfigMapping(prefix = "child")
    interface ChildInterface extends SuperInterface {

        ChildNested childNested();

        interface ChildNested {
        }
    }

//     interface ChildNested {
    }

//     interface ChildNested {
    }

    static class ConfigClassOnly {
    }

    @ConfigMapping(prefix = "mixed")
    interface MixedConfig {

        NestedOne one();

        NestedTwo two();

        interface NestedOne {
        }

        interface NestedTwo {
        }
    }

//     interface NestedOne {
    }

//     interface NestedTwo {
    }

//     interface NestedOne {
    }

//     interface NestedTwo {
    }

    static class OrphanConfigClass {
    }

    interface InterfaceWithNullNested {
    }

    interface InterfaceWithNullSuperTypes {
    }

    interface InterfaceWithNullSuperElement {
    }

    interface InterfaceWithSuperHavingNullNested {
    }

    static class ConfigClassWithNullInterfaceType {
    }

    static class CyclicConfigClassA {
    }

    interface CyclicInterfaceB {
    }

    interface ServerParent {

        String parent();

        ServerParentNested parentNested();

        interface ServerParentNested {
            // marker
        }
    }

//     interface ServerParentNested {
        // marker
    }

//     interface ServerParentNested {
        // marker
    }

    interface ServerChild extends ServerParent {

        String child();

        ChildNested childNested();

        interface ChildNested {
            // marker
        }
    }

//     interface ChildNested {
        // marker
    }

//     interface ChildNested {
        // marker
    }

    @ConfigMapping(prefix = "server")
    interface ServerNested {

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

        boolean enabled();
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

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

    /**
     * Creates a {@link ConfigMappingMetadata} mock whose {@code getInterfaceType()} returns {@code type}.
     */
    private static ConfigMappingMetadata mockMetadata(Class<?> type) {
        ConfigMappingMetadata meta = mock(ConfigMappingMetadata.class);
        // raw cast needed because of generic signature of thenReturn
        when(meta.getInterfaceType()).thenReturn((Class) type);
        return meta;
    }

    /**
     * Creates a {@link ConfigMappingInterface} mock with the supplied collections.
     */
    private static ConfigMappingInterface mockInterfaceMetadata(Class<?> type, List<ConfigMappingMetadata> nested, List<ConfigMappingInterface> superTypes) {
        ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
        when(iface.getInterfaceType()).thenReturn((Class) type);
        // getNested returns a List<? extends ConfigMappingMetadata>
        when(iface.getNested()).thenReturn((List) nested);
        // getSuperTypes returns an array
        when(iface.getSuperTypes()).thenReturn(superTypes.toArray(new ConfigMappingInterface[0]));
        return iface;
    }

    /**
     * Creates a {@link ConfigMappingClass} mock.
     */
    private static ConfigMappingClass mockClassMetadata(Class<?> type) {
        ConfigMappingClass cls = mock(ConfigMappingClass.class);
        when(cls.getInterfaceType()).thenReturn((Class) type);
        return cls;
    }

    /**
     * Provides arguments for the parameterised tests that verify normal (non‑exceptional)
     * behaviour. Each argument consists of:
     * <ul>
     *   <li>the class to query</li>
     *   <li>a description (used only for readability)</li>
     *   <li>a list of expected interface/class types that must appear in the result</li>
     * </ul>
     */
    private static Stream<Arguments> normalScenarioProvider() {
        return Stream.of(// 1. Interface only.
        Arguments.of(InterfaceOnly.class, "InterfaceOnly – only the interface itself", List.of(InterfaceOnly.class)), // 2. Interface with nested types.
        Arguments.of(InterfaceWithNested.class, "InterfaceWithNested – interface + its nested types", List.of(InterfaceWithNested.class, InterfaceWithNested.NestedA.class, InterfaceWithNested.NestedB.class)), // 3. Interface with super‑type.
        Arguments.of(ChildInterface.class, "ChildInterface – child + super type", List.of(ChildInterface.class, ChildInterface.ChildNested.class, SuperInterface.class, SuperInterface.SuperSuper.class)), // 4. Plain configuration class.
        Arguments.of(ConfigClassOnly.class, "ConfigClassOnly – only a ConfigMappingClass", List.of(ConfigClassOnly.class)), // 5. Mixed interface + class recursion.
        Arguments.of(MixedConfig.class, "MixedConfig – interface branch then class branch (recursion)", List.of(MixedConfig.class, MixedConfig.NestedOne.class, MixedConfig.NestedTwo.class, MixedConfig.class, MixedConfig.class)));
    }

    /**
     * Verify that the method correctly discovers:
     * <ul>
     *   <li>the top‑level {@code ConfigMappingInterface}</li>
     *   <li>its nested interfaces</li>
     *   <li>the super‑type interface and its nested interfaces</li>
     * </ul>
     */
    @Test
    void interfaceWithNestedAndSuperTypes() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerChild.class);
        List<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toList());
        assertTrue(types.contains(ServerChild.class), "Should contain the child interface");
        assertTrue(types.contains(ServerChild.ChildNested.class), "Should contain child nested interface");
        assertTrue(types.contains(ServerParent.class), "Should contain the parent interface");
        assertTrue(types.contains(ServerParent.ServerParentNested.class), "Should contain parent nested interface");
        assertEquals(4, types.size(), "Exactly four mapping metadata objects are expected for the hierarchy");
    }

    /**
     * Verify that a simple {@code @ConfigMapping} interface with nested interfaces is
     * processed correctly – the method must return the top‑level interface and all
     * of its nested interfaces.
     */
    @Test
    void simpleInterfaceWithNested() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerNested.class);
        List<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).collect(Collectors.toList());
        assertTrue(types.contains(ServerNested.class), "Top‑level interface must be present");
        assertTrue(types.contains(ServerNested.Environment.class), "Nested Environment interface must be present");
        assertTrue(types.contains(ServerNested.Log.class), "Nested Log interface must be present");
        assertTrue(types.contains(ServerNested.Ssl.class), "Nested Ssl interface must be present");
        assertTrue(types.contains(ServerNested.App.class), "Nested App interface must be present");
        assertEquals(5, types.size(), "Exactly five mapping metadata objects are expected for ServerNested");
    }

    /**
     * Verify that a type which does not participate in the config‑mapping mechanism
     * (i.e. it is neither a {@code @ConfigMapping} interface nor a {@code @ConfigProperties}
     * class) yields an empty list.
     */
    @Test
    void nonMappingTypeReturnsEmptyList() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(PlainPojo.class);
        assertNotNull(metadata, "The returned list must never be null");
        assertTrue(metadata.isEmpty(), "A non‑mapping type should produce an empty list");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("normalScenarioProvider")
    void normalScenarios(Class<?> type, String description, List<Class<?>> expectedTypes) {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingClass> classMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
            ConfigMappingInterface ifaceMeta = null;
            if (type == InterfaceOnly.class) {
                ifaceMeta = mockInterfaceMetadata(InterfaceOnly.class, Collections.emptyList(), Collections.emptyList());
                ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceOnly.class)).thenReturn(ifaceMeta);
            } else if (type == InterfaceWithNested.class) {
                List<ConfigMappingMetadata> nested = List.of(mockMetadata(InterfaceWithNested.NestedA.class), mockMetadata(InterfaceWithNested.NestedB.class));
                ifaceMeta = mockInterfaceMetadata(InterfaceWithNested.class, nested, Collections.emptyList());
                ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNested.class)).thenReturn(ifaceMeta);
            } else if (type == ChildInterface.class) {
                List<ConfigMappingMetadata> childNested = List.of(mockMetadata(ChildInterface.ChildNested.class));
                List<ConfigMappingInterface> superTypes = List.of(mockInterfaceMetadata(SuperInterface.class, List.of(mockMetadata(SuperInterface.SuperSuper.class)), Collections.emptyList()));
                ifaceMeta = mockInterfaceMetadata(ChildInterface.class, childNested, superTypes);
                ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(ChildInterface.class)).thenReturn(ifaceMeta);
            } else if (type == MixedConfig.class) {
                List<ConfigMappingMetadata> nested = List.of(mockMetadata(MixedConfig.NestedOne.class), mockMetadata(MixedConfig.NestedTwo.class));
                ifaceMeta = mockInterfaceMetadata(MixedConfig.class, nested, Collections.emptyList());
                ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(MixedConfig.class)).thenReturn(ifaceMeta);
            } else {
                ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(type)).thenReturn(null);
            }
            ConfigMappingClass classMeta = null;
            if (type == ConfigClassOnly.class) {
                classMeta = mockClassMetadata(ConfigClassOnly.class);
                classMock.when(() -> ConfigMappingClass.getConfigurationClass(ConfigClassOnly.class)).thenReturn(classMeta);
                loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(ConfigClassOnly.class)).thenReturn(null);
            } else if (type == MixedConfig.class) {
                classMeta = mockClassMetadata(MixedConfig.class);
                classMock.when(() -> ConfigMappingClass.getConfigurationClass(MixedConfig.class)).thenReturn(classMeta);
                loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(MixedConfig.class)).thenReturn(ifaceMeta);
            } else {
                classMock.when(() -> ConfigMappingClass.getConfigurationClass(type)).thenReturn(null);
            }
            loaderMock.when(() -> ConfigMappingLoader.getConfigMappingClass(any())).thenReturn(null);
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(type);
            List<Class<?>> actual = result.stream().map(ConfigMappingMetadata::getInterfaceType).toList();
            for (Class<?> expected : expectedTypes) {
                assertTrue(actual.contains(expected), () -> "Result should contain " + expected.getSimpleName());
            }
            assertEquals(expectedTypes.size(), actual.size(), "Result size must match expected number of metadata objects");
        }
    }

    @Test
    void nullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(null));
    }

    @Test
    void primitiveArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(int.class));
    }

    @Test
    void configClassPresentButGetConfigMappingReturnsNull() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingClass> classMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
            ConfigMappingClass clsMeta = mockClassMetadata(OrphanConfigClass.class);
            classMock.when(() -> ConfigMappingClass.getConfigurationClass(OrphanConfigClass.class)).thenReturn(clsMeta);
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(OrphanConfigClass.class)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(OrphanConfigClass.class));
        }
    }

    @Test
    void configurationInterfaceNestedReturnsNull() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class)) {
            ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
            when(iface.getInterfaceType()).thenReturn((Class) InterfaceWithNullNested.class);
            when(iface.getNested()).thenReturn(null);
            when(iface.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);
            ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNullNested.class)).thenReturn(iface);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithNullNested.class));
        }
    }

    @Test
    void configurationInterfaceSuperTypesCollectionNull() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class)) {
            ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
            when(iface.getInterfaceType()).thenReturn((Class) InterfaceWithNullSuperTypes.class);
            when(iface.getNested()).thenReturn(Collections.emptyList());
            when(iface.getSuperTypes()).thenReturn(null);
            ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNullSuperTypes.class)).thenReturn(iface);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithNullSuperTypes.class));
        }
    }

    @Test
    void configurationInterfaceSuperTypesContainsNullElement() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class)) {
            ConfigMappingInterface superIface = mock(ConfigMappingInterface.class);
            when(superIface.getInterfaceType()).thenReturn((Class) SuperInterface.class);
            when(superIface.getNested()).thenReturn(Collections.emptyList());
            when(superIface.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);
            ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
            when(iface.getInterfaceType()).thenReturn((Class) InterfaceWithNullSuperElement.class);
            when(iface.getNested()).thenReturn(Collections.emptyList());
            when(iface.getSuperTypes()).thenReturn(new ConfigMappingInterface[] { superIface, null });
            ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithNullSuperElement.class)).thenReturn(iface);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithNullSuperElement.class));
        }
    }

    @Test
    void superTypeNestedReturnsNull() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class)) {
            ConfigMappingInterface superIface = mock(ConfigMappingInterface.class);
            when(superIface.getInterfaceType()).thenReturn((Class) SuperInterface.class);
            when(superIface.getNested()).thenReturn(null);
            when(superIface.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);
            ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
            when(iface.getInterfaceType()).thenReturn((Class) InterfaceWithSuperHavingNullNested.class);
            when(iface.getNested()).thenReturn(Collections.emptyList());
            when(iface.getSuperTypes()).thenReturn(new ConfigMappingInterface[] { superIface });
            ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(InterfaceWithSuperHavingNullNested.class)).thenReturn(iface);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(InterfaceWithSuperHavingNullNested.class));
        }
    }

    @Test
    void configClassMappingReturnsInterfaceTypeNull() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingClass> classMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
            ConfigMappingClass clsMeta = mockClassMetadata(ConfigClassWithNullInterfaceType.class);
            classMock.when(() -> ConfigMappingClass.getConfigurationClass(ConfigClassWithNullInterfaceType.class)).thenReturn(clsMeta);
            ConfigMappingInterface iface = mock(ConfigMappingInterface.class);
            when(iface.getInterfaceType()).thenReturn(null);
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(ConfigClassWithNullInterfaceType.class)).thenReturn(iface);
            assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(ConfigClassWithNullInterfaceType.class));
        }
    }

    @Test
    void cyclicConfigClassInterfaceMappingLeadsToStackOverflow() {
        try (MockedStatic<ConfigMappingInterface> ifaceMock = mockStatic(ConfigMappingInterface.class);
            MockedStatic<ConfigMappingClass> classMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
            ConfigMappingClass classA = mockClassMetadata(CyclicConfigClassA.class);
            classMock.when(() -> ConfigMappingClass.getConfigurationClass(CyclicConfigClassA.class)).thenReturn(classA);
            ConfigMappingInterface ifaceB = mock(ConfigMappingInterface.class);
            when(ifaceB.getInterfaceType()).thenReturn((Class) CyclicInterfaceB.class);
            when(ifaceB.getNested()).thenReturn(Collections.emptyList());
            when(ifaceB.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(CyclicConfigClassA.class)).thenReturn(ifaceB);
            loaderMock.when(() -> ConfigMappingLoader.getConfigMappingClass(CyclicInterfaceB.class)).thenReturn(CyclicConfigClassA.class);
            assertThrows(StackOverflowError.class, () -> ConfigMappingLoader.getConfigMappingsMetadata(CyclicConfigClassA.class));
        }
    }
}