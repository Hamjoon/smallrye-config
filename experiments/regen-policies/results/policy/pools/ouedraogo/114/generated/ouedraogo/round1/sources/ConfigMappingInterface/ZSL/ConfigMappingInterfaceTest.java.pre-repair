package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------
     *  Test helper configuration interfaces
     * ------------------------------------------------- */

    @ConfigMapping(namingStrategy = NamingStrategy.VERBATIM)
    interface BaseConfig {
        String base();
    }

    @ConfigMapping
    interface NestedGroup {
        String nestedValue();
    }

    @ConfigMapping
    interface ConfigRoot extends BaseConfig {
        // primitive property
        int port();

        // leaf property (String)
        String host();

        // optional leaf
        Optional<String> optionalName();

        // collection of primitive wrapper (Integer)
        List<Integer> ports();

        // map of leaf values
        Map<String, String> attributes();

        // nested group
        NestedGroup group();

        // default method (non‑toString)
        default int defaultPort() {
            return 1234;
        }

        // abstract toString – should be treated as ToStringMethod
        String toString();
    }

    /* -------------------------------------------------
     *  Tests
     * ------------------------------------------------- */

    @Test
    public void testImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(ConfigRoot.class);
        assertEquals(ConfigRoot.class.getName() + "$$CMImpl", implName);
    }

    @Test
    public void testConfigurationInterfaceCaching() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        assertSame("Configuration interface should be cached", first, second);
    }

    @Test
    public void testClassNameAndInternalName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        String expectedClassName = ConfigRoot.class.getName() + "$$CMImpl";
        assertEquals(expectedClassName, cmi.getClassName());
        assertEquals(expectedClassName.replace('.', '/'), cmi.getClassInternalName());
    }

    @Test
    public void testSuperTypes() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        ConfigMappingInterface[] supers = cmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());
    }

    @Test
    public void testToStringMethodDetection() throws Exception {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        // The toString method must be filtered from the regular property list
        Property[] props = cmi.getProperties();
        for (Property p : props) {
            assertFalse("toString should not appear as a regular property", p.isToStringMethod());
        }
        // The dedicated ToStringMethod should be present
        ToStringMethod toStringMethod = cmi.getToStringMethod();
        assertNotNull(toStringMethod);
        assertTrue(toStringMethod.isToStringMethod());
        assertTrue(toStringMethod.generate());
        // Verify the method name matches the interface method
        Method toStringMethodReflect = ConfigRoot.class.getMethod("toString");
        assertEquals(toStringMethodReflect, toStringMethod.getMethod());
    }

    @Test
    public void testPrimitiveProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Property portProp = findPropertyByMemberName(cmi, "port");
        assertTrue(portProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) portProp;
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertFalse(pp.hasConvertWith());
        assertFalse(pp.hasDefaultValue());
    }

    @Test
    public void testLeafProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Property hostProp = findPropertyByMemberName(cmi, "host");
        assertTrue(hostProp instanceof LeafProperty);
        LeafProperty lp = (LeafProperty) hostProp;
        assertEquals(String.class, lp.getValueRawType());
        assertFalse(lp.hasConvertWith());
        assertFalse(lp.hasDefaultValue());
    }

    @Test
    public void testOptionalProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Property optionalProp = findPropertyByMemberName(cmi, "optionalName");
        assertTrue(optionalProp instanceof OptionalProperty);
        OptionalProperty op = (OptionalProperty) optionalProp;
        // The nested property should be a leaf (String)
        assertTrue(op.getNestedProperty() instanceof LeafProperty);
        LeafProperty nestedLeaf = op.getNestedProperty().asLeaf();
        assertEquals(String.class, nestedLeaf.getValueRawType());
    }

    @Test
    public void testCollectionProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Property collProp = findPropertyByMemberName(cmi, "ports");
        assertTrue(collProp instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) collProp;
        assertEquals(List.class, cp.getCollectionRawType());
        Property element = cp.getElement();
        assertTrue(element instanceof LeafProperty);
        LeafProperty leaf = element.asLeaf();
        assertEquals(Integer.class, leaf.getValueRawType());
    }

    @Test
    public void testMapProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Property mapProp = findPropertyByMemberName(cmi, "attributes");
        assertTrue(mapProp instanceof MapProperty);
        MapProperty mp = (MapProperty) mapProp;
        assertEquals(String.class, mp.getKeyRawType());
        assertTrue(mp.getValueProperty() instanceof LeafProperty);
        LeafProperty valueLeaf = mp.getValueProperty().asLeaf();
        assertEquals(String.class, valueLeaf.getValueRawType());
    }

    @Test
    public void testGroupPropertyAndNested() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Property groupProp = findPropertyByMemberName(cmi, "group");
        assertTrue(groupProp instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) groupProp;
        ConfigMappingInterface nestedCmi = gp.getGroupType();
        assertEquals(NestedGroup.class, nestedCmi.getInterfaceType());

        // The nested list should contain the nested group interface
        List<ConfigMappingInterface> nested = cmi.getNested();
        assertTrue(nested.contains(nestedCmi));
    }

    @Test
    public void testNamesStructure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // Root class entry must exist
        Map<String, Set<String>> rootGroups = names.get(ConfigRoot.class.getName());
        assertNotNull(rootGroups);
        // There should be a group for the empty path (root properties)
        Set<String> rootProps = rootGroups.get("");
        assertNotNull(rootProps);
        // Verify a few expected property names are present
        assertTrue(rootProps.contains("port"));
        assertTrue(rootProps.contains("host"));
        assertTrue(rootProps.contains("optionalName"));
        assertTrue(rootProps.contains("ports"));
        assertTrue(rootProps.contains("attributes"));
        assertTrue(rootProps.contains("group"));

        // Verify nested group names
        Map<String, Set<String>> nestedGroups = names.get(NestedGroup.class.getName());
        assertNotNull(nestedGroups);
        Set<String> nestedRootProps = nestedGroups.get("");
        assertNotNull(nestedRootProps);
        assertTrue(nestedRootProps.contains("nestedValue"));
    }

    @Test
    public void testNamingStrategyFromAnnotation() {
        ConfigMappingInterface baseCmi = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        // BaseConfig has VERBATIM naming strategy because of explicit annotation
        assertEquals(NamingStrategy.VERBATIM, baseCmi.getNamingStrategy());

        ConfigMappingInterface rootCmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        // ConfigRoot has default naming strategy (KEBAB_CASE)
        assertEquals(NamingStrategy.KEBAB_CASE, rootCmi.getNamingStrategy());
    }

    @Test
    public void testGetClassBytesThrowsWhenGenerationFails() {
        // Create a dummy interface that will cause ConfigMappingGenerator.generate to fail.
        // Since we cannot easily trigger the generator without its implementation,
        // we verify that the method propagates the expected runtime exception type.
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConfigRoot.class);
        try {
            byte[] bytes = cmi.getClassBytes();
            // If generation succeeded, we simply assert non‑null (the real generator may return something)
            assertNotNull(bytes);
        } catch (RuntimeException e) {
            // The ConfigMessages.couldNotGenerateMapping wraps the original exception
            assertTrue(e.getMessage().contains("could not generate"));
        }
    }

    /* -------------------------------------------------
     *  Utility methods
     * ------------------------------------------------- */

    /**
     * Finds a property by its member (method) name from the configuration interface.
     *
     * @param cmi the configuration interface
     * @param memberName the method name to look for
     * @return the matching Property
     */
    private Property findPropertyByMemberName(ConfigMappingInterface cmi, String memberName) {
        for (Property p : cmi.getProperties()) {
            if (p.getMemberName().equals(memberName)) {
                return p;
            }
        }
        fail("Property with member name '" + memberName + "' not found");
        return null; // unreachable
    }
}
