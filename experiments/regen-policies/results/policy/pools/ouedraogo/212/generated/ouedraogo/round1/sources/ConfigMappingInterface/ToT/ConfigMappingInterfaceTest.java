package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

public class ConfigMappingInterfaceTest {

    /* -------------------------------------------------------
     *  Minimal annotation stubs required for compilation
     * ------------------------------------------------------- */
    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.TYPE})
    public @interface ConfigMapping {
        String prefix() default "";
        NamingStrategy namingStrategy() default NamingStrategy.KEBAB_CASE;
        boolean beanStyleGetters() default false;

        enum NamingStrategy implements java.util.function.Function<String, String> {
            VERBATIM, KEBAB_CASE, SNAKE_CASE;
            @Override
            public String apply(String name) {
                return name; // simple identity implementation for tests
            }
        }
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithDefault {
        String value();
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD})
    public @interface WithDefaults {}

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithConverter {
        Class<? extends Converter<?>> value();
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithName {
        String value();
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithParentName {}

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithUnnamedKey {
        String value();
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithKeys {
        Class<? extends Supplier<Iterable<String>>> value();
    }

    /* -------------------------------------------------------
     *  Dummy Converter implementation
     * ------------------------------------------------------- */
    public static class DummyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /* -------------------------------------------------------
     *  Test configuration interfaces
     * ------------------------------------------------------- */
    @ConfigMapping
    public interface BaseConfig {
        int baseNumber();

        @WithName("base-text")
        String baseText();
    }

    @ConfigMapping(namingStrategy = ConfigMapping.NamingStrategy.VERBATIM, beanStyleGetters = true)
    public interface SubConfig extends BaseConfig {
        // primitive with default
        @WithDefault("true")
        boolean flag();

        // leaf with explicit converter
        @WithConverter(DummyStringConverter.class)
        String converted();

        // map with unnamed key and keys provider
        @WithUnnamedKey("id")
        @WithKeys(DummyKeysProvider.class)
        Map<String, Integer> idMap();

        // collection of leafs
        List<String> names();

        // optional leaf
        Optional<String> optionalLeaf();

        // group property (nested interface)
        NestedGroup group();

        // toString method – should be recognised as ToStringMethod
        String toString();
    }

    // keys provider used for map tests
    public static class DummyKeysProvider implements Supplier<Iterable<String>> {
        @Override
        public Iterable<String> get() {
            return Collections.emptyList();
        }
    }

    @ConfigMapping
    public interface NestedGroup {
        String inner();

        // map whose value is a group
        Map<String, SubGroup> subMap();

        // collection of groups
        Set<SubGroup> subSet();
    }

    @ConfigMapping
    public interface SubGroup {
        @WithParentName
        String parentName(); // should produce empty property name (parent)

        String leaf();
    }

    /* -------------------------------------------------------
     *  Tests
     * ------------------------------------------------------- */

    @Test
    public void testImplementationClassNameAndInternalName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        assertNotNull(cmi);
        String implName = ConfigMappingInterface.getImplementationClassName(SubConfig.class);
        assertThat(implName, endsWith("$$CMImpl"));
        assertEquals(implName, cmi.getClassName());

        // internal name replaces '.' with '/'
        String internal = cmi.getClassInternalName();
        assertEquals(implName.replace('.', '/'), internal);
    }

    @Test
    public void testSuperTypesDetection() {
        ConfigMappingInterface subCmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        ConfigMappingInterface[] supers = subCmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());
    }

    @Test
    public void testPropertiesDetectionAndTypes() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Property[] props = cmi.getProperties();
        // Count expected properties (excluding toString which is a ToStringMethod)
        // baseNumber, baseText, flag, converted, idMap, names, optionalLeaf, group
        assertEquals(8, props.length);

        Map<String, Property> byMember = new HashMap<>();
        for (Property p : props) {
            byMember.put(p.getMemberName(), p);
        }

        // primitive property
        Property baseNumber = byMember.get("baseNumber");
        assertTrue(baseNumber instanceof ConfigMappingInterface.PrimitiveProperty);
        ConfigMappingInterface.PrimitiveProperty prim = (ConfigMappingInterface.PrimitiveProperty) baseNumber;
        assertEquals(int.class, prim.getPrimitiveType());
        assertEquals(Integer.class, prim.getBoxType());

        // leaf with explicit @WithName
        Property baseText = byMember.get("baseText");
        assertTrue(baseText instanceof ConfigMappingInterface.LeafProperty);
        assertEquals("base-text", baseText.getPropertyName()); // default naming KEBAB_CASE

        // primitive with default value
        Property flag = byMember.get("flag");
        assertTrue(flag instanceof ConfigMappingInterface.PrimitiveProperty);
        ConfigMappingInterface.PrimitiveProperty flagPrim = (ConfigMappingInterface.PrimitiveProperty) flag;
        assertTrue(flagPrim.hasDefaultValue());
        assertEquals("true", flagPrim.getDefaultValue());

        // leaf with converter
        Property converted = byMember.get("converted");
        assertTrue(converted instanceof ConfigMappingInterface.LeafProperty);
        ConfigMappingInterface.LeafProperty leaf = (ConfigMappingInterface.LeafProperty) converted;
        assertEquals(DummyStringConverter.class, leaf.getConvertWith());

        // map property
        Property idMap = byMember.get("idMap");
        assertTrue(idMap instanceof ConfigMappingInterface.MapProperty);
        ConfigMappingInterface.MapProperty mapProp = (ConfigMappingInterface.MapProperty) idMap;
        assertEquals(String.class, mapProp.getKeyRawType());
        assertTrue(mapProp.hasKeyUnnamed());
        assertEquals("id", mapProp.getKeyUnnamed());
        assertTrue(mapProp.hasKeyProvider());
        assertEquals(DummyKeysProvider.class, mapProp.getKeysProvider());

        // collection property
        Property names = byMember.get("names");
        assertTrue(names instanceof ConfigMappingInterface.CollectionProperty);
        ConfigMappingInterface.CollectionProperty coll = (ConfigMappingInterface.CollectionProperty) names;
        assertEquals(List.class, coll.getCollectionRawType());

        // optional leaf
        Property optionalLeaf = byMember.get("optionalLeaf");
        assertTrue(optionalLeaf instanceof ConfigMappingInterface.OptionalProperty);
        ConfigMappingInterface.OptionalProperty optProp = (ConfigMappingInterface.OptionalProperty) optionalLeaf;
        assertTrue(optProp.isLeaf());
        assertTrue(optProp.asLeaf().isLeaf());

        // group property
        Property group = byMember.get("group");
        assertTrue(group instanceof ConfigMappingInterface.GroupProperty);
        ConfigMappingInterface.GroupProperty gp = (ConfigMappingInterface.GroupProperty) group;
        assertEquals(NestedGroup.class, gp.getGroupType().getInterfaceType());
    }

    @Test
    public void testToStringMethodRecognition() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        // The toString method should be stored as ToStringMethod, not in the regular properties array
        ConfigMappingInterface.ToStringMethod tsm = cmi.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate()); // the method exists, so generate == true
        // Ensure it is not present in getProperties()
        for (Property p : cmi.getProperties()) {
            assertFalse(p.isToStringMethod());
        }
    }

    @Test
    public void testNamingStrategyAndBeanStyleGetters() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        assertTrue(cmi.hasConfigMapping());
        assertEquals(ConfigMapping.NamingStrategy.VERBATIM, cmi.getNamingStrategy());
        assertTrue(cmi.isBeanStyleGetters());
    }

    @Test
    public void testNestedGroupDiscovery() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        List<ConfigMappingInterface> nested = cmi.getNested();
        // Expected nested types: NestedGroup, SubGroup (via map and collection)
        Set<Class<?>> nestedTypes = new HashSet<>();
        for (ConfigMappingInterface n : nested) {
            nestedTypes.add(n.getInterfaceType());
        }
        assertThat(nestedTypes, hasItems(NestedGroup.class, SubGroup.class));
    }

    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // Top level key is the class name of SubConfig
        assertTrue(names.containsKey(SubConfig.class.getName()));
        Map<String, Set<String>> subConfigNames = names.get(SubConfig.class.getName());

        // Verify a few expected paths
        // For primitive flag – path is empty string (root) and property name "flag"
        assertTrue(subConfigNames.containsKey(""));
        assertThat(subConfigNames.get(""), hasItem("flag"));

        // For map idMap – there should be a path for the map keys (e.g., "*") and for the map values
        assertTrue(subConfigNames.containsKey("*"));
        assertThat(subConfigNames.get("*"), hasItem("idMap"));

        // For nested group property "group" – there should be a path "group"
        assertTrue(subConfigNames.containsKey("group"));
        assertThat(subConfigNames.get("group"), hasItem("inner"));
    }

    @Test
    public void testParentNamePropertyBehaviour() {
        ConfigMappingInterface subGroupCmi = ConfigMappingInterface.getConfigurationInterface(SubGroup.class);
        Property[] props = subGroupCmi.getProperties();
        // The method annotated with @WithParentName should have an empty property name
        Property parentNameProp = null;
        for (Property p : props) {
            if (p.getMemberName().equals("parentName")) {
                parentNameProp = p;
                break;
            }
        }
        assertNotNull(parentNameProp);
        assertTrue(parentNameProp.isParentPropertyName());
        assertEquals("", parentNameProp.getPropertyName());
    }

    @Test
    public void testPrimitivePropertyUnboxInfo() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        Property flagProp = null;
        for (Property p : cmi.getProperties()) {
            if (p.getMemberName().equals("flag")) {
                flagProp = p;
                break;
            }
        }
        assertNotNull(flagProp);
        assertTrue(flagProp instanceof ConfigMappingInterface.PrimitiveProperty);
        ConfigMappingInterface.PrimitiveProperty prim = (ConfigMappingInterface.PrimitiveProperty) flagProp;
        // Verify unbox method name/descriptor for boolean primitive
        assertEquals("booleanValue", prim.getUnboxMethodName());
        assertEquals("()Z", prim.getUnboxMethodDescriptor());
    }
}
