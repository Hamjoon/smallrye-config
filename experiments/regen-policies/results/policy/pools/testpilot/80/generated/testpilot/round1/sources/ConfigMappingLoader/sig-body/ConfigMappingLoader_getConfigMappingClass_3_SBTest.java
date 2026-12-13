package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMappingClass(Class)}.
 * The test covers both branches:
 * <ul>
 *   <li>When {@code ConfigMappingClass.getConfigurationClass} returns {@code null},
 *       the original type is returned.</li>
 *   <li>When it returns a non‑null {@code ConfigMappingClass},
 *       the result of {@code ConfigMappingLoader.loadClass} is returned.</li>
 * </ul>
 */
public class ConfigMappingLoader_getConfigMappingClass_3_SBTest {

    // Dummy types used in the test
    static class OriginalType {}
    static class MappedType {}
    static class LoadedClass {}

    @Test
    public void testGetConfigMappingClass() {
        // Mock static collaborators
        try (MockedStatic<ConfigMappingClass> cfgMappingClassMock = Mockito.mockStatic(ConfigMappingClass.class);
             MockedStatic<ConfigMappingLoader> cfgLoaderMock = Mockito.mockStatic(ConfigMappingLoader.class,
                     Mockito.CALLS_REAL_METHODS)) {

            // -----------------------------------------------------------------
            // 1. Stub out the private validation – we just let it do nothing.
            // -----------------------------------------------------------------
            cfgLoaderMock.when(() -> ConfigMappingLoader.validateAnnotations(Mockito.any()))
                         .thenAnswer(invocation -> null);

            // -----------------------------------------------------------------
            // 2. First scenario – ConfigMappingClass.getConfigurationClass returns null.
            // -----------------------------------------------------------------
            cfgMappingClassMock.when(() -> ConfigMappingClass.getConfigurationClass(OriginalType.class))
                               .thenReturn(null);

            Class<?> resultOriginal = ConfigMappingLoader.getConfigMappingClass(OriginalType.class);
            assertEquals("When no mapping class is found the original type must be returned",
                         OriginalType.class, resultOriginal);

            // -----------------------------------------------------------------
            // 3. Second scenario – a mapping class is found.
            // -----------------------------------------------------------------
            // Mock a ConfigMappingClass instance (its actual content is irrelevant)
            ConfigMappingClass dummyMapping = Mockito.mock(ConfigMappingClass.class);
            cfgMappingClassMock.when(() -> ConfigMappingClass.getConfigurationClass(MappedType.class))
                               .thenReturn(dummyMapping);

            // Stub loadClass to return a known class
            cfgLoaderMock.when(() -> ConfigMappingLoader.loadClass(MappedType.class, dummyMapping))
                         .thenReturn(LoadedClass.class);

            Class<?> resultMapped = ConfigMappingLoader.getConfigMappingClass(MappedType.class);
            assertEquals("When a mapping class is present the class returned by loadClass must be used",
                         LoadedClass.class, resultMapped);
        }
    }
}
