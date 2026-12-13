package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getMappingsBuilder_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Minimal stub for the {@code SecretKeysHandler} interface.
     * The real interface is part of the SmallRye Config API; we only need a mock,
     * but defining the type here avoids compilation issues if the interface is not
     * on the test classpath.
     */
    interface SecretKeysHandler {
        // No methods needed for the current tests.
    }

    /**
     * Dummy class used as a placeholder for {@code withMapping(...)} calls.
     */
    static class DummyMapping {
        // No content required; the class merely needs to exist.
    }

    /**
     * Executed before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Executed after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    /**
     * Verify that {@code getMappingsBuilder()} never returns {@code null}.
     */
    @Test
    void getMappingsBuilder_ShouldReturnNonNullInstance() {
        // when
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilder = builder.getMappingsBuilder();
        // then
        assertNotNull(mappingsBuilder, "MappingBuilder should not be null");
    }

    /**
     * Verify that repeated calls on the same builder return the same instance.
     */
    @Test
    void getMappingsBuilder_ShouldReturnSameInstanceOnRepeatedCalls() {
        // when
        SmallRyeConfigBuilder.MappingBuilder firstCall = builder.getMappingsBuilder();
        SmallRyeConfigBuilder.MappingBuilder secondCall = builder.getMappingsBuilder();
        // then
        assertSame(firstCall, secondCall, "Multiple calls on the same SmallRyeConfigBuilder must return the identical MappingBuilder instance");
    }

    /**
     * Verify that two distinct builders have distinct MappingBuilder instances.
     */
    @Test
    void getMappingsBuilder_DifferentBuildersShouldHaveDistinctInstances() {
        // given
        SmallRyeConfigBuilder anotherBuilder = new SmallRyeConfigBuilder();
        // when
        SmallRyeConfigBuilder.MappingBuilder builderMappings = builder.getMappingsBuilder();
        SmallRyeConfigBuilder.MappingBuilder anotherMappings = anotherBuilder.getMappingsBuilder();
        // then
        assertNotSame(builderMappings, anotherMappings, "Each SmallRyeConfigBuilder must own its own MappingBuilder instance");
    }

    @Test
    void getMappingsBuilder_AfterWithDefaultValue_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withDefaultValue("some.key", "someValue");
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withDefaultValue()");
    }

    @Test
    void getMappingsBuilder_AfterBuild_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        // Build the configuration – this may internally use the MappingBuilder,
        // but must not replace it.
        builder.build();
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after build()");
    }

    @Test
    void getMappingsBuilder_AfterWithMapping_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withMapping(DummyMapping.class);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withMapping(Class)");
    }

    @Test
    void getMappingsBuilder_AfterWithMapping_WithPrefix_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withMapping(DummyMapping.class, "custom.prefix");
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withMapping(Class, String)");
    }

    @Test
    void getMappingsBuilder_AfterWithMappingIgnore_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withMappingIgnore("some.path");
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withMappingIgnore()");
    }

    @Test
    void getMappingsBuilder_AfterWithProfile_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withProfile("dev");
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withProfile()");
    }

    @Test
    void getMappingsBuilder_AfterWithProfiles_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withProfiles(Arrays.asList("dev", "test"));
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withProfiles()");
    }

    @Test
    void getMappingsBuilder_AfterWithSources_Varargs_ShouldRemainSame(@Mock ConfigSource dummySource) {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withSources(dummySource);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withSources(ConfigSource...)");
    }

    @Test
    void getMappingsBuilder_AfterWithSources_Collection_ShouldRemainSame(@Mock ConfigSource source1, @Mock ConfigSource source2) {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        List<ConfigSource> list = Arrays.asList(source1, source2);
        builder.withSources(list);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withSources(Collection)");
    }

    @Test
    void getMappingsBuilder_AfterWithSources_Provider_ShouldRemainSame(@Mock ConfigSourceProvider provider) {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withSources(provider);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withSources(ConfigSourceProvider)");
    }

    @Test
    void getMappingsBuilder_AfterSetAddDefaultSources_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.setAddDefaultSources(false);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after setAddDefaultSources()");
    }

    @Test
    void getMappingsBuilder_AfterSetAddDiscoveredConverters_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.setAddDiscoveredConverters(false);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after setAddDiscoveredConverters()");
    }

    @Test
    void getMappingsBuilder_AfterForClassLoader_ShouldRemainSame() {
        ClassLoader customCl = Thread.currentThread().getContextClassLoader();
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.forClassLoader(customCl);
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after forClassLoader()");
    }

    @Test
    void getMappingsBuilder_AfterWithSecretKeys_ShouldRemainSame() {
        SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
        builder.withSecretKeys("my.secret");
        SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
        assertSame(before, after, "MappingBuilder must stay unchanged after withSecretKeys()");
    }

//     @Test
//     void getMappingsBuilder_AfterWithSecretKeysHandlers_ShouldRemainSame(@Mock SecretKeysHandler handler) {
//         SmallRyeConfigBuilder.MappingBuilder before = builder.getMappingsBuilder();
//         // The builder method accepts var‑args, so passing a single mock works fine.
//         builder.withSecretKeysHandlers(handler);
//         SmallRyeConfigBuilder.MappingBuilder after = builder.getMappingsBuilder();
//         assertSame(before, after, "MappingBuilder must stay unchanged after withSecretKeysHandlers()");
//     }
}