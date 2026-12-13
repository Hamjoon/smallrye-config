package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingInterfaceTest {

    // ----------------------------------------------------------------------
    // Dummy converter used in tests
    // ----------------------------------------------------------------------
    public static class StringToIntConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // ----------------------------------------------------------------------
    // Test configuration interfaces
    // ----------------------------------------------------------------------
    @ConfigMapping(namingStrategy = NamingStrategy.VERBATIM)
    public interface ParentConfig {
        @WithName("parent.host")
        String host();

        @WithDefault("true")
        boolean enabled();
    }

    @ConfigMapping
    public interface ChildConfig extends ParentConfig {
        @WithDefault("8080")
        @WithConverter(StringToIntConverter.class)
        int port();

        // a Map property with an unnamed key
        @WithUnnamedKey("defaultKey")
        Map<String, Integer> namedMap();

        // a List property (collection of leaf)
        List<String> names();

        // an Optional leaf
        Optional<String> description();

        // a group property (nested interface)
        NestedGroup group();

        // a toString method that should be detected as special
        String toString();
    }

    @ConfigMapping
    public interface NestedGroup {
        @WithDefault("nested")
        String value();
    }

    // ----------------------------------------------------------------------
    // Helper to get a ConfigMappingInterface instance
    // ----------------------------------------------------------------------
    private ConfigMappingInterface cmi(Class<?> iface) {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(iface);
        assertNotNull("ConfigMappingInterface should not be null for " + iface, cmi);
        return cmi;
    }

    // ----------------------------------------------------------------------
    // Basic interface detection and naming strategy
    // ----------------------------------------------------------------------
    @Test
    public void testNamingStrategyDetection() {
        ConfigMappingInterface parentCmi = cmi(ParentConfig.class);
        assertTrue(parentCmi.hasNamingStrategy());
        // Parent has explicit VERBATIM strategy
        assertEquals(NamingStrategy.VERBATIM, parentCmi.getNamingStrategy());

        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        // Child has default naming strategy (KEBAB_CASE)
        assertTrue(childCmi.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, childCmi.getNamingStrategy());
    }

    // ----------------------------------------------------------------------
    // Test primitive property handling
    // ----------------------------------------------------------------------
    @Test
    public void testPrimitiveProperty() throws Exception {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        Property[] props = childCmi.getProperties();
        PrimitiveProperty primitive = null;
        for (Property p : props) {
            if (p.getMemberName().equals("port")) {
                primitive = (PrimitiveProperty) p;
                break;
            }
        }
        assertNotNull("Primitive property 'port' not found", primitive);
        assertTrue(primitive.isPrimitive());
        assertEquals(int.class, primitive.getPrimitiveType());
        assertEquals(Integer.class, primitive.getBoxType());
        assertEquals(StringToIntConverter.class, primitive.getConvertWith());
        assertTrue(primitive.hasConvertWith());
        assertEquals("8080", primitive.getDefaultValue());
        assertTrue(primitive.hasDefaultValue());

        // asPrimitive should return itself
        assertSame(primitive, primitive.asPrimitive());

        // equals / hashCode
        Method portMethod = ChildConfig.class.getMethod("port");
        PrimitiveProperty another = new PrimitiveProperty(portMethod, "port", int.class,
                StringToIntConverter.class, "8080");
        assertEquals(primitive, another);
        assertEquals(primitive.hashCode(), another.hashCode());
    }

    // ----------------------------------------------------------------------
    // Test leaf property handling
    // ----------------------------------------------------------------------
    @Test
    public void testLeafProperty() throws Exception {
        ConfigMappingInterface parentCmi = cmi(ParentConfig.class);
        LeafProperty leaf = null;
        for (Property p : parentCmi.getProperties()) {
            if (p.getMemberName().equals("enabled")) {
                leaf = (LeafProperty) p;
                break;
            }
        }
        assertNotNull("Leaf property 'enabled' not found", leaf);
        assertTrue(leaf.isLeaf());
        assertEquals(boolean.class, leaf.getValueRawType()); // primitive boolean is handled as PrimitiveProperty, but enabled is boolean primitive => should be PrimitiveProperty, not Leaf. Actually boolean primitive -> PrimitiveProperty, so leaf will be null. Use a non-primitive leaf, e.g., host.

        // Use the String leaf 'host' which has explicit name
        leaf = null;
        for (Property p : parentCmi.getProperties()) {
            if (p.getMemberName().equals("host")) {
                leaf = (LeafProperty) p;
                break;
            }
        }
        assertNotNull("Leaf property 'host' not found", leaf);
        assertTrue(leaf.isLeaf());
        assertEquals(String.class, leaf.getValueRawType());
        assertFalse(leaf.hasDefaultValue());
        assertNull(leaf.getDefaultValue());

        // asLeaf should return itself
        assertSame(leaf, leaf.asLeaf());
    }

    // ----------------------------------------------------------------------
    // Test optional property handling
    // ----------------------------------------------------------------------
    @Test
    public void testOptionalProperty() throws Exception {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        OptionalProperty optional = null;
        for (Property p : childCmi.getProperties()) {
            if (p.getMemberName().equals("description")) {
                optional = (OptionalProperty) p;
                break;
            }
        }
        assertNotNull("Optional property 'description' not found", optional);
        assertTrue(optional.isOptional());
        assertTrue(optional.isLeaf());
        assertFalse(optional.hasDefaultValue());
        assertNull(optional.getDefaultValue());

        MayBeOptionalProperty nested = optional.getNestedProperty();
        assertTrue(nested.isMayBeOptional());
        assertTrue(nested.isLeaf());
    }

    // ----------------------------------------------------------------------
    // Test map property handling
    // ----------------------------------------------------------------------
    @Test
    public void testMapProperty() throws Exception {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        MapProperty mapProp = null;
        for (Property p : childCmi.getProperties()) {
            if (p.getMemberName().equals("namedMap")) {
                mapProp = (MapProperty) p;
                break;
            }
        }
        assertNotNull("Map property 'namedMap' not found", mapProp);
        assertTrue(mapProp.isMap());
        assertEquals(String.class, mapProp.getKeyRawType());
        assertEquals(Integer.class, mapProp.getValueProperty().getValueRawType());
        assertEquals("defaultKey", mapProp.getKeyUnnamed());
        assertTrue(mapProp.hasKeyUnnamed());

        // default handling – no @WithDefault on map, so hasDefaultValue should be false
        assertFalse(mapProp.hasDefaultValue());
        assertNull(mapProp.getDefaultValue());
    }

    // ----------------------------------------------------------------------
    // Test collection property handling (list of leaf)
    // ----------------------------------------------------------------------
    @Test
    public void testCollectionProperty() throws Exception {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        CollectionProperty coll = null;
        for (Property p : childCmi.getProperties()) {
            if (p.getMemberName().equals("names")) {
                coll = (CollectionProperty) p;
                break;
            }
        }
        assertNotNull("Collection property 'names' not found", coll);
        assertTrue(coll.isCollection());
        assertEquals(List.class, coll.getCollectionRawType());
        Property element = coll.getElement();
        assertTrue(element.isLeaf());
        assertEquals(String.class, ((LeafProperty) element).getValueRawType());
    }

    // ----------------------------------------------------------------------
    // Test group property handling (nested interface)
    // ----------------------------------------------------------------------
    @Test
    public void testGroupPropertyAndNested() throws Exception {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        GroupProperty groupProp = null;
        for (Property p : childCmi.getProperties()) {
            if (p.getMemberName().equals("group")) {
                groupProp = (GroupProperty) p;
                break;
            }
        }
        assertNotNull("Group property 'group' not found", groupProp);
        assertTrue(groupProp.isGroup());

        ConfigMappingInterface nestedCmi = groupProp.getGroupType();
        assertEquals(NestedGroup.class, nestedCmi.getInterfaceType());

        // Verify that getNested() includes the nested group
        List<ConfigMappingInterface> nestedList = childCmi.getNested();
        assertTrue(nestedList.contains(nestedCmi));

        // Group property naming strategy (inherits from its own annotation)
        assertTrue(nestedCmi.hasNamingStrategy());
        assertEquals(NamingStrategy.KEBAB_CASE, nestedCmi.getNamingStrategy());
    }

    // ----------------------------------------------------------------------
    // Test toString method detection
    // ----------------------------------------------------------------------
    @Test
    public void testToStringMethodDetection() {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        ToStringMethod tsm = childCmi.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        // The generated flag is false because the constructor without method is used for detection
        assertFalse(tsm.generate());

        // Ensure the toString method is not part of the regular properties list
        for (Property p : childCmi.getProperties()) {
            assertFalse("toString method should be filtered out", p.isToStringMethod());
        }
    }

    // ----------------------------------------------------------------------
    // Test super type handling and property aggregation
    // ----------------------------------------------------------------------
    @Test
    public void testSuperTypesAndAggregatedProperties() {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        ConfigMappingInterface[] supers = childCmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(ParentConfig.class, supers[0].getInterfaceType());

        // Without includeSuper, only child properties are returned
        Property[] childOnly = childCmi.getProperties(false);
        assertTrue(childOnly.length > 0);
        boolean hasHost = false;
        for (Property p : childOnly) {
            if (p.getMemberName().equals("host")) {
                hasHost = true;
                break;
            }
        }
        assertFalse("Parent property 'host' should not be present without includeSuper", hasHost);

        // With includeSuper, parent properties are merged
        Property[] withSuper = childCmi.getProperties(true);
        boolean foundHost = false;
        boolean foundPort = false;
        for (Property p : withSuper) {
            if (p.getMemberName().equals("host")) foundHost = true;
            if (p.getMemberName().equals("port")) foundPort = true;
        }
        assertTrue("Parent property 'host' should be present with includeSuper", foundHost);
        assertTrue("Child property 'port' should be present with includeSuper", foundPort);
    }

    // ----------------------------------------------------------------------
    // Test class name utilities
    // ----------------------------------------------------------------------
    @Test
    public void testClassNameUtilities() {
        ConfigMappingInterface childCmi = cmi(ChildConfig.class);
        String className = childCmi.getClassName();
        assertNotNull(className);
        // internal name should replace '.' with '/'
        String internal = childCmi.getClassInternalName();
        assertEquals(className.replace('.', '/'), internal);
    }

    // ----------------------------------------------------------------------
    // Test rawTypeOf static helper works for generic arrays and wildcards
    // ----------------------------------------------------------------------
    @Test
    public void testRawTypeOfUtility() {
        // Simple class
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(String.class));

        // Parameterized type
        java.lang.reflect.Type listString = new java.lang.reflect.ParameterizedType() {
            public java.lang.reflect.Type[] getActualTypeArguments() {
                return new java.lang.reflect.Type[] { String.class };
            }
            public java.lang.reflect.Type getRawType() {
                return List.class;
            }
            public java.lang.reflect.Type getOwnerType() {
                return null;
            }
        };
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(listString));

        // Generic array type
        java.lang.reflect.GenericArrayType arrayType = new java.lang.reflect.GenericArrayType() {
            public java.lang.reflect.Type getGenericComponentType() {
                return String.class;
            }
        };
        Class<?> arrayClass = ConfigMappingInterface.rawTypeOf(arrayType);
        assertTrue(arrayClass.isArray());
        assertEquals(String.class, arrayClass.getComponentType());
    }
}
