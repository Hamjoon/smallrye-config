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
        // The loader uses this to discover the root interface type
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
        Mockito.when(mockInterface.getNested()).thenReturn(new ConfigMappingInterface[]{mockNested});
        Mockito.when(mockInterface.getSuperTypes()).thenReturn(new ConfigMappingInterface[]{mockSuper});

        // Super interface hierarchy
        Mockito.when(mockSuper.getNested()).thenReturn(new ConfigMappingInterface[]{mockSuperNested});
        Mockito.when(mockSuper.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);

        // Nested and super‑nested have no further nesting or supertypes
        Mockito.when(mockNested.getNested()).thenReturn(new ConfigMappingInterface[0]);
        Mockito.when(mockNested.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);
        Mockito.when(mockSuperNested.getNested()).thenReturn(new ConfigMappingInterface[0]);
        Mockito.when(mockSuperNested.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);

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
            // Fallback for any other type (including DummyClass) – return null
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
            classStatic.when(() -> ConfigMappingClass.getConfigurationClass(Mockito.any()))
                    .thenReturn(null);

            // ConfigMappingLoader.getConfigMapping(...)
            loaderStatic.when(() -> ConfigMappingLoader.getConfigMapping(DummyClass.class))
                    .thenReturn(mockConfigMapping);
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
