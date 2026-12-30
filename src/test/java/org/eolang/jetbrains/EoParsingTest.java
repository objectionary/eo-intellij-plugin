/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.testFramework.fixtures.CodeInsightTestFixture;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests of the EO parser against the test data.
 *
 * @since 0.0.0
 */
@ExtendWith(EoFixture.class)
final class EoParsingTest {

    /**
     * Parses the test data without errors.
     *
     * @param fixture The IntelliJ fixture
     * @todo #30:30min Enable the tests. Since new grammar was added to eolang
     *  need to update antlr4 grammar, remake and refactor parsing tests. Don't
     *  forget to get codecov coverage level up before resolving this task.
     */
    @Test
    void parsesTestData(final CodeInsightTestFixture fixture) {
        fixture.setTestDataPath("src/test/testData_1");
        Assertions.assertNotNull(
            fixture.configureByFile("ParsingTestData.eo"),
            "The parser must not fail on the test data"
        );
        EoParsingChecks.assertSaneParsing(fixture);
        EoParsingChecks.assertMatchesExpectedTree(fixture);
    }
}
