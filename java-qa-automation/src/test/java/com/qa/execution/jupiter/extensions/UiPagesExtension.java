package com.qa.execution.jupiter.extensions;

import com.qa.ui.pages.UiPages;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

public final class UiPagesExtension implements ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(UiPagesExtension.class);

    @Override
    public boolean supportsParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        return parameterContext.getParameter().getType() == UiPages.class
                && parameterContext.getDeclaringExecutable() instanceof Method
                && extensionContext.getTestMethod().isPresent();
    }

    @Override
    public Object resolveParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        // Creating UiPages does not start a browser; BrowserSession initializes lazily.
        return extensionContext
                .getStore(NAMESPACE)
                .computeIfAbsent(
                        UiPages.class,
                        key -> new UiPages(BrowserSessionExtension.getOrCreate(extensionContext)),
                        UiPages.class);
    }
}
