package com.qa.execution.jupiter.extensions;

import com.qa.core.cleanup.CleanupRegistry;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

public final class CleanupRegistryExtension implements ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(CleanupRegistryExtension.class);

    @Override
    public boolean supportsParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        return parameterContext.getParameter().getType() == CleanupRegistry.class
                && parameterContext.getDeclaringExecutable() instanceof Method
                && extensionContext.getTestMethod().isPresent();
    }

    @Override
    public Object resolveParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        return getOrCreate(extensionContext);
    }

    static CleanupRegistry getOrCreate(ExtensionContext context) {

        return context.getStore(NAMESPACE)
                .computeIfAbsent(
                        CleanupRegistry.class, key -> new CleanupRegistry(), CleanupRegistry.class);
    }
}
