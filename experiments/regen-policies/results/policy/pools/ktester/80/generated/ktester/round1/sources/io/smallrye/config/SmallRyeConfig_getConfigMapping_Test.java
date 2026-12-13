package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import java.util.Set;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigMapping_Test {

    interface Plain {

        String hello();
    }

//     interface Plain {

        String hello();
    }

//     interface Plain {

        String hello();
    }

//     interface Plain {

        String hello();
    }

//     interface Plain {

        String hello();
    }

    @ConfigMapping(prefix = "my")
    interface MyMapping {

        String name();

        int number();

        // A default method to ensure that default methods are ignored by the mapping logic.
        default String ignored() {
            return "ignored";
        }
    }

    @ConfigProperties(prefix = "other")
    static class OtherProperties {

        private String value;

        private List<Integer> list;

        public String getValue() {
            return value;
        }

        public List<Integer> getList() {
            return list;
        }
    }

    @ConfigMapping(prefix = "my.prefix")
    interface AnnotatedInterface {

        String foo();
    }

    interface UnannotatedInterface {

        String bar();
    }

    @ConfigProperties(prefix = "my.class.prefix")
    static class AnnotatedClass {

        private String baz;

        public String getBaz() {
            return baz;
        }
    }

    static class UnannotatedClass {

        private String qux;
    }

    @ConfigProperties(prefix = "ignored")
    interface InterfaceWithConfigProperties {

        String something();
    }

    @ConfigMapping(prefix = "only.mapping")
    static class ClassWithConfigMappingOnly {

        private String data;
    }

    @ConfigMapping(prefix = "ignore.me")
    @ConfigProperties(prefix = "class.prefix")
    static class ClassWithBothAnnotations {

        private String info;
    }

    @ConfigMapping(prefix = "parent.prefix")
    interface ParentAnnotatedInterface {

        String parentProp();
    }

    interface SubInterface extends ParentAnnotatedInterface {

        String childProp();
    }

    @ConfigMapping(prefix = "impl.prefix")
    interface InterfaceAnnotatedMapping {

        String implProp();
    }

    static class ImplementingClass implements InterfaceAnnotatedMapping {

        public String implProp() {
            return "value";
        }
    }

    interface SomeInterface {

        String something();
    }

//     interface Plain {

        String hello();
    }

    /* ---------------------------------------------------------------------- */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-" + key;
            }

            @Override
            public int getOrdinal() {
                // Use a high ordinal so it overrides any default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getConfigMapping_interfaceWithPrefix() {
        // Arrange – supply configuration values that match the prefix defined on MyMapping
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.name", "test-name"), config("my.number", "42")).build();
        // Act – obtain the mapping instance
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        // Assert – the proxy returns the expected values
        assertNotNull(mapping, "Mapping instance should not be null");
        assertEquals("test-name", mapping.name(), "Property 'name' should be resolved from config");
        assertEquals(42, mapping.number(), "Property 'number' should be resolved from config");
    }

    @Test
    void getConfigMapping_classWithConfigProperties() {
        // Arrange – supply configuration values for the @ConfigProperties class
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("other.value", "some-value"), config("other.list", "1,2,3")).build();
        // Act – obtain the mapping instance
        OtherProperties props = config.getConfigMapping(OtherProperties.class);
        // Assert – verify that the values are correctly injected
        assertNotNull(props, "Properties instance should not be null");
        assertEquals("some-value", props.getValue(), "String property should be resolved");
        assertEquals(List.of(1, 2, 3), props.getList(), "List property should be resolved and converted");
    }

    @Test
    void getConfigMapping_withoutAnnotationUsesEmptyPrefix() {
        // Arrange – a plain interface without any mapping annotation
        interface Plain {

            String hello();
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("hello", "world")).build();
        // Act
        Plain plain = config.getConfigMapping(Plain.class);
        // Assert
        assertNotNull(plain);
        assertEquals("world", plain.hello());
    }

    @Test
    void getConfigMapping_delegates_interfaceAnnotatedWithConfigMapping() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = spy(real);
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(AnnotatedInterface.class), eq("my.prefix"));
        Object result = spy.getConfigMapping(AnnotatedInterface.class);
        assertSame(expected, result, "Result should be the one returned by the overloaded method");
        verify(spy).getConfigMapping(AnnotatedInterface.class, "my.prefix");
    }

    @Test
    void getConfigMapping_delegates_unannotatedInterface_usesEmptyPrefix() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(UnannotatedInterface.class), eq(""));
        Object result = spy.getConfigMapping(UnannotatedInterface.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(UnannotatedInterface.class, "");
    }

    @Test
    void getConfigMapping_delegates_classAnnotatedWithConfigProperties() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(AnnotatedClass.class), eq("my.class.prefix"));
        Object result = spy.getConfigMapping(AnnotatedClass.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(AnnotatedClass.class, "my.class.prefix");
    }

    @Test
    void getConfigMapping_delegates_unannotatedClass_usesEmptyPrefix() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(UnannotatedClass.class), eq(""));
        Object result = spy.getConfigMapping(UnannotatedClass.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(UnannotatedClass.class, "");
    }

    @Test
    void getConfigMapping_interfaceAnnotatedWithConfigProperties_ignoresAnnotation() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(InterfaceWithConfigProperties.class), eq(""));
        Object result = spy.getConfigMapping(InterfaceWithConfigProperties.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(InterfaceWithConfigProperties.class, "");
    }

    @Test
    void getConfigMapping_classAnnotatedWithConfigMappingOnly_ignoresAnnotation() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(ClassWithConfigMappingOnly.class), eq(""));
        Object result = spy.getConfigMapping(ClassWithConfigMappingOnly.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(ClassWithConfigMappingOnly.class, "");
    }

    @Test
    void getConfigMapping_classWithBothAnnotations_prefersConfigProperties() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(ClassWithBothAnnotations.class), eq("class.prefix"));
        Object result = spy.getConfigMapping(ClassWithBothAnnotations.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(ClassWithBothAnnotations.class, "class.prefix");
    }

    @Test
    void getConfigMapping_subInterface_withoutOwnAnnotation_usesEmptyPrefix() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(SubInterface.class), eq(""));
        Object result = spy.getConfigMapping(SubInterface.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(SubInterface.class, "");
    }

    @Test
    void getConfigMapping_implementingClass_ignoresInterfaceAnnotation() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(ImplementingClass.class), eq(""));
        Object result = spy.getConfigMapping(ImplementingClass.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(ImplementingClass.class, "");
    }

    @Test
    void getConfigMapping_primitiveType_usesEmptyPrefix() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(int.class), eq(""));
        Object result = spy.getConfigMapping(int.class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(int.class, "");
    }

    @Test
    void getConfigMapping_arrayType_usesEmptyPrefix() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        Object expected = new Object();
        doReturn(expected).when(spy).getConfigMapping(eq(String[].class), eq(""));
        Object result = spy.getConfigMapping(String[].class);
        assertSame(expected, result);
        verify(spy).getConfigMapping(String[].class, "");
    }

    @Test
    void getConfigMapping_nullArgument_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getConfigMapping(null), "Calling getConfigMapping(null) should throw NPE");
    }

//     @Test
//     void getConfigMapping_delegatedMethodThrowsConfigException_propagates() {
//         SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
//         ConfigException toThrow = new ConfigException("delegated failure");
//         doThrow(toThrow).when(spy).getConfigMapping(eq(AnnotatedInterface.class), eq("my.prefix"));
//         ConfigException ex = assertThrows(ConfigException.class, () -> spy.getConfigMapping(AnnotatedInterface.class), "ConfigException should be propagated unchanged");
//         assertSame(toThrow, ex);
//     }

    @Test
    void getConfigMapping_delegatedMethodThrowsIllegalArgumentException_propagates() {
        SmallRyeConfig spy = spy(new SmallRyeConfigBuilder().build());
        IllegalArgumentException toThrow = new IllegalArgumentException("bad mapping");
        doThrow(toThrow).when(spy).getConfigMapping(eq(UnannotatedClass.class), eq(""));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.getConfigMapping(UnannotatedClass.class), "IllegalArgumentException should be propagated unchanged");
        assertSame(toThrow, ex);
    }

    @Test
    void getConfigMapping_securityExceptionDuringIsInterface_propagates() {
        // Mock a Class object that throws SecurityException when isInterface() is called.
        @SuppressWarnings("unchecked")
        Class<SomeInterface> mockedClass = mock(Class.class);
        when(mockedClass.isInterface()).thenThrow(new SecurityException("access denied"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SecurityException ex = assertThrows(SecurityException.class, () -> config.getConfigMapping(mockedClass), "SecurityException from isInterface() should propagate");
        assertEquals("access denied", ex.getMessage());
    }

    @Test
    void getConfigMapping_securityExceptionDuringAnnotationAccess_propagates() {
        // Mock a Class that is an interface but throws when getAnnotation(ConfigMapping.class) is called.
        @SuppressWarnings("unchecked")
        Class<AnnotatedInterface> mockedClass = mock(Class.class);
        when(mockedClass.isInterface()).thenReturn(true);
        when(mockedClass.getAnnotation(ConfigMapping.class)).thenThrow(new SecurityException("annotation access denied"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SecurityException ex = assertThrows(SecurityException.class, () -> config.getConfigMapping(mockedClass), "SecurityException from getAnnotation should propagate");
        assertEquals("annotation access denied", ex.getMessage());
    }
}