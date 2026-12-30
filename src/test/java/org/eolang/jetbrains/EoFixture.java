/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.testFramework.EdtTestUtil;
import com.intellij.testFramework.TestApplicationManager;
import com.intellij.testFramework.fixtures.CodeInsightTestFixture;
import com.intellij.testFramework.fixtures.IdeaTestFixtureFactory;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.InvocationInterceptor.Invocation;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

/**
 * JUnit 5 extension running IntelliJ Platform fixtures.
 *
 * <p>It boots the test application once per JVM and provides a fresh
 * {@link CodeInsightTestFixture} to every test method that declares it
 * as a parameter. Every test method is invoked on the event dispatch
 * thread, as the legacy JUnit runner of the IntelliJ test framework
 * used to do. The fixture is torn down when the test method
 * finishes.</p>
 *
 * @since 0.0.5
 */
public final class EoFixture implements BeforeAllCallback, BeforeEachCallback,
    AfterEachCallback, ParameterResolver, InvocationInterceptor {

    /**
     * Namespace keeping the per-test fixture in the JUnit store.
     */
    private static final Namespace NAMESPACE = Namespace.create(EoFixture.class);

    /**
     * Ctor.
     */
    public EoFixture() {
        // There is no state to initialize
    }

    @Override
    public void beforeAll(final ExtensionContext context) {
        TestApplicationManager.getInstance();
    }

    @Override
    public void beforeEach(final ExtensionContext context) throws Exception {
        final IdeaTestFixtureFactory factory = IdeaTestFixtureFactory.getFixtureFactory();
        final CodeInsightTestFixture fixture = factory.createCodeInsightFixture(
            factory.createLightFixtureBuilder(null, context.getDisplayName()).getFixture()
        );
        fixture.setUp();
        context.getStore(EoFixture.NAMESPACE).put(CodeInsightTestFixture.class, fixture);
    }

    @Override
    public void afterEach(final ExtensionContext context) throws Exception {
        final Object kept = context.getStore(EoFixture.NAMESPACE)
            .remove(CodeInsightTestFixture.class);
        if (kept != null) {
            ((CodeInsightTestFixture) kept).tearDown();
        }
    }

    @Override
    public void interceptTestMethod(
        final Invocation<Void> invocation,
        final ReflectiveInvocationContext<Method> method,
        final ExtensionContext context
    ) throws Throwable {
        EdtTestUtil.runInEdtAndWait(invocation::proceed);
    }

    @Override
    public boolean supportsParameter(final ParameterContext params, final ExtensionContext ctx) {
        return params.getParameter().getType() == CodeInsightTestFixture.class;
    }

    @Override
    public Object resolveParameter(final ParameterContext params, final ExtensionContext ctx) {
        return ctx.getStore(EoFixture.NAMESPACE).get(CodeInsightTestFixture.class);
    }
}
