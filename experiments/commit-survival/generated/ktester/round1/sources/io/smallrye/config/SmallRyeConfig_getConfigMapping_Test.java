import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigMapping_Test {

//     @ConfigProperties(prefix = "props")
    class Props {

        public String key() {
            // method body will be replaced by the generated proxy
            return null;
        }
    }

    @ConfigProperties(prefix = "props")
//     class Props {

        public String key() {
            // method body will be replaced by the generated proxy
            return null;
        }
    }

    /**
     * Interface without any mapping annotation – the prefix should be empty.
     */
    interface NoPrefixConfig {

        String value();
    }

//     @ConfigMapping(prefix = "my")
    interface MyConfig {

        String name();

        int number();
    }

//     @ConfigMapping(prefix = "my.prefix")
    interface InterfaceWithMapping {

        String foo();
    }

//     @ConfigMapping(prefix = "")
    interface InterfaceWithEmptyMapping {

        String bar();
    }

    interface InterfaceWithoutMapping {

        String baz();
    }

//     @ConfigProperties(prefix = "app.config")
    static class ClassWithProperties {

        public String something() {
            return null;
        }
    }

//     @ConfigProperties(prefix = "")
    static class ClassWithEmptyProperties {

        public String somethingElse() {
            return null;
        }
    }

    static class ClassWithoutProperties {

        public String nothing() {
            return null;
        }
    }

//     @ConfigMapping(prefix = "dual.prefix")
//     @ConfigProperties(prefix = "ignored")
    interface InterfaceWithBothAnnotations {

        String dual();
    }

//     @ConfigProperties(prefix = "class.prefix")
//     @ConfigMapping(prefix = "ignored")
    static class ClassWithBothAnnotations {

        public String value() {
            return null;
        }
    }

//     @ConfigMapping(prefix = "impl.prefix")
    interface InterfaceWithMappingForImpl {

        String impl();
    }

    static class ClassImplementingAnnotatedInterface implements InterfaceWithMappingForImpl {

        public String impl() {
            return null;
        }
    }

//     @ConfigProperties(prefix = "ignored")
    interface InterfaceWithOnlyConfigProperties {

        String ignored();
    }

    @ConfigProperties(prefix = "props")
//     class Props {

        public String key() {
            // method body will be replaced by the generated proxy
            return null;
        }
    }

    // method body will be replaced by the generated proxy
    private static Stream<Arguments> prefixResolutionProvider() {
        return Stream.of(Arguments.of(SmallRyeConfig_getConfigMapping_Test.InterfaceWithMapping.class, "my.prefix", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.InterfaceWithEmptyMapping.class, "", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.InterfaceWithoutMapping.class, "", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.ClassWithProperties.class, "app.config", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.ClassWithEmptyProperties.class, "", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.ClassWithoutProperties.class, "", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.InterfaceWithBothAnnotations.class, "dual.prefix", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.ClassWithBothAnnotations.class, "class.prefix", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.ClassImplementingAnnotatedInterface.class, "", false), Arguments.of(int.class, "", false), Arguments.of(String[].class, "", false), Arguments.of(SmallRyeConfig_getConfigMapping_Test.InterfaceWithOnlyConfigProperties.class, "", false));
    }

    /**
     * Helper that creates a simple {@link ConfigSource} from an even number of
     * {@code String} arguments representing key/value pairs.
     */
//     private static ConfigSource config(String... keyValues) {
//         if ((keyValues.length % 2) != 0) {
//             throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
//         }
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < keyValues.length; i += 2) {
//             map.put(keyValues[i], keyValues[i + 1]);
//         }
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return map;
//             }
// 
//             @Override
//             public String getValue(String key) {
//                 return map.get(key);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 // high enough to win over default sources
//                 return 500;
//             }
//         };
//     }

//     @Test
//     void getConfigMappingWithPrefixFromConfigMappingAnnotation() {
//         // Arrange – provide the properties that match the mapping prefix.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.name", "hello", "my.number", "7")).build();
//         // Act – obtain the mapping.
//         MyConfig mapping = config.getConfigMapping(SmallRyeConfig_getConfigMapping_Test.MyConfig.class);
//         // Assert – values are correctly read and converted.
//         assertNotNull(mapping);
//         assertEquals("hello", mapping.name());
//         assertEquals(7, mapping.number());
//     }

//     @Test
//     void getConfigMappingWithoutAnnotationUsesEmptyPrefix() {
//         // Arrange – property name is used as‑is because there is no prefix.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("value", "test")).build();
//         // Act – obtain the mapping for an interface that has no mapping annotation.
//         NoPrefixConfig mapping = config.getConfigMapping(SmallRyeConfig_getConfigMapping_Test.NoPrefixConfig.class);
//         // Assert – the value is resolved directly.
//         assertNotNull(mapping);
//         assertEquals("test", mapping.value());
//     }

//     @Test
//     void getConfigMappingWithConfigPropertiesAnnotation() {
//         // Arrange – a class annotated with @ConfigProperties should use its prefix.
//         @ConfigProperties(prefix = "props")
//         class Props {
// 
//             public String key() {
//                 // method body will be replaced by the generated proxy
//                 return null;
//             }
//         }
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("props.key", "propValue")).build();
//         // Act
//         Props mapping = config.getConfigMapping(Props.class);
//         // Assert
//         assertNotNull(mapping);
//         assertEquals("propValue", mapping.key());
//     }

//     @Test
//     void getConfigMappingReturnsSameInstanceForRepeatedCalls() {
//         // Arrange
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.name", "once")).build();
//         // Act
//         MyConfig first = config.getConfigMapping(SmallRyeConfig_getConfigMapping_Test.MyConfig.class);
//         MyConfig second = config.getConfigMapping(SmallRyeConfig_getConfigMapping_Test.MyConfig.class);
//         // Assert – the implementation caches the mapping, so the instances are identical.
//         assertSame(first, second);
//     }

    /**
     * Verifies that {@link SmallRyeConfig#getConfigMapping(Class)} resolves the correct
     * prefix based on the presence of {@code @ConfigMapping} or {@code @ConfigProperties},
     * and forwards the call to {@code getConfigMapping(type, prefix)}.
     *
     * @param type
     * 		the class/interface supplied to the method under test
     * @param expectedPrefix
     * 		the prefix that the implementation should compute
     * @param expectNPE
     * 		whether a {@link NullPointerException} is expected
     */
//     @ParameterizedTest(name = "[{index}] type={0}, expectedPrefix=''{1}''")
//     @MethodSource("prefixResolutionProvider")
//     void getConfigMapping_resolvesPrefixCorrectly(Class<?> type, String expectedPrefix, boolean expectNPE) {
//         // -----------------------------------------------------------------
//         // 1️⃣  Build a real config (empty sources – we never reach the
//         // actual mapping logic) and spy it.
//         // -----------------------------------------------------------------
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig configSpy = spy(realConfig);
//         // -----------------------------------------------------------------
//         // 2️⃣  Stub the overloaded method that receives the calculated prefix.
//         // For non‑primitive / non‑array types we return a Mockito mock,
//         // otherwise we simply return null (the method under test does not
//         // impose any further contract on the returned value).
//         // -----------------------------------------------------------------
//         Object stubResult;
//         if (type.isInterface() || ((!type.isPrimitive()) && (!type.isArray()))) {
//             stubResult = mock(type);
//         } else {
//             stubResult = null;
//         }
//         doReturn(stubResult).when(configSpy).getConfigMapping(eq(type), eq(expectedPrefix));
//         // -----------------------------------------------------------------
//         // 3️⃣  Execute the method under test and verify behaviour.
//         // -----------------------------------------------------------------
//         if (expectNPE) {
//             assertThrows(NullPointerException.class, () -> configSpy.getConfigMapping(null));
//         } else {
//             @SuppressWarnings("unchecked")
//             Object result = configSpy.getConfigMapping(type);
//             assertSame(stubResult, result, "The returned instance must be the one produced by the delegated call.");
//             // Verify that the delegated method was invoked exactly once with the
//             // expected prefix.
//             verify(configSpy, times(1)).getConfigMapping(eq(type), eq(expectedPrefix));
//         }
//     }

    /**
     * The method does not perform a null‑check on the {@code type} argument,
     * therefore passing {@code null} must raise a {@link NullPointerException}.
     */
//     @Test
//     void getConfigMapping_nullArgumentThrowsNPE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NullPointerException.class, () -> config.getConfigMapping(null));
//     }
}