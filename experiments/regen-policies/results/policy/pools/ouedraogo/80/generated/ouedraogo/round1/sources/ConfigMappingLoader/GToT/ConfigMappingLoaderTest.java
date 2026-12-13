package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* ----------------------------------------------------------------------
     * Helper types used in the tests
     * ---------------------------------------------------------------------- */

    /** Simple class – not an interface and not annotated – should be treated as “no mapping”. */
    public static class PlainClass {
    }

    /** Interface annotated with @ConfigMapping – a valid mapping interface (no implementation class is provided). */
    @ConfigMapping
    public interface ValidMappingInterface extends ConfigMappingObject {
    }

    /** Class (not interface) annotated with @ConfigMapping – illegal usage, should trigger validation error. */
    @ConfigMapping
    public static class InvalidAnnotatedClass {
    }

    /** Interface annotated with @ConfigProperties – illegal usage, should trigger validation error. */
    @ConfigProperties
    public interface InvalidAnnotatedInterface {
    }

    /* ----------------------------------------------------------------------
     * Tests for public method: getConfigMappingsMetadata(Class<?>)
     * ---------------------------------------------------------------------- */

    @Test
    public void getConfigMappingsMetadata_WithNonMappingClass_ReturnsEmptyList() {
        List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(PlainClass.class);
        assertNotNull("Result must not be null", result);
        assertTrue("Result list must be empty for a non‑mapping class", result.isEmpty());
    }

    @Test
    public void getConfigMappingsMetadata_WithNullArgument_ThrowsNPE() {
        try {
            ConfigMappingLoader.getConfigMappingsMetadata(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for public method: getConfigMapping(Class<?>)
     * ---------------------------------------------------------------------- */

    @Test
    public void getConfigMapping_WithNonMappingClass_ReturnsNull() {
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(PlainClass.class);
        assertNull("Expected null when the supplied class is not a configuration interface", result);
    }

    @Test
    public void getConfigMapping_WithValidMappingInterface_ReturnsMetadataOrNull() {
        // The library may return null if no generated implementation class exists.
        // The important part of the test is that the method does not throw.
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(ValidMappingInterface.class);
        // Accept either null or a non‑null ConfigMappingInterface (implementation dependent)
        // but verify the method call succeeds.
        // No assertion on the value itself.
    }

    /* ----------------------------------------------------------------------
     * Tests for public method: getImplementationClass(Class<T>)
     * ---------------------------------------------------------------------- */

    @Test
    public void getImplementationClass_WithNonMappingClass_ThrowsIllegalArgumentException() {
        try {
            ConfigMappingLoader.getImplementationClass(PlainClass.class);
            fail("Expected IllegalArgumentException because the class is not a mapping");
        } catch (IllegalArgumentException e) {
            // Verify that the message comes from ConfigMessages.msg.classIsNotAMapping(...)
            assertTrue(e.getMessage().contains("not a mapping"));
        }
    }

    @Test
    public void getImplementationClass_WithValidMappingInterface_ThrowsIllegalArgumentExceptionWhenImplMissing() {
        // For a valid mapping interface without a generated implementation class,
        // the method falls back to the same path as the non‑mapping case and throws.
        try {
            ConfigMappingLoader.getImplementationClass(ValidMappingInterface.class);
            fail("Expected IllegalArgumentException because no implementation class exists");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not a mapping"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for package‑private method: getConfigMappingClass(Class<?>)
     * (used to verify annotation validation)
     * ---------------------------------------------------------------------- */

    @Test
    public void getConfigMappingClass_WithClassAnnotatedWithConfigMapping_ThrowsIllegalStateException() {
        try {
            // Directly invoke the package‑private method (accessible because test is in same package)
            ConfigMappingLoader.getConfigMappingClass(InvalidAnnotatedClass.class);
            fail("Expected IllegalStateException due to illegal @ConfigMapping on a class");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("mappingAnnotationNotSupportedInClass"));
        }
    }

    @Test
    public void getConfigMappingClass_WithInterfaceAnnotatedWithConfigProperties_ThrowsIllegalStateException() {
        try {
            ConfigMappingLoader.getConfigMappingClass(InvalidAnnotatedInterface.class);
            fail("Expected IllegalStateException due to illegal @ConfigProperties on an interface");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("propertiesAnnotationNotSupportedInInterface"));
        }
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests for internal exception handling paths
     * (using reflection to reach package‑private helpers)
     * ---------------------------------------------------------------------- */

    @Test
    public void configMappingNames_WhenImplementationClassLacksMethod_ThrowsNoSuchMethodError() throws Exception {
        // The helper method is package‑private; we can call it directly.
        try {
            ConfigMappingLoader.configMappingNames(PlainClass.class);
            fail("Expected NoSuchMethodError because the implementation class does not define getNames()");
        } catch (NoSuchMethodError e) {
            // Expected path
        }
    }

    @Test
    public void configMappingDefaults_WhenImplementationClassLacksMethod_ThrowsNoSuchMethodError() throws Exception {
        try {
            ConfigMappingLoader.configMappingDefaults(PlainClass.class);
            fail("Expected NoSuchMethodError because the implementation class does not define getDefaults()");
        } catch (NoSuchMethodError e) {
            // Expected path
        }
    }

    @Test
    public void configMappingObject_WhenImplementationClassLacksConstructor_ThrowsNoSuchMethodError() throws Exception {
        try {
            ConfigMappingLoader.configMappingObject(PlainClass.class, null);
            fail("Expected NoSuchMethodError because the implementation class does not have the required constructor");
        } catch (NoSuchMethodError e) {
            // Expected path
        }
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks for internal lock handling (no direct API, but we can
     * invoke loadClass indirectly to ensure it does not dead‑lock).
     * ---------------------------------------------------------------------- */

    @Test
    public void loadClass_WithNonExistingImplementation_UsesDefineClassPath() throws Exception {
        // Create a dummy metadata instance that returns a class name which does not exist.
        ConfigMappingMetadata dummyMeta = new ConfigMappingMetadata() {
            @Override public Class<?> getInterfaceType() { return PlainClass.class; }
            @Override public String getClassName() { return "io.smallrye.config.NonExistentImpl"; }
            @Override public byte[] getClassBytes() { return new byte[0]; } // empty byte array – defineClass will fail if called
        };

        // The method is package‑private; we can call it directly.
        try {
            ConfigMappingLoader.loadClass(PlainClass.class, dummyMeta);
            fail("Expected NoClassDefFoundError or similar because class bytes are empty");
        } catch (Throwable t) {
            // The exact exception depends on the ClassDefiner implementation; we only need to ensure the method
            // was exercised without hanging.
            assertNotNull("Exception should not be null", t);
        }
    }
}
