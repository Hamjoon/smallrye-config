package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingClass#getClassName()}.
 *
 * <p>This test creates an instance of {@link ConfigMappingClass} without invoking its
 * (non‑public) constructor by using {@code sun.misc.Unsafe#allocateInstance}. This
 * allows us to inject a known value into the private {@code interfaceName} field
 * and verify that {@code getClassName()} returns that value.</p>
 */
public class ConfigMappingClass_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // --------------------------------------------------------------------
        // 1) Obtain an instance of sun.misc.Unsafe (the only supported way is via reflection)
        // --------------------------------------------------------------------
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // --------------------------------------------------------------------
        // 2) Allocate a ConfigMappingClass instance without calling any constructor
        // --------------------------------------------------------------------
        ConfigMappingClass mapping = (ConfigMappingClass) unsafe.allocateInstance(ConfigMappingClass.class);

        // --------------------------------------------------------------------
        // 3) Inject a known value into the private 'interfaceName' field
        // --------------------------------------------------------------------
        Field nameField = ConfigMappingClass.class.getDeclaredField("interfaceName");
        nameField.setAccessible(true);
        String expectedName = "com.example.MyConfig";
        nameField.set(mapping, expectedName);

        // --------------------------------------------------------------------
        // 4) Verify that getClassName() returns the injected value
        // --------------------------------------------------------------------
        assertEquals("The class name should match the injected interface name",
                expectedName, mapping.getClassName());
    }
}
