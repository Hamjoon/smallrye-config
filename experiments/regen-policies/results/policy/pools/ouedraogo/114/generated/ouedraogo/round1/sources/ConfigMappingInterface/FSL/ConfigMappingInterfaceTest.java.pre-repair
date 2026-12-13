package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------------
     *  Test helper interfaces used to build ConfigMappingInterface
     * ------------------------------------------------------------- */

    interface NestedConfig {
        String nestedProp();
    }

    interface SimpleConfig {
        int intValue();

        String stringValue();

        Optional<String> optionalValue();

        List<String> listValue();

        Map<String, Integer> mapValue();

        NestedConfig nested();

        // Abstract toString method – should be recognised as a ToStringMethod
        String toString();
    }

    interface SuperConfig {
        String superProp();
    }

    interface ChildConfig extends SuperConfig, SimpleConfig {
        // inherits everything from SuperConfig and SimpleConfig
    }

    /* -------------------------------------------------------------
     *  Tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(SimpleConfig.class);
        assertTrue(implName.endsWith("$$CMImpl"));
        assertTrue(implName.startsWith(SimpleConfig.class.getName()));
    }

    @Test
    public void testGetConfigurationInterfaceBasic() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(cmi);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
        assertEquals(ConfigMappingInterface.getImplementationClassName(SimpleConfig.class), cmi.getClassName());
    }

    @Test
    public void testSuperTypesHandling() {
        ConfigMappingInterface childCmi = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        assertNotNull(childCmi);

        ConfigMappingInterface[] supers = childCmi.getSuperTypes();
        // ChildConfig directly extends SuperConfig and SimpleConfig – both should appear
        Set<Class<?>> superInterfaces = new HashSet<>();
        for (ConfigMappingInterface sup : supers) {
            superInterfaces.add(sup.getInterfaceType());
        }
        assertEquals(2, supers.length);
        assertTrue(superInterfaces.contains(SuperConfig.class));
        assertTrue(superInterfaces.contains(SimpleConfig.class));
    }

    @Test
    public void testPropertyTypesDetection() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = cmi.getProperties();

        // The toString method is filtered out, so we expect 6 properties (int, String, Optional, List, Map, Nested)
        assertEquals(6, props.length);

        boolean foundInt = false, foundString = false, foundOptional = false,
                foundList = false, foundMap = false, foundNested = false;

        for (Property p : props) {
            if (p.isPrimitive()) {
                foundInt = true;
                assertTrue(p instanceof PrimitiveProperty);
                PrimitiveProperty pp = (PrimitiveProperty) p;
                assertEquals(int.class, pp.getPrimitiveType());
                assertEquals(Integer.class, pp.getBoxType());
                assertFalse(pp.hasConvertWith());
            } else if (p.isLeaf()) {
                // Could be the String leaf or the leaf inside List/Map
                if (p.getMemberName().equals("stringValue")) {
                    foundString = true;
                    assertTrue(p instanceof LeafProperty);
                }
            } else if (p.isOptional()) {
                foundOptional = true;
                assertTrue(p instanceof OptionalProperty);
                OptionalProperty op = (OptionalProperty) p;
                assertTrue(op.getNestedProperty().isLeaf());
            } else if (p.isCollection()) {
                foundList = true;
                assertTrue(p instanceof CollectionProperty);
                CollectionProperty cp = (CollectionProperty) p;
                assertTrue(cp.getElement().isLeaf());
            } else if (p.isMap()) {
                foundMap = true;
                assertTrue(p instanceof MapProperty);
                MapProperty mp = (MapProperty) p;
                assertTrue(mp.getValueProperty().isLeaf());
                assertEquals(String.class, mp.getKeyRawType());
            } else if (p.isGroup()) {
                foundNested = true;
                assertTrue(p instanceof GroupProperty);
                GroupProperty gp = (GroupProperty) p;
                assertEquals(NestedConfig.class, gp.getGroupType().getInterfaceType());
            }
        }

        assertTrue("int primitive not found", foundInt);
        assertTrue("String leaf not found", foundString);
        assertTrue("Optional property not found", foundOptional);
        assertTrue("List property not found", foundList);
        assertTrue("Map property not found", foundMap);
        assertTrue("Nested group property not found", foundNested);
    }

    @Test
    public void testToStringMethodDetection() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ToStringMethod tsm = cmi.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        // The generated method has generate() == true only when a method is supplied; our abstract toString yields false
        assertFalse(tsm.generate());

        // Ensure the toString method is NOT present in the regular properties array
        for (Property p : cmi.getProperties()) {
            assertFalse(p.isToStringMethod());
        }
    }

    @Test
    public void testClassInternalName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String internal = cmi.getClassInternalName();
        assertEquals(cmi.getClassName().replace('.', '/'), internal);
    }

    @Test
    public void testNestedInterfacesDiscovery() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        List<ConfigMappingInterface> nested = cmi.getNested();
        assertEquals(1, nested.size());
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType());
    }

    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // Outer key should be the fully qualified class name
        assertTrue(names.containsKey(SimpleConfig.class.getName()));

        Map<String, Set<String>> classMap = names.get(SimpleConfig.class.getName());
        // The root path is represented by the empty string
        assertTrue(classMap.containsKey(""));

        Set<String> rootProperties = classMap.get("");
        // Verify that a few expected property names appear (the naming strategy is KEBAB_CASE by default)
        // KEBAB_CASE converts camelCase to kebab-case, e.g., "intValue" -> "int-value"
        assertTrue(rootProperties.contains("int-value"));
        assertTrue(rootProperties.contains("string-value"));
        assertTrue(rootProperties.contains("optional-value"));
        assertTrue(rootProperties.contains("list-value"));
        assertTrue(rootProperties.contains("map-value"));
        assertTrue(rootProperties.contains("nested"));
    }

    @Test
    public void testRawTypeOfUtilityMethod() {
        // Primitive
        assertEquals(int.class, ConfigMappingInterface.rawTypeOf(int.class));

        // Parameterized type
        java.lang.reflect.Type listStringType = SimpleConfig.class.getMethod("listValue").getGenericReturnType();
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(listStringType));

        // Generic array
        Class<?> arrayType = int[].class;
        assertEquals(int[].class, ConfigMappingInterface.rawTypeOf(arrayType));

        // Wildcard (e.g., Optional<String>)
        java.lang.reflect.Type optionalType = SimpleConfig.class.getMethod("optionalValue").getGenericReturnType();
        assertEquals(Optional.class, ConfigMappingInterface.rawTypeOf(optionalType));
    }

    @Test
    public void testPrimitivePropertyDirectConstruction() throws NoSuchMethodException {
        Method method = SimpleConfig.class.getMethod("intValue");
        PrimitiveProperty pp = new PrimitiveProperty(method, null, int.class, null, null);
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertFalse(pp.hasConvertWith());
        assertFalse(pp.hasDefaultValue());
        assertTrue(pp.isPrimitive());
        assertEquals("intValue", pp.getMemberName());
        // unboxing method name/descriptor for int
        assertEquals("intValue", pp.getUnboxMethodName());
        assertEquals("()I", pp.getUnboxMethodDescriptor());
    }

    @Test
    public void testEqualityAndHashCodeOfProperties() throws NoSuchMethodException {
        Method m1 = SimpleConfig.class.getMethod("stringValue");
        Method m2 = SimpleConfig.class.getMethod("stringValue"); // same method

        LeafProperty leaf1 = new LeafProperty(m1, null, m1.getGenericReturnType(), null, null);
        LeafProperty leaf2 = new LeafProperty(m2, null, m2.getGenericReturnType(), null, null);

        assertEquals(leaf1, leaf2);
        assertEquals(leaf1.hashCode(), leaf2.hashCode());

        // Different method
        Method m3 = SimpleConfig.class.getMethod("intValue");
        LeafProperty leaf3 = new LeafProperty(m3, null, m3.getGenericReturnType(), null, null);
        assertNotEquals(leaf1, leaf3);
    }
}
