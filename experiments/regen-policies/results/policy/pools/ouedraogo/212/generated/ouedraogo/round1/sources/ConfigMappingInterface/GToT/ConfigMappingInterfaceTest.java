package io.smallrye.config;
import io.smallrye.config.ConfigMapping.NamingStrategy;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

public class ConfigMappingInterfaceTest {

    /* ---------- Minimal annotation and helper definitions ---------- */

    // ConfigMapping annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE)
    public @interface ConfigMapping {
        String prefix() default "";
        NamingStrategy namingStrategy() default NamingStrategy.KEBAB_CASE;
        boolean beanStyleGetters() default false;
    }

    // WithDefault annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target(java.lang.annotation.ElementType.METHOD)
    public @interface WithDefault {
        String value();
    }

    // WithName annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.PARAMETER})
    public @interface WithName {
        String value();
    }

    // WithParentName annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target(java.lang.annotation.ElementType.METHOD)
    public @interface WithParentName {}

    // WithConverter annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithConverter {
        Class<? extends Converter<?>> value();
    }

    // WithUnnamedKey annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithUnnamedKey {
        String value();
    }

    // WithKeys annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.TYPE_USE})
    public @interface WithKeys {
        Class<? extends Supplier<Iterable<String>>> value();
    }

    // WithDefaults annotation
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target(java.lang.annotation.ElementType.METHOD)
    public @interface WithDefaults {}

    // Dummy Converter implementation
    public static class StringConverter implements Converter<String> {
        public String convert(String value) { return value; }
    }

    /* ---------- Sample configuration interfaces ---------- */

    @ConfigMapping(prefix = "simple")
    public interface SimpleConfig {
        String name();

        int count();

        @WithDefault("true")
        boolean enabled();

        @WithName("custom")
        String customName();

        // abstract toString method – should be detected as ToStringMethod
        String toString();
    }

    @ConfigMapping(prefix = "base")
    public interface BaseConfig {
        String base();
    }

    @ConfigMapping(prefix = "child")
    public interface ChildConfig extends BaseConfig {
        String child();

        // abstract toString method – overrides parent toString detection
        String toString();
    }

    @ConfigMapping(prefix = "group")
    public interface ParentConfig {
        @WithName("myGroup")
        Group group();

        interface Group {
            String inner();

            // nested group inside group (to test getNested recursion)
            SubGroup sub();

            @ConfigMapping
            interface SubGroup {
                String leaf();
            }
        }
    }

    @ConfigMapping(prefix = "invalid")
    public interface InvalidConfig {
        // illegal: method with a parameter
        String withParam(String param);
    }

    @ConfigMapping(prefix = "invalidVoid")
    public interface InvalidVoidConfig {
        // illegal: void return type
        void voidMethod();
    }

    /* ---------- Tests ---------- */

    @Test
    public void testGetConfigurationInterface_basic() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(cmi);
        assertEquals(SimpleConfig.class, cmi.getInterfaceType());
        assertEquals(ConfigMappingInterface.getImplementationClassName(SimpleConfig.class), cmi.getClassName());
    }

    @Test
    public void testGetConfigurationInterface_cachingAndNulls() {
        // Same class should return the same cached instance
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertSame(first, second);

        // Non‑interface class returns null
        assertNull(ConfigMappingInterface.getConfigurationInterface(String.class));

        // java.* class returns null
        assertNull(ConfigMappingInterface.getConfigurationInterface(java.util.List.class));
    }

    @Test
    public void testSuperTypesHierarchy() {
        ConfigMappingInterface childCmi = ConfigMappingInterface.getConfigurationInterface(ChildConfig.class);
        ConfigMappingInterface[] supers = childCmi.getSuperTypes();
        assertEquals(1, supers.length);
        assertEquals(BaseConfig.class, supers[0].getInterfaceType());
    }

    @Test
    public void testPropertiesAggregationAndToStringDetection() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Property[] props = simple.getProperties();
        // Expect 4 real properties (name, count, enabled, customName) – toString is filtered out
        assertThat(Arrays.asList(props), hasSize(4));

        Set<String> memberNames = new HashSet<>();
        for (Property p : props) {
            memberNames.add(p.getMemberName());
        }
        assertThat(memberNames, containsInAnyOrder("name", "count", "enabled", "customName"));

        // Verify ToStringMethod detection via getToStringMethod()
        ToStringMethod tsm = simple.getToStringMethod();
        assertNotNull(tsm);
        assertTrue(tsm.isToStringMethod());
        assertTrue(tsm.generate()); // because the abstract toString method was present
    }

    @Test
    public void testHasConfigMapping_andNamingStrategy() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertTrue(simple.hasConfigMapping());
        assertEquals(NamingStrategy.KEBAB_CASE, simple.getNamingStrategy());

        // Interface without @ConfigMapping annotation
        class NoAnnotation {}
        // Using reflection to create a ConfigMappingInterface instance is not possible,
        // so we test the negative path via getConfigurationInterface which returns null.
        assertNull(ConfigMappingInterface.getConfigurationInterface(NoAnnotation.class));
    }

    @Test
    public void testBeanStyleGettersFlag() {
        @ConfigMapping(beanStyleGetters = true)
        interface BeanStyle { String getValue(); }

        ConfigMappingInterface bean = ConfigMappingInterface.getConfigurationInterface(BeanStyle.class);
        assertTrue(bean.isBeanStyleGetters());
    }

    @Test
    public void testClassInternalName() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String internal = simple.getClassInternalName();
        assertEquals(simple.getClassName().replace('.', '/'), internal);
    }

    @Test
    public void testGetNestedGroups() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        // Expect two nested groups: ParentConfig.Group and ParentConfig.Group.SubGroup
        Set<Class<?>> nestedTypes = new HashSet<>();
        for (ConfigMappingInterface cmi : nested) {
            nestedTypes.add(cmi.getInterfaceType());
        }
        assertTrue(nestedTypes.contains(ParentConfig.Group.class));
        assertTrue(nestedTypes.contains(ParentConfig.Group.SubGroup.class));
    }

    @Test
    public void testGetNamesStructure() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Map<String, Map<String, Set<String>>> names = simple.getNames();

        // Top‑level key is the fully qualified class name
        assertTrue(names.containsKey(SimpleConfig.class.getName()));
        Map<String, Set<String>> classMap = names.get(SimpleConfig.class.getName());

        // Paths should contain an empty string for the root and the property names
        assertTrue(classMap.containsKey(""));
        Set<String> rootProps = classMap.get("");
        assertThat(rootProps, containsInAnyOrder("name", "count", "enabled", "customName"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethodWithParameter() {
        // Trigger processing of InvalidConfig – should throw during getConfigurationInterface()
        ConfigMappingInterface.getConfigurationInterface(InvalidConfig.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMethodVoidReturn() {
        ConfigMappingInterface.getConfigurationInterface(InvalidVoidConfig.class);
    }

    @Test
    public void testPrimitivePropertyDetails() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        Optional<Property> countPropOpt = Arrays.stream(simple.getProperties())
                .filter(p -> p.getMemberName().equals("count"))
                .findFirst();
        assertTrue(countPropOpt.isPresent());
        Property countProp = countPropOpt.get();
        assertTrue(countProp.isPrimitive());
        PrimitiveProperty pp = countProp.asPrimitive();
        assertEquals(int.class, pp.getPrimitiveType());
        assertEquals(Integer.class, pp.getBoxType());
        assertFalse(pp.hasConvertWith());
    }

    @Test
    public void testOptionalPropertyAndDefaultValue() {
        @ConfigMapping
        interface OptionalConfig {
            @WithDefault("42")
            Optional<Integer> maybe();
        }

        ConfigMappingInterface optCmi = ConfigMappingInterface.getConfigurationInterface(OptionalConfig.class);
        Property maybeProp = optCmi.getProperties()[0];
        assertTrue(maybeProp.isOptional());
        OptionalProperty op = maybeProp.asOptional();
        assertTrue(op.isLeaf());
        LeafProperty leaf = op.asLeaf();
        assertEquals("42", leaf.getDefaultValue());
        assertTrue(leaf.hasDefaultValue());
    }

    @Test
    public void testMapPropertyWithUnnamedKeyAndDefaults() {
        @ConfigMapping
        interface MapConfig {
            @WithUnnamedKey("myKey")
            @WithDefaults
            Map<String, Integer> values();
        }

        ConfigMappingInterface mapCmi = ConfigMappingInterface.getConfigurationInterface(MapConfig.class);
        Property mapProp = mapCmi.getProperties()[0];
        assertTrue(mapProp.isMap());
        MapProperty mp = mapProp.asMap();
        assertEquals("myKey", mp.getKeyUnnamed());
        assertTrue(mp.hasKeyUnnamed());
        assertTrue(mp.hasDefaultValue()); // because @WithDefaults is present
    }

    @Test
    public void testCollectionPropertyOfGroup() {
        @ConfigMapping
        interface Group {
            String inner();
        }

        @ConfigMapping
        interface CollectionConfig {
            List<Group> groups();
        }

        ConfigMappingInterface collCmi = ConfigMappingInterface.getConfigurationInterface(CollectionConfig.class);
        Property groupsProp = collCmi.getProperties()[0];
        assertTrue(groupsProp.isCollection());
        CollectionProperty cp = groupsProp.asCollection();
        assertEquals(Group.class, cp.getCollectionRawType());
        Property element = cp.getElement();
        assertTrue(element.isGroup());
        GroupProperty gp = element.asGroup();
        assertEquals(Group.class, gp.getGroupType().getInterfaceType());
    }

    @Test
    public void testDefaultMethodPropertyDetection() {
        @ConfigMapping
        interface WithDefaultMethod {
            default String greet() { return "hi"; }

            // default implementation of a method that has a separate default method in the generated DefaultImpls class.
            // For the purpose of this test we simulate by providing a default method implementation.
            // The library will treat it as a DefaultMethodProperty.
        }

        // The library only treats methods that have a companion DefaultImpls class.
        // Since we cannot generate that class here, we verify that no DefaultMethodProperty is created.
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(WithDefaultMethod.class);
        for (Property p : cmi.getProperties()) {
            assertFalse(p.isDefaultMethod());
        }
    }
}
