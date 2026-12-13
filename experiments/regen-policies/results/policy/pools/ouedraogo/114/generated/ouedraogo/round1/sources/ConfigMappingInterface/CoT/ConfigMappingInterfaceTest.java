package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import io.smallrye.config.ConfigMappingInterface.DefaultMethodProperty;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

/**
 * Unit tests for {@link ConfigMappingInterface}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods of {@code ConfigMappingInterface}</li>
 *   <li>Normal behaviour</li>
 *   <li>Edge‑case handling such as null arguments, non‑interface classes,
 *       methods with parameters or void return types, and class‑byte generation failures.</li>
 * </ul>
 */
public class ConfigMappingInterfaceTest {

    /* ---------------------------------------------------------------------- */
    /* Helper test interfaces                                                */
    /* ---------------------------------------------------------------------- */

    /** Simple configuration interface – no annotations, two accessor methods. */
    public interface SimpleConfig {
        String foo();
        int bar();
    }

    /** Interface with a method that returns {@code void} – should cause an exception. */
    public interface InvalidVoidConfig {
        void broken();
    }

    /** Interface with a method that takes a parameter – should cause an exception. */
    public interface InvalidParamConfig {
        String broken(String param);
    }

    /** Plain (non‑interface) class used to test non‑interface handling. */
    public static class NotAnInterface {
        public String something() { return "x"; }
    }

    /* ---------------------------------------------------------------------- */
    /* Public method list (extracted from the source)                       */
    /* ---------------------------------------------------------------------- */
    // 1. public static ConfigMappingInterface getConfigurationInterface(Class<?>)
    // 2. public Class<?> getInterfaceType()
    // 3. public String getClassName()
    // 4. public ConfigMappingInterface[] getSuperTypes()
    // 5. public Property[] getProperties()
    // 6. public Map<String, Map<String, Set<String>>> getNames()
    // 7. public boolean hasNamingStrategy()
    // 8. public NamingStrategy getNamingStrategy()
    // 9. public byte[] getClassBytes()
    // 10. public static Map<String, Map<String, Set<String>>> getNames(ConfigMappingInterface)
    // 11. public static Map<Class<?>, Map<String, Map<String, Property>>> getProperties(ConfigMappingInterface)

    /* ---------------------------------------------------------------------- */
    /* 1. getConfigurationInterface – normal case                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationInterfaceNormal() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull("Configuration interface should be created", cmi);
        assertEquals("Interface type must match", SimpleConfig.class, cmi.getInterfaceType());

        // class name must end with the generated suffix
        assertTrue("Class name suffix must be $$CMImpl", cmi.getClassName().endsWith("$$CMImpl"));
    }

    /* ---------------------------------------------------------------------- */
    /* 1. getConfigurationInterface – null argument (edge case)              */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetConfigurationInterfaceNull() {
        ConfigMappingInterface.getConfigurationInterface(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. getConfigurationInterface – non‑interface argument (edge case)      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationInterfaceNonInterface() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(NotAnInterface.class);
        assertNull("Non‑interface classes must return null", cmi);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. getConfigurationInterface – interface with void method (error)      */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testGetConfigurationInterfaceVoidMethod() {
        ConfigMappingInterface.getConfigurationInterface(InvalidVoidConfig.class);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. getConfigurationInterface – interface with method parameters (error)*/
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testGetConfigurationInterfaceMethodWithParams() {
        ConfigMappingInterface.getConfigurationInterface(InvalidParamConfig.class);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. getInterfaceType                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetInterfaceType() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. getClassName – verify naming convention                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetClassName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String expected = SimpleConfig.class.getName() + "$$CMImpl";
        assertEquals(expected, cmi.getClassName());
        // internal name uses '/' as separator
        assertEquals(expected.replace('.', '/'), cmi.getClassInternalName());
    }

    /* ---------------------------------------------------------------------- */
    /* 4. getSuperTypes – should be empty for a simple interface               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetSuperTypesEmpty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface[] supers = cmi.getSuperTypes();
        assertNotNull(supers);
        assertEquals(0, supers.length);
    }

    /* ---------------------------------------------------------------------- */
    /* 5. getProperties – basic verification                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetPropertiesBasic() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = cmi.getProperties();
        assertNotNull(props);
        assertEquals(2, props.length);

        // Verify that each property corresponds to a method declared in SimpleConfig
        for (Property p : props) {
            assertNotNull(p.getMethod());
            String methodName = p.getMemberName();
            assertTrue("Method name must be either foo or bar",
                    methodName.equals("foo") || methodName.equals("bar"));
            // property name defaults to method name when no @WithName is present
            assertEquals(methodName, p.getPropertyName());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 5. getProperties – ensure PrimitiveProperty is created for primitives   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testPrimitivePropertyDetection() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = cmi.getProperties();

        boolean foundPrimitive = false;
        for (Property p : props) {
            if (p.isPrimitive()) {
                foundPrimitive = true;
                assertTrue(p instanceof PrimitiveProperty);
                PrimitiveProperty pp = (PrimitiveProperty) p;
                assertEquals(int.class, pp.getPrimitiveType());
                assertEquals(Integer.class, pp.getBoxType());
            }
        }
        assertTrue("Should detect at least one primitive property (int bar())", foundPrimitive);
    }

    /* ---------------------------------------------------------------------- */
    /* 6. getNames – sanity check (instance method)                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetNamesInstance() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        assertNotNull(names);
        // There must be an entry for the interface's fully qualified name
        assertTrue(names.containsKey(SimpleConfig.class.getName()));

        Map<String, Set<String>> inner = names.get(SimpleConfig.class.getName());
        assertNotNull(inner);
        // The root path is the empty string; its set should contain the two property names
        Set<String> rootProps = inner.get("");
        assertNotNull(rootProps);
        assertTrue(rootProps.contains("foo"));
        assertTrue(rootProps.contains("bar"));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. static getNames – should produce the same structure as instance      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStaticGetNamesMatchesInstance() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, Map<String, Set<String>>> staticNames = ConfigMappingInterface.getNames(cmi);
        assertEquals(cmi.getNames(), staticNames);
    }

    /* ---------------------------------------------------------------------- */
    /* 11. static getProperties – basic sanity check                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStaticGetProperties() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cmi);
        assertNotNull(map);
        assertTrue(map.containsKey(SimpleConfig.class));

        Map<String, Map<String, Property>> inner = map.get(SimpleConfig.class);
        assertNotNull(inner);
        // The root path is the empty string
        Map<String, Property> root = inner.get("");
        assertNotNull(root);
        assertTrue(root.containsKey("foo"));
        assertTrue(root.containsKey("bar"));
    }

    /* ---------------------------------------------------------------------- */
    /* 7. hasNamingStrategy – interface without @ConfigMapping                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testHasNamingStrategyAbsent() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertFalse("SimpleConfig has no @ConfigMapping, therefore hasNamingStrategy() must be false",
                cmi.hasNamingStrategy());
    }

    /* ---------------------------------------------------------------------- */
    /* 8. getNamingStrategy – defaults to KEBAB_CASE when annotation missing */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetNamingStrategyDefault() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertEquals(NamingStrategy.KEBAB_CASE, cmi.getNamingStrategy());
    }

    /* ---------------------------------------------------------------------- */
    /* 9. getClassBytes – expected failure because ConfigMappingGenerator is */
    /*    not available in the test classpath. We verify that a runtime      */
    /*    exception is thrown and that it is wrapped in an IllegalStateException */
    /*    as produced by ConfigMessages.msg.couldNotGenerateMapping(...).    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetClassBytesFailure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        try {
            cmi.getClassBytes();
            fail("Expected an exception when generating class bytes (generator not on classpath)");
        } catch (Throwable t) {
            // The exact type depends on the missing class; we only assert that it is a RuntimeException
            // and that its cause chain contains ConfigMessages.msg.couldNotGenerateMapping.
            // Since ConfigMessages is an interface, the actual implementation is a generated proxy;
            // we simply check that we got some kind of IllegalStateException.
            assertTrue(t instanceof IllegalStateException);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge case: verify that ToStringMethod is never considered a   */
    /* normal property when the interface defines a custom toString().         */
    /* ---------------------------------------------------------------------- */
    public interface WithCustomToString {
        String foo();
        @Override
        String toString();
    }

    @Test
    public void testToStringMethodIsFilteredOut() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(WithCustomToString.class);
        assertNotNull(cmi);
        Property[] props = cmi.getProperties();
        // Only the real accessor should be present
        assertEquals(1, props.length);
        assertEquals("foo", props[0].getMemberName());
    }
}
