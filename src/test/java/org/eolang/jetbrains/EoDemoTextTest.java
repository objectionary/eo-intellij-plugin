/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.psi.PsiErrorElement;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.CodeInsightTestFixture;
import java.util.Collection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Test that the demo text of the color settings page is valid EO.
 *
 * @since 0.0.0
 */
@ExtendWith(EoFixture.class)
final class EoDemoTextTest {

    /**
     * The demo text must parse without errors.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void hasNoSyntaxErrors(final CodeInsightTestFixture fixture) {
        final Collection<PsiErrorElement> errors = PsiTreeUtil.collectElementsOfType(
            fixture.configureByText(EoFileType.INSTANCE, new EoColorSettingsPage().getDemoText()),
            PsiErrorElement.class
        );
        Assertions.assertTrue(
            errors.isEmpty(),
            String.format("Demo text has syntax errors: %s", errors)
        );
    }
}
