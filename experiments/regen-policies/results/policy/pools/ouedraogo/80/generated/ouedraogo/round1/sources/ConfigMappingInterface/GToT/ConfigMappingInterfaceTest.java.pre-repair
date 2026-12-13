package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.List;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------------
     * Helper configuration interfaces used by the test suite
     * ------------------------------------------------------------- */

    // Simple base interface – no @ConfigMapping annotation (no naming strategy)
    interface BaseConfig {
        long baseLong();
    }

    // Root configuration interface – annotated, extends BaseConfig
    @ConfigMapping(prefix = "root")
    interface RootConfig extends BaseConfig {
        int intValue();

        String stringValue();

        // Primitive with default value
        @WithDefault("7")
        int defaultInt();

        // Optional leaf
        Optional<String> optionalString();

        // Nested group
        ChildConfig child();

        // Map property (String -> Integer)
        Map<String, Integer> values();

        // toString method – should be detected as ToStringMethod
        String toString();
    }

    // Nested group interface
    @ConfigMapping(prefix = "child")
    interface ChildConfig {
        String name();

        // Collection of leafs
        List<String> tags();
    }

    // Interface that deliberately violates the method contract (has a parameter)
    @ConfigMapping(prefix = "bad")
    interface BadConfig {
        String badMethod(String param);
    }

    // Interface without @ConfigMapping – should still be processed (no naming strategy)
    interface NoAnnotationConfig {
        boolean flag();
    }

    /* -------------------------------------------------------------
     * 1. Basic public method extraction & sanity checks
     * ------------------------------------------------------------- */

    @Test
    public void testGetConfigurationInterface_basic() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        assertNotNull("ConfigMappingInterface should be created for a valid config interface", cmi);
        assertEquals(RootConfig.class, cmi.getInterfaceType());

        // className contains the interface name and ends with "Impl"
        String className = cmi.getClassName();
        assertThat(className, startsWith(RootConfig.class.getName()));
        assertThat(className, endsWith("Impl"));
    }

    @Test
    public void testGetConfigurationInterface_nonConfig() {
        // Primitive type – not an interface
        assertNull(ConfigMappingInterface.getConfigurationInterface(String.class));

        // java.* class – should be ignored
        assertNull(ConfigMappingInterface.getConfigurationInterface(java.util.List.class));
    }

    @Test
    public void testHasNamingStrategy_and_getNamingStrategy() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        assertTrue("RootConfig is annotated with @ConfigMapping", cmi.hasNamingStrategy());
        // No explicit namingStrategy defined → default is KEBAB_CASE
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());

        ConfigMappingInterface baseCmi = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        assertFalse("BaseConfig has no @ConfigMapping annotation", baseCmi.hasNamingStrategy());
        // default strategy when no annotation is present
        assertEquals(NamingStrategy.KEBAB_CASE, baseCmi.getNamingStrategy());
    }

    @Test
    public void testGetClassInternalName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        String internal = cmi.getClassInternalName();
        assertEquals(cmi.getClassName().replace('.', '/'), internal);
    }

    /* -------------------------------------------------------------
     * 2. Super types handling
     * ------------------------------------------------------------- */

    @Test
    public void testSuperTypes() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        ConfigMappingInterface[] supers = cmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());
    }

    /* -------------------------------------------------------------
     * 3. Property extraction – type checks for each supported kind
     * ------------------------------------------------------------- */

    @Test
    public void testPropertiesExtraction() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        Property[] props = cmi.getProperties();

        // Helper to find a property by the underlying method name
        java.util.function.Function<String, Property> byMember = name -> {
            for (Property p : props) {
                if (p.getMemberName().equals(name)) {
                    return p;
                }
            }
            return null;
        };

        // Primitive int
        Property intProp = byMember.apply("intValue");
        assertNotNull(intProp);
        assertTrue(intProp.isPrimitive());
        assertTrue(intProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) intProp;
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());

        // Primitive with default
        Property defaultIntProp = byMember.apply("defaultInt");
        assertNotNull(defaultIntProp);
        assertTrue(defaultIntProp.isPrimitive());
        PrimitiveProperty dpp = (PrimitiveProperty) defaultIntProp;
        assertTrue(dpp.hasDefaultValue());
        assertEquals("7", dpp.getDefaultValue());

        // Leaf String
        Property stringProp = byMember.apply("stringValue");
        assertNotNull(stringProp);
        assertTrue(stringProp.isLeaf());
        assertTrue(stringProp instanceof LeafProperty);
        LeafProperty lp = (LeafProperty) stringProp;
        assertEquals(String.class, lp.getValueRawType());

        // Optional leaf
        Property optionalProp = byMember.apply("optionalString");
        assertNotNull(optionalProp);
        assertTrue(optionalProp.isOptional());
        assertTrue(optionalProp instanceof OptionalProperty);
        OptionalProperty op = (OptionalProperty) optionalProp;
        assertTrue(op.isLeaf());
        assertTrue(op.asLeaf() instanceof LeafProperty);
        assertEquals(String.class, op.asLeaf().getValueRawType());

        // Group (nested)
        Property childProp = byMember.apply("child");
        assertNotNull(childProp);
        assertTrue(childProp.isGroup());
        assertTrue(childProp instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) childProp;
        assertEquals(ChildConfig.class, gp.getGroupType().getInterfaceType());

        // Map property
        Property mapProp = byMember.apply("values");
        assertNotNull(mapProp);
        assertTrue(mapProp.isMap());
        assertTrue(mapProp instanceof MapProperty);
        MapProperty mp = (MapProperty) mapProp;
        assertEquals(String.class, mp.getKeyRawType());
        assertTrue(mp.getValueProperty().isLeaf());

        // ToString method should be filtered out from the regular properties list
        Property toStringProp = byMember.apply("toString");
        assertNull(toStringProp);
        // However the ToStringMethod is stored separately
        assertTrue(cmi.getToStringMethod().generate());
    }

    @Test
    public void testGetNames_structure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // Root class name entry
        assertTrue(names.containsKey(RootConfig.class.getName()));
        Map<String, Set<String>> rootGroups = names.get(RootConfig.class.getName());

        // Root path (empty string) should contain the leaf properties
        assertTrue(rootGroups.containsKey(""));
        Set<String> rootLeaves = rootGroups.get("");
        // Expected leaf property names (using default naming strategy – kebab-case)
        assertThat(rootLeaves, hasItems("int-value", "string-value", "default-int", "optional-string", "values"));

        // Nested group path "child"
        assertTrue(rootGroups.containsKey("child"));
        Set<String> childLeaves = rootGroups.get("child");
        // ChildConfig leaves
        assertThat(childLeaves, hasItems("name", "tags"));
    }

    /* -------------------------------------------------------------
     * 4. Nested configuration discovery
     * ------------------------------------------------------------- */

    @Test
    public void testGetNested() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        List<ConfigMappingInterface> nested = cmi.getNested();
        // Should contain ChildConfig (as a nested configuration)
        assertEquals(1, nested.size());
        assertEquals(ChildConfig.class, nested.get(0).getInterfaceType());
    }

    /* -------------------------------------------------------------
     * 5. Edge cases – illegal method signatures
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethodWithParameterThrows() {
        // The static call triggers class loading and therefore processing of BadConfig
        ConfigMappingInterface.getConfigurationInterface(BadConfig.class);
    }

    @Test
    public void testNoAnnotationConfigProperties() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(NoAnnotationConfig.class);
        assertNotNull(cmi);
        assertFalse(cmi.hasNamingStrategy());

        Property[] props = cmi.getProperties();
        assertEquals(1, props.length);
        assertEquals("flag", props[0].getMemberName());
        assertTrue(props[0].isLeaf());
    }

    /* -------------------------------------------------------------
     * 6. Property equality & hashCode (basic contract)
     * ------------------------------------------------------------- */

    @Test
    public void testPropertyEqualsAndHashCode() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(RootConfig.class);
        Property[] props = cmi.getProperties();

        Property intProp1 = null, intProp2 = null;
        for (Property p : props) {
            if (p.getMemberName().equals("intValue")) {
                intProp1 = p;
                break;
            }
        }
        assertNotNull(intProp1);

        // Retrieve the same property via reflection again – should be equal
        try {
            Method m = RootConfig.class.getMethod("intValue");
            PrimitiveProperty recreated = new PrimitiveProperty(m, null, int.class, null, null);
            intProp2 = recreated;
        } catch (NoSuchMethodException e) {
            fail("Method reflection failed");
        }

        assertEquals(intProp1, intProp2);
        assertEquals(intProp1.hashCode(), intProp2.hashCode());
    }

    /* -------------------------------------------------------------
     * 7. Path utility basic sanity (indirectly exercised via getNames)
     * ------------------------------------------------------------- */

    @Test
    public void testPathUtilityBehaviour() throws Exception {
        // Directly instantiate a Path and exercise a few methods
        java.lang.reflect.Constructor<Path> ctor = ConfigMappingInterface.Path.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Path p = ctor.newInstance();

        // Simulate building a group path
        Path afterGroup = p.group("myGroup");
        assertEquals("myGroup", afterGroup.get());

        // Simulate map wildcard
        Path afterMap = afterGroup.map();
        assertEquals("myGroup.*", afterMap.get());

        // Simulate collection after map
        Path afterCollection = afterMap.collection();
        assertEquals("myGroup.*[*]", afterCollection.get());
    }
}
