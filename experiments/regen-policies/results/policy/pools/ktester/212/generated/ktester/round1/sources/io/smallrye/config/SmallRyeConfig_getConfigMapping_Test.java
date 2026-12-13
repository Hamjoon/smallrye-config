package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.EnumSet;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Set;
// added import
// import org.eclipse.microprofile.config.inject.ConfigMapping;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigMapping_Test {

    /**
     * Simple {@link ConfigSource} backed by a {@link Map}. Used in the tests to
     * provide configuration data without needing the full SmallRye infrastructure.
     */
    static class MapBackedConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private final int ordinal;

        MapBackedConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = properties;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    // No @ConfigMapping – prefix should be empty
    interface NoPrefixConfig {

        String hello();
    }

    /**
     * Interface annotated with {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "my.prefix")
    interface TestConfigInterface {

        String foo();
    }

    /**
     * Interface without any mapping annotation.
     */
    interface NoAnnotationInterface {

        String bar();
    }

    /**
     * Class annotated with {@code @ConfigProperties}.
     */
    @ConfigProperties(prefix = "class.prefix")
    static class TestConfigClass {
        // dummy class – no behaviour needed for the test
    }

    /**
     * Class without any mapping annotation.
     */
    static class NoAnnotationClass {
    }

    /**
     * Interface annotated only with {@code @ConfigProperties}.
     */
    @ConfigProperties(prefix = "only.props")
    interface InterfaceWithOnlyConfigProperties {

        String something();
    }

    /**
     * Class annotated only with {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "only.mapping")
    static class ClassWithOnlyConfigMapping {
    }

    /**
     * Class annotated with both {@code @ConfigProperties} and {@code @ConfigMapping}.
     */
    @ConfigProperties(prefix = "class.both.prefix")
    @ConfigMapping(prefix = "ignored")
    static class ClassWithBothAnnotations {
    }

    /**
     * Interface with an explicit empty prefix in {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "")
    interface InterfaceWithEmptyPrefix {

        String empty();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "my")
    interface MyConfig {

        // property name defaults to method name
        String value();
    }

    /* ---------------------------------------------------------------------- */
    static Stream<Arguments> prefixResolutionProvider() {
        return Stream.of(// group: Interface with @ConfigMapping annotation
        Arguments.of(TestConfigInterface.class, "my.prefix", false, null), // group: Interface without @ConfigMapping annotation
        Arguments.of(NoAnnotationInterface.class, "", false, null), // group: Class with @ConfigProperties annotation
        Arguments.of(TestConfigClass.class, "class.prefix", false, null), // group: Class without @ConfigProperties annotation
        Arguments.of(NoAnnotationClass.class, "", false, null), // group: Interface annotated only with @ConfigProperties (should be ignored)
        Arguments.of(InterfaceWithOnlyConfigProperties.class, "", false, null), // group: Class annotated only with @ConfigMapping (should be ignored)
        Arguments.of(ClassWithOnlyConfigMapping.class, "", false, null), // group: Class annotated with both @ConfigProperties and @ConfigMapping
        Arguments.of(ClassWithBothAnnotations.class, "class.both.prefix", false, null), // group: Interface with @ConfigMapping that defines an explicit empty prefix
        Arguments.of(InterfaceWithEmptyPrefix.class, "", false, null));
    }

    @Test
    void getConfigMapping_withInterfaceHavingPrefix_returnsProxyWithValues() {
        // Arrange: a config source that provides the property "my.value"
        Map<String, String> data = Map.of("my.value", "greeting");
        ConfigSource source = new MapBackedConfigSource("test-source", data, 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // Act
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        // Assert
        assertNotNull(mapping, "Mapping proxy must not be null");
        assertEquals("greeting", mapping.value(), "The value returned by the proxy must match the underlying configuration");
    }

    @Test
    void getConfigMapping_withInterfaceWithoutPrefix_usesEmptyPrefix() {
        // Arrange: a config source that provides the property "hello"
        Map<String, String> data = Map.of("hello", "world");
        ConfigSource source = new MapBackedConfigSource("test-source", data, 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // Act
        NoPrefixConfig mapping = config.getConfigMapping(NoPrefixConfig.class);
        // Assert
        assertNotNull(mapping, "Mapping proxy must not be null");
        assertEquals("world", mapping.hello(), "When no prefix is defined the property name is used directly");
    }

    @Test
    void getConfigMapping_missingProperty_returnsDefaultOrNull() {
        // Arrange: empty configuration source
        ConfigSource source = new MapBackedConfigSource("empty-source", Map.of(), 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // Act
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        // Assert
        // The SmallRyeConfig implementation returns null for missing values
        assertNotNull(mapping, "Mapping proxy must still be created");
        assertNull(mapping.value(), "Missing configuration property should resolve to null");
    }

    /**
     * Verifies that the correct prefix is extracted and passed to the overloaded
     * {@code getConfigMapping(Class, String)} method.
     *
     * The overloaded method is mocked to return a dummy object, allowing us to
     * assert that the wrapper method returns exactly that object.
     */
    @ParameterizedTest(name = "[{index}] type={0}, expectedPrefix=''{1}''")
    @MethodSource("prefixResolutionProvider")
    @DisplayName("Prefix extraction and delegation")
    void getConfigMapping_delegatesWithCorrectPrefix(Class<?> type, String expectedPrefix, boolean expectException, Class<? extends Throwable> exceptionClass) {
        // ------------------------------------------------------------------
        // Arrange – create a spy of SmallRyeConfig and stub the overloaded
        // method so that we can capture the arguments.
        // ------------------------------------------------------------------
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Object dummyResult = new Object();
        if (expectException) {
            doThrow(exceptionClass).when(config).getConfigMapping(eq(type), eq(expectedPrefix));
        } else {
            doReturn(dummyResult).when(config).getConfigMapping(eq(type), eq(expectedPrefix));
        }
        // ------------------------------------------------------------------
        // Act
        // ------------------------------------------------------------------
        Object result = config.getConfigMapping(type);
        // ------------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------------
        assertSame(dummyResult, result, "The wrapper should return exactly the object produced by the overloaded method");
        // Verify that the overloaded method was called once with the expected args
        verify(config, times(1)).getConfigMapping(eq(type), eq(expectedPrefix));
    }

    @Test
    @DisplayName("Null argument results in NullPointerException")
    void getConfigMapping_nullArgument_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getConfigMapping(null), "Calling getConfigMapping(null) must fail fast with NPE");
    }

    @Test
    @DisplayName("Primitive type argument – downstream IllegalArgumentException")
    void getConfigMapping_primitiveType_propagatesDownstreamException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        // Stub the overloaded method to throw the expected exception
        doThrow(new IllegalArgumentException("primitive types not supported")).when(config).getConfigMapping(eq(int.class), eq(""));
        // The wrapper should propagate the IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(int.class), "Primitive types are not supported – the downstream exception must be propagated");
    }

    @Test
    @DisplayName("Array type argument – downstream IllegalArgumentException")
    void getConfigMapping_arrayType_propagatesDownstreamException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        doThrow(new IllegalArgumentException("array types not supported")).when(config).getConfigMapping(eq(String[].class), eq(""));
        assertThrows(IllegalArgumentException.class, () -> config.getConfigMapping(String[].class), "Array types are not supported – the downstream exception must be propagated");
    }

    @Test
    @DisplayName("Enum type argument – empty prefix and successful delegation")
    void getConfigMapping_enumType_delegatesWithEmptyPrefix() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Object dummy = new Object();
        doReturn(dummy).when(config).getConfigMapping(eq(SampleEnum.class), eq(""));
        Object result = config.getConfigMapping(SampleEnum.class);
        assertSame(dummy, result, "Enum types should be delegated with an empty prefix");
        verify(config, times(1)).getConfigMapping(eq(SampleEnum.class), eq(""));
    }

    @Test
    @DisplayName("Security manager blocks annotation access – SecurityException propagated")
    void getConfigMapping_securityManagerBlocksAnnotationAccess() {
        // Create a mock Class that throws SecurityException when getAnnotation is called
        @SuppressWarnings("unchecked")
        Class<Object> mockedClass = mock(Class.class);
        when(mockedClass.isInterface()).thenReturn(true);
        when(mockedClass.getAnnotation(ConfigMapping.class)).thenThrow(new SecurityException("access denied"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // The wrapper method does not catch SecurityException, so it should propagate
        assertThrows(SecurityException.class, () -> config.getConfigMapping(mockedClass), "When a SecurityException occurs while reading annotations it must be propagated");
    }
}