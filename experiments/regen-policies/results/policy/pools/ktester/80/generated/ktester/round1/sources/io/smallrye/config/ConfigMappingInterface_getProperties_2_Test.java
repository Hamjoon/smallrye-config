package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.function.Executable;
import org.mockito.MockedStatic;
import io.smallrye.config.ConfigMappingInterface.Property;

@ExtendWith(MockitoExtension.class)
@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_2_Test {

    /**
     * Simple configuration mapping used only for the purpose of this test.
     */
    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String host();

        int port();
    }

    /**
     * Simple concrete {@link ConfigMappingInterface} implementation used in the tests.
     */
//     private static final class SimpleConfigMapping extends ConfigMappingInterface {

        private final Class<?> ifaceClass;

        private final ConfigMapping.NamingStrategy namingStrategy;

        private final Property[] properties;

        private final List<ConfigMappingInterface> nested;

        private final ConfigMappingInterface[] superTypes;

//         SimpleConfigMapping(Class<?> ifaceClass, ConfigMapping.NamingStrategy namingStrategy, Property[] properties, List<ConfigMappingInterface> nested, ConfigMappingInterface[] superTypes) {
            this.ifaceClass = ifaceClass;
            this.namingStrategy = namingStrategy;
            this.properties = properties;
            this.nested = nested == null ? Collections.emptyList() : nested;
            this.superTypes = superTypes == null ? new ConfigMappingInterface[0] : superTypes;
        }

        @Override
        public Class<?> getInterfaceType() {
            return ifaceClass;
        }

        @Override
        public ConfigMapping.NamingStrategy getNamingStrategy() {
            return namingStrategy;
        }

        @Override
        public Property[] getProperties() {
            return properties;
        }

        @Override
        public List<ConfigMappingInterface> getNested() {
            return nested;
        }

        @Override
        public ConfigMappingInterface[] getSuperTypes() {
            return superTypes;
        }
        // The remaining methods of the interface have default implementations in the library,
        // so we do not need to provide concrete bodies here.
    }

    @Nested
    @DisplayName("NamingStrategy handling")
    class NamingStrategyHandling {

        @Test
        @DisplayName("null NamingStrategy with no properties")
        void nullNamingStrategy() {
            ConfigMappingInterface mapping = mockMapping(Dummy.class, null, new ConfigMappingInterface.Property[0], Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.get(Dummy.class).isEmpty(), "When there are no properties the inner map must be empty");
        }

        @Test
        @DisplayName("non‑null NamingStrategy with no properties")
        void nonNullNamingStrategy() {
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.get(Dummy.class).isEmpty(), "When there are no properties the inner map must be empty even with a NamingStrategy");
        }
    }

    @Nested
    @DisplayName("Empty properties")
    class EmptyProperties {

        @Test
        void emptyPropertyArray() {
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            assertEquals(1, result.size());
            assertTrue(result.get(Dummy.class).isEmpty(), "Result should contain an empty inner map when the property array is empty");
        }
    }

    @Nested
    @DisplayName("Single simple property")
    class SingleSimpleProperty {

        @Test
        void simpleRootProperty() {
            ConfigMappingInterface.Property prop = mockProperty(null, "my.prop");
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { prop }, Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            Map<String, Map<String, Property>> groups = result.get(Dummy.class);
            assertEquals(1, groups.size());
            assertTrue(groups.containsKey(""), "Root group key must be the empty string");
            Map<String, Property> rootProps = groups.get("");
            assertEquals(1, rootProps.size());
            assertSame(prop, rootProps.get("my.prop"));
        }
    }

    @Nested
    @DisplayName("Grouped property handling")
    class GroupedProperty {

        @Test
        void propertyInExplicitGroup() {
            ConfigMappingInterface.Property prop = mockProperty("my-group", "inner.prop");
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { prop }, Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            Map<String, Map<String, Property>> groups = result.get(Dummy.class);
            assertEquals(1, groups.size());
            assertTrue(groups.containsKey("my-group"));
            Map<String, Property> groupProps = groups.get("my-group");
            assertEquals(1, groupProps.size());
            assertSame(prop, groupProps.get("inner.prop"));
        }
    }

    @Nested
    @DisplayName("Nested ConfigMappingInterface handling")
    class NestedMapping {

        @Test
        void parentWithChild() {
            ConfigMappingInterface.Property childProp = mockProperty(null, "child.prop");
            ConfigMappingInterface child = mockMapping(Child.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { childProp }, Collections.emptyList(), null);
            ConfigMappingInterface parent = mockMapping(Parent.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], Collections.singletonList(child), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(parent);
            assertEquals(2, result.size());
            // parent entry must be present but empty
            assertTrue(result.get(Parent.class).isEmpty());
            // child entry
            Map<String, Map<String, Property>> childGroups = result.get(Child.class);
            assertEquals(1, childGroups.size());
            Map<String, Property> root = childGroups.get("");
            assertNotNull(root);
            assertEquals(1, root.size());
            assertSame(childProp, root.get("child.prop"));
        }
    }

    @Nested
    @DisplayName("Multiple groups and properties")
    class MultipleGroups {

        @Test
        void severalPropertiesAcrossGroups() {
            ConfigMappingInterface.Property p1 = mockProperty(null, "root.one");
            ConfigMappingInterface.Property p2 = mockProperty("groupA", "a.one");
            ConfigMappingInterface.Property p3 = mockProperty("groupB", "b.one");
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { p1, p2, p3 }, Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            Map<String, Map<String, Property>> groups = result.get(Dummy.class);
            assertEquals(3, groups.size());
            assertEquals(p1, groups.get("").get("root.one"));
            assertEquals(p2, groups.get("groupA").get("a.one"));
            assertEquals(p3, groups.get("groupB").get("b.one"));
        }
    }

    @Nested
    @DisplayName("Duplicate property keys in same group")
    class DuplicateKeys {

        @Test
        void laterPropertyOverridesEarlier() {
            ConfigMappingInterface.Property first = mockProperty(null, "duplicate.prop");
            ConfigMappingInterface.Property second = mockProperty(null, "duplicate.prop");
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { first, second }, Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            Map<String, Property> root = result.get(Dummy.class).get("");
            assertEquals(1, root.size());
            assertSame(second, root.get("duplicate.prop"), "The second property should overwrite the first one");
        }
    }

    @Nested
    @DisplayName("Empty string group name treated as default")
    class EmptyStringGroup {

        @Test
        void emptyStringGroupIsRoot() {
            ConfigMappingInterface.Property prop = mockProperty("", "empty.group.prop");
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { prop }, Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            Map<String, Map<String, Property>> groups = result.get(Dummy.class);
            assertEquals(1, groups.size());
            assertTrue(groups.containsKey(""), "Empty string group should be treated as the root group");
            assertSame(prop, groups.get("").get("empty.group.prop"));
        }
    }

    @Nested
    @DisplayName("Deeply nested ConfigMappingInterfaces")
    class DeeplyNested {

        @Test
        void threeLevelNesting() {
            ConfigMappingInterface.Property grandProp = mockProperty(null, "grand.prop");
            ConfigMappingInterface grandChild = mockMapping(GrandChild.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { grandProp }, Collections.emptyList(), null);
            ConfigMappingInterface child = mockMapping(Child.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], Collections.singletonList(grandChild), null);
            ConfigMappingInterface top = mockMapping(Parent.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], Collections.singletonList(child), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(top);
            assertEquals(3, result.size());
            assertTrue(result.get(Parent.class).isEmpty());
            assertTrue(result.get(Child.class).isEmpty());
            Map<String, Property> grandRoot = result.get(GrandChild.class).get("");
            assertNotNull(grandRoot);
            assertEquals(1, grandRoot.size());
            assertSame(grandProp, grandRoot.get("grand.prop"));
        }
    }

    @Nested
    @DisplayName("Inherited properties from super interface")
    class SuperTypes {

        @Test
        void parentAndChildBothPresent() {
            ConfigMappingInterface.Property parentProp = mockProperty(null, "parent.prop");
            ConfigMappingInterface.Property childProp = mockProperty(null, "child.prop");
            ConfigMappingInterface parent = mockMapping(Parent.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { parentProp }, Collections.emptyList(), null);
            ConfigMappingInterface child = mockMapping(Child.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { childProp }, Collections.emptyList(), new ConfigMappingInterface[] { parent });
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(child);
            assertEquals(2, result.size());
            Map<String, Property> parentRoot = result.get(Parent.class).get("");
            assertNotNull(parentRoot);
            assertSame(parentProp, parentRoot.get("parent.prop"));
            Map<String, Property> childRoot = result.get(Child.class).get("");
            assertNotNull(childRoot);
            assertSame(childProp, childRoot.get("child.prop"));
        }
    }

    @Nested
    @DisplayName("Robustness / error handling")
    class ErrorHandling {

        @Test
        @DisplayName("null Property element is ignored")
        void nullPropertyElement() {
            ConfigMappingInterface.Property[] props = new ConfigMappingInterface.Property[] { null };
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, props, Collections.emptyList(), null);
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
            assertTrue(result.get(Dummy.class).isEmpty(), "Null property entries should be skipped and not cause NPE");
        }

        @Test
        @DisplayName("null configMapping argument")
        void nullArgument() {
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(null));
        }

        @Test
        @DisplayName("null properties array")
        void nullPropertiesArray() {
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, null, Collections.emptyList(), null);
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(mapping));
        }

        @Test
        @DisplayName("property with null key")
        void propertyWithNullKey() {
            ConfigMappingInterface.Property prop = mockProperty(null, null);
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[] { prop }, Collections.emptyList(), null);
            assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(mapping));
        }

        @Test
        @DisplayName("null element in nested list")
        void nullNestedElement() {
            List<ConfigMappingInterface> nested = new ArrayList<>();
            nested.add(null);
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], nested, null);
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(mapping));
        }

        @Test
        @DisplayName("null element in super types array")
        void nullSuperTypeElement() {
            ConfigMappingInterface[] superTypes = new ConfigMappingInterface[] { null };
            ConfigMappingInterface mapping = mockMapping(Dummy.class, ConfigMapping.NamingStrategy.KEBAB_CASE, new ConfigMappingInterface.Property[0], Collections.emptyList(), superTypes);
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(mapping));
        }

        @Test
        @DisplayName("invalid naming strategy that throws")
        void brokenNamingStrategy() {
            // Create a mock NamingStrategy that throws on any method call
            ConfigMapping.NamingStrategy broken = mock(ConfigMapping.NamingStrategy.class);
            // any call – we make toString() throw; the implementation may call toString()
            doThrow(new UnsupportedOperationException("broken")).when(broken).toString();
            ConfigMappingInterface mapping = mockMapping(Dummy.class, broken, new ConfigMappingInterface.Property[0], Collections.emptyList(), null);
            assertThrows(UnsupportedOperationException.class, () -> ConfigMappingInterface.getProperties(mapping));
        }
    }

    interface Dummy {
    }

    interface Parent {
    }

    interface Child {
    }

    interface GrandChild {
    }

    /**
     * Creates a mock {@link ConfigMappingInterface.Property} with the given
     * group name (may be {@code null} or empty) and property key.
     */
    private static ConfigMappingInterface.Property mockProperty(String group, String key) {
        return proxyProperty(group, key);
    }

    /**
     * Creates a mock {@link ConfigMappingInterface} with the supplied behaviour.
     *
     * @param ifaceClass        the class that the metadata represents
     * @param namingStrategy    naming strategy (may be {@code null})
     * @param properties        array of {@link Property} (may be {@code null})
     * @param nested            list of nested {@link ConfigMappingInterface} (may be {@code null})
     * @param superTypes        array of super‑type {@link ConfigMappingInterface} (may be {@code null})
     */
    private static ConfigMappingInterface mockMapping(Class<?> ifaceClass, ConfigMapping.NamingStrategy namingStrategy, ConfigMappingInterface.Property[] properties, List<ConfigMappingInterface> nested, ConfigMappingInterface[] superTypes) {
        return new SimpleConfigMapping(ifaceClass, namingStrategy, properties, nested, superTypes);
    }

    /**
     * Minimal {@link ConfigMappingInterface.Property} implementation created with a dynamic proxy.
     *
     * @param group the group name (may be {@code null} or empty)
     * @param key   the property key (may be {@code null})
     * @return a {@link Property} instance that returns the supplied values for the
     *         {@code group()} and {@code key()} methods (if they exist) and {@code null}
     *         for any other method.
     */
    private static ConfigMappingInterface.Property proxyProperty(String group, String key) {
        return (ConfigMappingInterface.Property) java.lang.reflect.Proxy.newProxyInstance(ConfigMappingInterface.Property.class.getClassLoader(), new Class[] { ConfigMappingInterface.Property.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "group":
                    return group;
                case "key":
                    return key;
                default:
                    // Return null for any other method – the real implementation only
                    // cares about group/key (or methods that have default implementations).
                    return null;
            }
        });
    }

    @Test
    void getPropertiesShouldReturnMapContainingInterface() {
        // GIVEN – a ConfigMappingInterface metadata object for {@link SimpleConfig}
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(mapping, "ConfigMappingInterface should not be null");
        // WHEN – we ask for the properties map
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappingInterface.getProperties(mapping);
        // THEN – the result must contain an entry for the SimpleConfig interface
        assertNotNull(result, "Resulting map must not be null");
        assertTrue(result.containsKey(SimpleConfig.class), "Resulting map should contain the SimpleConfig class as a key");
        // The inner map for the interface must contain a group (the empty string for the root)
        Map<String, Map<String, Property>> groups = result.get(SimpleConfig.class);
        assertNotNull(groups, "Group map for SimpleConfig must not be null");
        // The root group (empty path) should be present
        assertTrue(groups.containsKey(""), "Root group (empty path) should be present for SimpleConfig");
        // The property map for the root group must contain the two properties defined above
        Map<String, Property> rootProperties = groups.get("");
        assertNotNull(rootProperties, "Root property map must not be null");
        assertEquals(2, rootProperties.size(), "Root property map should contain exactly two properties (host, port)");
        assertTrue(rootProperties.containsKey("host"), "Root property map should contain the 'host' property");
        assertTrue(rootProperties.containsKey("port"), "Root property map should contain the 'port' property");
    }
}