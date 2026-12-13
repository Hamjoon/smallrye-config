import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DayOfWeek;
import java.util.AbstractList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingClass_getConfigurationClass_Test {

    class LocalConfig {
    }

//     class LocalConfig {
    }

    /**
     * Simple empty class – already used by the original tests.
     */
    static class Empty {
    }

    /**
     * Example concrete class with getters – used by the original tests.
     */
    static class ServerCamelCase {

        private String theHost;

        private int thePort;

        public String getTheHost() {
            return theHost;
        }

        public int getThePort() {
            return thePort;
        }
    }

    /**
     * Package‑private interface – should be rejected because configuration
     * mapping interfaces must be {@code public}.
     */
    interface HiddenConfig {
    }

//     class LocalConfig {
    }

    /**
     * Provides a stream of valid class types (interface and concrete class).
     */
    private static Stream<Arguments> validClassProvider() {
        return Stream.of(Arguments.of(Map.class), Arguments.of(String.class), Arguments.of(List.class));
    }

    /**
     * Provides a stream of class types that are considered invalid for configuration mapping.
     */
    private static Stream<Arguments> invalidClassProvider() {
        // Local inner class – defined inside this method
        class LocalConfig {
        }
        Runnable lambda = () -> {
        };
        Class<?> lambdaClass = lambda.getClass();
        return Stream.of(Arguments.of(int.class), Arguments.of(String[].class), Arguments.of(AbstractList.class), Arguments.of(DayOfWeek.class), Arguments.of(ConfigMappingClass_getConfigurationClass_Test.HiddenConfig.class), Arguments.of(LocalConfig.class), Arguments.of(lambdaClass));
    }

    /**
     * The focal method must reject a {@code null} argument.
     */
//     @Test
//     void getConfigurationClass_nullArgument_throwsException() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingClass.getConfigurationClass(null));
//         assertTrue(thrown.getMessage().contains("classType"));
//     }

    /**
     * For a regular (non‑null) class the method should return a non‑null
     * {@link ConfigMappingClass} instance.
     */
//     @Test
//     void getConfigurationClass_validClass_returnsInstance() {
//         ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConfigMappingClass_getConfigurationClass_Test.Empty.class);
//         assertNotNull(result, "Result must not be null for a valid class");
//         // The returned instance must implement ConfigMappingMetadata
//         assertTrue(result instanceof ConfigMappingMetadata, "Result should implement ConfigMappingMetadata");
//     }

    /**
     * The {@code ClassValue} cache inside {@link ConfigMappingClass} must return the
     * same instance for repeated calls with the same class.
     */
//     @Test
//     void getConfigurationClass_sameClass_returnsCachedInstance() {
//         ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(ConfigMappingClass_getConfigurationClass_Test.Empty.class);
//         ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(ConfigMappingClass_getConfigurationClass_Test.Empty.class);
//         assertSame(first, second, "Subsequent calls with the same class should return the cached instance");
//     }

    /**
     * Different classes must yield different {@link ConfigMappingClass} instances.
     */
//     @Test
//     void getConfigurationClass_differentClasses_returnDistinctInstances() {
//         ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(ConfigMappingClass_getConfigurationClass_Test.Empty.class);
//         ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(ConfigMappingClass_getConfigurationClass_Test.ServerCamelCase.class);
//         assertNotSame(first, second, "Different classes should produce distinct ConfigMappingClass instances");
//     }

    /**
     * Valid interface and concrete class handling – the method must return a
     * non‑null {@link ConfigMappingClass} for each supplied type.
     */
//     @ParameterizedTest(name = "Valid type {0}")
//     @MethodSource("validClassProvider")
//     void getConfigurationClass_validTypes_returnNonNull(Class<?> classType) {
//         ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(classType);
//         assertNotNull(result, "Result must not be null for valid class type: " + classType);
//         assertTrue(result instanceof ConfigMappingMetadata, "Result should implement ConfigMappingMetadata for class type: " + classType);
//     }

    /**
     * The {@code ClassValue} cache must return the identical instance for repeated
     * invocations with the same class (here using {@link List} as an example).
     */
//     @Test
//     void getConfigurationClass_caching_sameInstanceForList() {
//         ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(List.class);
//         ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(List.class);
//         assertSame(first, second, "Repeated calls with List.class should return the cached instance");
//     }

    /**
     * Unsupported types must cause an {@link IllegalArgumentException}.
     */
//     @ParameterizedTest(name = "Invalid type {0}")
//     @MethodSource("invalidClassProvider")
//     void getConfigurationClass_invalidTypes_throwException(Class<?> classType) {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingClass.getConfigurationClass(classType), "Expected IllegalArgumentException for class type: " + classType);
//         // The message should contain the class name to aid debugging
//         assertTrue(thrown.getMessage().contains(classType.getName()));
//     }
}