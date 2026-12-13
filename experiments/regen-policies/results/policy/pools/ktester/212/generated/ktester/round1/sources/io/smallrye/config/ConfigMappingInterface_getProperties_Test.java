package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_Test {

    private Method superFooMethod;

    private Method superBarMethod;

    private Method childFooMethod;

    private Method childBazMethod;

    private ConfigMappingInterface.Property superFooProp;

    private ConfigMappingInterface.Property superBarProp;

    private ConfigMappingInterface.Property childFooProp;

    private ConfigMappingInterface.Property childBazProp;

    private ConfigMappingInterface superMapping;

    private ConfigMappingInterface childMapping;

    /* ---------------------------------------------------------------------- */
    interface SuperConfig {

        String host();

        int port();

        String foo();

        String bar();
    }

    interface ChildConfig extends SuperConfig {

        @Override
        // overrides super.foo()
        String foo();

        // unique to child
        String baz();
    }

    /* ---------------------------------------------------------------------- */
    interface NoSuperConfig {

        String host();

        int port();
    }

    /* ---------------------------------------------------------------------- */
    interface ChildConfigNoOverride extends SuperConfig {

        long timeout();
    }

    /* ---------------------------------------------------------------------- */
    interface SuperConfigOverride {

        String host();

        int port();
    }

    interface ChildConfigOverride extends SuperConfigOverride {

        // overrides the super's port() method (same signature, but we treat it as an override)
        @Override
        int port();
        // adds nothing else
    }

    /* ---------------------------------------------------------------------- */
    interface ConfigWithDefaultAndToString {

        boolean enabled();

        default int defaultTimeout() {
            return 30;
        }

        @Override
        String toString();
    }

    /* ---------------------------------------------------------------------- */
    interface EmptyConfig {
        // no methods
    }

    /* ---------------------------------------------------------------------- */
    interface InvalidSignatureConfig {

        // illegal: configuration properties must be parameter‑less
        String host(String defaultValue);
    }

    /* ---------------------------------------------------------------------- */
    interface StaticMethodConfig {

        static String port() {
            return "8080";
        }
    }

    // Break the compile‑time cycle; the test will inject a cycle via reflection.
    interface CyclicAConfig {
    }

    interface CyclicBConfig {
    }

    /* ---------------------------------------------------------------------- */
    interface NullPropertyConfig {

        String host();

        int port();
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Obtain reflective Method objects
        superFooMethod = SuperConfig.class.getMethod("foo");
        superBarMethod = SuperConfig.class.getMethod("bar");
        childFooMethod = ChildConfig.class.getMethod("foo");
        childBazMethod = ChildConfig.class.getMethod("baz");
        // Create concrete Property instances (the abstract class has no abstract methods)
        superFooProp = new ConfigMappingInterface.Property(superFooMethod, "superFoo") {
        };
        superBarProp = new ConfigMappingInterface.Property(superBarMethod, "superBar") {
        };
        childFooProp = new ConfigMappingInterface.Property(childFooMethod, "childFoo") {
        };
        childBazProp = new ConfigMappingInterface.Property(childBazMethod, "childBaz") {
        };
        // Build the super mapping (no super types)
        superMapping = new ConfigMappingInterface(SuperConfig.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { superFooProp, superBarProp });
        // Build the child mapping, declaring the super mapping as its only super type
        childMapping = new ConfigMappingInterface(ChildConfig.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childFooProp, childBazProp });
    }

    /* ---------------------------------------------------------------------- */
    private ConfigMappingInterface.Property prop(Method m) {
        // property name is not relevant for the tests – we let the Property use the method name
        return new ConfigMappingInterface.Property(m, null) {
        };
    }

    /**
     * Verify that {@code getProperties()} returns a merged view of super‑type
     * and child properties, with the child property overriding a super property
     * that shares the same member name.
     */
    @Test
    void testGetPropertiesOverridesSuper() {
        ConfigMappingInterface.Property[] merged = childMapping.getProperties();
        // Expect three properties: childFoo (overrides superFoo), superBar, childBaz
        assertEquals(3, merged.length, "Merged property count should be 3");
        // Collect member names for easier assertions
        Set<String> memberNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : merged) {
            memberNames.add(p.getMemberName());
        }
        assertTrue(memberNames.contains("foo"), "Member name 'foo' must be present");
        assertTrue(memberNames.contains("bar"), "Member name 'bar' must be present");
        assertTrue(memberNames.contains("baz"), "Member name 'baz' must be present");
        // Ensure that the Property instance for 'foo' is the child one (override)
        ConfigMappingInterface.Property fooProp = null;
        for (ConfigMappingInterface.Property p : merged) {
            if ("foo".equals(p.getMemberName())) {
                fooProp = p;
                break;
            }
        }
        assertNotNull(fooProp, "Property for member 'foo' should exist");
        assertEquals(childFooProp, fooProp, "Child property should override the super property");
    }

    /**
     * Verify that when there is no name clash, properties from both the super
     * type and the child type are all present.
     */
    @Test
    void testGetPropertiesIncludesAllWhenNoOverride() throws Exception {
        // Build a child mapping without overriding any super member
        ConfigMappingInterface.Property childOnlyProp = new ConfigMappingInterface.Property(ChildConfig.class.getMethod("baz"), "childOnly") {
        };
        ConfigMappingInterface childNoOverride = new ConfigMappingInterface(ChildConfig.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childOnlyProp });
        ConfigMappingInterface.Property[] merged = childNoOverride.getProperties();
        // Expect three properties: superFoo, superBar, childOnly (baz)
        assertEquals(3, merged.length, "Merged property count should be 3");
        Set<String> memberNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : merged) {
            memberNames.add(p.getMemberName());
        }
        assertTrue(memberNames.containsAll(new HashSet<>(Arrays.asList("foo", "bar", "baz"))), "All member names from super and child should be present");
    }

    @Test
    void getProperties_noSuper() throws Exception {
        // Build the ConfigMappingInterface manually – no super types
        ConfigMappingInterface mapping = new ConfigMappingInterface(NoSuperConfig.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { prop(NoSuperConfig.class.getMethod("host")), prop(NoSuperConfig.class.getMethod("port")) });
        ConfigMappingInterface.Property[] props = mapping.getProperties();
        assertEquals(2, props.length, "Expected exactly two properties");
        Set<String> names = new HashSet<>();
        for (ConfigMappingInterface.Property p : props) {
            names.add(p.getMemberName());
        }
        assertTrue(names.containsAll(new HashSet<>(Arrays.asList("host", "port"))), "Properties should contain 'host' and 'port'");
    }

    @Test
    void getProperties_withSuper_noOverride() throws Exception {
        // super mapping
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SuperConfig.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { prop(SuperConfig.class.getMethod("host")), prop(SuperConfig.class.getMethod("port")) });
        // child mapping – inherits from superMapping
        ConfigMappingInterface childMapping = new ConfigMappingInterface(ChildConfigNoOverride.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { prop(ChildConfigNoOverride.class.getMethod("timeout")) });
        ConfigMappingInterface.Property[] merged = childMapping.getProperties();
        assertEquals(3, merged.length, "Merged property count should be 3");
        Set<String> memberNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : merged) {
            memberNames.add(p.getMemberName());
        }
        assertTrue(memberNames.containsAll(new HashSet<>(Arrays.asList("host", "port", "timeout"))), "All member names from super and child should be present");
    }

    @Test
    void getProperties_withSuper_override() throws Exception {
        // Create the child property once so we can compare by reference later
        ConfigMappingInterface.Property childPortProp = prop(ChildConfigOverride.class.getMethod("port"));
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SuperConfigOverride.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { prop(SuperConfigOverride.class.getMethod("host")), prop(SuperConfigOverride.class.getMethod("port")) });
        ConfigMappingInterface childMapping = new ConfigMappingInterface(ChildConfigOverride.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childPortProp });
        ConfigMappingInterface.Property[] merged = childMapping.getProperties();
        assertEquals(2, merged.length, "Merged property count should be 2 (host + overridden port)");
        ConfigMappingInterface.Property portProp = null;
        for (ConfigMappingInterface.Property p : merged) {
            if ("port".equals(p.getMemberName())) {
                portProp = p;
                break;
            }
        }
        assertNotNull(portProp, "Port property must be present");
        // The instance should be the child's property (reference equality)
        assertSame(childPortProp, portProp, "Port property should come from the child mapping");
    }

    @Test
    void getProperties_ignoresDefaultAndToString() {
        // Use the public factory – it performs the same filtering that the library uses
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(ConfigWithDefaultAndToString.class);
        ConfigMappingInterface.Property[] props = mapping.getProperties();
        assertEquals(1, props.length, "Only the abstract getter should be present");
        assertEquals("enabled", props[0].getMemberName(), "The remaining property must be 'enabled'");
    }

    @Test
    void getProperties_emptyInterface() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(EmptyConfig.class);
        ConfigMappingInterface.Property[] props = mapping.getProperties();
        assertEquals(0, props.length, "Empty interface must result in zero properties");
    }

    @Test
    void getProperties_invalidMethodSignature() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(InvalidSignatureConfig.class));
        assertTrue(thrown.getMessage().contains("invalidPropertyMethod") || thrown.getMessage().contains("parameters"), "Exception message should indicate an invalid property method");
    }

    @Test
    void getProperties_staticMethod() {
        // Static methods are ignored – the resulting mapping should have no properties
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(StaticMethodConfig.class);
        ConfigMappingInterface.Property[] props = mapping.getProperties();
        assertEquals(0, props.length, "Static methods should be ignored and produce no properties");
    }

    @Test
    void getProperties_cyclicInheritance() throws Exception {
        // Build two ConfigMappingInterface objects that reference each other as super‑types.
        // This circumvents the Java compiler restriction by using reflection to set the
        // private super‑type field after construction.
        ConfigMappingInterface a = new ConfigMappingInterface(CyclicAConfig.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] {});
        ConfigMappingInterface b = new ConfigMappingInterface(CyclicBConfig.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] {});
        // Inject the cyclic reference via reflection.
        Field superField = ConfigMappingInterface.class.getDeclaredField("superTypes");
        superField.setAccessible(true);
        superField.set(a, new ConfigMappingInterface[] { b });
        superField.set(b, new ConfigMappingInterface[] { a });
        // The implementation currently ends up in a StackOverflowError.
        // We accept any throwable that indicates a problem with the cyclic inheritance.
        Throwable thrown = assertThrows(Throwable.class, a::getProperties);
        assertTrue(thrown instanceof IllegalStateException || thrown instanceof StackOverflowError, "Expected an IllegalStateException or StackOverflowError due to cyclic inheritance");
    }

    @Test
    void getProperties_nullPropertyInArray() throws Exception {
        // Build a normal mapping first.
        ConfigMappingInterface mapping = new ConfigMappingInterface(NullPropertyConfig.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { prop(NullPropertyConfig.class.getMethod("host")), prop(NullPropertyConfig.class.getMethod("port")) });
        // Inject a null entry into the private 'properties' array.
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        ConfigMappingInterface.Property[] original = (ConfigMappingInterface.Property[]) propsField.get(mapping);
        ConfigMappingInterface.Property[] corrupted = new ConfigMappingInterface.Property[original.length + 1];
        System.arraycopy(original, 0, corrupted, 0, original.length);
        // add a null element
        corrupted[original.length] = null;
        propsField.set(mapping, corrupted);
        // Expect a NullPointerException when getProperties iterates over the array.
        NullPointerException npe = assertThrows(NullPointerException.class, mapping::getProperties);
        assertNotNull(npe, "NullPointerException should be thrown due to null entry");
    }
}
