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
import io.smallrye.config.ConfigMapping;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------
     * Helper configuration interfaces used by the tests
     * ------------------------------------------------------- */

    @ConfigMapping // default naming strategy (KEBAB_CASE)
    public interface BaseConfig {
        boolean isEnabled();
    }

    @ConfigMapping(namingStrategy = NamingStrategy.VERBATIM)
    public interface SimpleConfig extends BaseConfig {
        // primitive
        int getPort();

        // leaf (String)
        String getHost();

        // optional leaf
        Optional<String> getOptional();

        // collection of leafs
        List<String> getNames();

        // map of leafs
        Map<String, Integer> getMap();

        // nested group
        NestedConfig getNested();

        // abstract toString method (should be treated as a ToStringMethod)
        String toString();

        // default method (Kotlin‑style default implementation – not a true Java default)
        // The library detects default implementations via a generated DefaultImpls class,
        // which we cannot create easily, so we simply ensure the detection path is exercised
        // by providing a method that would be considered a default method if such a class existed.
        default String defaultGreeting() {
            return "hello";
        }
    }

    @ConfigMapping
    public interface NestedConfig {
        String getValue();
    }

    // Invalid configuration: method returns void – should cause IllegalArgumentException
    public interface BadConfigVoid {
        void doSomething();
    }

    // Invalid configuration: method has a parameter – should cause IllegalArgumentException
    public interface BadConfigParams {
        String withParam(String p);
    }

    /* -------------------------------------------------------
     * Tests
     * ------------------------------------------------------- */

    @Test
    public void testGetConfigurationInterfaceValid() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull("Configuration interface should be created", cfg);
        assertEquals("Interface type must match", SimpleConfig.class, cfg.getInterfaceType());
    }

    @Test
    public void testGetConfigurationInterfaceInvalidVoid() {
        try {
            ConfigMappingInterface.getConfigurationInterface(BadConfigVoid.class);
            fail("Expected IllegalArgumentException for void return type");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testGetConfigurationInterfaceInvalidParams() {
        try {
            ConfigMappingInterface.getConfigurationInterface(BadConfigParams.class);
            fail("Expected IllegalArgumentException for method with parameters");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testSuperTypes() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface[] supers = cfg.getSuperTypes();
        assertEquals("SimpleConfig extends one super interface", 1, supers.length);
        assertEquals("Super interface should be BaseConfig", BaseConfig.class, supers[0].getInterfaceType());
    }

    @Test
    public void testPropertiesIncludeSuper() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] allProps = cfg.getProperties(true);
        // Count: primitive, leaf, optional, collection, map, group, toString = 7
        // plus the super property isEnabled = 1 => total 8
        assertEquals("All properties including super", 8, allProps.length);
        // Verify that a property from the super type is present
        boolean foundEnabled = false;
        for (Property p : allProps) {
            if (p.getMemberName().equals("isEnabled")) {
                foundEnabled = true;
                break;
            }
        }
        assertTrue("Super type property isEnabled should be present", foundEnabled);
    }

    @Test
    public void testPrimitiveProperty() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p = findProperty(cfg, "getPort");
        assertTrue(p instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) p;
        assertTrue(pp.isPrimitive());
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
    }

    @Test
    public void testLeafProperty() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p = findProperty(cfg, "getHost");
        assertTrue(p instanceof LeafProperty);
        LeafProperty lp = (LeafProperty) p;
        assertTrue(lp.isLeaf());
        assertEquals(String.class, lp.getValueRawType());
    }

    @Test
    public void testOptionalProperty() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p = findProperty(cfg, "getOptional");
        assertTrue(p instanceof OptionalProperty);
        OptionalProperty op = (OptionalProperty) p;
        assertTrue(op.isOptional());
        // The nested property inside the optional should be a leaf (String)
        assertTrue(op.getNestedProperty() instanceof LeafProperty);
        LeafProperty nestedLeaf = op.getNestedProperty().asLeaf();
        assertEquals(String.class, nestedLeaf.getValueRawType());
    }

    @Test
    public void testCollectionProperty() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p = findProperty(cfg, "getNames");
        assertTrue(p instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) p;
        assertTrue(cp.isCollection());
        assertEquals(List.class, cp.getCollectionRawType());
        assertTrue(cp.getElement() instanceof LeafProperty);
        LeafProperty elementLeaf = cp.getElement().asLeaf();
        assertEquals(String.class, elementLeaf.getValueRawType());
    }

    @Test
    public void testMapProperty() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p = findProperty(cfg, "getMap");
        assertTrue(p instanceof MapProperty);
        MapProperty mp = (MapProperty) p;
        assertTrue(mp.isMap());
        assertEquals(String.class, mp.getKeyRawType());
        // Value property should be a leaf (Integer)
        assertTrue(mp.getValueProperty() instanceof LeafProperty);
        LeafProperty valueLeaf = mp.getValueProperty().asLeaf();
        assertEquals(Integer.class, valueLeaf.getValueRawType());
    }

    @Test
    public void testGroupProperty() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p = findProperty(cfg, "getNested");
        assertTrue(p instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) p;
        assertTrue(gp.isGroup());
        ConfigMappingInterface nestedCfg = gp.getGroupType();
        assertEquals(NestedConfig.class, nestedCfg.getInterfaceType());
        // Verify that the nested config has its own property
        Property nestedProp = findProperty(nestedCfg, "getValue");
        assertTrue(nestedProp instanceof LeafProperty);
    }

    @Test
    public void testToStringMethodDetection() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        // The abstract toString method should be represented by a ToStringMethod instance
        Property p = findProperty(cfg, "toString");
        assertTrue(p instanceof ToStringMethod);
        ToStringMethod tsm = (ToStringMethod) p;
        assertTrue(tsm.isToStringMethod());
        assertTrue("generate flag should be true for abstract toString method", tsm.generate());
    }

    @Test
    public void testNamingStrategy() {
        ConfigMappingInterface cfgSimple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        // SimpleConfig has explicit VERBATIM naming strategy
        assertEquals(NamingStrategy.VERBATIM, cfgSimple.getNamingStrategy());

        ConfigMappingInterface cfgBase = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        // BaseConfig uses default (KEBAB_CASE)
        assertEquals(NamingStrategy.KEBAB_CASE, cfgBase.getNamingStrategy());
    }

    @Test
    public void testHasNamingStrategy() {
        ConfigMappingInterface cfgSimple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertTrue(cfgSimple.hasNamingStrategy());

        ConfigMappingInterface cfgBase = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        assertTrue(cfgBase.hasNamingStrategy());
    }

    @Test
    public void testClassNameAndInternalName() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String className = cfg.getClassName();
        assertNotNull(className);
        assertTrue(className.contains("SimpleConfig"));
        // internal name replaces '.' with '/'
        String internal = cfg.getClassInternalName();
        assertEquals(className.replace('.', '/'), internal);
    }

    @Test
    public void testGetNested() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        List<ConfigMappingInterface> nested = cfg.getNested();
        // Should contain exactly one nested config (NestedConfig)
        assertEquals(1, nested.size());
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType());
    }

    @Test
    public void testGetClassBytes() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        byte[] bytes = cfg.getClassBytes();
        assertNotNull("Class bytes must not be null", bytes);
        assertTrue("Class bytes should contain some data", bytes.length > 0);
    }

    @Test
    public void testPropertyEqualsAndHashCode() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property p1 = findProperty(cfg, "getHost");
        Property p2 = findProperty(cfg, "getHost");
        assertEquals("Same property instances should be equal", p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        // Different property
        Property other = findProperty(cfg, "getPort");
        assertNotEquals(p1, other);
    }

    @Test
    public void testPropertyEqualsAcrossHierarchy() throws Exception {
        // BaseConfig defines isEnabled(); SimpleConfig inherits it.
        ConfigMappingInterface cfgSimple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface cfgBase = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        Property superProp = findProperty(cfgBase, "isEnabled");
        Property inheritedProp = findProperty(cfgSimple, "isEnabled");
        // Equality should succeed because the method exists in the hierarchy
        assertEquals(superProp, inheritedProp);
    }

    /* -------------------------------------------------------
   * Helper method to locate a property by its member name
   * ------------------------------------------------------- */
    private Property findProperty(ConfigMappingInterface cfg, String memberName) {
        for (Property p : cfg.getProperties(true)) {
            if (memberName.equals(p.getMemberName())) {
                return p;
            }
        }
        fail("Property '" + memberName + "' not found");
        return null; // unreachable
    }
}
