package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.DefaultMethodProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /**
     * Simple nested configuration interface used as a group property.
     */
    public interface NestedConfig {
        String nestedValue();
    }

    /**
     * Main configuration interface used for the majority of tests.
     * It contains a mixture of primitive, leaf, optional, group, map and collection properties,
     * as well as a custom {@code toString()} method to trigger {@link ToStringMethod} handling.
     */
    public interface MyConfig {
        int intProp();

        String stringProp();

        Optional<String> optionalString();

        NestedConfig group();

        Map<String, Integer> mapProp();

        List<String> listProp();

        // Custom toString method – must be abstract, non‑default, no parameters, returns String
        String toString();
    }

    /**
     * Helper to retrieve a property by its member (method) name.
     */
    private static Property findPropertyByMemberName(Property[] properties, String memberName) {
        for (Property p : properties) {
            if (memberName.equals(p.getMemberName())) {
                return p;
            }
        }
        throw new AssertionError("Property with member name '" + memberName + "' not found");
    }

    @Test
    public void testConfigurationInterfaceMetadata() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should be created for MyConfig", cmi);

        // Interface type
        assertEquals(MyConfig.class, cmi.getInterfaceType());

        // Class name should contain the interface name and end with "Impl"
        String className = cmi.getClassName();
        assertTrue(className.startsWith(MyConfig.class.getName()));
        assertTrue(className.endsWith("Impl"));

        // No super types for this simple example
        assertNotNull(cmi.getSuperTypes());
        assertEquals(0, cmi.getSuperTypes().length);

        // Naming strategy – no @ConfigMapping annotation, should fall back to KEBAB_CASE
        assertFalse(cmi.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());

        // Internal class name uses '/' as separator
        assertEquals(className.replace('.', '/'), cmi.getClassInternalName());
    }

    @Test
    public void testPropertiesDetectionAndTypes() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Property[] props = cmi.getProperties();

        // Expect 7 properties: intProp, stringProp, optionalString, group, mapProp, listProp, toString
        assertEquals(7, props.length);

        // ----- Primitive property -----
        Property intProp = findPropertyByMemberName(props, "intProp");
        assertTrue(intProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) intProp;
        assertTrue(pp.isPrimitive());
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertEquals("intProp", pp.getPropertyName());

        // ----- Leaf property (String) -----
        Property stringProp = findPropertyByMemberName(props, "stringProp");
        assertTrue(stringProp instanceof LeafProperty);
        LeafProperty lp = (LeafProperty) stringProp;
        assertTrue(lp.isLeaf());
        assertEquals(String.class, lp.getValueRawType());
        assertEquals("stringProp", lp.getPropertyName());

        // ----- Optional property (Optional<String>) -----
        Property optionalProp = findPropertyByMemberName(props, "optionalString");
        assertTrue(optionalProp instanceof OptionalProperty);
        OptionalProperty op = (OptionalProperty) optionalProp;
        assertTrue(op.isOptional());
        // Nested property should be a leaf (String)
        Property nested = op.getNestedProperty();
        assertTrue(nested instanceof LeafProperty);
        LeafProperty nestedLeaf = (LeafProperty) nested;
        assertEquals(String.class, nestedLeaf.getValueRawType());

        // ----- Group property (NestedConfig) -----
        Property groupProp = findPropertyByMemberName(props, "group");
        assertTrue(groupProp instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) groupProp;
        assertTrue(gp.isGroup());
        ConfigMappingInterface nestedCmi = gp.getGroupType();
        assertEquals(NestedConfig.class, nestedCmi.getInterfaceType());

        // ----- Map property (Map<String,Integer>) -----
        Property mapProp = findPropertyByMemberName(props, "mapProp");
        assertTrue(mapProp instanceof MapProperty);
        MapProperty mp = (MapProperty) mapProp;
        assertTrue(mp.isMap());
        assertEquals(String.class, mp.getKeyRawType());
        // Value property should be a leaf with raw type Integer
        Property valueProp = mp.getValueProperty();
        assertTrue(valueProp instanceof LeafProperty);
        LeafProperty valueLeaf = (LeafProperty) valueProp;
        assertEquals(Integer.class, valueLeaf.getValueRawType());

        // ----- Collection property (List<String>) -----
        Property listProp = findPropertyByMemberName(props, "listProp");
        assertTrue(listProp instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) listProp;
        assertTrue(cp.isCollection());
        // Element should be a leaf (String)
        Property element = cp.getElement();
        assertTrue(element instanceof LeafProperty);
        LeafProperty elementLeaf = (LeafProperty) element;
        assertEquals(String.class, elementLeaf.getValueRawType());

        // ----- ToStringMethod detection -----
        Property toStringProp = findPropertyByMemberName(props, "toString");
        assertTrue(toStringProp instanceof ToStringMethod);
        ToStringMethod tsm = (ToStringMethod) toStringProp;
        assertTrue(tsm.isToStringMethod());
        // When constructed with a real method, generate() returns true
        assertTrue(tsm.generate());

        // ----- Equality and hashCode sanity checks -----
        // Same method should be equal
        Property anotherIntProp = findPropertyByMemberName(cmi.getProperties(), "intProp");
        assertEquals(intProp, anotherIntProp);
        assertEquals(intProp.hashCode(), anotherIntProp.hashCode());

        // Different property should not be equal
        assertNotEquals(intProp, stringProp);
    }

    @Test
    public void testNestedInterfacesDiscovery() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        List<ConfigMappingInterface> nested = cmi.getNested();

        // Only one nested interface (NestedConfig) should be discovered
        assertEquals(1, nested.size());
        ConfigMappingInterface nestedCmi = nested.get(0);
        assertEquals(NestedConfig.class, nestedCmi.getInterfaceType());
    }

    @Test
    public void testNamesStructure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // The top‑level key must be the fully qualified name of MyConfig
        assertTrue(names.containsKey(MyConfig.class.getName()));

        Map<String, Set<String>> myConfigGroups = names.get(MyConfig.class.getName());

        // Verify that the root group (empty path) contains all top‑level property names
        Set<String> rootProps = myConfigGroups.get("");
        assertNotNull(rootProps);
        assertThat(rootProps, org.hamcrest.Matchers.hasItems("intProp", "stringProp", "optionalString", "group", "mapProp", "listProp", "toString"));

        // Verify that the nested group (property "group") contains its own property
        Set<String> groupProps = myConfigGroups.get("group");
        assertNotNull(groupProps);
        assertThat(groupProps, org.hamcrest.Matchers.hasItem("nestedValue"));
    }

    @Test
    public void testGetConfigurationInterfaceRejectsInvalidTypes() {
        // Null argument – should throw NPE via Assert.checkNotNullParam
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }

        // Non‑interface class
        assertNull("Non‑interface should return null", ConfigMappingInterface.getConfigurationInterface(String.class));

        // Interface from java package – should be ignored
        assertNull("java.util.List should be ignored", ConfigMappingInterface.getConfigurationInterface(List.class));
    }
}
