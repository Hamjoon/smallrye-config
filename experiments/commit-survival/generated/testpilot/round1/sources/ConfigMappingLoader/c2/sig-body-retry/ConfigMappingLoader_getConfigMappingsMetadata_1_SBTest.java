package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMappingsMetadata(Class)}.
 */
public class ConfigMappingLoader_getConfigMappingsMetadata_1_SBTest {

    // Dummy types used only as keys for the static look‑ups
    static class DummyClass {}
    static interface DummyInterface {}

    @Test
    public void testGetConfigMappingsMetadata() {
        // -----------------------------------------------------------------
        // Mocks for the various configuration metadata objects
        // -----------------------------------------------------------------
        ConfigMappingInterface mockInterface = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface mockSuper = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface mockNested = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface mockSuperNested = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingClass mockClass = Mockito.mock(ConfigMappingClass.class);
        ConfigMapping mockConfigMapping = Mockito.mock(ConfigMapping.class);

        // -----------------------------------------------------------------
        // Stubbing the behaviour of the metadata objects
        // -----------------------------------------------------------------
        // In the current SmallRye Config API the methods return arrays, not lists.
        Mockito.when(mockInterface.getNested()).thenReturn(new ConfigMappingInterface[]{mockNested});
        Mockito.when(mockInterface.getSuperTypes()).thenReturn(new ConfigMappingInterface[]{mockSuper});

        Mockito.when(mockSuper.getNested()).thenReturn(new ConfigMappingInterface[]{mockSuperNested});
        Mockito.when(mockSuper.getSuperTypes()).thenReturn(new ConfigMappingInterface[0]);

        // -----------------------------------------------------------------
        // Static method stubbing
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class);
             MockedStatic<ConfigMappingClass> classMock = Mockito.mockStatic(ConfigMappingClass.class);
             MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class,
                     Mockito.CALLS_REAL_METHODS)) {

            // ConfigMappingInterface.getConfigurationInterface(...)
            ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(DummyClass.class))
                    .thenReturn(mockInterface);
            ifaceMock.when(() -> ConfigMappingInterface.getConfigurationInterface(DummyInterface.class))
                    .thenReturn(mockInterface);

            // ConfigMappingClass.getConfigurationClass(...)
            classMock.when(() -> ConfigMappingClass.getConfigurationClass(DummyClass.class))
                    .thenReturn(mockClass);
            classMock.when(() -> ConfigMappingClass.getConfigurationClass(DummyInterface.class))
                    .thenReturn(null); // no class for the interface

            // ConfigMappingLoader.getConfigMapping(...)
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyClass.class))
                    .thenReturn(mockConfigMapping);
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyInterface.class))
                    .thenReturn(mockConfigMapping);

            // ConfigMapping#getInterfaceClass() – the actual method name in the API
            Mockito.when(mockConfigMapping.getInterfaceClass()).thenReturn(DummyInterface.class);

            // -----------------------------------------------------------------
            // Invoke the method under test
            // -----------------------------------------------------------------
            java.util.List<ConfigMappingMetadata> result =
                    ConfigMappingLoader.getConfigMappingsMetadata(DummyClass.class);

            // -----------------------------------------------------------------
            // Verify the resulting list – we only care that all expected metadata
            // objects are present, order is not guaranteed by the implementation.
            // -----------------------------------------------------------------
            assertThat(result, containsInAnyOrder(
                    mockInterface,          // configuration interface for DummyClass
                    mockNested,            // its nested
                    mockSuper,             // its super type
                    mockSuperNested,       // nested of the super type
                    mockClass,             // configuration class for DummyClass
                    mockInterface,         // recursive call for DummyInterface – interface again
                    mockNested,
                    mockSuper,
                    mockSuperNested
            ));
        }
    }
}
