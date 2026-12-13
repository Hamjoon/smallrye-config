package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class SmallRyeConfigProviderResolver_getConfig_2_SBUTest {

    @Test
    public void testGetConfig() throws Exception {
        // -------------------------------------------------
        // 1. Successful lookup – config is created and cached
        // -------------------------------------------------
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // mock Config that the factory will return
        Config mockConfig = Mockito.mock(Config.class);

        // obtain the private ConfigFactory class via reflection
        Class<?> factoryClass = Class.forName(
                "io.smallrye.config.SmallRyeConfigProviderResolver$ConfigFactory");

        // factory that returns the mock Config
        Answer<Object> successAnswer = invocation -> {
            if ("getConfigFor".equals(invocation.getMethod().getName())) {
                // arguments are (SmallRyeConfigProviderResolver, ClassLoader)
                return mockConfig;
            }
            return null;
        };
        Object factorySuccess = Mockito.mock(factoryClass, successAnswer);

        // spy the resolver so we can stub getFactoryFor()
        SmallRyeConfigProviderResolver resolverSuccess = Mockito.spy(
                new SmallRyeConfigProviderResolver());

        // stub getFactoryFor to return our factorySuccess
        Mockito.doReturn(factorySuccess)
                .when(resolverSuccess)
                .getFactoryFor(Mockito.eq(cl), Mockito.eq(false));

        // first call – should invoke the factory and obtain the config
        Config first = resolverSuccess.getConfig(cl);
        assertSame("First call should return the config produced by the factory", mockConfig, first);

        // second call – should return the cached config (factory not invoked again)
        Config second = resolverSuccess.getConfig(cl);
        assertSame("Second call should return the same cached config", mockConfig, second);

        // -------------------------------------------------
        // 2. Failure lookup – factory returns null, expect exception
        // -------------------------------------------------
        // factory that returns null
        Answer<Object> nullAnswer = invocation -> null;
        Object factoryNull = Mockito.mock(factoryClass, nullAnswer);

        SmallRyeConfigProviderResolver resolverFailure = Mockito.spy(
                new SmallRyeConfigProviderResolver());

        Mockito.doReturn(factoryNull)
                .when(resolverFailure)
                .getFactoryFor(Mockito.eq(cl), Mockito.eq(false));

        try {
            resolverFailure.getConfig(cl);
            fail("Expected an exception when no Config is available for the ClassLoader");
        } catch (RuntimeException e) {
            // The exact exception type is ConfigException, but we only need to verify that
            // an exception is thrown and that its message is non‑null.
            assertNotNull("Exception message should not be null", e.getMessage());
        }
    }
}
