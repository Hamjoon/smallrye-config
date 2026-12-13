package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;

class SmallRyeConfigBuilder_getClassLoader_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        builder = null;
    }

    @Test
    void getClassLoader_returnsContextClassLoader_byDefault() {
        // GIVEN – a newly created builder (handled in @BeforeEach)
        // WHEN
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertNotNull(result, "The default class loader should never be null");
        // The default is obtained via SecuritySupport.getContextClassLoader(),
        // which should be the same as the current thread's context class loader.
        assertSame(Thread.currentThread().getContextClassLoader(), result, "The default class loader should be the thread context class loader");
    }

    @Test
    void forClassLoader_overwritesClassLoader() {
        // GIVEN
        ClassLoader customLoader = new URLClassLoader(new URL[0], builder.getClassLoader());
        // WHEN
        SmallRyeConfigBuilder returned = builder.forClassLoader(customLoader);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertSame(builder, returned, "forClassLoader should return the same builder instance");
        assertSame(customLoader, result, "The class loader should be the one supplied to forClassLoader");
    }

    @Test
    void forClassLoader_acceptsCustomSubclass() {
        // GIVEN – an anonymous subclass of ClassLoader
        ClassLoader customSubclassLoader = new ClassLoader(builder.getClassLoader()) {

            @Override
            public String toString() {
                return "customSubclass";
            }
        };
        // WHEN
        builder.forClassLoader(customSubclassLoader);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertSame(customSubclassLoader, result, "The returned ClassLoader should be the custom subclass instance");
    }

    @Test
    void forClassLoader_multipleCalls_lastOneWins() {
        // GIVEN
        ClassLoader first = new URLClassLoader(new URL[0], builder.getClassLoader());
        ClassLoader second = new URLClassLoader(new URL[0], builder.getClassLoader());
        // WHEN
        builder.forClassLoader(first);
        builder.forClassLoader(second);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertSame(second, result, "The second call to forClassLoader should override the first one");
    }

    @Test
    void forClassLoader_repeatedSameLoader_isIdempotent() {
        // GIVEN
        ClassLoader loader = new URLClassLoader(new URL[0], builder.getClassLoader());
        // WHEN
        builder.forClassLoader(loader);
        // repeat with the same instance
        builder.forClassLoader(loader);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertSame(loader, result, "Repeatedly setting the same loader should leave the instance unchanged");
    }

    @Test
    void forClassLoader_acceptsNull_andReturnsNull() {
        // GIVEN – a builder with default (non‑null) loader
        // WHEN
        builder.forClassLoader(null);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertNull(result, "When forClassLoader(null) is called, getClassLoader() must return null");
    }

    @Test
    void forClassLoader_resetToNull_afterNonNull() {
        // GIVEN
        ClassLoader nonNull = new URLClassLoader(new URL[0], builder.getClassLoader());
        builder.forClassLoader(nonNull);
        // WHEN
        builder.forClassLoader(null);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertNull(result, "A subsequent forClassLoader(null) should clear a previously set loader");
    }

    @Test
    void forClassLoader_setNonNullAfterNull() {
        // GIVEN
        // start with null
        builder.forClassLoader(null);
        ClassLoader loader = new URLClassLoader(new URL[0]);
        // WHEN
        builder.forClassLoader(loader);
        ClassLoader result = builder.getClassLoader();
        // THEN
        assertSame(loader, result, "A non‑null loader set after a null value should be stored and returned");
    }
}
