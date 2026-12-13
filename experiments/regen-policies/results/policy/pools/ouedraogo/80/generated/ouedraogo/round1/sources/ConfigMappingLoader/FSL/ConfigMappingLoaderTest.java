package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    // -------------------------------------------------------------------------
    // Helper types used by the tests
    // -------------------------------------------------------------------------

    /** Simple implementation of {@link ConfigMappingMetadata} used in the tests. */
    private static final class TestMetadata implements ConfigMappingMetadata {
        private final Class<?> interfaceType;
        private final String className;
        private final byte[] classBytes;

        TestMetadata(Class<?> interfaceType, String className, byte[] classBytes) {
            this.interfaceType = interfaceType;
            this.className = className;
            this.classBytes = classBytes;
        }

        @Override
        public Class<?> getInterfaceType() {
            return interfaceType;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            return classBytes;
        }
    }

    /** Dummy ConfigMapping interface – used to test annotation validation. */
    @ConfigMapping
    private interface DummyConfigMappingInterface {
        // no methods required
    }

    /** Dummy class annotated with @ConfigMapping – illegal, should trigger validation error. */
    @ConfigMapping
    private static final class DummyConfigMappingClass {
        // no members
    }

    /** Dummy interface annotated with @ConfigProperties – illegal, should trigger validation error. */
    @ConfigProperties
    private interface DummyConfigPropertiesInterface {
        // no members
    }

    /** Simple implementation of {@link ConfigMappingObject} used for successful object creation tests. */
    private interface SimpleMapping extends ConfigMappingObject {
        // marker interface
    }

    /** Implementation class that follows the naming convention expected by {@code getImplementationClass}. */
    public static final class SimpleMappingImpl implements SimpleMapping {
        // static methods required by the loader
        public static Map<String, Map<String, Set<String>>> getNames() {
            return Collections.singletonMap("root",
                    Collections.singletonMap("sub", Collections.emptySet()));
        }

        public static Map<String, String> getDefaults() {
            return Collections.singletonMap("key", "value");
        }

        public SimpleMappingImpl(ConfigMappingContext ctx) {
            // constructor used by configMappingObject()
        }
    }

    /** Implementation class WITHOUT a proper constructor – used to test error handling. */
    public static final class NoConstructorMapping implements SimpleMapping {
        // No constructor taking ConfigMappingContext
    }

    /** Implementation class whose static methods throw runtime exceptions – used to test propagation. */
    public static final class ThrowingMapping implements SimpleMapping {
        public static Map<String, Map<String, Set<String>>> getNames() {
            throw new RuntimeException("boom");
        }

        public static Map<String, String> getDefaults() {
            throw new RuntimeException("boom");
        }

        public ThrowingMapping(ConfigMappingContext ctx) {
            // normal constructor
        }
    }

    /** A class that already exists and will be returned by {@code loadClass} when it is found. */
    public static final class AlreadyLoaded implements SimpleMapping {
        public AlreadyLoaded(ConfigMappingContext ctx) {
        }
    }

    // -------------------------------------------------------------------------
    // Test infrastructure for replacing the private static final CACHE field
    // -------------------------------------------------------------------------

    private static final Field CACHE_FIELD;
    private static final ClassValue<?> ORIGINAL_CACHE;

    static {
        try {
            CACHE_FIELD = ConfigMappingLoader.class.getDeclaredField("CACHE");
            CACHE_FIELD.setAccessible(true);
            // remove final modifier
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(CACHE_FIELD, CACHE_FIELD.getModifiers() & ~Modifier.FINAL);
            ORIGINAL_CACHE = (ClassValue<?>) CACHE_FIELD.get(null);
        } catch (Exception e) {
            throw new AssertionError("Failed to obtain reference to ConfigMappingLoader.CACHE", e);
        }
    }

    @After
    public void restoreCache() throws Exception {
        // restore the original CACHE after each test to avoid cross‑test contamination
        CACHE_FIELD.set(null, ORIGINAL_CACHE);
    }

    private void replaceCacheWith(final ClassValue<?> newCache) throws Exception {
        CACHE_FIELD.set(null, newCache);
    }

    // -------------------------------------------------------------------------
    // Tests for validateAnnotations
    // -------------------------------------------------------------------------

    @Test
    public void testValidateAnnotationsRejectsConfigMappingOnClass() throws Exception {
        try {
            ConfigMappingLoader.validateAnnotations(DummyConfigMappingClass.class);
            fail("Expected IllegalStateException because @ConfigMapping on a class is illegal");
        } catch (IllegalStateException e) {
            // Expected – message comes from ConfigMessages.msg.mappingAnnotationNotSupportedInClass
            assertTrue(e.getMessage().contains("mappingAnnotationNotSupportedInClass"));
        }
    }

    @Test
    public void testValidateAnnotationsRejectsConfigPropertiesOnInterface() throws Exception {
        try {
            ConfigMappingLoader.validateAnnotations(DummyConfigPropertiesInterface.class);
            fail("Expected IllegalStateException because @ConfigProperties on an interface is illegal");
        } catch (IllegalStateException e) {
            // Expected – message comes from ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface
            assertTrue(e.getMessage().contains("propertiesAnnotationNotSupportedInInterface"));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderLock (private static)
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassLoaderLockReturnsSameObjectForSameName() throws Exception {
        // Access the private method via reflection
        java.lang.reflect.Method method = ConfigMappingLoader.class
                .getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);

        Object lock1 = method.invoke(null, "my.test.Class");
        Object lock2 = method.invoke(null, "my.test.Class");

        assertSame("Lock objects for the same class name must be identical (cached)", lock1, lock2);
    }

    @Test
    public void testGetClassLoaderLockReturnsDifferentObjectsForDifferentNames() throws Exception {
        java.lang.reflect.Method method = ConfigMappingLoader.class
                .getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);

        Object lockA = method.invoke(null, "ClassA");
        Object lockB = method.invoke(null, "ClassB");

        assertNotSame("Different class names must yield different lock objects", lockA, lockB);
    }

    // -------------------------------------------------------------------------
    // Tests for configMappingNames and configMappingDefaults
    // -------------------------------------------------------------------------

    @Test
    public void testConfigMappingNamesSuccess() throws Exception {
        // Replace CACHE with a ClassValue that returns our SimpleMappingImpl holder
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(SimpleMappingImpl.class);
            }
        };
        replaceCacheWith(fakeCache);

        Map<String, Map<String, Set<String>>> names = ConfigMappingLoader
                .configMappingNames(SimpleMapping.class);

        assertNotNull(names);
        assertTrue(names.containsKey("root"));
        assertTrue(names.get("root").containsKey("sub"));
    }

    @Test
    public void testConfigMappingNamesNoSuchMethodError() throws Exception {
        // Use a holder whose implementation class does NOT contain a static getNames method
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(NoConstructorMapping.class);
            }
        };
        replaceCacheWith(fakeCache);

        try {
            ConfigMappingLoader.configMappingNames(SimpleMapping.class);
            fail("Expected NoSuchMethodError because getNames method is missing");
        } catch (NoSuchMethodError e) {
            assertTrue(e.getMessage().contains("getNames"));
        }
    }

    @Test
    public void testConfigMappingNamesPropagatesRuntimeException() throws Exception {
        // Use a holder whose implementation class throws RuntimeException from getNames()
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(ThrowingMapping.class);
            }
        };
        replaceCacheWith(fakeCache);

        try {
            ConfigMappingLoader.configMappingNames(SimpleMapping.class);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    @Test
    public void testConfigMappingDefaultsSuccess() throws Exception {
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(SimpleMappingImpl.class);
            }
        };
        replaceCacheWith(fakeCache);

        Map<String, String> defaults = ConfigMappingLoader.configMappingDefaults(SimpleMapping.class);
        assertNotNull(defaults);
        assertEquals("value", defaults.get("key"));
    }

    @Test
    public void testConfigMappingDefaultsNoSuchMethodError() throws Exception {
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(NoConstructorMapping.class);
            }
        };
        replaceCacheWith(fakeCache);

        try {
            ConfigMappingLoader.configMappingDefaults(SimpleMapping.class);
            fail("Expected NoSuchMethodError because getDefaults method is missing");
        } catch (NoSuchMethodError e) {
            assertTrue(e.getMessage().contains("getDefaults"));
        }
    }

    @Test
    public void testConfigMappingDefaultsPropagatesRuntimeException() throws Exception {
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(ThrowingMapping.class);
            }
        };
        replaceCacheWith(fakeCache);

        try {
            ConfigMappingLoader.configMappingDefaults(SimpleMapping.class);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Tests for configMappingObject
    // -------------------------------------------------------------------------

    private ConfigMappingContext dummyContext() {
        // SmallRyeConfig can be mocked with Mockito – it is not part of the library under test.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        return new ConfigMappingContext(config, Collections.emptyMap());
    }

    @Test
    public void testConfigMappingObjectSuccess() throws Exception {
        // Set up CACHE to return SimpleMappingImpl
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(SimpleMappingImpl.class);
            }
        };
        replaceCacheWith(fakeCache);

        SimpleMapping instance = ConfigMappingLoader
                .configMappingObject(SimpleMapping.class, dummyContext());

        assertNotNull(instance);
        assertTrue(instance instanceof SimpleMappingImpl);
    }

    @Test
    public void testConfigMappingObjectMissingConstructor() throws Exception {
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(NoConstructorMapping.class);
            }
        };
        replaceCacheWith(fakeCache);

        try {
            ConfigMappingLoader.configMappingObject(SimpleMapping.class, dummyContext());
            fail("Expected NoSuchMethodError because the required constructor is missing");
        } catch (NoSuchMethodError e) {
            assertTrue(e.getMessage().contains("<init>"));
        }
    }

    @Test
    public void testConfigMappingObjectConstructorThrowsRuntimeException() throws Exception {
        // Use a subclass whose constructor deliberately throws
        class BadCtor implements SimpleMapping {
            public BadCtor(ConfigMappingContext ctx) {
                throw new RuntimeException("ctor failure");
            }
        }

        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> fakeCache = new ClassValue<>() {
            @Override
            protected ConfigMappingLoader.ConfigMappingObjectHolder computeValue(Class<?> type) {
                return new ConfigMappingLoader.ConfigMappingObjectHolder(BadCtor.class);
            }
        };
        replaceCacheWith(fakeCache);

        try {
            ConfigMappingLoader.configMappingObject(SimpleMapping.class, dummyContext());
            fail("Expected RuntimeException to be propagated from the constructor");
        } catch (RuntimeException e) {
            assertEquals("ctor failure", e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Tests for loadClass synchronization and fallback behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testLoadClassReturnsAlreadyLoadedClass() throws Exception {
        // Create metadata that points to a class that already exists in the classpath
        TestMetadata metadata = new TestMetadata(
                SimpleMapping.class,
                AlreadyLoaded.class.getName(),
                new byte[0] // class bytes are irrelevant because the class will be found first
        );

        // Invoke the private static loadClass method via reflection
        java.lang.reflect.Method loadClassMethod = ConfigMappingLoader.class
                .getDeclaredMethod("loadClass", Class.class, ConfigMappingMetadata.class);
        loadClassMethod.setAccessible(true);

        Class<?> result = (Class<?>) loadClassMethod.invoke(null, SimpleMapping.class, metadata);
        assertEquals(AlreadyLoaded.class, result);
    }

    @Test
    public void testLoadClassDefinesNewClassWhenNotPresent() throws Exception {
        // Define a unique class name that does NOT exist yet
        final String dynamicClassName = "io.smallrye.config.DynamicGeneratedImpl";

        // Minimal bytecode for an empty class implementing ConfigMappingObject.
        // The byte array is deliberately empty – ClassDefiner.defineClass will throw,
        // but we can still verify that loadClass attempts to define the class.
        byte[] emptyBytes = new byte[0];

        TestMetadata metadata = new TestMetadata(
                SimpleMapping.class,
                dynamicClassName,
                emptyBytes
        );

        java.lang.reflect.Method loadClassMethod = ConfigMappingLoader.class
                .getDeclaredMethod("loadClass", Class.class, ConfigMappingMetadata.class);
        loadClassMethod.setAccessible(true);

        try {
            loadClassMethod.invoke(null, SimpleMapping.class, metadata);
            fail("Expected a linkage error because the byte array does not represent a valid class");
        } catch (Throwable t) {
            // The exact exception type depends on the ClassDefiner implementation,
            // but we assert that something went wrong during class definition.
            assertTrue(t.getCause() != null);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for getImplementationClass error handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetImplementationClassThrowsWhenNotMapping() throws Exception {
        // Dummy interface without any mapping metadata/annotations
        interface NotAMapping {
        }

        try {
            ConfigMappingLoader.getImplementationClass(NotAMapping.class);
            fail("Expected IllegalArgumentException because the class is not a config mapping");
        } catch (IllegalArgumentException e) {
            // Verify that the message originates from ConfigMessages.msg.classIsNotAMapping
            assertTrue(e.getMessage().contains("classIsNotAMapping"));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for ConfigMappingObjectHolder accessor
    // -------------------------------------------------------------------------

    @Test
    public void testConfigMappingObjectHolderReturnsImplementationClass() throws Exception {
        Constructor<? extends ConfigMappingObject> ctor = SimpleMappingImpl.class
                .getDeclaredConstructor(ConfigMappingContext.class);
        // Use reflection to instantiate the holder directly
        Constructor<?> holderCtor = ConfigMappingLoader.ConfigMappingObjectHolder.class
                .getDeclaredConstructor(Class.class);
        holderCtor.setAccessible(true);
        Object holder = holderCtor.newInstance(SimpleMappingImpl.class);

        java.lang.reflect.Method getImplMethod = ConfigMappingLoader.ConfigMappingObjectHolder.class
                .getMethod("getImplementationClass");
        Class<?> implClass = (Class<?>) getImplMethod.invoke(holder);
        assertEquals(SimpleMappingImpl.class, implClass);
    }

    // -------------------------------------------------------------------------
    // Clean‑up helper (restore original CACHE after each test)
    // -------------------------------------------------------------------------

    // The @After method defined earlier already restores the original CACHE.
}
