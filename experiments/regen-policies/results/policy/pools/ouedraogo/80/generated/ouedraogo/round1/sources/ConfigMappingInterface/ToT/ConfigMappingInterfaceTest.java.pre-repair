package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* --------------------------------------------------------------------- */
    /* Helper interfaces used in the tests                                   */
    /* --------------------------------------------------------------------- */

    // Empty interface – no methods, no super‑types
    interface EmptyConfig { }

    // Simple primitive and leaf properties
    interface SimpleConfig {
        int intValue();                 // primitive
        String stringValue();           // leaf
    }

    // Optional leaf property
    interface OptionalConfig {
        Optional<String> optionalString();
    }

    // Map property (String → Integer)
    interface MapConfig {
        Map<String, Integer> map();
    }

    // Collection of leaf elements
    interface ListConfig {
        List<String> list();
    }

    // Group property – nested configuration interface
    interface ChildConfig {
        String name();
    }
    interface ParentConfig {
        ChildConfig child();
    }

    // Inheritance – super type with a property
    interface BaseConfig {
        String base();
    }
    interface DerivedConfig extends BaseConfig {
        String derived();
    }

    // Explicit toString method – should be recognised as ToStringMethod
    interface ToStringConfig {
        String toString();
    }

    // Illegal configurations – used to provoke errors
    interface BadParamConfig {
        String bad(String param);
    }
    interface BadVoidConfig {
        void voidMethod();
    }

    /* --------------------------------------------------------------------- */
    /* 1. Null‑argument validation for the static factory method               */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetConfigurationInterface_NullArgument() {
        ConfigMappingInterface.getConfigurationInterface(null);
    }

    /* --------------------------------------------------------------------- */
    /* 2. Empty interface – no properties, no super types                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEmptyInterface() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(EmptyConfig.class);
        assertNotNull(cmi);
        assertEquals(EmptyConfig.class, cmi.getInterfaceType());
        assertArrayEquals(new ConfigMappingInterface[0], cmi.getSuperTypes());
        assertArrayEquals(ConfigMappingInterface.NO_PROPERTIES, cmi.getProperties());
        assertTrue(cmi.getNested().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Primitive and leaf properties                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSimpleProperties() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = cmi.getProperties();
        assertEquals(2, props.length);

        // Find property by member name for deterministic assertions
        Map<String, Property> byMember = new HashMap<>();
        for (Property p : props) byMember.put(p.getMemberName(), p);

        // intValue → PrimitiveProperty
        Property intProp = byMember.get("intValue");
        assertTrue(intProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) intProp;
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertTrue(pp.isPrimitive());

        // stringValue → LeafProperty
        Property strProp = byMember.get("stringValue");
        assertTrue(strProp instanceof LeafProperty);
        LeafProperty lp = (LeafProperty) strProp;
        assertEquals(String.class, lp.getValueRawType());
        assertTrue(lp.isLeaf());
    }

    /* --------------------------------------------------------------------- */
    /* 4. Optional property – should be recognised as OptionalProperty       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOptionalProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(OptionalConfig.class);
        Property[] props = cmi.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p instanceof OptionalProperty);
        OptionalProperty opt = (OptionalProperty) p;
        assertTrue(opt.isOptional());
        // nested leaf
        assertTrue(opt.getNestedProperty() instanceof LeafProperty);
        assertEquals(String.class, opt.getNestedProperty().asLeaf().getValueRawType());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Map property – key and value handling                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MapConfig.class);
        Property[] props = cmi.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p instanceof MapProperty);
        MapProperty mp = (MapProperty) p;

        // key type
        assertEquals(String.class, mp.getKeyRawType());
        // value property should be leaf (Integer)
        assertTrue(mp.getValueProperty() instanceof LeafProperty);
        LeafProperty valueLeaf = (LeafProperty) mp.getValueProperty();
        assertEquals(Integer.class, valueLeaf.getValueRawType());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Collection property – List of leaf elements                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCollectionProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ListConfig.class);
        Property[] props = cmi.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) p;
        assertEquals(List.class, cp.getCollectionRawType());

        // element must be leaf (String)
        assertTrue(cp.getElement() instanceof LeafProperty);
        LeafProperty elem = (LeafProperty) cp.getElement();
        assertEquals(String.class, elem.getValueRawType());
    }

    /* --------------------------------------------------------------------- */
    /* 7. Group property – nested configuration interface                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGroupProperty() {
        ConfigMappingInterface parentCmi = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        Property[] props = parentCmi.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) p;
        assertEquals(ChildConfig.class, gp.getGroupType().getInterfaceType());

        // Verify that nested properties are reachable via getNested()
        List<ConfigMappingInterface> nested = parentCmi.getNested();
        assertEquals(1, nested.size());
        assertEquals(ChildConfig.class, nested.get(0).getInterfaceType());
    }

    /* --------------------------------------------------------------------- */
    /* 8. Super‑type handling – derived interface should expose its super type */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSuperTypes() {
        ConfigMappingInterface derivedCmi = ConfigMappingInterface.getConfigurationInterface(DerivedConfig.class);
        ConfigMappingInterface[] supers = derivedCmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());

        // All properties (including inherited) should be present
        Property[] props = derivedCmi.getProperties();
        assertEquals(2, props.length);
        Set<String> memberNames = new HashSet<>();
        for (Property p : props) memberNames.add(p.getMemberName());
        assertTrue(memberNames.contains("base"));
        assertTrue(memberNames.contains("derived"));
    }

    /* --------------------------------------------------------------------- */
    /* 9. toString method detection – should be a ToStringMethod               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringMethodDetection() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ToStringConfig.class);
        Property[] props = cmi.getProperties();
        // toString method is filtered out of the regular properties list
        assertEquals(0, props.length);
        // It should be stored as the toStringMethod field
        ToStringMethod tsm = cmi.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate());
    }

    /* --------------------------------------------------------------------- */
    /* 10. getNames – structural validation of the generated name map          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface parentCmi = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        Map<String, Map<String, Set<String>>> names = parentCmi.getNames();

        // Should contain entries for both ParentConfig and ChildConfig
        assertTrue(names.containsKey(ParentConfig.class.getName()));
        assertTrue(names.containsKey(ChildConfig.class.getName()));

        // For ParentConfig, there is a root entry ("") containing the child property name
        Map<String, Set<String>> parentGroups = names.get(ParentConfig.class.getName());
        assertTrue(parentGroups.containsKey(""));
        Set<String> rootProps = parentGroups.get("");
        assertTrue(rootProps.contains("child")); // property name derived from method name

        // For ChildConfig, there is a root entry with its leaf property
        Map<String, Set<String>> childGroups = names.get(ChildConfig.class.getName());
        assertTrue(childGroups.containsKey(""));
        Set<String> childProps = childGroups.get("");
        assertTrue(childProps.contains("name"));
    }

    /* --------------------------------------------------------------------- */
    /* 11. Illegal configuration – method with parameters should fail          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIllegalMethodWithParameters() {
        try {
            ConfigMappingInterface.getConfigurationInterface(BadParamConfig.class);
            fail("Expected IllegalArgumentException due to method parameters");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("cannot accept parameters"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 12. Illegal configuration – void return type should fail                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIllegalVoidMethod() {
        try {
            ConfigMappingInterface.getConfigurationInterface(BadVoidConfig.class);
            fail("Expected IllegalArgumentException due to void return type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Void config methods are not allowed"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 13. Class name generation – ensure deterministic format                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClassNameGeneration() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String expected = SimpleConfig.class.getName() + SimpleConfig.class.getName().hashCode() + "Impl";
        assertEquals(expected, cmi.getClassName());
        // internal name replaces '.' with '/'
        String internal = expected.replace('.', '/');
        assertEquals(internal, cmi.getClassInternalName());
    }

    /* --------------------------------------------------------------------- */
    /* 14. Naming strategy fallback – when no @ConfigMapping present          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNamingStrategyFallback() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        // No @ConfigMapping annotation, should default to KEBAB_CASE
        assertFalse(cmi.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());
    }
}
