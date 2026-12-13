package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests {@link ConfigMappingLoader#getConfigMappingsMetadata(Class)}.
 */
public class ConfigMappingLoader_getConfigMappingsMetadata_1_SBTest {

    // Dummy types used only as keys for the static look‑ups.
    private static class DummyClass {}
    private interface DummyInterface {}
    private interface DummySuperInterface {}
    private interface DummyNestedInterface {}

    @Test
    public void testGetConfigMappingsMetadata() {
        // -----------------------------------------------------------------
        // Prepare mocks for the ConfigMapping* hierarchy
        // -----------------------------------------------------------------
        // Mock for the ConfigMappingClass that will be returned for DummyClass
        ConfigMappingClass mockConfigClass = Mockito.mock(ConfigMappingClass.class);

        // Mock for the ConfigMapping returned by ConfigMappingLoader.getConfigMapping(DummyClass)
        ConfigMapping mockConfigMapping = Mockito.mock(ConfigMapping.class);
        Mockito.when(mockConfigMapping.getInterfaceType()).thenReturn(DummyInterface.class);

        // Mock for the ConfigMappingInterface that represents DummyInterface
        ConfigMappingInterface mockInterface = Mockito.mock(ConfigMappingInterface.class);
        // Nested interface inside DummyInterface
        ConfigMappingInterface mockNested = Mockito.mock(ConfigMappingInterface.class);
        // Super interface of DummyInterface
        ConfigMappingInterface mockSuper = Mockito.mock(ConfigMappingInterface.class);
        // Nested inside the super interface (empty for this test)
        ConfigMappingInterface mockSuperNested = Mockito.mock(ConfigMappingInterface.class);

        // -----------------------------------------------------------------
        // Configure the behaviour of the mocks
        // -----------------------------------------------------------------
        // Interface hierarchy
        Mockito.when(mockInterface.getNested()).thenReturn(List.of(mockNested));
        Mockito.when(mockInterface.getSuperTypes()).thenReturn(List.of(mockSuper));

        // Super interface hierarchy
        Mockito.when(mockSuper.getNested()).thenReturn(List.of(mockSuperNested));
        Mockito.when(mockSuper.getSuperTypes()).thenReturn(List.of());

        // Nested and super‑nested have no further nesting or supertypes
        Mockito.when(mockNested.getNested()).thenReturn(List.of());
        Mockito.when(mockNested.getSuperTypes()).thenReturn(List.of());
        Mockito.when(mockSuperNested.getNested()).thenReturn(List.of());
        Mockito.when(mockSuperNested.getSuperTypes()).thenReturn(List.of());

        // -----------------------------------------------------------------
        // Mock static methods of the three classes that the loader uses
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingInterface> ifaceStatic = Mockito.mockStatic(ConfigMappingInterface.class);
             MockedStatic<ConfigMappingClass> classStatic = Mockito.mockStatic(ConfigMappingClass.class);
             MockedStatic<ConfigMappingLoader> loaderStatic = Mockito.mockStatic(ConfigMappingLoader.class)) {

            // ConfigMappingInterface.getConfigurationInterface(...)
            ifaceStatic.when(() -> ConfigMappingInterface.getConfigurationInterface(DummyInterface.class))
                    .thenReturn(mockInterface);
            ifaceStatic.when(() -> ConfigMappingInterface.getConfigurationInterface(DummySuperInterface.class))
                    .thenReturn(mockSuper);
            ifaceStatic.when(() -> ConfigMappingInterface.getConfigurationInterface(DummyNestedInterface.class))
                    .thenReturn(mockNested);
            // For any other type (including DummyClass) return null
            ifaceStatic.when(() -> ConfigMappingInterface.getConfigurationInterface(Mockito.any()))
                    .thenAnswer(invocation -> {
                        Class<?> arg = invocation.getArgument(0);
                        if (arg == DummyInterface.class) return mockInterface;
                        if (arg == DummySuperInterface.class) return mockSuper;
                        if (arg == DummyNestedInterface.class) return mockNested;
                        return null;
                    });

            // ConfigMappingClass.getConfigurationClass(...)
            classStatic.when(() -> ConfigMappingClass.getConfigurationClass(DummyClass.class))
                    .thenReturn(mockConfigClass);
            // For any other type return null
            classStatic.when(() -> ConfigMappingClass.getConfigurationClass(Mockito.any()))
                    .thenReturn(null);

            // ConfigMappingLoader.getConfigMapping(...)
            loaderStatic.when(() -> ConfigMappingLoader.getConfigMapping(DummyClass.class))
                    .thenReturn(mockConfigMapping);
            // For any other type return null (not used in this test)
            loaderStatic.when(() -> ConfigMappingLoader.getConfigMapping(Mockito.any()))
                    .thenReturn(null);

            // -----------------------------------------------------------------
            // Invoke the method under test
            // -----------------------------------------------------------------
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(DummyClass.class);

            // -----------------------------------------------------------------
            // Verify the result – order matters because the implementation builds
            // the list in a deterministic way.
            // -----------------------------------------------------------------
            // Expected order:
            // 1. the ConfigMappingClass for DummyClass
            // 2. the ConfigMappingInterface for DummyInterface
            // 3. its nested interface (mockNested)
            // 4. its super interface (mockSuper)
            // 5. the super interface's nested interface (mockSuperNested)
            assertThat(result, Matchers.contains(
                    mockConfigClass,
                    mockInterface,
                    mockNested,
                    mockSuper,
                    mockSuperNested
            ));

            // Also assert the size is exactly 5
            assertEquals(5, result.size());
        }
    }
}
