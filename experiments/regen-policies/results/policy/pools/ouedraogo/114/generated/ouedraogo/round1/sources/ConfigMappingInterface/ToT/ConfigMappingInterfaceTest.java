package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.DefaultMethodProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* --------------------------------------------------------------
     *  Helper interfaces used for the tests
     * -------------------------------------------------------------- */

    @ConfigMapping(namingStrategy = NamingStrategy.VERBATIM)
    interface BaseConfig {
        int getIntValue(); // primitive property

        @WithDefault("default-string")
        String getStringValue(); // leaf with default

        @WithParentName
        String parentPrefixed(); // property with empty name (parent)

        // default method – should be wrapped as DefaultMethodProperty
        default String defaultMethod() {
            return "default";
        }

        // toString method – should be recognized as ToStringMethod
        String toString();
    }

    interface SubConfig extends BaseConfig {
        // overrides getStringValue with same type – should replace super property
        @WithDefault("sub-default")
        String getStringValue();

        // new leaf property
        @WithConverter(MyIntConverter.class)
        Integer getConvertedInt();

        // optional leaf
        Optional<String> getOptionalString();

        // group property
        GroupConfig getGroup();

        // map property with unnamed key
        @WithUnnamedKey("unnamed")
        Map<String, Integer> getMap();

        // collection of leafs
        List<String> getList();

        // collection of groups
        Set<GroupConfig> getGroupSet();
    }

    @ConfigMapping
    interface GroupConfig {
        @WithDefault("group-leaf")
        String getGroupLeaf();
    }

    // Simple converter for testing – just a stub
    public static class MyIntConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /* --------------------------------------------------------------
     *  Tests
     * -------------------------------------------------------------- */

    @Test
    public void testImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(BaseConfig.class);
        assertTrue(implName.endsWith("$$CMImpl"));
        assertTrue(implName.startsWith(BaseConfig.class.getName()));
    }

    @Test
    public void testConfigurationInterfaceCachingAndInvalidInput() {
        ConfigMappingInterface cfg1 = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        ConfigMappingInterface cfg2 = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        assertSame("ConfigurationInterface should be cached", cfg1, cfg2);

        // Non‑interface input must yield null (e.g., String.class)
        assertNull(ConfigMappingInterface.getConfigurationInterface(String.class));
    }

    @Test
    public void testSuperTypesAndPropertyInheritance() {
        ConfigMappingInterface subCfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        assertNotNull(subCfg);

        // Super types should contain BaseConfig representation
        ConfigMappingInterface[] supers = subCfg.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());

        // All properties (including inherited) should be present
        Property[] allProps = subCfg.getProperties();
        Set<String> names = new HashSet<>();
        for (Property p : allProps) {
            names.add(p.getMemberName());
        }
        // From BaseConfig
        assertTrue(names.contains("getIntValue"));
        assertTrue(names.contains("parentPrefixed"));
        // Overridden method should appear only once
        assertTrue(names.contains("getStringValue"));
        // SubConfig specific
        assertTrue(names.contains("getConvertedInt"));
        assertTrue(names.contains("getOptionalString"));
        assertTrue(names.contains("getGroup"));
        assertTrue(names.contains("getMap"));
        assertTrue(names.contains("getList"));
        assertTrue(names.contains("getGroupSet"));
        // Default method and toString are not part of normal properties
        assertFalse(names.contains("defaultMethod"));
        assertFalse(names.contains("toString"));
    }

    @Test
    public void testPrimitivePropertyDetails() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        Property intProp = findPropertyByMember(cfg, "getIntValue");
        assertTrue(intProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) intProp;
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertFalse(pp.hasConvertWith());
        assertFalse(pp.hasDefaultValue());
    }

    @Test
    public void testLeafPropertyWithDefaultAndConverter() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        // leaf with @WithDefault
        Property leaf = findPropertyByMember(cfg, "getStringValue");
        assertTrue(leaf instanceof LeafProperty);
        LeafProperty lp = (LeafProperty) leaf;
        assertTrue(lp.hasDefaultValue());
        assertEquals("sub-default", lp.getDefaultValue());

        // leaf with custom converter
        Property conv = findPropertyByMember(cfg, "getConvertedInt");
        assertTrue(conv instanceof LeafProperty);
        LeafProperty convLeaf = (LeafProperty) conv;
        assertEquals(MyIntConverter.class, convLeaf.getConvertWith());
    }

    @Test
    public void testOptionalPropertyBehaviour() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Property opt = findPropertyByMember(cfg, "getOptionalString");
        assertTrue(opt instanceof OptionalProperty);
        OptionalProperty op = (OptionalProperty) opt;
        assertTrue(op.isOptional());
        // nested property should be a leaf
        assertTrue(op.getNestedProperty() instanceof LeafProperty);
        LeafProperty nestedLeaf = (LeafProperty) op.getNestedProperty();
        assertEquals(String.class, nestedLeaf.getValueRawType());
    }

    @Test
    public void testGroupPropertyAndNamingStrategy() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Property group = findPropertyByMember(cfg, "getGroup");
        assertTrue(group instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) group;
        // group type must be the generated ConfigMappingInterface for GroupConfig
        assertEquals(GroupConfig.class, gp.getGroupType().getInterfaceType());
        // GroupConfig has default naming strategy (KEBAB_CASE) because it has no @ConfigMapping
        assertEquals(NamingStrategy.KEBAB_CASE, gp.getNamingStrategy());
        // The containing SubConfig uses VERBATIM (declared on BaseConfig)
        assertTrue(cfg.hasNamingStrategy());
        assertEquals(NamingStrategy.VERBATIM, cfg.getNamingStrategy());
    }

    @Test
    public void testMapAndCollectionProperties() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);

        // Map property with unnamed key
        Property mapProp = findPropertyByMember(cfg, "getMap");
        assertTrue(mapProp instanceof MapProperty);
        MapProperty mp = (MapProperty) mapProp;
        assertTrue(mp.hasKeyUnnamed());
        assertEquals("unnamed", mp.getKeyUnnamed());
        assertTrue(mp.getValueProperty() instanceof LeafProperty);
        LeafProperty mapValueLeaf = (LeafProperty) mp.getValueProperty();
        assertEquals(Integer.class, mapValueLeaf.getValueRawType());

        // List of leafs
        Property listProp = findPropertyByMember(cfg, "getList");
        assertTrue(listProp instanceof CollectionProperty);
        CollectionProperty cpList = (CollectionProperty) listProp;
        assertEquals(List.class, cpList.getCollectionRawType());
        assertTrue(cpList.getElement() instanceof LeafProperty);
        LeafProperty listElement = (LeafProperty) cpList.getElement();
        assertEquals(String.class, listElement.getValueRawType());

        // Set of groups
        Property setProp = findPropertyByMember(cfg, "getGroupSet");
        assertTrue(setProp instanceof CollectionProperty);
        CollectionProperty cpSet = (CollectionProperty) setProp;
        assertEquals(Set.class, cpSet.getCollectionRawType());
        assertTrue(cpSet.getElement() instanceof GroupProperty);
        GroupProperty setElementGroup = (GroupProperty) cpSet.getElement();
        assertEquals(GroupConfig.class, setElementGroup.getGroupType().getInterfaceType());
    }

    @Test
    public void testDefaultMethodAndToStringDetection() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        // Default method should be wrapped as DefaultMethodProperty
        Property[] props = cfg.getProperties();
        boolean foundDefault = false;
        for (Property p : props) {
            if (p instanceof DefaultMethodProperty) {
                foundDefault = true;
                DefaultMethodProperty dmp = (DefaultMethodProperty) p;
                assertEquals("defaultMethod", dmp.getMethod().getName());
                assertTrue(dmp.isDefaultMethod());
                assertNotNull(dmp.getDefaultMethod());
                break;
            }
        }
        assertTrue("Default method property should be present", foundDefault);

        // toString method is captured separately (not in getProperties)
        ConfigMappingInterface.ToStringMethod tsm = cfg.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate());
    }

    @Test
    public void testNamesStructure() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Map<String, Map<String, Set<String>>> names = cfg.getNames();

        // Top‑level key must be the fully qualified name of SubConfig
        assertTrue(names.containsKey(SubConfig.class.getName()));
        Map<String, Set<String>> subNames = names.get(SubConfig.class.getName());

        // Root path (empty string) should contain leaf/property names of the root
        Set<String> rootProps = subNames.get("");
        assertNotNull(rootProps);
        // Verify a few expected leaf names (using VERBATIM naming strategy)
        assertTrue(rootProps.contains("intValue")); // from getIntValue()
        assertTrue(rootProps.contains("stringValue")); // overridden leaf
        assertTrue(rootProps.contains("convertedInt")); // from getConvertedInt()
        assertTrue(rootProps.contains("optionalString")); // optional leaf
        assertTrue(rootProps.contains("group")); // group property
        assertTrue(rootProps.contains("map")); // map property
        assertTrue(rootProps.contains("list")); // collection of leafs
        assertTrue(rootProps.contains("groupSet")); // collection of groups

        // Verify nested group leaf name appears under its own path
        Map<String, Set<String>> groupNames = names.get(GroupConfig.class.getName());
        assertNotNull(groupNames);
        Set<String> groupRoot = groupNames.get("");
        assertTrue(groupRoot.contains("groupLeaf"));
    }

    /* --------------------------------------------------------------
     *  Utility method to locate a property by its member name
     * -------------------------------------------------------------- */
    private Property findPropertyByMember(ConfigMappingInterface cfg, String memberName) {
        for (Property p : cfg.getProperties()) {
            if (memberName.equals(p.getMemberName())) {
                return p;
            }
        }
        fail("Property with member name " + memberName + " not found");
        return null; // unreachable
    }
}
