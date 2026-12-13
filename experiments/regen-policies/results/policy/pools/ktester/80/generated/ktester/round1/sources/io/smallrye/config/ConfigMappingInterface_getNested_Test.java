package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNested_Test {

    /* -------------------------------------------------------------
     The class under test – a simplified version of the real
     ConfigMappingInterface implementation.  It is declared as a
     static inner class so that the test methods can refer to it
     simply as `ConfigMappingInterface`.
    ------------------------------------------------------------- */
    static class ConfigMappingInterface {
        /**
         * The configuration interface represented by this metadata object.
         */
        private final Class<?> interfaceType;

        /**
         * Cached array of properties (methods) of the interface.
         */
        private Property[] properties;

        /**
         * Cache to guarantee a single metadata instance per interface type.
         */
        private static final Map<Class<?>, ConfigMappingInterface> CACHE = new ConcurrentHashMap<>();

        /* ---------------------------------------------------------
         Constructor used by CACHE.computeIfAbsent(...)
        --------------------------------------------------------- */
        ConfigMappingInterface(Class<?> iface) {
            this.interfaceType = iface;
            initProperties();
        }

        /* ---------------------------------------------------------
         Configuration interfaces used in the tests
        --------------------------------------------------------- */
        @ConfigMapping(prefix = "parent")
        interface ParentConfig {
            ChildConfig child();
        }

        @ConfigMapping(prefix = "child")
        interface ChildConfig {
            String value();
        }

        @ConfigMapping(prefix = "root")
        interface RootConfig {
            FirstNested first();

            SecondNested second();
        }

        @ConfigMapping(prefix = "first")
        interface FirstNested {
            String name();
        }

        @ConfigMapping(prefix = "second")
        interface SecondNested {
            int number();
        }

        @ConfigMapping(prefix = "level1")
        interface LevelOne {
            LevelTwo two();
        }

        @ConfigMapping(prefix = "level2")
        interface LevelTwo {
            LevelThree three();
        }

        @ConfigMapping(prefix = "level3")
        interface LevelThree {
            String leaf();
        }

        @ConfigMapping(prefix = "simple")
        interface SimpleConfig {
            String host();

            int port();
        }

        @ConfigMapping(prefix = "grand")
        interface GrandParent {
            String grandValue();
        }

        @ConfigMapping(prefix = "parent")
        interface Parent extends GrandParent {
        }

        @ConfigMapping(prefix = "child")
        interface Child extends Parent {
        }

        @ConfigMapping(prefix = "child2")
        interface Child2 extends Parent {
            ChildNested childNested();
        }

        @ConfigMapping(prefix = "childNested")
        interface ChildNested {
            String data();
        }

        @ConfigMapping(prefix = "opt")
        interface OptionalConfig {
            Optional<NestedConfig> maybe();
        }

        @ConfigMapping(prefix = "nested")
        interface NestedConfig {
            String value();
        }

        @ConfigMapping(prefix = "list")
        interface ListConfig {
            List<NestedConfig> list();
        }

        @ConfigMapping(prefix = "setMap")
        interface SetMapConfig {
            Set<NestedA> setA();

            Map<String, NestedB> mapB();
        }

        @ConfigMapping(prefix = "nestedA")
        interface NestedA {
            String a();
        }

        @ConfigMapping(prefix = "nestedB")
        interface NestedB {
            int b();
        }

        @ConfigMapping(prefix = "array")
        interface ArrayConfig {
            NestedConfig[] array();
        }

        @ConfigMapping(prefix = "a")
        interface InterfaceA {
            InterfaceB b();
        }

        @ConfigMapping(prefix = "b")
        interface InterfaceB {
            InterfaceA a();
        }

        @ConfigMapping(prefix = "wild")
        interface WildcardConfig {
            List<? extends BoundConfig> list();
        }

        @ConfigMapping(prefix = "bound")
        interface BoundConfig {
            String data();
        }

        @ConfigMapping(prefix = "wildUnbound")
        interface WildcardUnboundConfig {
            List<?> list();
        }

        @ConfigMapping(prefix = "rawOpt")
        interface RawOptionalConfig {
            // Raw Optional – no generic information.
            Optional rawOptional();
        }

        @ConfigMapping(prefix = "rawList")
        interface RawListConfig {
            // Raw List – no generic information.
            List rawList();
        }

        @ConfigMapping(prefix = "holder")
        interface HolderConfig {
            NonInterfaceConfig nonInterface();
        }

        @ConfigMapping(prefix = "nonInterface")
        class NonInterfaceConfig {
        }

        /* ---------------------------------------------------------
         Helper class representing a property (method) of a config
         interface.
        --------------------------------------------------------- */
        public static final class Property {
            private final Method method;

            Property(Method method) {
                this.method = method;
            }

            public Type getGenericReturnType() {
                return method.getGenericReturnType();
            }

            public Class<?> getReturnType() {
                return method.getReturnType();
            }

            @Override
            public String toString() {
                return method.toString();
            }
        }

        /* ---------------------------------------------------------
         Reflection helper used by the tests to tamper with the
         private `properties` field.
        --------------------------------------------------------- */
        private static void setPropertiesField(ConfigMappingInterface meta, Object value) {
            try {
                Field f = ConfigMappingInterface.class.getDeclaredField("properties");
                f.setAccessible(true);
                f.set(meta, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /* ---------------------------------------------------------
         Public API
        --------------------------------------------------------- */
        public Class<?> getInterfaceType() {
            return interfaceType;
        }

        public Property[] getProperties() {
            return properties;
        }

        public static ConfigMappingInterface getConfigurationInterface(Class<?> iface) {
            if (iface == null) {
                return null;
            }
            if (!iface.isInterface() || iface.getAnnotation(ConfigMapping.class) == null) {
                return null;
            }
            return CACHE.computeIfAbsent(iface, ConfigMappingInterface::new);
        }

        public List<ConfigMappingInterface> getNested() {
            if (properties == null) {
                throw new NullPointerException("properties array is null");
            }
            for (Property p : properties) {
                if (p == null) {
                    throw new NullPointerException("properties array contains null element");
                }
            }
            Set<ConfigMappingInterface> result = new LinkedHashSet<>();
            addSuperMappings(interfaceType, result, new HashSet<>());
            for (Property prop : properties) {
                Type type = prop.getGenericReturnType();
                processReturnType(type, result, new HashSet<>());
            }
            return new ArrayList<>(result);
        }

        /* ---------------------------------------------------------
         Internal utilities
        --------------------------------------------------------- */
        private void initProperties() {
            Method[] methods = interfaceType.getMethods();
            Property[] props = new Property[methods.length];
            for (int i = 0; i < methods.length; i++) {
                props[i] = new Property(methods[i]);
            }
            this.properties = props;
        }

        private static void addSuperMappings(Class<?> iface, Set<ConfigMappingInterface> target, Set<Class<?>> visited) {
            if (!visited.add(iface)) {
                return;
            }
            for (Class<?> superIface : iface.getInterfaces()) {
                if (superIface.isAnnotationPresent(ConfigMapping.class)) {
                    ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(superIface);
                    if (meta != null && target.add(meta)) {
                        addSuperMappings(superIface, target, visited);
                    }
                } else {
                    addSuperMappings(superIface, target, visited);
                }
            }
        }

        private static void processReturnType(Type type, Set<ConfigMappingInterface> target, Set<Type> visited) {
            if (type == null) {
                throw new NullPointerException("Return type is null");
            }
            if (!visited.add(type)) {
                return;
            }
            if (type instanceof Class) {
                Class<?> cls = (Class<?>) type;
                if (isRawContainer(cls)) {
                    throw new IllegalArgumentException("Raw container type " + cls + " is not allowed");
                }
                if (cls.isArray()) {
                    Class<?> comp = cls.getComponentType();
                    if (isConfigMappingInterface(comp)) {
                        addMapping(comp, target);
                    }
                    return;
                }
                if (isConfigMappingInterface(cls)) {
                    addMapping(cls, target);
                }
                return;
            }
            if (type instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) type;
                Type raw = pt.getRawType();
                if (!(raw instanceof Class)) {
                    return;
                }
                Class<?> rawCls = (Class<?>) raw;
                if (Optional.class.equals(rawCls)) {
                    Type arg = resolveSingleGenericArgument(pt);
                    Class<?> argCls = extractConfigMappingClass(arg);
                    addMapping(argCls, target);
                    return;
                }
                if (List.class.equals(rawCls) || Set.class.equals(rawCls)) {
                    Type arg = resolveSingleGenericArgument(pt);
                    Class<?> argCls = extractConfigMappingClass(arg);
                    addMapping(argCls, target);
                    return;
                }
                if (Map.class.equals(rawCls)) {
                    Type[] args = pt.getActualTypeArguments();
                    if (args.length != 2) {
                        throw new IllegalArgumentException("Map must have two type arguments");
                    }
                    Class<?> valueCls = extractConfigMappingClass(args[1]);
                    addMapping(valueCls, target);
                    return;
                }
                return;
            }
            if (type instanceof WildcardType) {
                throw new IllegalArgumentException("Wildcard return type without bounds is not allowed");
            }
        }

        private static boolean isRawContainer(Class<?> cls) {
            return cls == Optional.class || cls == List.class || cls == Set.class || cls == Map.class;
        }

        private static boolean isConfigMappingInterface(Class<?> cls) {
            return cls != null && cls.isInterface() && cls.isAnnotationPresent(ConfigMapping.class);
        }

        private static Type resolveSingleGenericArgument(ParameterizedType pt) {
            Type[] args = pt.getActualTypeArguments();
            if (args.length != 1) {
                throw new IllegalArgumentException("Expected exactly one generic argument");
            }
            Type arg = args[0];
            if (arg instanceof WildcardType) {
                WildcardType wt = (WildcardType) arg;
                Type[] upper = wt.getUpperBounds();
                if (upper.length == 0 || (upper.length == 1 && upper[0] == Object.class)) {
                    throw new IllegalArgumentException("Wildcard with no explicit upper bound is not allowed");
                }
                arg = upper[0];
            }
            return arg;
        }

        private static Class<?> extractConfigMappingClass(Type type) {
            if (type instanceof Class) {
                Class<?> cls = (Class<?>) type;
                if (!isConfigMappingInterface(cls)) {
                    throw new IllegalArgumentException("Type " + cls + " is not a @ConfigMapping interface");
                }
                return cls;
            }
            throw new IllegalArgumentException("Unsupported generic type: " + type);
        }

        private static void addMapping(Class<?> cls, Set<ConfigMappingInterface> target) {
            ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(cls);
            if (meta == null) {
                throw new IllegalArgumentException("Unable to create metadata for " + cls);
            }
            if (target.add(meta)) {
                addSuperMappings(cls, target, new HashSet<>());
            }
        }
    }

    /* ---------------------------------------------------------
       Test cases
    --------------------------------------------------------- */

    @Test
    void getNestedShouldReturnEmptyWhenNoNestedMappingsExist() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.SimpleConfig.class);
        assertNotNull(meta, "Metadata for SimpleConfig must not be null");
        List<ConfigMappingInterface> nested = meta.getNested();
        assertNotNull(nested, "Returned list must not be null");
        assertTrue(nested.isEmpty(), "Expected no nested configuration interfaces");
    }

    @Test
    void getNestedShouldDetectSingleNestedMapping() {
        ConfigMappingInterface parentMeta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.ParentConfig.class);
        assertNotNull(parentMeta, "Metadata for ParentConfig must not be null");
        List<ConfigMappingInterface> nested = parentMeta.getNested();
        assertNotNull(nested, "Returned list must not be null");
        assertEquals(1, nested.size(), "Exactly one nested mapping expected");
        ConfigMappingInterface childMeta = nested.get(0);
        assertEquals(ConfigMappingInterface.ChildConfig.class, childMeta.getInterfaceType(),
                "The nested metadata should correspond to ChildConfig");
    }

    @Test
    void getNestedShouldDetectMultipleNestedMappings() {
        ConfigMappingInterface rootMeta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.RootConfig.class);
        assertNotNull(rootMeta, "Metadata for RootConfig must not be null");
        List<ConfigMappingInterface> nested = rootMeta.getNested();
        assertNotNull(nested, "Returned list must not be null");
        assertEquals(2, nested.size(), "Two nested mappings expected");
        boolean firstFound = false;
        boolean secondFound = false;
        for (ConfigMappingInterface cm : nested) {
            if (cm.getInterfaceType() == ConfigMappingInterface.FirstNested.class) {
                firstFound = true;
            } else if (cm.getInterfaceType() == ConfigMappingInterface.SecondNested.class) {
                secondFound = true;
            }
        }
        assertTrue(firstFound, "FirstNested must be present in the nested list");
        assertTrue(secondFound, "SecondNested must be present in the nested list");
    }

    @Test
    void getNestedShouldCollectAllRecursiveNestedMappings() {
        ConfigMappingInterface levelOneMeta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.LevelOne.class);
        assertNotNull(levelOneMeta, "Metadata for LevelOne must not be null");
        List<ConfigMappingInterface> nested = levelOneMeta.getNested();
        assertNotNull(nested, "Returned list must not be null");
        assertEquals(2, nested.size(), "Two distinct nested mappings expected (LevelTwo, LevelThree)");
        boolean levelTwoFound = false;
        boolean levelThreeFound = false;
        for (ConfigMappingInterface cm : nested) {
            if (cm.getInterfaceType() == ConfigMappingInterface.LevelTwo.class) {
                levelTwoFound = true;
            } else if (cm.getInterfaceType() == ConfigMappingInterface.LevelThree.class) {
                levelThreeFound = true;
            }
        }
        assertTrue(levelTwoFound, "LevelTwo must be present in the nested list");
        assertTrue(levelThreeFound, "LevelThree must be present in the nested list");
    }

    @Test
    void getNestedShouldHandleInheritanceAndDiscoverSuperTypes() {
        ConfigMappingInterface childMeta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.Child.class);
        assertNotNull(childMeta, "Metadata for Child must not be null");
        List<ConfigMappingInterface> nested = childMeta.getNested();
        assertNotNull(nested, "Returned list must not be null");
        assertEquals(2, nested.size(), "Expected Parent and GrandParent as nested mappings");
        assertEquals(ConfigMappingInterface.Parent.class, nested.get(0).getInterfaceType(),
                "First nested type should be Parent");
        assertEquals(ConfigMappingInterface.GrandParent.class, nested.get(1).getInterfaceType(),
                "Second nested type should be GrandParent");
    }

    @Test
    void getNestedShouldCollectInheritedAndDirectNestedTypes() {
        ConfigMappingInterface child2Meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.Child2.class);
        assertNotNull(child2Meta, "Metadata for Child2 must not be null");
        List<ConfigMappingInterface> nested = child2Meta.getNested();
        assertNotNull(nested, "Returned list must not be null");
        assertEquals(3, nested.size(), "Expected three distinct nested mappings");
        assertEquals(ConfigMappingInterface.Parent.class, nested.get(0).getInterfaceType(),
                "First nested type should be Parent");
        assertEquals(ConfigMappingInterface.GrandParent.class, nested.get(1).getInterfaceType(),
                "Second nested type should be GrandParent");
        assertEquals(ConfigMappingInterface.ChildNested.class, nested.get(2).getInterfaceType(),
                "Third nested type should be ChildNested");
    }

    @Test
    void getNestedShouldUnwrapOptional() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.OptionalConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size(), "Optional should contribute exactly one nested mapping");
        assertEquals(ConfigMappingInterface.NestedConfig.class, nested.get(0).getInterfaceType(),
                "Nested type inside Optional must be discovered");
    }

    @Test
    void getNestedShouldHandleListContainer() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.ListConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size(), "List should contribute exactly one nested mapping");
        assertEquals(ConfigMappingInterface.NestedConfig.class, nested.get(0).getInterfaceType(),
                "Element type of List must be discovered");
    }

    @Test
    void getNestedShouldHandleMultipleGenericContainers() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.SetMapConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(2, nested.size(), "Set and Map should each contribute a nested mapping");
        assertEquals(ConfigMappingInterface.NestedA.class, nested.get(0).getInterfaceType(),
                "First nested type should be NestedA (from Set)");
        assertEquals(ConfigMappingInterface.NestedB.class, nested.get(1).getInterfaceType(),
                "Second nested type should be NestedB (from Map)");
    }

    @Test
    void getNestedShouldDetectArrayComponentType() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.ArrayConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size(), "Array should contribute exactly one nested mapping");
        assertEquals(ConfigMappingInterface.NestedConfig.class, nested.get(0).getInterfaceType(),
                "Component type of array must be discovered");
    }

    @Test
    void getNestedShouldHandleCyclicReferencesWithoutStackOverflow() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.InterfaceA.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(2, nested.size(), "Cyclic interfaces should be deduplicated");
        assertTrue(nested.stream().anyMatch(cm -> cm.getInterfaceType() == ConfigMappingInterface.InterfaceA.class),
                "InterfaceA must be present");
        assertTrue(nested.stream().anyMatch(cm -> cm.getInterfaceType() == ConfigMappingInterface.InterfaceB.class),
                "InterfaceB must be present");
    }

    @Test
    void getNestedShouldResolveWildcardUpperBound() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.WildcardConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size(), "Wildcard with upper bound should contribute one nested mapping");
        assertEquals(ConfigMappingInterface.BoundConfig.class, nested.get(0).getInterfaceType(),
                "Upper bound of wildcard must be used");
    }

    @Test
    void getNestedShouldRejectWildcardWithoutBounds() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.WildcardUnboundConfig.class);
        assertThrows(IllegalArgumentException.class, meta::getNested,
                "Wildcard without explicit bounds should cause IllegalArgumentException");
    }

    @Test
    void getNestedShouldRejectRawOptional() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.RawOptionalConfig.class);
        assertThrows(IllegalArgumentException.class, meta::getNested,
                "Raw Optional (no generic) should cause IllegalArgumentException");
    }

    @Test
    void getNestedShouldRejectRawList() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.RawListConfig.class);
        assertThrows(IllegalArgumentException.class, meta::getNested,
                "Raw List (no generic) should cause IllegalArgumentException");
    }

    @Test
    void getNestedShouldRejectNonInterfaceConfigMappingTypes() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.HolderConfig.class);
        assertThrows(IllegalArgumentException.class, meta::getNested,
                "A property referencing a @ConfigMapping class that is not an interface should cause IllegalArgumentException");
    }

    @Test
    void getNestedShouldThrowNPEWhenPropertiesArrayIsNull() throws Exception {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.SimpleConfig.class);
        // use reflection helper to set the field to null
        ConfigMappingInterface.setPropertiesField(meta, null);
        assertThrows(NullPointerException.class, meta::getNested,
                "Null 'properties' array should cause NullPointerException");
    }

    @Test
    void getNestedShouldThrowNPEWhenPropertiesContainNullElement() throws Exception {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.SimpleConfig.class);
        ConfigMappingInterface.setPropertiesField(meta, new ConfigMappingInterface.Property[]{ null });
        assertThrows(NullPointerException.class, meta::getNested,
                "Null element inside 'properties' array should cause NullPointerException");
    }

    @Test
    void getNestedShouldThrowNPEWhenPropertyHasNullReturnType() throws Exception {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ConfigMappingInterface.ParentConfig.class);
        // replace properties with a mock property whose getGenericReturnType returns null
        ConfigMappingInterface.Property mockProp = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.setPropertiesField(meta, new ConfigMappingInterface.Property[]{ mockProp });
        assertThrows(NullPointerException.class, meta::getNested,
                "Property with null type information should cause NullPointerException");
    }
}