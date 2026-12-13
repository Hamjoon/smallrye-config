import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getMappingsBuilder_Test {

//     private SmallRyeConfigBuilder configBuilder;

    /**
     * Dummy mapping class used in some tests.
     */
    static class DummyMapping {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test interference.
        configBuilder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the pattern clear.
        configBuilder = null;
    }

    @Test
    void getMappingsBuilder_shouldReturnNonNullBuilder() {
        // GIVEN
        // (configBuilder is already created in @BeforeEach)
        // WHEN
        ConfigMappingProvider.Builder builder = configBuilder.getMappingsBuilder();
        // THEN
        assertNotNull(builder, "The mappings builder should not be null");
    }

    @Test
    void getMappingsBuilder_shouldReturnSameInstanceOnRepeatedCalls() {
        // GIVEN
        ConfigMappingProvider.Builder firstCall = configBuilder.getMappingsBuilder();
        // WHEN
        ConfigMappingProvider.Builder secondCall = configBuilder.getMappingsBuilder();
        // THEN
        assertSame(firstCall, secondCall, "Subsequent calls should return the same Builder instance");
    }

    @Test
    void getMappingsBuilder_distinctInstancesPerBuilder() {
        // GIVEN two independent SmallRyeConfigBuilder objects
        SmallRyeConfigBuilder builderA = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder builderB = new SmallRyeConfigBuilder();
        // WHEN we obtain their mapping builders
        ConfigMappingProvider.Builder mappingsA = builderA.getMappingsBuilder();
        ConfigMappingProvider.Builder mappingsB = builderB.getMappingsBuilder();
        // THEN the two builder instances must be different (no shared state)
        assertNotSame(mappingsA, mappingsB, "Each SmallRyeConfigBuilder must have its own ConfigMappingProvider.Builder instance");
    }

    @Test
    void getMappingsBuilder_initialEmptyState() throws Exception {
        // GIVEN a freshly created SmallRyeConfigBuilder
        ConfigMappingProvider.Builder builder = configBuilder.getMappingsBuilder();
        // WHEN we inspect the internal mappings collection via reflection
        Map<?, ?> mappings = invokeGetMappings(builder);
        // THEN the collection should be empty
        assertTrue(mappings.isEmpty(), "A newly created ConfigMappingProvider.Builder should contain no mappings");
    }

    @Test
    void getMappingsBuilder_typeVerification() {
        // GIVEN
        ConfigMappingProvider.Builder builder = configBuilder.getMappingsBuilder();
        // THEN the returned object must be an instance of the expected nested class
        assertTrue(builder instanceof ConfigMappingProvider.Builder, "Returned object must be an instance of ConfigMappingProvider.Builder");
    }

    @Test
    void getMappingsBuilder_consistencyAfterOtherConfigurationCalls() {
        // GIVEN
        ConfigMappingProvider.Builder first = configBuilder.getMappingsBuilder();
        // WHEN we invoke a series of unrelated configuration methods
        configBuilder.withDefaultValue("some.key", "someValue").addDefaultSources().withProfile("dev");
        // THEN the builder reference must remain unchanged
        ConfigMappingProvider.Builder second = configBuilder.getMappingsBuilder();
        assertSame(first, second, "The mappings builder must stay the same after other configuration calls");
    }

    @Test
    void getMappingsBuilder_remainsAccessibleAfterBuild() {
        // GIVEN a builder that we will build
        ConfigMappingProvider.Builder beforeBuild = configBuilder.getMappingsBuilder();
        // WHEN we build the configuration
        SmallRyeConfig config = configBuilder.build();
        // THEN we can still retrieve the same (non‑null) mappings builder
        ConfigMappingProvider.Builder afterBuild = configBuilder.getMappingsBuilder();
        assertNotNull(afterBuild, "Mappings builder should still be non‑null after build()");
        assertSame(beforeBuild, afterBuild, "The same mappings builder instance must be returned after build()");
    }

    @Test
    void getMappingsBuilder_reflectsChangesMadeThroughBuilderApi() throws Exception {
        // GIVEN a dummy mapping class
        ConfigMappingProvider.Builder builder = configBuilder.getMappingsBuilder();
        // WHEN we add a mapping via the public SmallRyeConfigBuilder API
        configBuilder.withMapping(DummyMapping.class);
        // THEN the internal builder must now contain the mapping
        Map<?, ?> mappings = invokeGetMappings(builder);
        assertTrue(mappings.containsKey(DummyMapping.class), "Builder should contain the mapping added via withMapping()");
    }

    /**
     * Tries to obtain the internal mapping map from a {@code ConfigMappingProvider.Builder}
     * instance. The concrete builder does not expose a public accessor, therefore we use
     * reflection to call a method named {@code getMappings} (if present) or to read a
     * field named {@code mappings}.
     *
     * @param builder
     * 		the builder instance
     * @return the internal map (may be empty)
     * @throws Exception
     * 		if neither method nor field can be accessed
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> invokeGetMappings(Object builder) throws Exception {
        // First, try a public/protected method called "getMappings"
        try {
            Method method = builder.getClass().getMethod("getMappings");
            method.setAccessible(true);
            Object result = method.invoke(builder);
            if (result instanceof Map) {
                return (Map<?, ?>) result;
            }
        } catch (NoSuchMethodException ignored) {
            // Continue to field access
        }
        // Fallback: try to read a field named "mappings"
        try {
            Field field = builder.getClass().getDeclaredField("mappings");
            field.setAccessible(true);
            Object result = field.get(builder);
            if (result instanceof Map) {
                return (Map<?, ?>) result;
            }
        } catch (NoSuchFieldException ignored) {
            // Continue to error
        }
        throw new IllegalStateException("Unable to access mappings collection of ConfigMappingProvider.Builder via reflection");
    }
}