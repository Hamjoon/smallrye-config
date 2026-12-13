package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMappingsMetadata(Class)}.
 */
public class ConfigMappingLoader_getConfigMappingsMetadata_1_SBTest {

    @Test
    public void testGetConfigMappingsMetadata() {
        // The type we ask the loader to inspect – it can be any class because we mock the static look‑ups.
        Class<?> type = Object.class;

        // --------------------------------------------------------------------
        // Create the mock metadata objects that will be returned by the static helpers.
        // --------------------------------------------------------------------
        ConfigMappingInterface iface = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface superIface = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingMetadata nested = Mockito.mock(ConfigMappingMetadata.class);
        ConfigMappingMetadata superNested = Mockito.mock(ConfigMappingMetadata.class);

        // Configure the behaviour of the mocks.
        Mockito.when(iface.getNested()).thenReturn(List.of(nested));
        Mockito.when(iface.getSuperTypes()).thenReturn(List.of(superIface));

        Mockito.when(superIface.getNested()).thenReturn(List.of(superNested));
        Mockito.when(superIface.getSuperTypes()).thenReturn(List.of());

        // --------------------------------------------------------------------
        // Mock the static methods that ConfigMappingLoader relies on.
        // --------------------------------------------------------------------
        try (MockedStatic<ConfigMappingInterface> ifaceStatic = Mockito.mockStatic(ConfigMappingInterface.class);
             MockedStatic<ConfigMappingClass> classStatic = Mockito.mockStatic(ConfigMappingClass.class)) {

            ifaceStatic.when(() -> ConfigMappingInterface.getConfigurationInterface(type)).thenReturn(iface);
            // No ConfigMappingClass for this type – we only want to test the interface branch.
            classStatic.when(() -> ConfigMappingClass.getConfigurationClass(type)).thenReturn(null);

            // --------------------------------------------------------------------
            // Invoke the method under test.
            // --------------------------------------------------------------------
            List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(type);

            // --------------------------------------------------------------------
            // Verify the result – order matters because the implementation adds items
            // in a specific sequence (interface, its nested, super‑type, super‑type's nested).
            // --------------------------------------------------------------------
            assertEquals(4, result.size());
            assertThat(result, contains(iface, nested, superIface, superNested));
        }
    }
}
