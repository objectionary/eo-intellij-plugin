/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.codeInsight.generation.actions.CommentByLineCommentAction;
import com.intellij.testFramework.fixtures.CodeInsightTestFixture;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link org.eolang.jetbrains.EoCommenter}.
 *
 * @since 0.0.5
 */
@ExtendWith(EoFixture.class)
final class EoCommenterTest {

    /**
     * Adds a single-line comment to an uncommented line.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void addsLineComment(final CodeInsightTestFixture fixture) {
        fixture.configureByText(EoFileType.INSTANCE, "<caret>[] > main");
        final CommentByLineCommentAction action = new CommentByLineCommentAction();
        action.actionPerformedImpl(fixture.getProject(), fixture.getEditor());
        Assertions.assertEquals(
            "#[] > main",
            fixture.getEditor().getDocument().getText(),
            "The line must be commented"
        );
    }

    /**
     * Removes the comment added to a line, restoring it as it was.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void removesLineComment(final CodeInsightTestFixture fixture) {
        fixture.configureByText(EoFileType.INSTANCE, "<caret>[] > main");
        final CommentByLineCommentAction action = new CommentByLineCommentAction();
        action.actionPerformedImpl(fixture.getProject(), fixture.getEditor());
        action.actionPerformedImpl(fixture.getProject(), fixture.getEditor());
        Assertions.assertEquals(
            "[] > main",
            fixture.getEditor().getDocument().getText(),
            "The comment must be removed"
        );
    }

    /**
     * Adds a single-line comment to an indented line.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void addsCommentToIndentedLine(final CodeInsightTestFixture fixture) {
        fixture.configureByText(EoFileType.INSTANCE, "  <caret>[] > main");
        final CommentByLineCommentAction action = new CommentByLineCommentAction();
        action.actionPerformedImpl(fixture.getProject(), fixture.getEditor());
        Assertions.assertEquals(
            "#  [] > main",
            fixture.getEditor().getDocument().getText(),
            "The indented line must be commented"
        );
    }

    /**
     * Removes the comment from an indented line, restoring it as it was.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void removesCommentFromIndentedLine(final CodeInsightTestFixture fixture) {
        fixture.configureByText(EoFileType.INSTANCE, "  <caret>[] > main");
        final CommentByLineCommentAction action = new CommentByLineCommentAction();
        action.actionPerformedImpl(fixture.getProject(), fixture.getEditor());
        action.actionPerformedImpl(fixture.getProject(), fixture.getEditor());
        Assertions.assertEquals(
            "  [] > main",
            fixture.getEditor().getDocument().getText(),
            "The comment must be removed from the indented line"
        );
    }
}
