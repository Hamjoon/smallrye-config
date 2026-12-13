import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSources_2_Test {

    class MyCustomSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap("custom.key", "custom.value");
        }

        @Override
        public String getValue(String propertyName) {
            return getProperties().get(propertyName);
        }

        @Override
        public String getName() {
            return "MyCustomSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return getProperties().keySet();
        }
    }

    /**
     * Simple custom source used by some tests.
     */
//     class MyCustomSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap("custom.key", "custom.value");
        }

        @Override
        public String getValue(String propertyName) {
            return getProperties().get(propertyName);
        }

        @Override
        public String getName() {
            return "MyCustomSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return getProperties().keySet();
        }
    }

    /**
     * Marker interface used by two custom ConfigSource implementations.
     */
    interface MyMarker {
    }

    /**
     * Base class for a custom ConfigSource – used to test superclass matching.
     */
    static class MyBaseConfigSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap("base.key", "base.val");
        }

        @Override
        public String getValue(String propertyName) {
            return getProperties().get(propertyName);
        }

        @Override
        public String getName() {
            return "MyBaseConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return getProperties().keySet();
        }
    }

    /**
     * First concrete ConfigSource – extends the base class and implements the marker.
     */
    static class MyConfigSourceA extends MyBaseConfigSource implements MyMarker {
    }

    /**
     * Second concrete ConfigSource – does NOT extend the base class but implements the marker.
     */
    static class MyConfigSourceB implements ConfigSource, MyMarker {

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap("b.key", "b.val");
        }

        @Override
        public String getValue(String propertyName) {
            return getProperties().get(propertyName);
        }

        @Override
        public String getName() {
            return "MyConfigSourceB";
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public Set<String> getPropertyNames() {
            return getProperties().keySet();
        }
    }

    /**
     * A ConfigSource that does not match any of the above types.
     */
    static class UnrelatedConfigSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap("un.related", "value");
        }

        @Override
        public String getValue(String propertyName) {
            return getProperties().get(propertyName);
        }

        @Override
        public String getName() {
            return "UnrelatedConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 300;
        }

        @Override
        public Set<String> getPropertyNames() {
            return getProperties().keySet();
        }
    }

//     class MyCustomSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.singletonMap("custom.key", "custom.value");
        }

        @Override
        public String getValue(String propertyName) {
            return getProperties().get(propertyName);
        }

        @Override
        public String getName() {
            return "MyCustomSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return getProperties().keySet();
        }
    }

    /**
     * Supplies arguments for {@link #testGetConfigSources(Class, int, String)}.
     */
    private static Stream<Arguments> provideGetConfigSourcesCases() {
        // Null argument – expect NPE (handled by a separate test)
        // ConfigSource.class with sources present – all three should be returned
        // MyConfigSourceA.class – only the A instance
        // MyMarker.class – both A and B implement the marker
        // MyBaseConfigSource.class – only A (subclass)
        // UnrelatedConfigSource.class – only its own instance
        // Primitive type – never assignable, should yield empty iterable
        // ConfigSource.class when configuration has no sources – empty iterable
        return Stream.of(Arguments.of(null, 0, "null type should throw NullPointerException"), Arguments.of(ConfigSource.class, 3, "ConfigSource.class returns all registered sources"), Arguments.of(SmallRyeConfig_getConfigSources_2_Test.MyConfigSourceA.class, 1, "MyConfigSourceA.class returns only its instances"), Arguments.of(SmallRyeConfig_getConfigSources_2_Test.MyMarker.class, 2, "MyMarker.class returns both marker‑implementing sources"), Arguments.of(SmallRyeConfig_getConfigSources_2_Test.MyBaseConfigSource.class, 1, "MyBaseConfigSource.class returns subclass instances"), Arguments.of(SmallRyeConfig_getConfigSources_2_Test.UnrelatedConfigSource.class, 1, "UnrelatedConfigSource.class returns its own instance"), Arguments.of(int.class, 0, "primitive int.class yields empty iterable"), Arguments.of(ConfigSource.class, 0, "ConfigSource.class on empty config yields empty iterable"));
    }

    /**
     * Creates a very small {@link ConfigSource} that contains a single
     * property. Used in a few tests where a generic source is required.
     *
     * @param key
     * 		the property name
     * @param value
     * 		the property value
     * @return a {@link ConfigSource} exposing the supplied key/value pair
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            private final Map<String, String> map = Collections.singletonMap(key, value);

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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * Verify that {@code getConfigSources(EnvConfigSource.class)} returns only the
     * {@link EnvConfigSource} instances present in the configuration.
     */
//     @Test
//     void getConfigSourcesFiltersByExactType() {
//         // Build a configuration containing an EnvConfigSource and a regular
//         // KeyValuesConfigSource (produced by the {@code config(...)} helper).
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(new EnvConfigSource(Collections.singletonMap("ENV_FOO", "bar"), 300)).withSources(config("my.prop", "123")).build();
//         // Retrieve only EnvConfigSource instances.
//         List<ConfigSource> envSources = new ArrayList<>();
//         config.getConfigSources(io.smallrye.config.EnvConfigSource.class).forEach(envSources::add);
//         // There must be exactly one EnvConfigSource and no other type.
//         assertEquals(1, envSources.size(), "Expected a single EnvConfigSource");
//         assertTrue(envSources.get(0) instanceof EnvConfigSource, "Returned source must be an instance of EnvConfigSource");
//     }

    /**
     * Verify that requesting a type for which no source exists yields an empty
     * {@link Iterable}.
     */
//     @Test
//     void getConfigSourcesReturnsEmptyWhenNoneMatch() {
//         // Build a configuration that only contains a KeyValuesConfigSource.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "value")).build();
//         // Attempt to retrieve EnvConfigSource instances – none were added.
//         List<ConfigSource> envSources = new ArrayList<>();
//         config.getConfigSources(io.smallrye.config.EnvConfigSource.class).forEach(envSources::add);
//         assertTrue(envSources.isEmpty(), "Expected no EnvConfigSource instances");
//     }

    /**
     * Verify that the method works with a custom {@link ConfigSource}
     * implementation supplied by the test itself.
     */
//     @Test
//     void getConfigSourcesWorksWithUserDefinedSource() {
//         // Define a tiny custom ConfigSource.
//         class MyCustomSource implements ConfigSource {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return Collections.singletonMap("custom.key", "custom.value");
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return getProperties().get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "MyCustomSource";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 return getProperties().keySet();
//             }
//         }
//         MyCustomSource custom = new MyCustomSource();
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(custom).build();
//         // Retrieve only MyCustomSource instances.
//         List<ConfigSource> customSources = new ArrayList<>();
//         config.getConfigSources(MyCustomSource.class).forEach(customSources::add);
//         assertEquals(1, customSources.size(), "Expected a single MyCustomSource");
//         assertSame(custom, customSources.get(0), "The returned source should be the same instance that was added");
//     }

    /**
     * Parameterised test covering the majority of the JSON test cases.
     *
     * @param type
     * 		the Class argument supplied to {@code getConfigSources}
     * @param expectedSize
     * 		expected number of elements in the returned iterable
     * @param description
     * 		short description of the scenario (used only for readability)
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideGetConfigSourcesCases")
//     void testGetConfigSources(Class<?> type, int expectedSize, String description) {
//         // Build a configuration that contains a mixture of custom sources.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MyConfigSourceA(), new MyConfigSourceB(), new UnrelatedConfigSource()).build();
//         // For the special case where we deliberately want *no* sources registered,
//         // we rebuild an empty configuration.
//         if ((type == ConfigSource.class) && (expectedSize == 0)) {
//             // empty config
//             config = new SmallRyeConfigBuilder().build();
//         }
//         // Act
//         List<ConfigSource> result = new ArrayList<>();
//         config.getConfigSources(type).forEach(result::add);
//         // Assert
//         assertEquals(expectedSize, result.size(), () -> "Expected " + expectedSize + " ConfigSource(s) for type " + (type == null ? "null" : type.getName()));
//         // Additional sanity checks for a few specific scenarios
//         if ((type == ConfigSource.class) && (expectedSize > 0)) {
//             // When the request type is the ConfigSource interface, all added sources must be present.
//             assertTrue(result.stream().anyMatch(s -> s instanceof MyConfigSourceA), "MyConfigSourceA must be present");
//             assertTrue(result.stream().anyMatch(s -> s instanceof MyConfigSourceB), "MyConfigSourceB must be present");
//             assertTrue(result.stream().anyMatch(s -> s instanceof UnrelatedConfigSource), "UnrelatedConfigSource must be present");
//         }
//         if (type == SmallRyeConfig_getConfigSources_2_Test.MyMarker.class) {
//             // Both A and B implement MyMarker.
//             assertTrue(result.stream().allMatch(s -> s instanceof MyMarker), "All returned sources must implement MyMarker");
//         }
//         if (type == SmallRyeConfig_getConfigSources_2_Test.MyBaseConfigSource.class) {
//             // Only A extends MyBaseConfigSource.
//             assertTrue(result.stream().allMatch(s -> s instanceof MyBaseConfigSource), "All returned sources must be assignable to MyBaseConfigSource");
//         }
//     }

    /**
     * Verifies that a {@code null} argument leads to a {@link NullPointerException}.
     * This test is separated from the parameterised suite because the suite would
     * treat the NPE as a test failure rather than an expected exception.
     */
//     @Test
//     void getConfigSourcesNullArgumentThrowsNPE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MyConfigSourceA()).build();
//         assertThrows(NullPointerException.class, () -> config.getConfigSources(null), "Calling getConfigSources(null) must throw NullPointerException");
//     }

    /**
     * Simulates the situation where the internal {@code getConfigSources()}
     * method returns {@code null}. The public {@code getConfigSources(Class)}
     * should then throw a {@link NullPointerException} because it attempts to
     * iterate over the null reference.
     */
//     @Test
//     void testGetConfigSourcesInternalNull() {
//         // Create a real config instance and then spy it.
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(new MyConfigSourceA()).build();
//         SmallRyeConfig spyConfig = Mockito.spy(realConfig);
//         // Stub the internal no‑arg method to return null.
//         Mockito.doReturn(null).when(spyConfig).getConfigSources();
//         // The public method must now throw NPE regardless of the supplied type.
//         assertThrows(NullPointerException.class, () -> spyConfig.getConfigSources(ConfigSource.class), "When internal getConfigSources() returns null, a NullPointerException is expected");
//     }
}