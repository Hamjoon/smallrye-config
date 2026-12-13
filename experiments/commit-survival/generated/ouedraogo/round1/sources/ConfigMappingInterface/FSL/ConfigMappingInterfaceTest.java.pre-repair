package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    // -------------------------------------------------------------------------
    // Helper configuration interfaces used by the tests
    // -------------------------------------------------------------------------

    /** Simple configuration interface with primitive, object and collection methods. */
    interface SimpleConfig {
        String name();

        int count();

        List<String> items();

        Map<String, Integer> map();

        Optional<String> optional();

        // toString is deliberately declared – it should be treated as a ToStringMethod
        String toString();
    }

    /** Super interface – provides a property that will be inherited. */
    interface SuperConfig {
        String superProp();
    }

    /** Sub interface that extends SuperConfig – used to test super‑type handling. */
    interface SubConfig extends SuperConfig {
        // redeclare a method from the super‑type (override) to test Property.equals()
        String superProp();

        // additional property
        String subProp();
    }

    /** Group interface – used as the return type of a group property. */
    interface Group {
        String groupName();
    }

    /** Interface that contains a group property. */
    interface WithGroup {
        Group group();
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testSimpleInterfaceProperties() throws Exception {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull("Configuration interface must not be null", cmi);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());

        // All declared methods except toString() should appear as properties
        Property[] props = cmi.getProperties();
        assertEquals("Expected 5 properties (name, count, items, map, optional)", 5, props.length);

        // Verify primitive property
        PrimitiveProperty intProp = null;
        for (Property p : props) {
            if ("count".equals(p.getMemberName())) {
                assertTrue(p.isPrimitive());
                intProp = p.asPrimitive();
                break;
            }
        }
        assertNotNull("Primitive property for 'count' not found", intProp);
        assertEquals(int.class, intProp.getPrimitiveType());
        assertEquals(Integer.class, intProp.getBoxType());
        assertFalse(intProp.hasConvertWith());

        // Verify leaf property (String)
        LeafProperty nameProp = null;
        for (Property p : props) {
            if ("name".equals(p.getMemberName())) {
                assertTrue(p.isLeaf());
                nameProp = p.asLeaf();
                break;
            }
        }
        assertNotNull("Leaf property for 'name' not found", nameProp);
        assertEquals(String.class, nameProp.getValueRawType());

        // Verify collection property (List<String>)
        CollectionProperty listProp = null;
        for (Property p : props) {
            if ("items".equals(p.getMemberName())) {
                assertTrue(p.isCollection());
                listProp = p.asCollection();
                break;
            }
        }
        assertNotNull("Collection property for 'items' not found", listProp);
        assertEquals(List.class, listProp.getCollectionRawType());
        assertTrue(listProp.getElement().isLeaf());

        // Verify map property (Map<String,Integer>)
        MapProperty mapProp = null;
        for (Property p : props) {
            if ("map".equals(p.getMemberName())) {
                assertTrue(p.isMap());
                mapProp = p.asMap();
                break;
            }
        }
        assertNotNull("Map property for 'map' not found", mapProp);
        assertEquals(String.class, mapProp.getKeyRawType());
        assertTrue(mapProp.getValueProperty().isLeaf());

        // Verify optional property (Optional<String>)
        OptionalProperty optProp = null;
        for (Property p : props) {
            if ("optional".equals(p.getMemberName())) {
                assertTrue(p.isOptional());
                optProp = p.asOptional();
                break;
            }
        }
        assertNotNull("Optional property for 'optional' not found", optProp);
        assertTrue(optProp.isLeaf());
        assertTrue(optProp.getNestedProperty().isLeaf());
    }

    @Test
    public void testToStringMethodIsFilteredOut() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        // The toString() method is identified as a ToStringMethod and must NOT appear in getProperties()
        for (Property p : cmi.getProperties()) {
            assertFalse("toString() should be filtered out", p.isToStringMethod());
        }

        // The dedicated ToStringMethod instance should be present via the internal field
        // (accessible through reflection because the getter is package‑private)
        ToStringMethod tsm = cmi.getToStringMethod();
        assertNotNull("ToStringMethod should be present", tsm);
        assertTrue(tsm.isToStringMethod());
        assertFalse(tsm.generate()); // no @WithConverter, so generate == false
    }

    @Test
    public void testSuperInterfacePropertiesAndIncludeSuperFlag() {
        ConfigMappingInterface superCmi = ConfigMappingInterface.getConfigurationInterface(SuperConfig.class);
        ConfigMappingInterface subCmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);

        // Super interface has exactly one property
        assertEquals(1, superCmi.getProperties().length);
        assertEquals("superProp", superCmi.getProperties()[0].getMemberName());

        // Sub interface declares its own property plus inherits the super one
        assertEquals(1, subCmi.getProperties().length); // only the declared one (override)
        assertEquals("subProp", subCmi.getProperties()[0].getMemberName());

        // When includeSuper = true we should see both properties (superProp + subProp)
        Property[] withSuper = subCmi.getProperties(true);
        assertEquals(2, withSuper.length);
        boolean foundSuper = false, foundSub = false;
        for (Property p : withSuper) {
            if ("superProp".equals(p.getMemberName())) foundSuper = true;
            if ("subProp".equals(p.getMemberName())) foundSub = true;
        }
        assertTrue("Inherited superProp should be present", foundSuper);
        assertTrue("Declared subProp should be present", foundSub);

        // Equality check – the overridden property from SubConfig must be equal to the one from SuperConfig
        Property superPropFromSuper = superCmi.getProperties()[0];
        Property superPropFromSub = null;
        for (Property p : withSuper) {
            if ("superProp".equals(p.getMemberName())) {
                superPropFromSub = p;
                break;
            }
        }
        assertNotNull(superPropFromSub);
        assertEquals(superPropFromSuper, superPropFromSub);
        assertEquals(superPropFromSuper.hashCode(), superPropFromSub.hashCode());
    }

    @Test
    public void testGroupPropertyDetection() {
        ConfigMappingInterface withGroupCmi = ConfigMappingInterface.getConfigurationInterface(WithGroup.class);
        assertEquals(1, withGroupCmi.getProperties().length);
        Property p = withGroupCmi.getProperties()[0];
        assertTrue("Group property should be recognized as group", p.isGroup());
        GroupProperty gp = p.asGroup();
        assertNotNull(gp);
        ConfigMappingInterface groupCi = gp.getGroupType();
        assertNotNull(groupCi);
        // The group type must contain its own property
        Property[] groupProps = groupCi.getProperties();
        assertEquals(1, groupProps.length);
        assertEquals("groupName", groupProps[0].getMemberName());
    }

    @Test
    public void testNamingStrategyDefaultsWhenNoAnnotation() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        // No @ConfigMapping annotation is present on SimpleConfig
        assertFalse("hasNamingStrategy should be false when annotation missing", cmi.hasNamingStrategy());
        // Default naming strategy is KEBAB_CASE
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());
    }

    @Test
    public void testClassNameAndInternalName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String className = cmi.getClassName();
        assertNotNull(className);
        // internal name replaces '.' with '/'
        String internal = cmi.getClassInternalName();
        assertEquals(className.replace('.', '/'), internal);
    }

    @Test
    public void testNestedInterfacesDiscovery() {
        // SimpleConfig does not contain any group or collection of groups, so nested list should be empty
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        List<ConfigMappingInterface> nested = cmi.getNested();
        assertTrue("SimpleConfig should have no nested configuration interfaces", nested.isEmpty());

        // WithGroup has a nested group interface
        ConfigMappingInterface withGroupCmi = ConfigMappingInterface.getConfigurationInterface(WithGroup.class);
        List<ConfigMappingInterface> nestedGroup = withGroupCmi.getNested();
        assertEquals(1, nestedGroup.size());
        assertEquals(Group.class, nestedGroup.get(0).getInterfaceType());
    }

    @Test
    public void testPropertyEqualsAcrossHierarchy() throws Exception {
        // Obtain the Property objects for the overridden method 'superProp' from both interfaces
        ConfigMappingInterface superCmi = ConfigMappingInterface.getConfigurationInterface(SuperConfig.class);
        ConfigMappingInterface subCmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Property superProp = superCmi.getProperties()[0];
        Property overriddenProp = null;
        for (Property p : subCmi.getProperties(true)) {
            if ("superProp".equals(p.getMemberName())) {
                overriddenProp = p;
                break;
            }
        }
        assertNotNull(overriddenProp);
        // They should be considered equal even though they belong to different declaring classes
        assertEquals(superProp, overriddenProp);
        assertEquals(superProp.hashCode(), overriddenProp.hashCode());
    }
}
