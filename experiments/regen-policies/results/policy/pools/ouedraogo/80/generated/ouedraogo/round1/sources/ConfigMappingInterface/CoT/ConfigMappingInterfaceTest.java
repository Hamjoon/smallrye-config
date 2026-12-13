package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.DefaultMethodProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* --------------------------------------------------------------
     *  1.  List of public methods (including signatures)
     * --------------------------------------------------------------
     *
     *   public static ConfigMappingInterface getConfigurationInterface(Class<?> interfaceType)
     *   public Class<?> getInterfaceType()
     *   public String getClassName()
     *   public ConfigMappingInterface[] getSuperTypes()
     *   public Property[] getProperties()
     *   public Map<String, Map<String, Set<String>>> getNames()
     *   public boolean hasNamingStrategy()
     *   public NamingStrategy getNamingStrategy()
     *   public byte[] getClassBytes()
     *
     */

    /* --------------------------------------------------------------
     *  Helper interfaces used in the tests
     * -------------------------------------------------------------- */

    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {
        int timeout();

        @WithDefault("default-name")
        String name();

        Optional<String> optionalValue();

        Map<String, Integer> mapValues();

        List<String> listValues();

        Group group();

        // default method – should be ignored as a property
        default String description() {
            return "default description";
        }

        interface Group {
            String sub();
        }
    }

    // Interface without @ConfigMapping – used to test default naming strategy handling
    interface NoAnnotationConfig {
        boolean flag();
    }

    // Interface that deliberately violates the rules (void method) – used to test exception handling
    @ConfigMapping
    interface InvalidConfig {
        void broken(); // illegal: void return type
    }

    // Non‑interface class – used to test that getConfigurationInterface returns null
    static class NotAnInterface {
        public int value() { return 1; }
    }

    // Interface whose name starts with "java" – should be ignored by the factory
    @ConfigMapping
    interface javaLike extends java.io.Serializable {
        int something();
    }

    /* --------------------------------------------------------------
     *  2.  Basic test cases for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testGetConfigurationInterface_validInterface() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull("Configuration interface should be created", cmi);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
    }

    @Test
    public void testGetConfigurationInterface_nullArgument() {
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected NullPointerException because of null argument");
        } catch (NullPointerException e) {
            // expected – Assert.checkNotNullParam throws NPE
        }
    }

    @Test
    public void testGetConfigurationInterface_nonInterface() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(NotAnInterface.class);
        assertNull("Non‑interface class should return null", cmi);
    }

    @Test
    public void testGetConfigurationInterface_javaPackage() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(javaLike.class);
        assertNull("Interface whose name starts with \"java\" should be ignored", cmi);
    }

    @Test
    public void testGetInterfaceType() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
    }

    @Test
    public void testGetClassName_format() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String className = cmi.getClassName();
        assertTrue("Class name should end with Impl", className.endsWith("Impl"));
        assertTrue("Class name should contain the interface's fully qualified name",
                className.contains(SimpleConfig.class.getName()));
    }

    @Test
    public void testGetSuperTypes_emptyWhenNoInheritance() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(cmi.getSuperTypes());
        assertEquals(0, cmi.getSuperTypes().length);
    }

    @Test
    public void testGetProperties_containsAllDeclaredProperties() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface.Property[] props = cmi.getProperties();
        // Expected property names (member names) – toString, default methods are ignored
        Set<String> expectedNames = new HashSet<>(Arrays.asList(
                "timeout", "name", "optionalValue", "mapValues", "listValues", "group"));
        Set<String> actualNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : props) {
            actualNames.add(p.getMemberName());
        }
        assertEquals("All declared properties should be present", expectedNames, actualNames);
    }

    @Test
    public void testPropertyTypes() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, ConfigMappingInterface.Property> byName = new HashMap<>();
        for (ConfigMappingInterface.Property p : cmi.getProperties()) {
            byName.put(p.getMemberName(), p);
        }

        // primitive int
        ConfigMappingInterface.Property timeout = byName.get("timeout");
        assertTrue(timeout instanceof PrimitiveProperty);
        assertTrue(timeout.isPrimitive());
        assertEquals(int.class, ((PrimitiveProperty) timeout).getPrimitiveType());

        // leaf with @WithDefault
        ConfigMappingInterface.Property name = byName.get("name");
        assertTrue(name instanceof LeafProperty);
        assertTrue(name.isLeaf());
        assertTrue(name.hasDefaultValue());
        assertEquals("default-name", name.getDefaultValue());

        // optional leaf
        ConfigMappingInterface.Property opt = byName.get("optionalValue");
        assertTrue(opt instanceof OptionalProperty);
        assertTrue(opt.isOptional());
        assertTrue(opt.isLeaf()); // Optional of leaf is considered leaf via delegation
        assertTrue(((OptionalProperty) opt).getNestedProperty() instanceof LeafProperty);

        // map property
        ConfigMappingInterface.Property map = byName.get("mapValues");
        assertTrue(map instanceof MapProperty);
        assertTrue(map.isMap());

        // collection (list) property
        ConfigMappingInterface.Property list = byName.get("listValues");
        assertTrue(list instanceof CollectionProperty);
        assertTrue(list.isCollection());

        // group property (nested interface)
        ConfigMappingInterface.Property group = byName.get("group");
        assertTrue(group instanceof GroupProperty);
        assertTrue(group.isGroup());
    }

    @Test
    public void testHasNamingStrategy_and_getNamingStrategy() {
        ConfigMappingInterface annotated = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface notAnnotated = ConfigMappingInterface.getConfigurationInterface(NoAnnotationConfig.class);

        assertTrue("Annotated interface should report naming strategy present", annotated.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, annotated.getNamingStrategy()); // default for @ConfigMapping

        assertFalse("Non‑annotated interface should not have naming strategy", notAnnotated.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, notAnnotated.getNamingStrategy()); // default fallback
    }

    @Test
    public void testGetNames_structure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // The outer map key is the fully qualified class name of the root configuration interface
        assertTrue(names.containsKey(SimpleConfig.class.getName()));

        Map<String, Set<String>> rootGroup = names.get(SimpleConfig.class.getName());

        // The root group should contain an entry for the empty path ("") with all root property names
        assertTrue(rootGroup.containsKey(""));
        Set<String> rootProps = rootGroup.get("");
        Set<String> expectedRootProps = new HashSet<>(Arrays.asList(
                "timeout", "name", "optionalValue", "mapValues", "listValues", "group"));
        assertEquals(expectedRootProps, rootProps);

        // Verify that nested group properties are also present
        assertTrue(rootGroup.containsKey("group"));
        Set<String> groupProps = rootGroup.get("group");
        assertEquals(Collections.singleton("sub"), groupProps);
    }

    @Test
    public void testGetClassBytes_exceptionPath() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        try {
            cmi.getClassBytes();
            fail("Expected an exception because ConfigMessages.msg is not initialised");
        } catch (NullPointerException | IllegalStateException e) {
            // The implementation throws ConfigMessages.msg.couldNotGenerateMapping(e)
            // which results in a NullPointerException (msg is null) or an IllegalStateException
            // depending on the runtime. Both are acceptable for this test.
        }
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testInvalidConfig_throwsDuringCreation() {
        try {
            ConfigMappingInterface.getConfigurationInterface(InvalidConfig.class);
            fail("Expected IllegalArgumentException because of void return type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Void config methods are not allowed"));
        }
    }

    @Test
    public void testInterfaceWithGenericParameters_isIgnored() {
        // Define a generic interface locally
        @ConfigMapping
        interface GenericConfig<T> {
            T value();
        }
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(GenericConfig.class);
        assertNull("Generic interfaces should be ignored (return null)", cmi);
    }

    @Test
    public void testToStringMethod_isNotConsideredAProperty() {
        // Create an interface with a non‑default toString method (should be ignored)
        @ConfigMapping
        interface ToStringConfig {
            int count();

            // non‑default toString – matches the isToStringMethod criteria
            String toString();
        }
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ToStringConfig.class);
        assertNotNull(cmi);
        ConfigMappingInterface.Property[] props = cmi.getProperties();
        // Only "count" should be present
        assertEquals(1, props.length);
        assertEquals("count", props[0].getMemberName());
    }

    @Test
    public void testPropertyEquals_considersMethodHierarchy() throws NoSuchMethodException {
        // Two different interfaces that share a method via inheritance
        @ConfigMapping
        interface Base {
            int shared();
        }
        @ConfigMapping
        interface Child extends Base {
            // inherits shared()
        }
        ConfigMappingInterface baseCmi = ConfigMappingInterface.getConfigurationInterface(Base.class);
        ConfigMappingInterface childCmi = ConfigMappingInterface.getConfigurationInterface(Child.class);

        ConfigMappingInterface.Property baseProp = baseCmi.getProperties()[0];
        ConfigMappingInterface.Property childProp = childCmi.getProperties()[0];

        // They should be equal because the method is the same (inherited)
        assertTrue(baseProp.equals(childProp));
        assertEquals(baseProp.hashCode(), childProp.hashCode());
    }

    @Test
    public void testRawTypeUtility_withArrayAndWildcard() {
        // Use the package‑private rawTypeOf method via reflection to ensure it works for arrays and wildcards
        try {
            Method rawTypeOf = ConfigMappingInterface.class.getDeclaredMethod("rawTypeOf", java.lang.reflect.Type.class);
            rawTypeOf.setAccessible(true);

            // Array type
            Class<?> arrayClass = java.util.List[].class;
            Class<?> resultArray = (Class<?>) rawTypeOf.invoke(null, arrayClass);
            assertEquals(arrayClass, resultArray);

            // Wildcard type ? extends Number
            java.lang.reflect.Type wildcard = new java.lang.reflect.Type() {
                @Override
                public String getTypeName() {
                    return "? extends java.lang.Number";
                }
            };
            // The method will throw IllegalArgumentException because the anonymous type is not a WildcardType.
            // This is expected – we just verify that the exception type matches the library contract.
            try {
                rawTypeOf.invoke(null, wildcard);
                fail("Expected IllegalArgumentException for unsupported Type");
            } catch (Exception ex) {
                assertTrue(ex.getCause() instanceof IllegalArgumentException);
            }
        } catch (Exception e) {
            fail("Reflection on rawTypeOf failed: " + e);
        }
    }
}
