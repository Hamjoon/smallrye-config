package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConfigMappings}.
 *
 * The tests focus on the public static utility methods and the
 * {@link ConfigMappings.ConfigClass} inner class.  No external libraries are
 * mocked – real objects are created using the constructors and factory
 * methods that are part of the source code supplied.
 */
public class ConfigMappingsTest {

    /* --------------------------------------------------------------------- */
    /*  registerConfigMappings / registerConfigProperties                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void registerConfigMappings_emptySetDoesNothing() {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> empty = Collections.emptySet();

        // Should simply return without throwing any exception
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void registerConfigProperties_emptySetDoesNothing() {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> empty = Collections.emptySet();

        // Should simply return without throwing any exception
        ConfigMappings.registerConfigProperties(config, empty);
    }

    /* --------------------------------------------------------------------- */
    /*  prefix(String, String) and prefix(String, String, StringBuilder)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void prefix_whenPrefixEmpty_returnsPath() {
        assertEquals("my.path", ConfigMappings.prefix("", "my.path"));
    }

    @Test
    public void prefix_whenPathEmpty_returnsPrefix() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void prefix_whenPathStartsWithBracket_appendsDirectly() {
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]"));
    }

    @Test
    public void prefix_whenBothNonEmptyAndPathNotBracket_appendsWithDot() {
        assertEquals("my.prefix.sub", ConfigMappings.prefix("my.prefix", "sub"));
    }

    @Test
    public void prefix_withStringBuilder_behaviourMatchesSimpleVersion() {
        StringBuilder sb = new StringBuilder("my.prefix");
        // case: path starts with '['
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]", sb));
        // reset builder for next case
        sb.setLength("my.prefix".length());

        // case: normal concatenation
        assertEquals("my.prefix.sub", ConfigMappings.prefix("my.prefix", "sub", sb));
        sb.setLength("my.prefix".length());

        // case: empty prefix => path only
        assertEquals("only.path", ConfigMappings.prefix("", "only.path", sb));
        sb.setLength(0); // builder is now empty, but that does not matter

        // case: empty path => prefix only
        assertEquals("just.prefix", ConfigMappings.prefix("just.prefix", "", sb));
    }

    /* --------------------------------------------------------------------- */
    /*  ConfigClass – construction, getters, equals & hashCode               */
    /* --------------------------------------------------------------------- */

    @ConfigMapping(prefix = "demo")
    interface DemoMapping {
        // No methods – the mapping is empty on purpose.
    }

    @ConfigProperties(prefix = "props")
    static class DemoProperties {
        // No fields – the properties class is empty on purpose.
    }

    @Test
    public void configClass_constructionWithInterfaceAndPrefix() {
        ConfigClass cc = new ConfigClass(DemoMapping.class, "demo");
        assertNotNull(cc);
        assertEquals(DemoMapping.class, cc.getType());
        assertEquals("demo", cc.getPrefix());

        // Because the interface does not declare any properties, the map must be empty.
        assertTrue(cc.getProperties().isEmpty());
    }

    @Test
    public void configClass_staticFactory_withInterfaceUsesAnnotationPrefix() {
        ConfigClass cc = ConfigClass.configClass(DemoMapping.class);
        // The @ConfigMapping annotation defines prefix = "demo"
        assertEquals("demo", cc.getPrefix());
        assertEquals(DemoMapping.class, cc.getType());
    }

    @Test
    public void configClass_staticFactory_withClassUsesConfigPropertiesAnnotation() {
        ConfigClass cc = ConfigClass.configClass(DemoProperties.class);
        // The @ConfigProperties annotation defines prefix = "props"
        assertEquals("props", cc.getPrefix());
        assertEquals(DemoProperties.class, cc.getType());
    }

    @Test
    public void configClass_equalsAndHashCode_behaveAsContract() {
        ConfigClass a = new ConfigClass(DemoMapping.class, "demo");
        ConfigClass b = new ConfigClass(DemoMapping.class, "demo");
        ConfigClass c = new ConfigClass(DemoMapping.class, "other");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());

        // Different objects have different hashCodes (not required but highly likely)
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void configClass_gettersReturnSuppliedValues() {
        ConfigClass cc = new ConfigClass(DemoMapping.class, "demo");
        assertEquals(DemoMapping.class, cc.getType());
        assertEquals("demo", cc.getPrefix());

        // The deprecated getKlass() should return the same value as getType()
        assertEquals(cc.getType(), cc.getKlass());
    }

    /* --------------------------------------------------------------------- */
    /*  getProperties – simple sanity check using a mapping without fields   */
    /* --------------------------------------------------------------------- */

    @Test
    public void getProperties_returnsEmptyMapWhenMappingHasNoProperties() {
        ConfigClass cc = new ConfigClass(DemoMapping.class, "demo");
        // The mapping interface does not declare any properties, therefore the
        // resulting map must be empty.
        assertTrue(ConfigMappings.getProperties(cc).isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Negative validation – ensure the factory throws the expected       */
    /*  IllegalStateException when an annotation is placed on the wrong      */
    /*  kind of type.                                                         */
    /* --------------------------------------------------------------------- */

    @ConfigMapping(prefix = "illegal")
    static class IllegalMappingClass {
        // A class (not an interface) annotated with @ConfigMapping – illegal.
    }

    @ConfigProperties(prefix = "illegal")
    interface IllegalPropertiesInterface {
        // An interface annotated with @ConfigProperties – illegal.
    }

    @Test(expected = IllegalStateException.class)
    public void configClass_factoryRejectsClassAnnotatedWithConfigMapping() {
        // The library is expected to throw IllegalStateException with the
        // message produced by ConfigMessages.msg.mappingAnnotationNotSupportedInClass.
        ConfigClass.configClass(IllegalMappingClass.class);
    }

    @Test(expected = IllegalStateException.class)
    public void configClass_factoryRejectsInterfaceAnnotatedWithConfigProperties() {
        ConfigClass.configClass(IllegalPropertiesInterface.class);
    }
}
