package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_forClassLoader_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary
        builder = null;
    }

    @Test
    void forClassLoader_shouldReplaceClassLoader() {
        // given: a distinct ClassLoader instance
        ClassLoader customClassLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };
        // when: the builder is instructed to use this ClassLoader
        SmallRyeConfigBuilder result = builder.forClassLoader(customClassLoader);
        // then: the builder returns itself (fluent API) and the internal class loader is updated
        assertSame(builder, result, "forClassLoader should return the same builder instance");
        assertSame(customClassLoader, builder.getClassLoader(), "Builder's class loader should be the one supplied to forClassLoader");
    }

    @Test
    void forClassLoader_acceptsNull_andStoresIt() {
        // when: null is passed
        SmallRyeConfigBuilder result = builder.forClassLoader(null);
        // then: the builder still returns itself and stores null
        assertSame(builder, result);
        assertNull(builder.getClassLoader(), "Builder's class loader should be null after passing null");
    }

    @Test
    void forClassLoader_multipleCalls_lastOneWins() {
        ClassLoader loader1 = new ClassLoader(this.getClass().getClassLoader()) {
        };
        ClassLoader loader2 = new ClassLoader(this.getClass().getClassLoader()) {
        };
        // first call
        builder.forClassLoader(loader1);
        assertSame(loader1, builder.getClassLoader(), "First loader should be stored");
        // second call overwrites the first
        builder.forClassLoader(loader2);
        assertSame(loader2, builder.getClassLoader(), "Second loader should replace the first one");
    }

    @Test
    void forClassLoader_isFluent_whenChainedWithOtherMethods() {
        ClassLoader custom = new ClassLoader(this.getClass().getClassLoader()) {
        };
        // chain with another builder method (withDefaultValue) after forClassLoader
        builder.forClassLoader(custom).withDefaultValue("my.prop", "myValue");
        assertSame(custom, builder.getClassLoader(), "Class loader should remain unchanged after further chaining");
        assertEquals("myValue", builder.getDefaultValues().get("my.prop"), "Default values added before/after forClassLoader must be preserved");
    }

    @Test
    void forClassLoader_doesNotAffectDefaultValues() {
        // arrange: add a default value before changing the class loader
        builder.withDefaultValue("my.prop", "myValue");
        ClassLoader custom = new ClassLoader(this.getClass().getClassLoader()) {
        };
        builder.forClassLoader(custom);
        // assert: default values are still present
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(1, defaults.size(), "Default values map size should remain unchanged");
        assertEquals("myValue", defaults.get("my.prop"));
    }

    @Test
    void forClassLoader_doesNotAffectAddedConfigSources() {
        // arrange: add a mock ConfigSource
        ConfigSource mockSource = mock(ConfigSource.class);
        // No stubbing needed; the builder only stores the reference
        builder.withSources(mockSource);
        ClassLoader custom = new ClassLoader(this.getClass().getClassLoader()) {
        };
        builder.forClassLoader(custom);
        // assert: the previously added source is still present
        assertTrue(builder.getSources().contains(mockSource), "ConfigSources added before forClassLoader must be retained");
    }

    @Test
    void forClassLoader_nullCanBeOverwrittenByNonNull() {
        // first set null
        builder.forClassLoader(null);
        assertNull(builder.getClassLoader());
        // then set a real loader
        ClassLoader nonNull = new ClassLoader(this.getClass().getClassLoader()) {
        };
        builder.forClassLoader(nonNull);
        assertSame(nonNull, builder.getClassLoader(), "A non‑null ClassLoader should overwrite a previously set null value");
    }

    @Test
    void forClassLoader_idempotentWhenSameLoaderSuppliedTwice() {
        ClassLoader same = new ClassLoader(this.getClass().getClassLoader()) {
        };
        builder.forClassLoader(same);
        ClassLoader afterFirst = builder.getClassLoader();
        builder.forClassLoader(same);
        ClassLoader afterSecond = builder.getClassLoader();
        assertSame(same, afterFirst);
        assertSame(same, afterSecond);
        assertSame(afterFirst, afterSecond, "Supplying the same ClassLoader repeatedly should not change the internal reference");
    }

    @Test
    void forClassLoader_withDefaultContextClassLoaderLeavesStateUnchanged() {
        // The builder is initialised with SecuritySupport.getContextClassLoader()
        ClassLoader defaultLoader = SecuritySupport.getContextClassLoader();
        // invoking with the same loader should keep the reference equal
        builder.forClassLoader(defaultLoader);
        assertSame(defaultLoader, builder.getClassLoader(), "Providing the default context ClassLoader should not alter the stored reference");
    }
}
