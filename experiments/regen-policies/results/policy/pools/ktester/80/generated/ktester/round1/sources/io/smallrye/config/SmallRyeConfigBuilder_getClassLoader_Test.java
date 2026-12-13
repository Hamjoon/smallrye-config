package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.URLClassLoader;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getClassLoader_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        builder = null;
    }

    @Test
    void defaultClassLoader_isContextClassLoader() {
        // Given – a freshly created builder (already done in @BeforeEach)
        // When
        ClassLoader actual = builder.getClassLoader();
        // Then
        ClassLoader expected = SecuritySupport.getContextClassLoader();
        assertNotNull(actual, "Builder should never return a null ClassLoader");
        assertSame(expected, actual, "Default ClassLoader should be the context ClassLoader");
    }

    @Test
    void forClassLoader_overwritesInternalClassLoader() {
        // Given
        URL[] emptyUrls = new URL[0];
        ClassLoader customLoader = new URLClassLoader(emptyUrls, null);
        // When
        builder.forClassLoader(customLoader);
        ClassLoader actual = builder.getClassLoader();
        // Then
        assertSame(customLoader, actual, "Builder should return the ClassLoader set via forClassLoader()");
    }

    @Test
    void forClassLoader_nullArgument_throwsNullPointerException() {
        // Expect a NPE when a null ClassLoader is supplied.
        assertThrows(NullPointerException.class, () -> builder.forClassLoader(null), "forClassLoader(null) must throw NullPointerException");
    }

    @Test
    void forClassLoader_multipleCalls_lastOneWins() {
        // Given two distinct loaders
        ClassLoader first = new URLClassLoader(new URL[0], null);
        ClassLoader second = new URLClassLoader(new URL[0], null);
        // When calling forClassLoader twice
        builder.forClassLoader(first);
        builder.forClassLoader(second);
        ClassLoader actual = builder.getClassLoader();
        // Then the second loader should be stored
        assertSame(second, actual, "The last forClassLoader call should overwrite the previous ClassLoader");
    }

    @Test
    void classLoader_isUnchanged_afterBuild() {
        // Given a custom loader
        ClassLoader custom = new URLClassLoader(new URL[0], null);
        builder.forClassLoader(custom);
        // When building the configuration
        SmallRyeConfig config = builder.build();
        // Then the builder's ClassLoader must remain unchanged
        assertSame(custom, builder.getClassLoader(), "Builder must retain the supplied ClassLoader after build()");
        assertNotNull(config, "build() should return a non‑null SmallRyeConfig instance");
    }

//     @Test
//     void classLoader_isUnchanged_afterAddingSources() {
//         // Given a custom loader
//         ClassLoader custom = new URLClassLoader(new URL[0], null);
//         builder.forClassLoader(custom);
//         // Mock a ConfigSource (no behaviour needed for this test)
//         ConfigSource mockSource = mock(ConfigSource.class);
//         when(mockSource.getOrdinal()).thenReturn(100);
//         when(mockSource.getName()).thenReturn("mockSource");
//         // When adding a source
//         builder.withSources(mockSource);
//         // Then the ClassLoader should still be the custom one
//         assertSame(custom, builder.getClassLoader(), "Adding sources must not modify the stored ClassLoader");
//     }

    @Test
    void customClassLoaderWithParent_isStoredExactly() {
        // Given a loader with an explicit parent
        ClassLoader parent = Thread.currentThread().getContextClassLoader();
        ClassLoader custom = new URLClassLoader(new URL[0], parent);
        // When setting it on the builder
        builder.forClassLoader(custom);
        ClassLoader actual = builder.getClassLoader();
        // Then the exact instance (including its parent relationship) must be returned
        assertSame(custom, actual, "Builder must store and return the exact ClassLoader instance");
        assertSame(parent, ((URLClassLoader) actual).getParent(), "The stored ClassLoader must preserve its parent relationship");
    }

    @Test
    void forClassLoader_sameInstance_multipleCalls_idempotent() {
        // Given a single loader
        ClassLoader loader = new URLClassLoader(new URL[0], null);
        // When calling forClassLoader repeatedly with the same instance
        builder.forClassLoader(loader);
        builder.forClassLoader(loader);
        builder.forClassLoader(loader);
        ClassLoader actual = builder.getClassLoader();
        // Then the reference must remain the same
        assertSame(loader, actual, "Repeated calls with the same ClassLoader must not change the stored reference");
    }

//     @Test
//     void mockClassLoader_isStoredAndReturned() {
//         // Given a Mockito mock of ClassLoader
//         ClassLoader mockLoader = mock(ClassLoader.class);
//         // When setting the mock on the builder
//         builder.forClassLoader(mockLoader);
//         ClassLoader actual = builder.getClassLoader();
//         // Then the builder should return the same mock instance
//         assertSame(mockLoader, actual, "Builder must accept and return any ClassLoader implementation, including mocks");
//     }
}