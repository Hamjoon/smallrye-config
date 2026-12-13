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

    /* ----------------------------------------------------------------------
     * 1. List all public methods (including signatures) of ConfigMappingInterface
     * ---------------------------------------------------------------------- */
    @Test
    public void testPublicMethodSignatures() {
        Set<String> expected = new HashSet<>(Arrays.asList(
                "public static io.smallrye.config.ConfigMappingInterface getConfigurationInterface(java.lang.Class<?>)",
                "public java.lang.Class<?> getInterfaceType()",
                "public java.lang.String getClassName()",
                "public io.smallrye.config.ConfigMappingInterface[] getSuperTypes()",
                "public io.smallrye.config.ConfigMappingInterface$Property[] getProperties()",
                "public java.util.Map<java.lang.String,java.util.Map<java.lang.String,java.util.Set<java.lang.String>>> getNames()",
                "public java.util.Map<java.lang.String,java.util.Map<java.lang.String,java.util.Set<java.lang.String>>> getNames(io.smallrye.config.ConfigMappingInterface)",
                "public java.util.Map<java.lang.Class<?>,java.util.Map<java.lang.String,java.util.Map<java.lang.String,io.smallrye.config.ConfigMappingInterface$Property>>> getProperties(io.smallrye.config.ConfigMappingInterface)",
                "public boolean hasConfigMapping()",
                "public io.smallrye.config.ConfigMapping$NamingStrategy getNamingStrategy()",
                "public boolean isBeanStyleGetters()",
                "public java.lang.String getClassInternalName()",
                "public java.util.List<io.smallrye.config.ConfigMappingInterface> getNested()",
                "public byte[] getClassBytes()"
        ));

        Set<String> actual = new HashSet<>();
        for (Method m : ConfigMappingInterface.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                actual.add(m.toString());
            }
        }
        assertTrue("Public methods differ", actual.containsAll(expected));
    }

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetImplementationClassName() {
        String implName = ConfigMappingInterface.getImplementationClassName(SampleConfig.class);
        assertEquals(SampleConfig.class.getName() + "$$CMImpl", implName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConfigurationInterface_Null() {
        ConfigMappingInterface.getConfigurationInterface(null);
    }

    @Test
    public void testGetConfigurationInterface_Simple() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SampleConfig.class);
        assertNotNull(cmi);
        assertEquals(SampleConfig.class, cmi.getInterfaceType());
        assertEquals(ConfigMappingInterface.getImplementationClassName(SampleConfig.class), cmi.getClassName());
        assertEquals(0, cmi.getSuperTypes().length);
        assertFalse(cmi.hasConfigMapping()); // SampleConfig has no @ConfigMapping
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());
    }

    @Test
    public void testGetProperties_PrimitiveAndLeaf() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SampleConfig.class);
        Property[] props = cmi.getProperties();

        // locate primitive property (int count())
        Optional<Property> countPropOpt = Arrays.stream(props)
                .filter(p -> p.getMemberName().equals("count"))
                .findFirst();
        assertTrue(countPropOpt.isPresent());
        Property countProp = countPropOpt.get();
        assertTrue(countProp.isPrimitive());
        assertTrue(countProp instanceof PrimitiveProperty);
        PrimitiveProperty pp = (PrimitiveProperty) countProp;
        assertEquals(int.class, pp.getPrimitiveType());

        // locate leaf property (String name())
        Optional<Property> namePropOpt = Arrays.stream(props)
                .filter(p -> p.getMemberName().equals("name"))
                .findFirst();
        assertTrue(namePropOpt.isPresent());
        Property nameProp = namePropOpt.get();
        assertTrue(nameProp.isLeaf());
        assertTrue(nameProp instanceof LeafProperty);
    }

    @Test
    public void testGetProperties_ToStringMethod() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ToStringConfig.class);
        Property[] props = cmi.getProperties();

        Optional<Property> toStringPropOpt = Arrays.stream(props)
                .filter(Property::isToStringMethod)
                .findFirst();
        assertTrue(toStringPropOpt.isPresent());
        Property toStringProp = toStringPropOpt.get();
        assertTrue(toStringProp instanceof ToStringMethod);
        ToStringMethod tsm = (ToStringMethod) toStringProp;
        assertTrue(tsm.generate()); // generated because we declared it
    }

    @Test
    public void testGetProperties_MapAndCollection() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ComplexConfig.class);
        Property[] props = cmi.getProperties();

        // map property
        Optional<Property> mapPropOpt = Arrays.stream(props)
                .filter(p -> p.getMemberName().equals("myMap"))
                .findFirst();
        assertTrue(mapPropOpt.isPresent());
        Property mapProp = mapPropOpt.get();
        assertTrue(mapProp.isMap());
        assertTrue(mapProp instanceof MapProperty);
        MapProperty mp = (MapProperty) mapProp;
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(mp.getKeyType()));
        assertTrue(mp.getValueProperty().isLeaf());

        // collection property (List<String> myList)
        Optional<Property> listPropOpt = Arrays.stream(props)
                .filter(p -> p.getMemberName().equals("myList"))
                .findFirst();
        assertTrue(listPropOpt.isPresent());
        Property listProp = listPropOpt.get();
        assertTrue(listProp.isCollection());
        assertTrue(listProp instanceof CollectionProperty);
        CollectionProperty cp = (CollectionProperty) listProp;
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(cp.getCollectionRawType()));
        assertTrue(cp.getElement().isLeaf());
    }

    @Test
    public void testGetNested() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = cmi.getNested();
        // NestedConfig has a group property of type InnerGroup
        assertEquals(1, nested.size());
        assertEquals(InnerGroup.class, nested.get(0).getInterfaceType());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethod_WithParameter() {
        // The interface contains a method with a parameter – should trigger IllegalArgumentException
        ConfigMappingInterface.getConfigurationInterface(BadConfigWithParam.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethod_VoidReturn() {
        // The interface contains a void‑returning method – should trigger IllegalArgumentException
        ConfigMappingInterface.getConfigurationInterface(BadConfigVoidReturn.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPropertyName_ConflictingAnnotations() {
        // Method annotated with both @WithParentName and @WithName should cause an exception
        ConfigMappingInterface.getConfigurationInterface(ConflictConfig.class);
    }

    /* ----------------------------------------------------------------------
     * 4. Helper interfaces used in the tests
     * ---------------------------------------------------------------------- */
    public interface SampleConfig {
        String name();
        int count();
        Optional<String> optionalValue();
        Map<String, Integer> myMap();
        List<String> myList();
    }

    public interface ToStringConfig {
        String name();
        // redeclare toString as an abstract method – should be recognised as a ToStringMethod property
        String toString();
    }

    public interface ComplexConfig {
        Map<String, Integer> myMap();
        List<String> myList();
    }

    public interface NestedConfig {
        InnerGroup inner();
    }

    public interface InnerGroup {
        String innerName();
    }

    public interface BadConfigWithParam {
        String invalidMethod(String param);
    }

    public interface BadConfigVoidReturn {
        void voidMethod();
    }

    public interface ConflictConfig {
        @WithParentName
        @WithName("conflict")
        String conflictMethod();
    }
}
