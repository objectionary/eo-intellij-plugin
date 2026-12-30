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
 * Tests of the EO parser against the test data with comments.
 *
 * @since 0.0.0
 */
@ExtendWith(EoFixture.class)
final class EoParsingCommentsTest {

    /**
     * Parses the test data with comments without errors.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void parsesTestData(final CodeInsightTestFixture fixture) {
        fixture.setTestDataPath("src/test/testData_2");
        Assertions.assertNotNull(
            fixture.configureByFile("ParsingTestData.eo"),
            "The parser must not fail on the test data with comments"
        );
        EoParsingChecks.assertSaneParsing(fixture);
        EoParsingChecks.assertMatchesExpectedTree(fixture);
    }
}
