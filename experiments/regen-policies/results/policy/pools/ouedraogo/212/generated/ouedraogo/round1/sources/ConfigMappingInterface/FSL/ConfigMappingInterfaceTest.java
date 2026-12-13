package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;
import io.smallrye.config.WithParentName;
import io.smallrye.config.WithUnnamedKey;
import io.smallrye.config.WithKeys;
import io.smallrye.config.WithConverter;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------
     *  Helper configuration interfaces used by the tests
     * ------------------------------------------------------- */

    @ConfigMapping
    interface BaseConfig {
        String base();
    }

    @ConfigMapping
    interface ChildConfig extends BaseConfig {
        @WithDefault("42")
        int number();
    }

    @ConfigMapping
    interface ToStringConfig {
        // a plain toString method (non‑default, returns String, no params)
        String toString();
    }

    @ConfigMapping
    interface MapConfig {
        Map<String, Integer> values();
    }

    @ConfigMapping
    interface ListConfig {
        List<String> items();
    }

    @ConfigMapping
    interface OptionalConfig {
        Optional<String> opt();
    }

    @ConfigMapping
    interface GroupConfig {
        BaseConfig group();
    }

    /* -------------------------------------------------------
     *  Tests for static utility methods
     * ------------------------------------------------------- */

    @Test
    public void testGetImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(BaseConfig.class);
        assertTrue("Implementation class name must end with $$CMImpl",
                implName.endsWith("$$CMImpl"));
        assertTrue("Implementation class name must start with the interface's fully qualified name",
                implName.startsWith(BaseConfig.class.getName()));
    }

    @Test
    public void testGetConfigurationInterfaceCaching() {
        ConfigMappingInterface cmi1 = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        ConfigMappingInterface cmi2 = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        assertSame("ClassValue cache must return the same instance", cmi1, cmi2);
    }

    /* -------------------------------------------------------
     *  Basic metadata checks
     * ------------------------------------------------------- */

    @Test
    public void testBasicMetadata() {
        ConfigMappingInterface base = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        assertEquals(BaseConfig.class, base.getInterfaceType());
        assertEquals(base.getClassName(), ConfigMappingInterface.getImplementationClassName(BaseConfig.class));
        assertEquals("org/smallrye/config/ConfigMappingInterfaceTest$BaseConfig$$CMImpl",
                base.getClassInternalName());
        assertFalse(base.isBeanStyleGetters());
        assertEquals(NamingStrategy.KEBAB_CASE, base.getNamingStrategy());
        assertTrue(base.hasConfigMapping());
        assertEquals(ToStringMethod.NONE, base.getToStringMethod());
    }

    @Test
    public void testSuperTypes() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        ConfigMappingInterface[] supers = child.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());
    }

    /* -------------------------------------------------------
     *  Property type detection
     * ------------------------------------------------------- */

    @Test
    public void testPrimitiveProperty() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        Property[] props = child.getProperties();
        // ChildConfig has two properties: base (inherited) and number (primitive)
        PrimitiveProperty numberProp = null;
        for (Property p : props) {
            if ("number".equals(p.getMemberName())) {
                assertTrue(p.isPrimitive());
                numberProp = (PrimitiveProperty) p;
                break;
            }
        }
        assertNotNull("Primitive property 'number' must be detected", numberProp);
        assertEquals(int.class, numberProp.getPrimitiveType());
        assertEquals(Integer.class, numberProp.getBoxType());
        assertTrue(numberProp.hasDefaultValue());
        assertEquals("42", numberProp.getDefaultValue());
        // No explicit converter
        assertFalse(numberProp.hasConvertWith());
    }

    @Test
    public void testLeafProperty() {
        ConfigMappingInterface base = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        Property[] props = base.getProperties();
        assertEquals(1, props.length);
        Property p = props[0];
        assertTrue(p.isLeaf());
        assertEquals("base", p.getMemberName());
        assertEquals("base", p.getPropertyName());
    }

    @Test
    public void testMapProperty() {
        ConfigMappingInterface mapCfg = ConfigMappingInterface.getConfigurationInterface(MapConfig.class);
        Property[] props = mapCfg.getProperties();
        assertEquals(1, props.length);
        assertTrue(props[0] instanceof MapProperty);
        MapProperty mapProp = (MapProperty) props[0];
        assertEquals(String.class, mapProp.getKeyRawType());
        assertEquals(Integer.class, ConfigMappingInterface.rawTypeOf(mapProp.getValueProperty().getMethod().getReturnType()));
        // value property should be a leaf (Integer)
        assertTrue(mapProp.getValueProperty().isLeaf());
    }

    @Test
    public void testCollectionProperty() {
        ConfigMappingInterface listCfg = ConfigMappingInterface.getConfigurationInterface(ListConfig.class);
        Property[] props = listCfg.getProperties();
        assertEquals(1, props.length);
        assertTrue(props[0] instanceof CollectionProperty);
        CollectionProperty colProp = (CollectionProperty) props[0];
        assertEquals(List.class, colProp.getCollectionRawType());
        assertTrue(colProp.getElement().isLeaf());
        LeafProperty leaf = colProp.getElement().asLeaf();
        assertEquals(String.class, leaf.getValueRawType());
    }

    @Test
    public void testOptionalProperty() {
        ConfigMappingInterface optCfg = ConfigMappingInterface.getConfigurationInterface(OptionalConfig.class);
        Property[] props = optCfg.getProperties();
        assertEquals(1, props.length);
        assertTrue(props[0] instanceof OptionalProperty);
        OptionalProperty optProp = (OptionalProperty) props[0];
        assertTrue(optProp.isOptional());
        assertTrue(optProp.getNestedProperty().isLeaf());
        LeafProperty leaf = optProp.getNestedProperty().asLeaf();
        assertEquals(String.class, leaf.getValueRawType());
    }

    @Test
    public void testGroupProperty() {
        ConfigMappingInterface groupCfg = ConfigMappingInterface.getConfigurationInterface(GroupConfig.class);
        Property[] props = groupCfg.getProperties();
        assertEquals(1, props.length);
        assertTrue(props[0] instanceof GroupProperty);
        GroupProperty groupProp = (GroupProperty) props[0];
        assertEquals(BaseConfig.class, groupProp.getGroupType().getInterfaceType());
        // The nested group should be reachable via getNested()
        List<ConfigMappingInterface> nested = groupCfg.getNested();
        assertEquals(1, nested.size());
        assertEquals(BaseConfig.class, nested.get(0).getInterfaceType());
    }

    @Test
    public void testToStringMethodDetection() {
        ConfigMappingInterface toStrCfg = ConfigMappingInterface.getConfigurationInterface(ToStringConfig.class);
        Property[] props = toStrCfg.getProperties();
        // toString() is filtered out of properties, but should be stored as the ToStringMethod
        assertEquals(0, props.length);
        ToStringMethod tsm = toStrCfg.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate());
    }

    /* -------------------------------------------------------
     *  Names map generation
     * ------------------------------------------------------- */

    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface child = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        Map<String, Map<String, Set<String>>> names = child.getNames();

        // Top level key is the fully qualified class name
        assertTrue(names.containsKey(ChildConfig.class.getName()));
        Map<String, Set<String>> childMap = names.get(ChildConfig.class.getName());

        // There should be a root entry (empty string) containing the property names
        Set<String> rootProps = childMap.get("");
        assertNotNull(rootProps);
        assertTrue(rootProps.contains("base"));
        assertTrue(rootProps.contains("number"));
    }

    /* -------------------------------------------------------
     *  Path utility – indirect verification via getNames()
     * ------------------------------------------------------- */

    @Test
    public void testPathGenerationForNestedGroup() {
        // GroupConfig has a nested BaseConfig; the path for the nested property should be "group.base"
        ConfigMappingInterface groupCfg = ConfigMappingInterface.getConfigurationInterface(GroupConfig.class);
        Map<String, Map<String, Set<String>>> names = groupCfg.getNames();

        Map<String, Set<String>> groupMap = names.get(GroupConfig.class.getName());
        // The root path (empty) contains the group property name
        assertTrue(groupMap.get("").contains("group"));

        // The nested group class should also have its own entry
        Map<String, Set<String>> baseMap = names.get(BaseConfig.class.getName());
        // Within the nested group, the property should be reachable via the empty path of that class
        assertTrue(baseMap.get("").contains("base"));
    }

    /* -------------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------------- */

    @Test
    public void testClassBytesGenerationDoesNotThrow() {
        ConfigMappingInterface base = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        // The generator may be a stub in the test environment; we only verify that it does not throw.
        byte[] bytes = base.getClassBytes();
        assertNotNull(bytes);
    }

    @Test
    public void testEqualsAndHashCodeOnProperties() throws NoSuchMethodException {
        Method m1 = BaseConfig.class.getMethod("base");
        Method m2 = BaseConfig.class.getMethod("base");
        LeafProperty p1 = new LeafProperty(m1, null, m1.getGenericReturnType(), null, null);
        LeafProperty p2 = new LeafProperty(m2, null, m2.getGenericReturnType(), null, null);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        Method mNumber = ChildConfig.class.getMethod("number");
        PrimitiveProperty prim1 = new PrimitiveProperty(mNumber, "number", int.class, null, null);
        PrimitiveProperty prim2 = new PrimitiveProperty(mNumber, "number", int.class, null, null);
        assertEquals(prim1, prim2);
        assertEquals(prim1.hashCode(), prim2.hashCode());
    }

    @Test
    public void testInvalidConverterValidationIsGraceful() throws Exception {
        // Define a dummy converter that does not match the target type to trigger validation logic.
        class BadConverter implements Converter<String> {
            public String convert(String s) { return s; }
        }
        // Create a synthetic method returning int but annotated with @WithConverter(BadConverter.class)
        // We cannot create such a method at runtime, but invoking the validation via reflection is enough:
        // The method should simply ignore the mismatch and not throw.
        Method intMethod = ChildConfig.class.getMethod("number");
        // Manually invoke the private static validateConverter via reflection
        java.lang.reflect.Method validate = ConfigMappingInterface.class.getDeclaredMethod(
                "validateConverter", Type.class, Class.class);
        validate.setAccessible(true);
        // No exception expected
        validate.invoke(null, intMethod.getGenericReturnType(), BadConverter.class);
    }
}
