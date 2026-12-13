package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock ConfigSourceInterceptorContext that will
        // return a ConfigValue for any requested name.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // regular (non‑secret) config value
        ConfigValue regularValue = Mockito.mock(ConfigValue.class);
        Mockito.when(regularValue.getName()).thenReturn("regular.key");
        Mockito.when(regularValue.getValue()).thenReturn("regularValue");
        Mockito.when(context.getValue("regular.key")).thenReturn(regularValue);

        // secret config value
        ConfigValue secretValue = Mockito.mock(ConfigValue.class);
        Mockito.when(secretValue.getName()).thenReturn("my.secret");
        Mockito.when(secretValue.getValue()).thenReturn("actualSecret");
        Mockito.when(context.getValue("my.secret")).thenReturn(secretValue);

        // -----------------------------------------------------------------
        // Arrange – instantiate the interceptor and inject a secret‑key set
        // containing only "my.secret".
        // -----------------------------------------------------------------
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // The interceptor keeps its secret‑keys in a private field named "secretKeys".
        // Use reflection to set it for the purpose of the test.
        Field secretKeysField = SecretKeysConfigSourceInterceptor.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        Set<String> secretKeys = Collections.singleton("my.secret");
        secretKeysField.set(interceptor, secretKeys);

        // -----------------------------------------------------------------
        // Act – invoke getValue for a regular key and for a secret key.
        // -----------------------------------------------------------------
        ConfigValue resultRegular = interceptor.getValue(context, "regular.key");
        ConfigValue resultSecret = interceptor.getValue(context, "my.secret");

        // -----------------------------------------------------------------
        // Assert – non‑secret values are returned unchanged.
        // -----------------------------------------------------------------
        assertNotNull(resultRegular);
        assertThat(resultRegular.getName(), is("regular.key"));
        assertThat(resultRegular.getValue(), is("regularValue"));

        // -----------------------------------------------------------------
        // Assert – secret values are masked using the message from ConfigMessages.
        // -----------------------------------------------------------------
        assertNotNull(resultSecret);
        assertThat(resultSecret.getName(), is("my.secret"));
        // The interceptor replaces the actual secret with the masked placeholder.
        assertThat(resultSecret.getValue(), is(ConfigMessages.msg.secretValueMasked()));
    }
}

/**
 * Minimal stub of the MicroProfile {@code ConfigSourceInterceptorContext}
 * used only for compilation of the test.
 */
interface ConfigSourceInterceptorContext {
    ConfigValue getValue(String name);
}

/**
 * Minimal stub of the MicroProfile {@code ConfigValue} used only for
 * compilation of the test. It is defined as an interface so that Mockito
 * can create mock instances of it.
 */
interface ConfigValue {
    String getName();

    String getValue();
}
