package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------------
     * Helper configuration interfaces used in the tests
     * ------------------------------------------------------------- */
    interface SuperConfig {
        String superProp();
    }

    interface SubConfig extends SuperConfig {
        int port();

        String host();

        // map of String -> Integer
        Map<String, Integer> numbers();

        // list of Strings
        List<String> names();

        // optional integer
        Optional<Integer> maybe();

        // nested group
        Nested nested();

        // a custom toString method (non‑default) – should be recognised as ToStringMethod
        String toString();
    }

    interface Nested {
        String value();
    }

    /* -------------------------------------------------------------
     * Tests
     * ------------------------------------------------------------- */

    @Test
    public void testImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(SubConfig.class);
        assertTrue("Implementation name must end with $$CMImpl", implName.endsWith("$$CMImpl"));
        assertTrue("Implementation name must start with the interface's fully qualified name",
                implName.startsWith(SubConfig.class.getName()));
    }

    @Test
    public void testGetConfigurationInterfaceCaching() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        assertNotNull(first);
        assertSame("The same instance should be returned from the cache", first, second);
    }

    @Test
    public void testSuperTypes() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        ConfigMappingInterface[] supers = cfg.getSuperTypes();
        // SubConfig extends SuperConfig, so we expect exactly one super type
        assertEquals(1, supers.length);
        assertEquals(SuperConfig.class, supers[0].getInterfaceType());
    }

    @Test
    public void testPropertiesAndTheirTypes() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        ConfigMappingInterface.Property[] props = cfg.getProperties();

        // Collect property instances by member name for easier assertions
        Map<String, ConfigMappingInterface.Property> byName = new HashMap<>();
        for (ConfigMappingInterface.Property p : props) {
            byName.put(p.getMemberName(), p);
        }

        // Primitive int property
        ConfigMappingInterface.Property portProp = byName.get("port");
        assertNotNull(portProp);
        assertTrue(portProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) portProp;
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertFalse(pp.hasConvertWith());

        // Leaf String property (host)
        ConfigMappingInterface.Property hostProp = byName.get("host");
        assertNotNull(hostProp);
        assertTrue(hostProp instanceof LeafProperty);
        LeafProperty hp = (LeafProperty) hostProp;
        assertEquals(String.class, hp.getValueRawType());

        // Map property
        ConfigMappingInterface.Property numbersProp = byName.get("numbers");
        assertNotNull(numbersProp);
        assertTrue(numbersProp instanceof MapProperty);
        MapProperty mp = (MapProperty) numbersProp;
        assertEquals(String.class, mp.getKeyRawType());
        assertEquals(Integer.class, mp.getValueProperty().getValueRawType());

        // Collection (List) property
        ConfigMappingInterface.Property namesProp = byName.get("names");
        assertNotNull(namesProp);
        assertTrue(namesProp instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) namesProp;
        assertEquals(List.class, cp.getCollectionRawType());
        assertTrue(cp.getElement() instanceof LeafProperty);
        LeafProperty elementLeaf = (LeafProperty) cp.getElement();
        assertEquals(String.class, elementLeaf.getValueRawType());

        // Optional property
        ConfigMappingInterface.Property maybeProp = byName.get("maybe");
        assertNotNull(maybeProp);
        assertTrue(maybeProp instanceof OptionalProperty);
        OptionalProperty op = (OptionalProperty) maybeProp;
        assertTrue(op.isOptional());
        assertTrue(op.getNestedProperty() instanceof LeafProperty);
        LeafProperty nestedLeaf = (LeafProperty) op.getNestedProperty();
        assertEquals(Integer.class, nestedLeaf.getValueRawType());

        // Group (nested) property
        ConfigMappingInterface.Property nestedProp = byName.get("nested");
        assertNotNull(nestedProp);
        assertTrue(nestedProp instanceof GroupProperty);
        GroupProperty gp = (GroupProperty) nestedProp;
        assertEquals(Nested.class, gp.getGroupType().getInterfaceType());

        // ToString method detection – should be stored separately
        ToStringMethod tsm = cfg.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate());

        // Ensure that the toString method is NOT part of the regular properties array
        assertNull("toString should be filtered out of normal properties", byName.get("toString"));
    }

    @Test
    public void testNamingStrategyDefaults() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        // No @ConfigMapping annotation, so default strategy must be KEBAB_CASE
        assertEquals(NamingStrategy.KEBAB_CASE, cfg.getNamingStrategy());
    }

    @Test
    public void testGetClassInternalName() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        String internal = cfg.getClassInternalName();
        // The internal name should replace '.' with '/'
        assertEquals(cfg.getClassName().replace('.', '/'), internal);
    }

    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Map<String, Map<String, Set<String>>> names = cfg.getNames();

        // Verify that the root entry for SubConfig exists
        String subConfigClassName = SubConfig.class.getName();
        assertTrue(names.containsKey(subConfigClassName));

        Map<String, Set<String>> subConfigPaths = names.get(subConfigClassName);
        // The root path (empty string) should contain all top‑level property names
        Set<String> rootProps = subConfigPaths.get("");
        assertNotNull(rootProps);
        // Expected property names (as they appear in the interface)
        Set<String> expected = new HashSet<>(Arrays.asList(
                "port", "host", "numbers", "names", "maybe", "nested"));
        assertEquals(expected, rootProps);

        // Nested group 'nested' should have its own path entry
        assertTrue(subConfigPaths.containsKey("nested"));
        Set<String> nestedProps = subConfigPaths.get("nested");
        assertEquals(Collections.singleton("value"), nestedProps);
    }

    @Test
    public void testGetPropertiesStaticMethod() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> map =
                ConfigMappingInterface.getProperties(cfg);

        // The map must contain entries for both SubConfig and Nested
        assertTrue(map.containsKey(SubConfig.class));
        assertTrue(map.containsKey(Nested.class));

        // Verify leaf property under SubConfig
        Map<String, Map<String, ConfigMappingInterface.Property>> subProps = map.get(SubConfig.class);
        Map<String, ConfigMappingInterface.Property> rootGroup = subProps.get("");
        assertNotNull(rootGroup.get("port"));
        assertTrue(rootGroup.get("port") instanceof PrimitiveProperty);

        // Verify nested group's property
        Map<String, ConfigMappingInterface.Property> nestedGroup = subProps.get("nested");
        assertNotNull(nestedGroup);
        assertTrue(nestedGroup.get("value") instanceof LeafProperty);
    }

    @Test
    public void testPrimitivePropertyUnboxInfo() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        ConfigMappingInterface.Property[] props = cfg.getProperties();
        for (ConfigMappingInterface.Property p : props) {
            if (p instanceof PrimitiveProperty) {
                PrimitiveProperty pp = (PrimitiveProperty) p;
                // For int primitive we know the unbox method name and descriptor
                assertEquals("intValue", pp.getUnboxMethodName());
                assertEquals("()I", pp.getUnboxMethodDescriptor());
                // Box type should be Integer
                assertEquals(Integer.class, pp.getBoxType());
            }
        }
    }
}
