package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;

class SmallRyeConfigBuilder_forClassLoader_Test {

    private SmallRyeConfigBuilder builder;

    // Simple custom subclass used in the corresponding test case
    static class MyClassLoader extends ClassLoader {
        // No additional behaviour required for the test
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void forClassLoader_shouldReturnSameBuilder_andSetClassLoader() {
        // given
        ClassLoader customClassLoader = new ClassLoader() {
        };
        // when
        SmallRyeConfigBuilder returned = builder.forClassLoader(customClassLoader);
        // then
        assertSame(builder, returned, "forClassLoader should return the same builder instance");
        assertEquals(customClassLoader, builder.getClassLoader(), "Builder's classLoader should be the one supplied to forClassLoader");
    }

    @Test
    void forClassLoader_withNull_shouldAllowNullClassLoader() {
        // given
        ClassLoader nullClassLoader = null;
        // when
        SmallRyeConfigBuilder returned = builder.forClassLoader(nullClassLoader);
        // then
        assertSame(builder, returned, "forClassLoader should return the same builder instance even when null");
        assertNull(builder.getClassLoader(), "Builder's classLoader should be null when null is supplied");
    }

    @Test
    void basicFunctionality_nonNullUrlClassLoader() throws Exception {
        // given: a URLClassLoader with no URLs (still a valid non‑null instance)
        URLClassLoader urlClassLoader = new URLClassLoader(new URL[0]);
        // when
        SmallRyeConfigBuilder returned = builder.forClassLoader(urlClassLoader);
        // then
        assertSame(builder, returned, "Method should return the same builder for fluent usage");
        assertSame(urlClassLoader, builder.getClassLoader(), "getClassLoader() must return the exact URLClassLoader instance supplied");
    }

    @Test
    void methodChaining_overwriteClassLoader() throws Exception {
        // given: first set to the thread context class loader
        ClassLoader first = Thread.currentThread().getContextClassLoader();
        // second: a distinct URLClassLoader
        ClassLoader second = new URLClassLoader(new URL[0]);
        // when: call twice
        builder.forClassLoader(first);
        SmallRyeConfigBuilder returned = builder.forClassLoader(second);
        // then
        assertSame(builder, returned, "Each call should return the same builder instance");
        assertSame(second, builder.getClassLoader(), "The second call must overwrite the previous class loader");
    }

    @Test
    void defaultClassLoaderVerification() {
        // given: a newly created builder (no forClassLoader call yet)
        ClassLoader expected = SecuritySupport.getContextClassLoader();
        // when
        ClassLoader actual = builder.getClassLoader();
        // then
        assertSame(expected, actual, "A new builder should be initialised with the context ClassLoader from SecuritySupport");
    }

    @Test
    void overwriteWithIdenticalInstance() {
        // given: obtain the thread context class loader
        ClassLoader ctx = Thread.currentThread().getContextClassLoader();
        // when: call forClassLoader twice with the same reference
        builder.forClassLoader(ctx);
        SmallRyeConfigBuilder returned = builder.forClassLoader(ctx);
        // then
        assertSame(builder, returned, "Method should continue to return the same builder");
        assertSame(ctx, builder.getClassLoader(), "The class loader reference should remain unchanged after overwriting with the same instance");
    }

    @Test
    void customClassLoaderSubclassHandling() {
        // given: an instance of a user‑defined ClassLoader subclass
        MyClassLoader myLoader = new MyClassLoader();
        // when
        SmallRyeConfigBuilder returned = builder.forClassLoader(myLoader);
        // then
        assertSame(builder, returned, "Builder instance should be returned for chaining");
        assertSame(myLoader, builder.getClassLoader(), "Builder must store the custom ClassLoader subclass without alteration");
    }

    @Test
    void interactionWithOtherBuilderConfiguration() {
        // given: toggle an unrelated flag
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: flag should be false before test");
        // when: set a new class loader
        ClassLoader cl = new URLClassLoader(new URL[0]);
        SmallRyeConfigBuilder returned = builder.forClassLoader(cl);
        // then: class loader updated and flag unchanged
        assertSame(builder, returned, "Method should still return the same builder");
        assertSame(cl, builder.getClassLoader(), "Class loader must be set to the supplied instance");
        assertFalse(builder.isAddDefaultSources(), "Changing the class loader must not affect other configuration flags");
    }
}
