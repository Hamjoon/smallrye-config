package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMapping.NamingStrategy;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    // ----------------------------------------------------------------------
    // Test configuration interfaces used by the test cases
    // ----------------------------------------------------------------------
    interface ParentConfig {
        String parentValue();
    }

    interface ChildConfig extends ParentConfig {
        int childCount();
    }

    interface NestedConfig {
        boolean flag();
    }

    interface MyConfig {
        // primitive
        int count();

        // leaf
        String name();

        // optional leaf
        Optional<String> opt();

        // map leaf values (String -> Integer)
        Map<String, Integer> map();

        // collection of leafs
        List<String> list();

        // group (nested configuration)
        NestedConfig nested();

        // explicit toString method (should be recognised as ToStringMethod)
        String toString();
    }

    // ----------------------------------------------------------------------
    // Helper utilities
    // ----------------------------------------------------------------------
    private Property findPropertyByMemberName(ConfigMappingInterface cmi, String memberName) {
        for (Property p : cmi.getProperties()) {
            if (p.getMemberName().equals(memberName)) {
                return p;
            }
        }
        return null;
    }

    // ----------------------------------------------------------------------
    // Basic retrieval tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetConfigurationInterface_basic() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should not be null", cmi);
        assertEquals(MyConfig.class, cmi.getInterfaceType());

        // class name must contain the interface name and end with "Impl"
        String className = cmi.getClassName();
        assertTrue(className.startsWith(MyConfig.class.getName()));
        assertTrue(className.endsWith("Impl"));

        // internal name replaces '.' with '/'
        String internalName = cmi.getClassInternalName();
        assertEquals(className.replace('.', '/'), internalName);
    }

    // ----------------------------------------------------------------------
    // Primitive property tests
    // ----------------------------------------------------------------------
    @Test
    public void testPrimitiveProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Property p = findPropertyByMemberName(cmi, "count");
        assertNotNull("Primitive property 'count' should be present", p);
        assertTrue(p.isPrimitive());
        PrimitiveProperty pp = p.asPrimitive();

        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertEquals("intValue", pp.getUnboxMethodName());
        assertEquals("()I", pp.getUnboxMethodDescriptor());
        // no default value and no converter
        assertFalse(pp.hasDefaultValue());
        assertFalse(pp.hasConvertWith());
    }

    // ----------------------------------------------------------------------
    // Optional property tests
    // ----------------------------------------------------------------------
    @Test
    public void testOptionalProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Property p = findPropertyByMemberName(cmi, "opt");
        assertNotNull("Optional property 'opt' should be present", p);
        assertTrue(p.isOptional());

        OptionalProperty op = p.asOptional();
        // nested property should be a leaf (String)
        Property nested = op.getNestedProperty();
        assertTrue("Nested property of optional should be leaf", nested.isLeaf());
        LeafProperty leaf = nested.asLeaf();
        assertEquals(String.class, leaf.getValueRawType());
    }

    // ----------------------------------------------------------------------
    // Group (nested) property tests
    // ----------------------------------------------------------------------
    @Test
    public void testGroupProperty_andNested() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Property p = findPropertyByMemberName(cmi, "nested");
        assertNotNull("Group property 'nested' should be present", p);
        assertTrue(p.isGroup());

        GroupProperty gp = p.asGroup();
        ConfigMappingInterface nestedCmi = gp.getGroupType();
        assertEquals(NestedConfig.class, nestedCmi.getInterfaceType());

        // getNested should contain the nested ConfigMappingInterface
        List<ConfigMappingInterface> nestedList = cmi.getNested();
        assertTrue("Nested list must contain the NestedConfig mapping", nestedList.contains(nestedCmi));
    }

    // ----------------------------------------------------------------------
    // Super type handling tests
    // ----------------------------------------------------------------------
    @Test
    public void testSuperTypes() {
        ConfigMappingInterface childCmi = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(childCmi);
        ConfigMappingInterface[] supers = childCmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(ParentConfig.class, supers[0].getInterfaceType());

        // Child's own property should be present together with parent's property
        Property childProp = findPropertyByMemberName(childCmi, "childCount");
        Property parentProp = findPropertyByMemberName(childCmi, "parentValue");
        assertNotNull(childProp);
        assertNotNull(parentProp);
    }

    // ----------------------------------------------------------------------
    // ToStringMethod detection tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringMethodDetection() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        // The 'toString' method should be recognised as a ToStringMethod
        Property p = findPropertyByMemberName(cmi, "toString");
        assertNotNull(p);
        assertTrue(p.isToStringMethod());

        ToStringMethod tsm = (ToStringMethod) p;
        assertTrue("generate() should be true when method is supplied", tsm.generate());
    }

    // ----------------------------------------------------------------------
    // Naming strategy and getNames structure tests
    // ----------------------------------------------------------------------
    @Test
    public void testNamesStructure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // Top level key is the fully qualified class name of the mapping interface
        assertTrue(names.containsKey(MyConfig.class.getName()));
        Map<String, Set<String>> rootMap = names.get(MyConfig.class.getName());

        // The root path is the empty string
        assertTrue(rootMap.containsKey(""));
        Set<String> rootProperties = rootMap.get("");

        // Expected property names (method names) at the root level
        List<String> expected = Arrays.asList("count", "name", "opt", "map", "list", "nested", "toString");
        for (String name : expected) {
            assertTrue("Root properties should contain '" + name + "'", rootProperties.contains(name));
        }

        // Verify naming strategy fallback (no @ConfigMapping annotation => KEBAB_CASE)
        assertFalse(cmi.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());
    }

    // ----------------------------------------------------------------------
    // Collection property tests
    // ----------------------------------------------------------------------
    @Test
    public void testCollectionProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Property p = findPropertyByMemberName(cmi, "list");
        assertNotNull(p);
        assertTrue(p.isCollection());

        CollectionProperty cp = p.asCollection();
        Property element = cp.getElement();
        assertTrue("Element of collection should be leaf", element.isLeaf());
        LeafProperty leaf = element.asLeaf();
        assertEquals(String.class, leaf.getValueRawType());
    }

    // ----------------------------------------------------------------------
    // Map property tests (leaf values)
    // ----------------------------------------------------------------------
    @Test
    public void testMapPropertyLeafValues() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Property p = findPropertyByMemberName(cmi, "map");
        assertNotNull(p);
        assertTrue(p.isMap());

        MapProperty mp = p.asMap();
        // key type should be String
        assertEquals(String.class, mp.getKeyRawType());
        // value property should be leaf (Integer)
        Property valueProp = mp.getValueProperty();
        assertTrue(valueProp.isLeaf());
        LeafProperty leaf = valueProp.asLeaf();
        assertEquals(Integer.class, leaf.getValueRawType());
    }

    // ----------------------------------------------------------------------
    // Verify that getClassBytes throws the expected exception when generation fails
    // (We cannot trigger a real generation, but we can verify that the method
    //  delegates to ConfigMappingGenerator and wraps any throwable.)
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassBytesExceptionWrapping() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        try {
            // The generator is not available in this test environment; we expect an exception.
            cmi.getClassBytes();
            fail("Expected an IllegalStateException from ConfigMessages.msg.couldNotGenerateMapping");
        } catch (IllegalStateException e) {
            // Expected path – the message comes from ConfigMessages.msg.couldNotGenerateMapping
            assertNotNull(e.getMessage());
        }
    }
}
