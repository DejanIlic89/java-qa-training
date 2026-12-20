package com.qa.extensions;

import com.qa.cleanup.CleanupRegistry;
import com.qa.config.ConfigLoader;
import com.qa.ui.browser.BrowserSession;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

public final class BrowserSessionExtension implements ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(BrowserSessionExtension.class);

    @Override
    public boolean supportsParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        return parameterContext.getParameter().getType() == BrowserSession.class
                && parameterContext.getDeclaringExecutable() instanceof Method
                && extensionContext.getTestMethod().isPresent();
    }

    @Override
    public Object resolveParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        CleanupRegistry cleanup = CleanupRegistryExtension.getOrCreate(extensionContext);

        return extensionContext
                .getStore(NAMESPACE)
                .computeIfAbsent(
                        BrowserSession.class,
                        key -> new BrowserSession(cleanup, ConfigLoader.load().ui()),
                        BrowserSession.class);
    }
}
