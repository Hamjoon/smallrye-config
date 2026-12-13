import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSources_2_Test {

//     private SmallRyeConfig config;

    // EnvConfigSource implements ConfigSource
    @Mock
//     private EnvConfigSource mockEnvSource;

    private ConfigSource regularSource;

    class UnrelatedConfigSource implements ConfigSource {

        @Override
        public String getName() {
            return "unrelated";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    class UnrelatedClass {
    }

//     class UnrelatedConfigSource implements ConfigSource {

        @Override
        public String getName() {
            return "unrelated";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

//     class UnrelatedClass {
    }

    /* --------------------------------------------------------------------- *
     * Helper ConfigSource implementations used in several test cases.
     * --------------------------------------------------------------------- */
    static abstract class BaseTestConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> properties;

        BaseTestConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = properties;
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
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /**
     * Concrete test source A – extends the common base class.
     */
    static final class TestConfigSourceA extends BaseTestConfigSource {

        TestConfigSourceA(String name, Map<String, String> props) {
            super(name, 100, props);
        }
    }

    /**
     * Concrete test source B – does not extend the base class.
     */
    static final class TestConfigSourceB implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> properties;

        TestConfigSourceB(String name, Map<String, String> props) {
            this.name = name;
            this.ordinal = 200;
            this.properties = props;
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
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

//     class UnrelatedConfigSource implements ConfigSource {

        @Override
        public String getName() {
            return "unrelated";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

//     class UnrelatedClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // a regular (non‑environment) source
//         regularSource = KeyValuesConfigSource.config("regular.key", "regularValue");
        // configure the mock EnvConfigSource – only the methods used by SmallRyeConfig are needed
        when(mockEnvSource.getName()).thenReturn("mockEnv");
        when(mockEnvSource.getOrdinal()).thenReturn(300);
        when(mockEnvSource.getPropertyNames()).thenReturn(Set.of("env.key"));
        when(mockEnvSource.getValue("env.key")).thenReturn("envValue");
        // Build a default SmallRyeConfig instance (used by the first three tests)
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(regularSource).withSources(mockEnvSource);
        config = builder.build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
        regularSource = null;
        // Mockito will reset the mock automatically between tests.
    }

    @Test
    void getConfigSources_allConfigSources() {
        Iterable<ConfigSource> iterable = config.getConfigSources(ConfigSource.class);
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);
        // Both the regular source and the mocked EnvConfigSource must be present
        assertEquals(2, list.size(), "Expected both config sources to be returned");
        assertTrue(list.contains(regularSource), "Regular source should be in the result");
        assertTrue(list.contains(mockEnvSource), "Env source should be in the result");
    }

//     @Test
//     void getConfigSources_onlyEnvConfigSource() {
//         Iterable<ConfigSource> iterable = config.getConfigSources(EnvConfigSource.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         // Only the EnvConfigSource should be returned
//         assertEquals(1, list.size(), "Expected only the EnvConfigSource to be returned");
//         assertSame(mockEnvSource, list.get(0), "Returned source should be the mocked EnvConfigSource");
//     }

    @Test
    void getConfigSources_noMatch() {
        // Use a class that none of the configured sources implement
        class UnrelatedConfigSource implements ConfigSource {

            @Override
            public String getName() {
                return "unrelated";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        }
        Iterable<ConfigSource> iterable = config.getConfigSources(UnrelatedConfigSource.class);
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);
        assertTrue(list.isEmpty(), "Expected no ConfigSource to match UnrelatedConfigSource");
    }

//     @Test
//     void filteringByConcreteType_testConfigSourceA() {
//         // Build a config containing two A instances and one B instance
//         TestConfigSourceA sourceA1 = new TestConfigSourceA("sourceA1", Map.of("a1.key", "v1"));
//         TestConfigSourceA sourceA2 = new TestConfigSourceA("sourceA2", Map.of("a2.key", "v2"));
//         TestConfigSourceB sourceB = new TestConfigSourceB("sourceB", Map.of("b.key", "vb"));
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(sourceA1, sourceA2, sourceB).build();
//         Iterable<ConfigSource> iterable = cfg.getConfigSources(SmallRyeConfig_getConfigSources_2_Test.TestConfigSourceA.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertEquals(2, list.size(), "Exactly two TestConfigSourceA instances must be returned");
//         assertTrue(list.containsAll(List.of(sourceA1, sourceA2)), "Both sourceA1 and sourceA2 should be present");
//     }

//     @Test
//     void filteringByConcreteType_testConfigSourceB() {
//         TestConfigSourceA sourceA1 = new TestConfigSourceA("sourceA1", Map.of("a1.key", "v1"));
//         TestConfigSourceB sourceB = new TestConfigSourceB("sourceB", Map.of("b.key", "vb"));
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(sourceA1, sourceB).build();
//         Iterable<ConfigSource> iterable = cfg.getConfigSources(SmallRyeConfig_getConfigSources_2_Test.TestConfigSourceB.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertEquals(1, list.size(), "Exactly one TestConfigSourceB instance must be returned");
//         assertSame(sourceB, list.get(0), "The returned source must be the TestConfigSourceB instance");
//     }

    @Test
    void nullTypeHandling_shouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> config.getConfigSources(null), "Calling getConfigSources(null) must throw NullPointerException");
    }

//     @Test
//     void noMatchingSources_returnsEmptyIterable() {
//         TestConfigSourceA sourceA = new TestConfigSourceA("sourceA", Map.of("a.key", "v"));
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(sourceA).build();
//         // Use a class that does not match any source
//         class UnrelatedClass {
//         }
//         Iterable<ConfigSource> iterable = cfg.getConfigSources(UnrelatedClass.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertTrue(list.isEmpty(), "Expected empty iterable when no source matches the given class");
//     }

//     @Test
//     void superclassAndInterfaceFiltering_interface() {
//         TestConfigSourceA sourceA = new TestConfigSourceA("sourceA", Map.of("a.key", "v"));
//         TestConfigSourceB sourceB = new TestConfigSourceB("sourceB", Map.of("b.key", "v"));
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(sourceA, sourceB).build();
//         // Query via the ConfigSource interface – should return both sources
//         Iterable<ConfigSource> iterable = cfg.getConfigSources(ConfigSource.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertEquals(2, list.size(), "All ConfigSource implementations must be returned");
//         assertTrue(list.containsAll(List.of(sourceA, sourceB)));
//     }

//     @Test
//     void superclassAndInterfaceFiltering_superclass() {
//         TestConfigSourceA sourceA1 = new TestConfigSourceA("sourceA1", Map.of("a1.key", "v"));
//         TestConfigSourceA sourceA2 = new TestConfigSourceA("sourceA2", Map.of("a2.key", "v"));
//         TestConfigSourceB sourceB = new TestConfigSourceB("sourceB", Map.of("b.key", "v"));
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(sourceA1, sourceA2, sourceB).build();
//         // BaseTestConfigSource is the common superclass of the A‑type sources
//         Iterable<ConfigSource> iterable = cfg.getConfigSources(SmallRyeConfig_getConfigSources_2_Test.BaseTestConfigSource.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertEquals(2, list.size(), "Only the two TestConfigSourceA instances should be returned");
//         assertTrue(list.containsAll(List.of(sourceA1, sourceA2)));
//     }

//     @Test
//     void allSourcesViaObjectClass() {
//         TestConfigSourceA sourceA = new TestConfigSourceA("sourceA", Map.of("a.key", "v"));
//         TestConfigSourceB sourceB = new TestConfigSourceB("sourceB", Map.of("b.key", "v"));
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(sourceA, sourceB).build();
//         Iterable<ConfigSource> iterable = cfg.getConfigSources(Object.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertEquals(2, list.size(), "Object.class should match every ConfigSource");
//         assertTrue(list.containsAll(List.of(sourceA, sourceB)));
//     }

//     @Test
//     void emptyConfiguration_returnsEmptyIterable() {
//         SmallRyeConfig emptyCfg = new SmallRyeConfigBuilder().build();
//         Iterable<ConfigSource> iterable = emptyCfg.getConfigSources(SmallRyeConfig_getConfigSources_2_Test.TestConfigSourceA.class);
//         List<ConfigSource> list = new ArrayList<>();
//         iterable.forEach(list::add);
//         assertTrue(list.isEmpty(), "When no ConfigSource is configured, the result must be empty");
//     }

//     @Test
//     void nullConfigSourceElement_insideIterable_throwsNPE() {
//         // Build a normal config first
//         TestConfigSourceA sourceA = new TestConfigSourceA("sourceA", Map.of("a.key", "v"));
//         SmallRyeConfig realCfg = new SmallRyeConfigBuilder().withSources(sourceA).build();
//         // Spy and replace the internal iterable with one containing a null entry
//         SmallRyeConfig spyCfg = spy(realCfg);
//         List<ConfigSource> listWithNull = new ArrayList<>();
//         listWithNull.add(sourceA);
//         // <-- the problematic element
//         listWithNull.add(null);
//         doReturn(listWithNull).when(spyCfg).getConfigSources();
//         assertThrows(NullPointerException.class, () -> spyCfg.getConfigSources(ConfigSource.class), "Iterating over a null ConfigSource element must raise NullPointerException");
//     }

//     @Test
//     void nullConfigSourcesIterable_throwsNPE() {
//         // Build a normal config first
//         SmallRyeConfig realCfg = new SmallRyeConfigBuilder().build();
//         // Spy and make getConfigSources() return null
//         SmallRyeConfig spyCfg = spy(realCfg);
//         doReturn(null).when(spyCfg).getConfigSources();
//         assertThrows(NullPointerException.class, () -> spyCfg.getConfigSources(ConfigSource.class), "When the internal iterable is null, a NullPointerException should be thrown");
//     }
}