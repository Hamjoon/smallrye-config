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
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* ----------------------------------------------------------------------
     * Helper interfaces used in the tests
     * ---------------------------------------------------------------------- */

    @ConfigMapping(namingStrategy = NamingStrategy.SNAKE_CASE)
    public interface SuperConfig {
        long superValue();                     // primitive long
    }

    @ConfigMapping
    public interface ChildConfig extends SuperConfig {
        int childValue();                      // primitive int
        String name();                         // leaf String
        Optional<String> optionalName();       // optional leaf
        NestedGroup group();                   // group
        Map<String, Integer> map();             // map
        List<String> list();                    // collection of leaf
        default String defaultMethod() { return "default"; } // default method
        String toString();                     // toString method (non‑default)
    }

    @ConfigMapping
    public interface NestedGroup {
        boolean enabled();                     // primitive boolean
    }

    public interface NotAConfig {
        void notConfig();                       // void return – illegal for config
    }

    public interface WithParam {
        int value(int param);                  // method with parameter – illegal for config
    }

    /* ----------------------------------------------------------------------
     * Tests for static factory method getConfigurationInterface
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testGetConfigurationInterface_NullArgument() {
        ConfigMappingInterface.getConfigurationInterface(null);
    }

    @Test
    public void testGetConfigurationInterface_NonInterface() {
        ConfigMappingInterface result = ConfigMappingInterface.getConfigurationInterface(String.class);
        assertNull("Non‑interface types must return null", result);
    }

    @Test
    public void testGetConfigurationInterface_JavaPackageInterface() {
        ConfigMappingInterface result = ConfigMappingInterface.getConfigurationInterface(java.util.List.class);
        assertNull("Interfaces from java.* packages must return null", result);
    }

    @Test
    public void testGetConfigurationInterface_ValidInterface() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull("Valid config interface should be created", cfg);
        assertEquals(ChildConfig.class, cfg.getInterfaceType());
    }

    /* ----------------------------------------------------------------------
     * Basic property inspection tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testPropertyTypes() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(cfg);

        Map<String, Property> props = indexByMemberName(cfg.getProperties());

        // primitive int
        Property childValue = props.get("childValue");
        assertTrue(childValue instanceof PrimitiveProperty);
        assertTrue(childValue.isPrimitive());
        assertEquals(int.class, ((PrimitiveProperty) childValue).getPrimitiveType());

        // primitive long from super interface (should be present only when includeSuper = true)
        Property superValue = props.get("superValue");
        assertNull("superValue should not be present without includeSuper", superValue);

        // leaf String
        Property name = props.get("name");
        assertTrue(name instanceof LeafProperty);
        assertTrue(name.isLeaf());

        // optional leaf
        Property optionalName = props.get("optionalName");
        assertTrue(optionalName instanceof OptionalProperty);
        assertTrue(optionalName.isOptional());
        OptionalProperty optProp = (OptionalProperty) optionalName;
        assertTrue(optProp.getNestedProperty() instanceof LeafProperty);

        // group
        Property group = props.get("group");
        assertTrue(group instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) group;
        assertEquals(NestedGroup.class, gp.getGroupType().getInterfaceType());

        // map
        Property map = props.get("map");
        assertTrue(map instanceof MapProperty);
        MapProperty mp = (MapProperty) map;
        assertEquals(String.class, mp.getKeyRawType());
        assertEquals(Integer.class, mp.getValueProperty().getValueRawType());

        // collection (list)
        Property list = props.get("list");
        assertTrue(list instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) list;
        assertEquals(List.class, cp.getCollectionRawType());
        assertTrue(cp.getElement() instanceof LeafProperty);
    }

    @Test
    public void testDefaultMethodAndToStringMethodDetection() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(cfg);

        Map<String, Property> props = indexByMemberName(cfg.getProperties());

        Property defaultMethod = props.get("defaultMethod");
        assertTrue(defaultMethod instanceof DefaultMethodProperty);
        DefaultMethodProperty dmp = (DefaultMethodProperty) defaultMethod;
        assertTrue(dmp.isDefaultMethod());

        Property toStringMethod = props.get("toString");
        assertTrue(toStringMethod instanceof ToStringMethod);
        ToStringMethod tsm = (ToStringMethod) toStringMethod;
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate()); // generate flag is true because method supplied
    }

    /* ----------------------------------------------------------------------
     * Tests for includeSuper flag
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetProperties_IncludeSuper() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(cfg);

        Property[] allProps = cfg.getProperties(true);
        Map<String, Property> map = indexByMemberName(allProps);

        assertNotNull("Super interface property must be present when includeSuper is true", map.get("superValue"));
        assertEquals(long.class, ((PrimitiveProperty) map.get("superValue")).getPrimitiveType());

        assertNotNull("Child interface property must be present", map.get("childValue"));
    }

    @Test
    public void testGetProperties_ExcludeSuper() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(cfg);

        Property[] ownProps = cfg.getProperties(false);
        Map<String, Property> map = indexByMemberName(ownProps);

        assertNull("Super interface property must NOT be present when includeSuper is false", map.get("superValue"));
        assertNotNull("Child interface property must be present", map.get("childValue"));
    }

    /* ----------------------------------------------------------------------
     * Tests for naming strategy handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testNamingStrategyPresence() {
        ConfigMappingInterface superCfg = ConfigMappingInterface.getConfigurationInterface(SuperConfig.class);
        ConfigMappingInterface childCfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);

        assertTrue(superCfg.hasNamingStrategy());
        assertEquals(NamingStrategy.SNAKE_CASE, superCfg.getNamingStrategy());

        // ChildConfig is annotated with @ConfigMapping without explicit namingStrategy,
        // thus default should be KEBAB_CASE.
        assertTrue(childCfg.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, childCfg.getNamingStrategy());
    }

    /* ----------------------------------------------------------------------
     * Tests for class name utilities
     * ---------------------------------------------------------------------- */

    @Test
    public void testClassNameAndInternalName() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(cfg);

        String className = cfg.getClassName();
        assertNotNull(className);
        assertTrue(className.endsWith("Impl"));

        String internalName = cfg.getClassInternalName();
        assertEquals(className.replace('.', '/'), internalName);
    }

    /* ----------------------------------------------------------------------
     * Tests for illegal method signatures (parameter / void)
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testInterfaceWithParameterMethodFails() {
        ConfigMappingInterface.getConfigurationInterface(WithParam.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInterfaceWithVoidMethodFails() {
        ConfigMappingInterface.getConfigurationInterface(NotAConfig.class);
    }

    /* ----------------------------------------------------------------------
     * Utility method to index properties by their member name
     * ---------------------------------------------------------------------- */
    private static Map<String, Property> indexByMemberName(Property[] properties) {
        Map<String, Property> map = new HashMap<>();
        for (Property p : properties) {
            map.put(p.getMemberName(), p);
        }
        return map;
    }
}
