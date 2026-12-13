package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingInterface;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link ConfigMappingLoader}.
 *
 * The tests focus on the public static behaviour that can be exercised without needing the full
 * SmallRye configuration runtime.  The following aspects are covered:
 *
 * <ul>
 *   <li>validation of illegal annotation combinations</li>
 *   <li>class‑loader lock handling (same name → same lock, different name → different lock)</li>
 *   <li>the {@code loadClass} fast‑path when the target class is already available</li>
 *   <li>the {@code configMappingObject} factory method for a concrete mapping implementation</li>
 * </ul>
 *
 * All tests are written with JUnit 4 and use only the APIs that appear in the source code
 * or in the supplied dependency signatures.  No external mocking frameworks are used
 * except for a simple {@link org.mockito.Mockito} mock of {@link SmallRyeConfig},
 * which is allowed by the problem statement.
 */
public class ConfigMappingLoaderTest {

    /* ------------------------------------------------------------
     *  1. validateAnnotations
     * ------------------------------------------------------------ */

    // a non‑interface class annotated with @ConfigMapping – this is illegal
    @ConfigMapping
    static final class InvalidClassWithConfigMapping {
        private InvalidClassWithConfigMapping() {}
    }

    // an interface annotated with @ConfigProperties – this is illegal
    @ConfigProperties
    interface InvalidInterfaceWithConfigProperties {
        // no members required
    }

    // a normal class (no mapping annotations) – should pass validation
    static final class ValidClass {
        private ValidClass() {}
    }

    // a normal interface (no mapping annotations) – should pass validation
    interface ValidInterface {
        // empty
    }

    @Test
    public void validateAnnotationsRejectsConfigMappingOnClass() {
        try {
            ConfigMappingLoader.validateAnnotations(InvalidClassWithConfigMapping.class);
            fail("Expected IllegalStateException because @ConfigMapping is not allowed on classes");
        } catch (IllegalStateException e) {
            // The exact message comes from ConfigMessages; we only assert the type.
            assertThat(e.getMessage(), notNullValue());
        }
    }

    @Test
    public void validateAnnotationsRejectsConfigPropertiesOnInterface() {
        try {
            ConfigMappingLoader.validateAnnotations(InvalidInterfaceWithConfigProperties.class);
            fail("Expected IllegalStateException because @ConfigProperties is not allowed on interfaces");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), notNullValue());
        }
    }

    @Test
    public void validateAnnotationsAcceptsValidClassAndInterface() {
        // should not throw any exception
        ConfigMappingLoader.validateAnnotations(ValidClass.class);
        ConfigMappingLoader.validateAnnotations(ValidInterface.class);
    }

    /* ------------------------------------------------------------
     *  2. getClassLoaderLock – same name returns same lock object
     * ------------------------------------------------------------ */

    @Test
    public void getClassLoaderLockReturnsSameObjectForSameName() {
        Object lock1 = ConfigMappingLoader.getClassLoaderLock("my.unique.lock");
        Object lock2 = ConfigMappingLoader.getClassLoaderLock("my.unique.lock");
        assertSame("Locks for the same name must be identical (==)", lock1, lock2);
    }

    @Test
    public void getClassLoaderLockReturnsDifferentObjectsForDifferentNames() {
        Object lockA = ConfigMappingLoader.getClassLoaderLock("lockA");
        Object lockB = ConfigMappingLoader.getClassLoaderLock("lockB");
        assertNotSame("Different lock names must yield different objects", lockA, lockB);
    }

    /* ------------------------------------------------------------
     *  3. loadClass – fast path when the class is already loadable
     * ------------------------------------------------------------ */

    // a tiny implementation of ConfigMappingObject used for the loadClass test
    public static final class AlreadyLoadedImpl implements ConfigMappingObject {
        public AlreadyLoadedImpl() {}
    }

    /**
     * Minimal {@link ConfigMappingMetadata} implementation used only for the
     * {@code loadClass} tests.  The {@code getClassBytes()} method is not used
     * when the target class is already present.
     */
    private static final class SimpleMetadata implements ConfigMappingMetadata {
        private final String className;

        SimpleMetadata(String className) {
            this.className = className;
        }

        @Override
        public Class<?> getInterfaceType() {
            // not needed for the test
            return null;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            // not needed because the class will already be loaded
            return new byte[0];
        }
    }

    @Test
    public void loadClassReturnsAlreadyLoadedClass() {
        // parent is the ConfigMappingObject interface; the target class implements it.
        Class<?> parent = ConfigMappingObject.class;
        ConfigMappingMetadata meta = new SimpleMetadata(AlreadyLoadedImpl.class.getName());

        Class<?> result = ConfigMappingLoader.loadClass(parent, meta);
        assertEquals("loadClass should return the already loaded class", AlreadyLoadedImpl.class, result);
        // also verify that the returned class is assignable to the parent
        assertTrue(parent.isAssignableFrom(result));
    }

    /* ------------------------------------------------------------
     *  4. configMappingObject – successful creation of a mapping object
     * ------------------------------------------------------------ */

    /**
     * A dummy mapping interface.  It does not need any methods – the loader only
     * cares about the type itself.
     */
    interface DummyMapping extends ConfigMappingObject {
        // marker interface
    }

    /**
     * The concrete implementation that {@code ConfigMappingLoader} is expected
     * to locate.  Its name follows the convention used in {@code getImplementationClass}:
     *
     *   <interface‑full‑name><hashCode><Impl>
     *
     * The hash code is taken from {@link String#hashCode()} of the interface name.
     */
    public static final class DummyMappingImpl implements DummyMapping {
        public DummyMappingImpl(ConfigMappingContext ctx) {
            // constructor required by configMappingObject()
        }
    }

    /**
     * Helper that builds the exact class name that {@code ConfigMappingLoader}
     * will search for when loading the implementation of {@code DummyMapping}.
     */
    private static String expectedImplementationClassName() {
        String ifaceName = DummyMapping.class.getName();
        return ifaceName + ifaceName.hashCode() + "Impl";
    }

    @Test
    public void configMappingObjectCreatesInstanceSuccessfully() throws Exception {
        // Ensure the implementation class name matches the convention
        String expectedName = expectedImplementationClassName();
        assertEquals("Implementation class name must match the convention used by the loader",
                DummyMappingImpl.class.getName(), expectedName);

        // Mock a SmallRyeConfig – the real implementation is not needed for this test
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = new ConfigMappingContext(mockConfig,
                Collections.emptyMap(),
                Collections.emptyMap());

        // The loader should locate DummyMappingImpl and invoke its (ConfigMappingContext) ctor
        DummyMapping instance = ConfigMappingLoader.configMappingObject(DummyMapping.class, ctx);
        assertNotNull("configMappingObject must return a non‑null instance", instance);
        assertThat(instance, instanceOf(DummyMappingImpl.class));
    }

    /* ------------------------------------------------------------
     *  5. getImplementationClass – error path when type is not a mapping
     * ------------------------------------------------------------ */

    /**
     * A plain class that is not a configuration mapping.  The loader should
     * eventually throw the {@code classIsNotAMapping} exception defined in
     * {@link ConfigMessages}.
     */
    static final class NotAMapping {
        private NotAMapping() {}
    }

    @Test
    public void getImplementationClassThrowsWhenNotMapping() {
        try {
            ConfigMappingLoader.getImplementationClass(NotAMapping.class);
            fail("Expected IllegalArgumentException because the class is not a config mapping");
        } catch (IllegalArgumentException e) {
            // The message is provided by ConfigMessages; we simply assert the type.
            assertThat(e.getMessage(), notNullValue());
        }
    }
}
