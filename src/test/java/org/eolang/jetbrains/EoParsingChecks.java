/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.lang.ASTNode;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiRecursiveElementWalkingVisitor;
import com.intellij.psi.impl.source.tree.ForeignLeafPsiElement;
import com.intellij.testFramework.ParsingTestCase;
import com.intellij.testFramework.fixtures.CodeInsightTestFixture;
import org.junit.jupiter.api.Assertions;

/**
 * Sanity checks for parsed EO test data, preserving the checks the legacy
 * {@link ParsingTestCase} doTest routine performed.
 *
 * @since 0.0.5
 */
final class EoParsingChecks {

    /**
     * Ctor.
     */
    private EoParsingChecks() {
    }

    /**
     * Asserts that the parsed file keeps its text consistent with the
     * document, survives a full reparse with the same tree, and exposes
     * consistent text ranges across the whole tree.
     *
     * @param fixture The IntelliJ fixture holding the parsed file
     */
    static void assertSaneParsing(final CodeInsightTestFixture fixture) {
        final PsiFile file = fixture.getFile();
        final Document document = file.getViewProvider().getDocument();
        Assertions.assertNotNull(document, "The document must be provided for the parsed file");
        Assertions.assertEquals(
            file.getText(),
            document.getText(),
            "document text mismatch"
        );
        for (final PsiFile root : file.getViewProvider().getAllFiles()) {
            Assertions.assertEquals(
                root.getViewProvider().getContents().toString(),
                root.getText(),
                "psi text mismatch"
            );
            ParsingTestCase.ensureParsed(root);
            ParsingTestCase.ensureCorrectReparse(root);
            checkRangeConsistency(root);
        }
    }

    /**
     * Asserts that the full PSI tree of the parsed file matches the expected
     * tree stored in the test data directory of the fixture.
     *
     * @param fixture The IntelliJ fixture holding the parsed file
     */
    static void assertMatchesExpectedTree(final CodeInsightTestFixture fixture) {
        ParsingTestCase.doCheckResult(
            fixture.getTestDataPath(),
            fixture.getFile(),
            true,
            "ParsingTestData",
            false,
            true
        );
    }

    /**
     * Walks the whole tree and validates that every node reports consistent
     * offsets and text against its parent and the file.
     *
     * @param file The parsed file
     * @checkstyle ProtectedMethodInFinalClassCheck (50 lines)
     */
    private static void checkRangeConsistency(final PsiFile file) {
        file.accept(
            new PsiRecursiveElementWalkingVisitor() {
                @Override
                public void visitElement(final PsiElement element) {
                    if (!(element instanceof ForeignLeafPsiElement)) {
                        try {
                            ensureNodeRangeConsistency(element, file);
                        } catch (final RuntimeException | AssertionError error) {
                            throw new AssertionError(
                                "In " + element + " of " + element.getClass(),
                                error
                            );
                        }
                    }
                    super.visitElement(element);
                }
            }
        );
    }

    /**
     * Validates that children of the given node cover it without gaps or
     * overlaps.
     *
     * @param parent The parent element
     * @param root The parsed file
     */
    private static void ensureNodeRangeConsistency(
        final PsiElement parent,
        final PsiFile root
    ) {
        final int parentOffset = parent.getTextRange().getStartOffset();
        int childOffset = 0;
        ASTNode child = parent.getNode().getFirstChildNode();
        if (child != null) {
            while (child != null) {
                final int childLength = checkChildRangeConsistency(
                    root,
                    parentOffset,
                    childOffset,
                    child
                );
                childOffset += childLength;
                child = child.getTreeNext();
            }
            Assertions.assertEquals(childOffset, parent.getTextLength());
        }
    }

    /**
     * Validates the offsets and the text of a single child node.
     *
     * @param root The parsed file
     * @param parentOffset The start offset of the parent in the file
     * @param childOffset The expected start offset of the child in the parent
     * @param child The child node
     * @return The text length of the child
     */
    private static int checkChildRangeConsistency(
        final PsiFile root,
        final int parentOffset,
        final int childOffset,
        final ASTNode child
    ) {
        Assertions.assertEquals(child.getStartOffsetInParent(), childOffset);
        Assertions.assertEquals(child.getStartOffset(), childOffset + parentOffset);
        final int childLength = child.getTextLength();
        Assertions.assertEquals(
            TextRange.from(childOffset + parentOffset, childLength),
            child.getTextRange()
        );
        if (!(child.getPsi() instanceof ForeignLeafPsiElement)) {
            Assertions.assertEquals(
                child.getTextRange().substring(root.getText()),
                child.getText()
            );
        }
        return childLength;
    }
}
