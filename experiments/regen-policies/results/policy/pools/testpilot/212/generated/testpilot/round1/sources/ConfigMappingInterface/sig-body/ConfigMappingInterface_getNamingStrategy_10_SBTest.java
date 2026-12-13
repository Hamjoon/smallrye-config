package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingInterface#getNamingStrategy()}.
 */
public class ConfigMappingInterface_getNamingStrategy_10_SBTest {

    // ----------------------------------------------------------------------
    // Dummy interfaces used for the test
    // ----------------------------------------------------------------------
    @ConfigMapping(namingStrategy = NamingStrategy.SNAKE_CASE)
    interface AnnotatedInterface {
    }

    // No @ConfigMapping annotation – should trigger the default KEBAB_CASE
    interface NoAnnotationInterface {
    }

    /**
     * Verifies that {@link ConfigMappingInterface#getNamingStrategy()} returns the naming strategy
     * defined by the {@link ConfigMapping} annotation when present and falls back to
     * {@link NamingStrategy#KEBAB_CASE} when the annotation is absent.
     */
    @Test
    public void testGetNamingStrategy() throws Exception {
        // --------------------------------------------------------------
        // 1. Interface annotated with @ConfigMapping(namingStrategy = SNAKE_CASE)
        // --------------------------------------------------------------
        ConfigMappingInterface annotatedInstance = Mockito.mock(ConfigMappingInterface.class,
                Mockito.CALLS_REAL_METHODS);
        setInterfaceType(annotatedInstance, AnnotatedInterface.class);
        assertEquals("Expected SNAKE_CASE when @ConfigMapping specifies it",
                NamingStrategy.SNAKE_CASE, annotatedInstance.getNamingStrategy());

        // --------------------------------------------------------------
        // 2. Interface without @ConfigMapping – should use the default
        // --------------------------------------------------------------
        ConfigMappingInterface noAnnoInstance = Mockito.mock(ConfigMappingInterface.class,
                Mockito.CALLS_REAL_METHODS);
        setInterfaceType(noAnnoInstance, NoAnnotationInterface.class);
        assertEquals("Expected default KEBAB_CASE when no @ConfigMapping is present",
                NamingStrategy.KEBAB_CASE, noAnnoInstance.getNamingStrategy());
    }

    /**
     * Helper that injects the {@code interfaceType} field of {@link ConfigMappingInterface}
     * via reflection. The field is package‑private in the SmallRye source, so we make it
     * accessible for the test.
     *
     * @param target the {@code ConfigMappingInterface} instance whose field is to be set
     * @param iface  the interface class to assign to {@code interfaceType}
     */
    private static void setInterfaceType(ConfigMappingInterface target, Class<?> iface) throws Exception {
        Field field = ConfigMappingInterface.class.getDeclaredField("interfaceType");
        field.setAccessible(true);
        field.set(target, iface);
    }
}
