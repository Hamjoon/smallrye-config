package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;   // fixed import
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_STest {

    private static final String SECRET_KEY_PROPERTY = "smallrye.config.secret-keys";
    private String originalSecretKeyProperty;

    @Before
    public void setUp() {
        // Preserve any existing value so we can restore it after the test
        originalSecretKeyProperty = System.getProperty(SECRET_KEY_PROPERTY);
        // Configure the interceptor to treat any key containing "password" as secret
        System.setProperty(SECRET_KEY_PROPERTY, "password");
    }

    @After
    public void tearDown() {
        // Restore the original system property (or clear it if it was not set)
        if (originalSecretKeyProperty != null) {
            System.setProperty(SECRET_KEY_PROPERTY, originalSecretKeyProperty);
        } else {
            System.clearProperty(SECRET_KEY_PROPERTY);
        }
    }

    @Test
    public void testGetValue() {
        // Arrange
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);

        final String secretName = "my.password";
        final String secretPlain = "mySuperSecret";
        final String masked = "******";

        // Stub the original ConfigValue
        Mockito.when(originalValue.getName()).thenReturn(secretName);
        Mockito.when(originalValue.getValue()).thenReturn(secretPlain);
        Mockito.when(originalValue.getSourceName()).thenReturn("test-source");
        Mockito.when(originalValue.getSourceOrdinal()).thenReturn(100);
        Mockito.when(originalValue.getPropertyName()).thenReturn(secretName);
        Mockito.when(originalValue.getRawValue()).thenReturn(secretPlain);
        Mockito.when(originalValue.getValueType()).thenReturn(String.class);

        // The context should return the original ConfigValue for the secret key
        Mockito.when(context.getValue(secretName)).thenReturn(originalValue);

        // Act
        ConfigValue result = interceptor.getValue(context, secretName);

        // Assert
        assertNotNull("Resulting ConfigValue must not be null", result);
        // The interceptor should mask the secret value
        assertThat("The value should be masked", result.getValue(), is(masked));
        // The name and source information should be preserved
        assertThat(result.getName(), is(secretName));
        assertThat(result.getSourceName(), is("test-source"));
        assertThat(result.getSourceOrdinal(), is(100));

        // Verify that the interceptor consulted the underlying context
        Mockito.verify(context).getValue(secretName);
    }
}
