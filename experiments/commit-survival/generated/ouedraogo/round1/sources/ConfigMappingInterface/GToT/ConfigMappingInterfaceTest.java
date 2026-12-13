package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterfaceTest {

    /* -----------------------------------------------------------
     *  Helper configuration interfaces used by the tests
     * ----------------------------------------------------------- */

    // Simple configuration – no super‑type, primitive & object properties
    public interface SimpleConfig {
        int number();                     // primitive
        String text();                    // leaf
    }

    // Super‑type used to test inheritance handling
    public interface ParentConfig {
        long parentVal();                 // primitive
    }

    // Child interface – extends ParentConfig and defines an abstract toString()
    public interface ChildConfig extends ParentConfig {
        String childVal();                // leaf
        // abstract toString() – should be recognised as a ToStringMethod
        String toString();
    }

    // Interface with an Optional property
    public interface OptionalConfig {
        Optional<String> optionalValue();
    }

    // Interface with a Map property
    public interface MapConfig {
        Map<String, Integer> mapValue();
    }

    // Nested group configuration
    public interface GroupConfig {
        SubConfig sub();                  // group
    }

    public interface SubConfig {
        double id();
    }

    // Interface that deliberately breaks the rules (parameterised method)
    public interface InvalidConfig {
        String broken(String param);
    }

    // Interface that returns void – also illegal for config mapping
    public interface VoidConfig {
        void nothing();
    }

    /* -----------------------------------------------------------
     *  1. Basic retrieval of a configuration interface
     * ----------------------------------------------------------- */

    @Test
    public void testGetConfigurationInterface_basic() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull("ConfigMappingInterface must not be null", cmi);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
        assertTrue("Class name should contain the interface name",
                cmi.getClassName().contains(SimpleConfig.class.getName()));
        // No super‑types for a top‑level interface
        assertArrayEquals(new ConfigMappingInterface[0], cmi.getSuperTypes());
        // Two properties (int and String)
        assertEquals(2, cmi.getProperties().length);
    }

    /* -----------------------------------------------------------
     *  2. Null argument handling
     * ----------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetConfigurationInterface_nullArgument() {
        ConfigMappingInterface.getConfigurationInterface(null);
    }

    /* -----------------------------------------------------------
     *  3. Non‑interface argument returns null
     * ----------------------------------------------------------- */

    @Test
    public void testGetConfigurationInterface_nonInterface() {
        ConfigMappingInterface result = ConfigMappingInterface.getConfigurationInterface(String.class);
        assertNull("Non‑interface types must yield null", result);
    }

    /* -----------------------------------------------------------
     *  4. Super‑type handling and includeSuper flag
     * ----------------------------------------------------------- */

    @Test
    public void testSuperTypes_andIncludeSuper() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(child);
        // Child has exactly one super‑type (ParentConfig)
        ConfigMappingInterface[] supers = child.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(ParentConfig.class, supers[0].getInterfaceType());

        // Properties without super‑type
        Property[] ownProps = child.getProperties(false);
        assertEquals(2, ownProps.length); // childVal + toString (which is filtered out)

        // Include super‑type properties
        Property[] allProps = child.getProperties(true);
        // parentVal (from ParentConfig) + childVal
        assertEquals(2, allProps.length);
        // Verify that the names match the method names
        assertThat(
                java.util.Arrays.asList(allProps[0].getMemberName(), allProps[1].getMemberName()),
                containsInAnyOrder("parentVal", "childVal"));
    }

    /* -----------------------------------------------------------
     *  5. Detection of a custom toString() method
     * ----------------------------------------------------------- */

    @Test
    public void testToStringMethodDetection() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        ToStringMethod toStringMethod = child.getToStringMethod();
        assertNotNull(toStringMethod);
        assertTrue(toStringMethod.isToStringMethod());
        assertTrue(toStringMethod.generate());   // generated because method is present
    }

    /* -----------------------------------------------------------
     *  6. Naming strategy defaults
     * ----------------------------------------------------------- */

    @Test
    public void testNamingStrategy_defaultWhenNoAnnotation() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertFalse(simple.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, simple.getNamingStrategy());
    }

    /* -----------------------------------------------------------
     *  7. PrimitiveProperty specifics
     * ----------------------------------------------------------- */

    @Test
    public void testPrimitiveProperty_behaviour() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = simple.getProperties();
        PrimitiveProperty primitiveProp = null;
        for (Property p : props) {
            if (p.isPrimitive()) {
                primitiveProp = p.asPrimitive();
                break;
            }
        }
        assertNotNull("Primitive property should be found", primitiveProp);
        assertEquals(int.class, primitiveProp.getPrimitiveType());
        assertEquals(Integer.class, primitiveProp.getBoxType());
        assertFalse(primitiveProp.hasDefaultValue());
        // package‑private helper methods are accessible because test is in same package
        assertEquals("intValue", primitiveProp.getUnboxMethodName());
        assertEquals("()I", primitiveProp.getUnboxMethodDescriptor());
    }

    /* -----------------------------------------------------------
     *  8. OptionalProperty specifics
     * ----------------------------------------------------------- */

    @Test
    public void testOptionalProperty_behaviour() {
        ConfigMappingInterface opt = ConfigMappingInterface.getConfigurationInterface(OptionalConfig.class);
        Property[] props = opt.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p.isOptional());
        OptionalProperty optProp = p.asOptional();
        assertTrue(optProp.isOptional());
        // The nested property should be a leaf (String)
        assertTrue(optProp.getNestedProperty().isLeaf());
        LeafProperty leaf = optProp.getNestedProperty().asLeaf();
        assertEquals(String.class, leaf.getValueRawType());
    }

    /* -----------------------------------------------------------
     *  9. MapProperty specifics
     * ----------------------------------------------------------- */

    @Test
    public void testMapProperty_behaviour() {
        ConfigMappingInterface map = ConfigMappingInterface.getConfigurationInterface(MapConfig.class);
        Property[] props = map.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p.isMap());
        MapProperty mapProp = p.asMap();

        assertEquals(String.class, mapProp.getKeyRawType());
        assertTrue(mapProp.hasKeyUnnamed() == false);
        assertEquals(Integer.class, mapProp.getValueProperty().asLeaf().getValueRawType());
        assertFalse(mapProp.hasDefaultValue());
    }

    /* -----------------------------------------------------------
     * 10. Group and nested configuration handling
     * ----------------------------------------------------------- */

    @Test
    public void testGroupProperty_andNestedRetrieval() {
        ConfigMappingInterface group = ConfigMappingInterface.getConfigurationInterface(GroupConfig.class);
        Property[] props = group.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p.isGroup());
        GroupProperty gp = p.asGroup();

        ConfigMappingInterface sub = gp.getGroupType();
        assertEquals(SubConfig.class, sub.getInterfaceType());

        // Verify nested retrieval – the group type should appear in the nested list
        java.util.List<ConfigMappingInterface> nested = group.getNested();
        assertEquals(1, nested.size());
        assertEquals(SubConfig.class, nested.get(0).getInterfaceType());
    }

    /* -----------------------------------------------------------
     * 11. Illegal method signatures – parameters
     * ----------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethodWithParameters() {
        // The call to getConfigurationInterface triggers property analysis which should throw
        ConfigMappingInterface.getConfigurationInterface(InvalidConfig.class);
    }

    /* -----------------------------------------------------------
     * 12. Illegal method signatures – void return type
     * ----------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethodWithVoidReturn() {
        ConfigMappingInterface.getConfigurationInterface(VoidConfig.class);
    }

    /* -----------------------------------------------------------
     * 13. Property equality and hashCode
     * ----------------------------------------------------------- */

    @Test
    public void testPropertyEqualsAndHashCode() throws Exception {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = simple.getProperties();
        Property p1 = props[0]; // int number()
        // Obtain the same property via reflection on the same method
        Method method = SimpleConfig.class.getMethod(p1.getMemberName());
        Property duplicate = new PrimitiveProperty(method, null, int.class, null, null);
        assertEquals(p1, duplicate);
        assertEquals(p1.hashCode(), duplicate.hashCode());

        // Different method -> not equal
        Property p2 = props[1]; // String text()
        assertNotEquals(p1, p2);
    }

    /* -----------------------------------------------------------
     * 14. getClassBytes – basic sanity (generator may return empty array)
     * ----------------------------------------------------------- */

    @Test
    public void testGetClassBytes_notNull() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        byte[] bytes = simple.getClassBytes();
        assertNotNull("Class bytes should never be null (may be empty)", bytes);
    }
}
