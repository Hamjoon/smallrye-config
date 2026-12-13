package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingInterface}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API method signatures and basic functionality</li>
 *   <li>Edge cases such as {@code null} arguments and caching behaviour</li>
 *   <li>Inheritance handling (super types and property aggregation)</li>
 *   <li>Naming‑strategy detection via {@code @ConfigMapping}</li>
 *   <li>Structure of the {@code getNames()} map</li>
 *   <li>Exception handling for {@code getClassBytes()}</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – all objects are created through the
 * constructors or factory methods that are part of the library source.
 */
public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------------
     *  Helper configuration interfaces used throughout the tests
     * ------------------------------------------------------------- */

    // Simple configuration interface – no @ConfigMapping annotation
    interface SimpleConfig {
        String name();

        int count();
    }

    // Base interface used to test super‑type handling
    interface BaseConfig {
        String base();
    }

    // Child interface that extends BaseConfig – used for super‑type tests
    interface ChildConfig extends BaseConfig {
        long child();
    }

    // Interface annotated with @ConfigMapping to test naming‑strategy support
    @ConfigMapping(prefix = "demo", namingStrategy = NamingStrategy.SNAKE_CASE)
    interface AnnotatedConfig {
        String someValue();

        // default method – should be ignored for property generation
        default String ignored() {
            return "ignored";
        }
    }

    /* -------------------------------------------------------------
     *  1. Basic public‑API behaviour
     * ------------------------------------------------------------- */

    @Test
    public void testGetImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(SimpleConfig.class);
        assertTrue("Implementation name must end with $$CMImpl",
                implName.endsWith("$$CMImpl"));
        assertTrue("Implementation name must start with the fully‑qualified interface name",
                implName.startsWith(SimpleConfig.class.getName()));
    }

    @Test
    public void testGetConfigurationInterfaceCaching() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertSame("The same ConfigMappingInterface instance must be returned for repeated calls",
                first, second);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigurationInterfaceNullArgument() {
        ConfigMappingInterface.getConfigurationInterface(null);
    }

    @Test
    public void testGetInterfaceTypeAndClassName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
        assertEquals(ConfigMappingInterface.getImplementationClassName(SimpleConfig.class), cmi.getClassName());
    }

    @Test
    public void testGetClassBytesThrowsIllegalStateException() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        try {
            cmi.getClassBytes();
            fail("Expected IllegalStateException from ConfigMessages.couldNotGenerateMapping");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.couldNotGenerateMapping – we only verify the type.
        }
    }

    /* -------------------------------------------------------------
     *  2. Super‑type handling
     * ------------------------------------------------------------- */

    @Test
    public void testSuperTypesArray() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        ConfigMappingInterface[] supers = child.getSuperTypes();

        // ChildConfig extends BaseConfig; we expect exactly one super‑type entry.
        assertEquals("ChildConfig should have exactly one super type", 1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());
    }

    @Test
    public void testPropertiesIncludeSuperTypeMembers() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        Property[] props = child.getProperties();

        // Collect member names for easier assertions
        Set<String> memberNames = new HashSet<>();
        for (Property p : props) {
            memberNames.add(p.getMemberName());
        }

        assertTrue("Inherited property 'base' must be present", memberNames.contains("base"));
        assertTrue("Declared property 'child' must be present", memberNames.contains("child"));
    }

    /* -------------------------------------------------------------
     *  3. Naming‑strategy detection
     * ------------------------------------------------------------- */

    @Test
    public void testHasNamingStrategyWhenAnnotated() {
        ConfigMappingInterface annotated = ConfigMappingInterface.getConfigurationInterface(AnnotatedConfig.class);
        assertTrue("Annotated interface must report having a naming strategy", annotated.hasNamingStrategy());
        assertEquals("Naming strategy must match the one defined in the annotation",
                NamingStrategy.SNAKE_CASE, annotated.getNamingStrategy());
    }

    @Test
    public void testHasNamingStrategyWhenNotAnnotated() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertFalse("Non‑annotated interface must not have a naming strategy", simple.hasNamingStrategy());
        assertEquals("Default naming strategy must be KEBAB_CASE",
                NamingStrategy.KEBAB_CASE, simple.getNamingStrategy());
    }

    /* -------------------------------------------------------------
     *  4. getNames() structure verification
     * ------------------------------------------------------------- */

    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, Map<String, Set<String>>> names = simple.getNames();

        // The outer map key is the fully qualified class name of the root interface
        assertTrue("Names map must contain the root interface name",
                names.containsKey(SimpleConfig.class.getName()));

        Map<String, Set<String>> inner = names.get(SimpleConfig.class.getName());

        // The root path is the empty string
        assertTrue("Inner map must contain the empty path for root properties",
                inner.containsKey(""));

        Set<String> rootProps = inner.get("");
        // Expected property names are the method names (no @WithName annotation)
        assertTrue("Root properties must contain 'name'", rootProps.contains("name"));
        assertTrue("Root properties must contain 'count'", rootProps.contains("count"));
    }

    /* -------------------------------------------------------------
     *  5. Property type specific checks (primitive, leaf, optional)
     * ------------------------------------------------------------- */

    @Test
    public void testPrimitivePropertyBehaviour() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = simple.getProperties();

        // Find the primitive 'int count()' property
        PrimitiveProperty intProp = null;
        for (Property p : props) {
            if (p.getMemberName().equals("count") && p.isPrimitive()) {
                intProp = (PrimitiveProperty) p;
                break;
            }
        }
        assertNotNull("Primitive property for 'count' must be detected", intProp);
        assertEquals(int.class, intProp.getPrimitiveType());
        assertEquals(Integer.class, intProp.getBoxType());
        assertFalse("Primitive property without @WithConverter must report hasConvertWith() == false",
                intProp.hasConvertWith());
    }

    @Test
    public void testOptionalLeafPropertyBehaviour() {
        // Define an interface with an Optional<String> method
        interface OptionalConfig {
            Optional<String> maybe();
        }

        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(OptionalConfig.class);
        Property[] props = cfg.getProperties();

        assertEquals("Exactly one property expected", 1, props.length);
        Property prop = props[0];
        assertTrue("Property must be recognised as optional", prop.isOptional());

        OptionalProperty optProp = (OptionalProperty) prop;
        assertTrue("Nested property of optional must be a leaf", optProp.getNestedProperty().isLeaf());
        LeafProperty leaf = optProp.getNestedProperty().asLeaf();
        assertEquals(String.class, leaf.getValueRawType());
    }

    /* -------------------------------------------------------------
     *  6. toString method detection (generated vs. none)
     * ------------------------------------------------------------- */

    @Test
    public void testToStringMethodDetection() {
        // Interface that defines a custom toString() method – should be ignored as a property
        interface ToStringConfig {
            String toString(); // not default, returns String
            String value();
        }

        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ToStringConfig.class);
        Property[] props = cfg.getProperties();

        // The generated ToStringMethod should be present internally but not part of the returned properties
        boolean hasToStringProp = false;
        for (Property p : props) {
            if (p.isToStringMethod()) {
                hasToStringProp = true;
                break;
            }
        }
        assertFalse("Explicit toString() method must not appear as a configuration property", hasToStringProp);
    }

    /* -------------------------------------------------------------
     *  7. Internal helper methods – Path building sanity checks
     * ------------------------------------------------------------- */

    @Test
    public void testPathUtilitySimple() {
        // Directly exercise the private static Path class via reflection
        // (allowed because the class is package‑private)
        try {
            java.lang.reflect.Constructor<Path> ctor = Path.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            Path path = ctor.newInstance();

            // Build a simple path for a leaf property named "foo"
            java.lang.reflect.Method getMethod = Path.class.getDeclaredMethod("get", Property.class, NamingStrategy.class);
            getMethod.setAccessible(true);
            // Create a dummy LeafProperty for the test
            java.lang.reflect.Constructor<LeafProperty> leafCtor =
                    LeafProperty.class.getDeclaredConstructor(Method.class, String.class, Type.class,
                            Class.class, String.class);
            leafCtor.setAccessible(true);
            Method dummyMethod = SimpleConfig.class.getMethod("name");
            LeafProperty leaf = leafCtor.newInstance(dummyMethod, null, String.class, null, null);

            String generated = (String) getMethod.invoke(path, leaf, NamingStrategy.KEBAB_CASE);
            assertEquals("Leaf property without explicit name should resolve to method name",
                    "name", generated);
        } catch (Exception e) {
            fail("Reflection on Path utilities failed: " + e);
        }
    }
}
