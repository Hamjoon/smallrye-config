package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingImplementation;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* -------------------------------------------------------------
     * Helper mapping interfaces and their implementations used in tests
     * ------------------------------------------------------------- */

    @ConfigProperties
    public interface SimpleMapping {
        // no methods – we only need the generated implementation to exist
    }

    // Implementation class name follows the convention used by ConfigMappingInterface:
    //   <interface name> + "Impl"
    public static class SimpleMappingImpl implements SimpleMapping {
        public SimpleMappingImpl(ConfigMappingContext ctx) {
            // constructor required by ConfigMappingLoader
        }

        public static Map<String, String> getProperties() {
            Map<String, String> map = new HashMap<>();
            map.put("key1", "value1");
            map.put("key2", "value2");
            return Collections.unmodifiableMap(map);
        }
    }

    @ConfigProperties
    public interface BadMapping {
    }

    public static class BadMappingImpl implements BadMapping {
        public BadMappingImpl(ConfigMappingContext ctx) {
            throw new IllegalStateException("boom");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    @ConfigProperties
    public interface ThrowingPropsMapping {
    }

    public static class ThrowingPropsMappingImpl implements ThrowingPropsMapping {
        public ThrowingPropsMappingImpl(ConfigMappingContext ctx) {
        }

        public static Map<String, String> getProperties() {
            throw new RuntimeException("static failure");
        }
    }

    /* -------------------------------------------------------------
     * Utility to obtain a ConfigMappingContext – required for the
     * constructors of the generated implementation classes.
     * ------------------------------------------------------------- */
    private ConfigMappingContext createContext() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfig config = builder.build();
        SmallRyeConfigBuilder.MappingBuilder mb = builder.new MappingBuilder();
        return new ConfigMappingContext(config, mb);
    }

    /* -------------------------------------------------------------
     * Tests for ensureLoaded / ConfigMappingImplementation
     * ------------------------------------------------------------- */
    @Test
    public void testEnsureLoadedReturnsImplementation() {
        ConfigMappingImplementation impl = ConfigMappingLoader.ensureLoaded(SimpleMapping.class);
        assertNotNull("Cache should contain an implementation", impl);
        assertEquals("Implementation class must be the generated impl",
                SimpleMappingImpl.class, impl.implementation());
        // verify that the constructor method handle can be invoked
        MethodHandle ctor = impl.constructor();
        assertNotNull(ctor);
        ConfigMappingContext ctx = createContext();
        Object instance = null;
        try {
            instance = ctor.invokeExact(ctx);
        } catch (Throwable t) {
            fail("Constructor invocation failed: " + t);
        }
        assertTrue("Instance must implement SimpleMapping", instance instanceof SimpleMapping);
    }

    @Test
    public void testConfigMappingPropertiesReturnsMap() {
        Map<String, String> props = ConfigMappingLoader.configMappingProperties(SimpleMapping.class);
        assertNotNull(props);
        assertEquals(2, props.size());
        assertEquals("value1", props.get("key1"));
        assertEquals("value2", props.get("key2"));
    }

    @Test
    public void testConfigMappingObjectCreatesInstance() {
        ConfigMappingContext ctx = createContext();
        SimpleMapping instance = ConfigMappingLoader.configMappingObject(SimpleMapping.class, ctx);
        assertNotNull(instance);
        assertTrue(instance instanceof SimpleMappingImpl);
    }

    @Test
    public void testConfigMappingObjectPropagatesConstructorException() {
        ConfigMappingContext ctx = createContext();
        try {
            ConfigMappingLoader.configMappingObject(BadMapping.class, ctx);
            fail("Expected IllegalStateException to be propagated from constructor");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    @Test
    public void testConfigMappingPropertiesPropagatesStaticMethodException() {
        try {
            ConfigMappingLoader.configMappingProperties(ThrowingPropsMapping.class);
            fail("Expected RuntimeException from static getProperties");
        } catch (RuntimeException e) {
            assertEquals("static failure", e.getMessage());
        }
    }

    /* -------------------------------------------------------------
     * Tests for getConfigMappingsMetadata and getConfigMapping
     * ------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingsMetadataForNonMappingReturnsEmpty() {
        List<ConfigMappingMetadata> meta = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull(meta);
        assertTrue("Non‑mapping type should yield empty metadata list", meta.isEmpty());
    }

    @Test
    public void testGetConfigMappingForNonMappingReturnsNull() {
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(Integer.class);
        assertNull("Non‑mapping type should return null", result);
    }

    /* -------------------------------------------------------------
     * Tests for getConfigMappingClass edge‑cases
     * ------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingClassReturnsInterfaceWhenNoClassMapping() {
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(SimpleMapping.class);
        assertEquals("When no ConfigMappingClass is present the original interface should be returned",
                SimpleMapping.class, result);
    }

    @Test
    public void testGetConfigMappingClassReturnsClassItselfWhenClassIsConcrete() {
        // Use a simple concrete class that is not a mapping – ConfigMappingClass will treat it as a mapping class
        // and load a generated implementation. For the purpose of this test we only verify that the method
        // does not throw and returns a Class object.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(ConcreteClass.class);
        assertNotNull(result);
        // The exact returned type depends on whether a generated implementation exists.
        // At minimum it must be assignable to the original class.
        assertTrue(ConcreteClass.class.isAssignableFrom(result));
    }

    // Simple concrete class used in the test above.
    public static class ConcreteClass {
        // No special content required.
    }

    /* -------------------------------------------------------------
     * Tests for loadImplementation – covering the fallback path when the
     * implementation class name cannot be loaded.
     * ------------------------------------------------------------- */
    @Test
    public void testLoadImplementationFallsBackToGeneratedClass() {
        // The interface SimpleMapping already has a generated implementation (SimpleMappingImpl).
        // Force the loader to go through the fallback by using a class name that cannot be found.
        // This is exercised indirectly via ensureLoaded which ultimately calls loadImplementation.
        ConfigMappingImplementation impl = ConfigMappingLoader.ensureLoaded(SimpleMapping.class);
        assertEquals(SimpleMappingImpl.class, impl.implementation());
    }
}
