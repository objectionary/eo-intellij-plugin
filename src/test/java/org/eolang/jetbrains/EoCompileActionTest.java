/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.notification.Notification;
import com.intellij.notification.Notifications;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.impl.SimpleDataContext;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.testFramework.TestActionEvent;
import com.intellij.testFramework.fixtures.CodeInsightTestFixture;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import org.jetbrains.idea.maven.model.MavenExplicitProfiles;
import org.jetbrains.idea.maven.model.MavenPlugin;
import org.jetbrains.idea.maven.project.MavenProject;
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
     * Notifies when there is no Idea project selected.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void notifiesWhenNoProjectSelected(final CodeInsightTestFixture fixture) {
        final Queue<Notification> captured = new LinkedList<>();
        EoCompileActionTest.listen(captured, null, fixture.getTestRootDisposable());
        new EoCompileAction().actionPerformed(new TestActionEvent(DataContext.EMPTY_CONTEXT));
        Assertions.assertEquals(
            "Select Idea project",
            captured.poll().getContent(),
            "The action must notify about the missing Idea project"
        );
    }

    /**
     * Notifies when the selected Idea project is not a Maven one.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void notifiesWhenProjectWithoutMaven(final CodeInsightTestFixture fixture) {
        final Project project = fixture.getProject();
        final Queue<Notification> captured = new LinkedList<>();
        EoCompileActionTest.listen(captured, project, fixture.getTestRootDisposable());
        new EoCompileAction().actionPerformed(EoCompileActionTest.eventWith(project));
        Assertions.assertEquals(
            String.format("Set up Maven project for %s", project.getName()),
            captured.poll().getContent(),
            "The action must notify about the missing Maven project"
        );
    }

    /**
     * Fails when the Maven project does not configure the EO plugin.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void failsWhenNoEoPlugin(final CodeInsightTestFixture fixture) {
        final MavenProject maven = new MavenProject(
            fixture.addFileToProject("pom.xml", "<project/>").getVirtualFile()
        ) {
            @Override
            public MavenPlugin findPlugin(final String group, final String artifact) {
                return null;
            }
        };
        Assertions.assertEquals(
            "eo-maven-plugin is not configured in your pom.xml, see https://github.com/objectionary/eo/tree/master/eo-maven-plugin",
            Assertions.assertThrows(
                IllegalStateException.class,
                () -> EoCompileAction.plugin(maven)
            ).getMessage(),
            "The action must explain the missing EO plugin"
        );
    }

    /**
     * Runs the versioned register goal of the EO plugin.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void setsRegisterGoal(final CodeInsightTestFixture fixture) {
        Assertions.assertEquals(
            Collections.singletonList("org.eolang:eo-maven-plugin:0.51.0:register"),
            EoCompileAction.parameters(
                new MavenProject(
                    fixture.addFileToProject("pom.xml", "<project/>").getVirtualFile()
                ),
                EoCompileActionTest.plugin(),
                new MavenExplicitProfiles(Collections.emptyList(), Collections.emptyList())
            ).getGoals(),
            "The action must run the versioned register goal of the EO plugin"
        );
    }

    /**
     * Passes explicit Maven profiles to the runner, enabled and disabled.
     *
     * @param fixture The IntelliJ fixture
     */
    @Test
    void passesExplicitProfiles(final CodeInsightTestFixture fixture) {
        Assertions.assertEquals(
            Map.of("eo", true, "green", true, "red", false),
            EoCompileAction.parameters(
                new MavenProject(
                    fixture.addFileToProject("pom.xml", "<project/>").getVirtualFile()
                ),
                EoCompileActionTest.plugin(),
                new MavenExplicitProfiles(
                    Arrays.asList("eo", "green"),
                    Collections.singletonList("red")
                )
            ).getProfilesMap(),
            "The action must pass explicit Maven profiles to the runner"
        );
    }

    private static void listen(
        final Queue<Notification> captured,
        final Project project,
        final Disposable disposable
    ) {
        final Notifications collector = EoCompileActionTest.collector(captured);
        ApplicationManager.getApplication().getMessageBus().connect(disposable)
            .subscribe(Notifications.TOPIC, collector);
        if (project != null) {
            project.getMessageBus().connect(disposable)
                .subscribe(Notifications.TOPIC, collector);
        }
    }

    private static Notifications collector(final Queue<Notification> captured) {
        return new Notifications() {
            @Override
            public void notify(final Notification notification) {
                captured.add(notification);
            }
        };
    }

    private static MavenPlugin plugin() {
        return new MavenPlugin(
            "org.eolang",
            "eo-maven-plugin",
            "0.51.0",
            false,
            false,
            null,
            Collections.emptyList(),
            Collections.emptyList()
        );
    }

    private static AnActionEvent eventWith(final Project project) {
        return new TestActionEvent(
            SimpleDataContext.getSimpleContext(CommonDataKeys.PROJECT, project)
        );
    }
}
