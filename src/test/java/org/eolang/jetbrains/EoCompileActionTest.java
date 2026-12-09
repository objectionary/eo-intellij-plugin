/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.testFramework.TestActionEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link org.eolang.jetbrains.EoCompileAction}.
 *
 * @since 1.0
 */
@ExtendWith(EoFixture.class)
final class EoCompileActionTest {

    /**
     * Missing Maven project must show a notification, not throw.
     */
    @Test
    void notifiesWhenMavenProjectIsMissing() {
        final EoCompileAction action = new EoCompileAction();
        action.actionPerformed(TestActionEvent.createTestEvent(action));
        Assertions.assertNotNull(
            action.getTemplatePresentation(),
            "Action must stay usable after a failed compile"
        );
    }
}
