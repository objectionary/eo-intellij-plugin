/*
 * SPDX-FileCopyrightText: Copyright (c) 2021-2025 Stepan Strunkov
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jetbrains;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.project.Project;
import java.util.Collections;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.idea.maven.execution.MavenRunConfigurationType;
import org.jetbrains.idea.maven.execution.MavenRunnerParameters;
import org.jetbrains.idea.maven.model.MavenExplicitProfiles;
import org.jetbrains.idea.maven.model.MavenPlugin;
import org.jetbrains.idea.maven.project.MavenProject;
import org.jetbrains.idea.maven.project.MavenProjectsManager;
import org.jetbrains.idea.maven.utils.actions.MavenActionUtil;

/**
 * Compile EO sources.
 *
 * @since 1.0
 * @todo #20:30min Make compile action complete adding remaining compile actions
 *  (assemble, transpile etc.)
 */
public final class EoCompileAction extends AnAction {

    /**
     * Ctor.
     */
    public EoCompileAction() {
        super();
    }

    @Override
    public void actionPerformed(@NotNull final AnActionEvent action) {
        try {
            EoCompileAction.performUnsafe(action);
        } catch (final IllegalStateException exception) {
            EoCompileAction.notifyCannotCompile(
                MavenActionUtil.getProject(action.getDataContext()),
                exception.getMessage()
            );
        }
    }

    /**
     * The EO plugin of the given Maven project, failing when the project
     * does not configure it.
     *
     * @param maven The Maven project
     * @return The EO plugin
     */
    static MavenPlugin plugin(final MavenProject maven) {
        final MavenPlugin plugin = maven.findPlugin("org.eolang", "eo-maven-plugin");
        if (plugin == null) {
            throw new IllegalStateException(
                "eo-maven-plugin is not configured in your pom.xml, see https://github.com/objectionary/eo/tree/master/eo-maven-plugin"
            );
        }
        return plugin;
    }

    /**
     * Runner parameters compiling the EO sources of the given Maven project
     * with the given EO plugin, enabling and disabling the given explicit
     * Maven profiles.
     *
     * @param maven The Maven project
     * @param plugin The EO plugin of the project
     * @param profiles Explicit Maven profiles
     * @return Maven runner parameters
     */
    static MavenRunnerParameters parameters(final MavenProject maven, final MavenPlugin plugin,
        final MavenExplicitProfiles profiles) {
        return new MavenRunnerParameters(
            true,
            maven.getDirectory(),
            maven.getFile().getName(),
            Collections.singletonList(
                String.format("org.eolang:eo-maven-plugin:%s:register", plugin.getVersion())
            ),
            profiles.getEnabledProfiles(),
            profiles.getDisabledProfiles()
        );
    }

    private static void performUnsafe(final AnActionEvent action) {
        final DataContext context = action.getDataContext();
        final Project project = MavenActionUtil.getProject(context);
        if (project == null) {
            throw new IllegalStateException("Select Idea project");
        }
        final MavenProject maven = MavenActionUtil.getMavenProject(context);
        if (maven == null) {
            throw new IllegalStateException(
                String.format("Set up Maven project for %s", project.getName())
            );
        }
        final MavenPlugin plugin = EoCompileAction.plugin(maven);
        final MavenProjectsManager manager = MavenActionUtil.getProjectsManager(context);
        if (manager != null) {
            MavenRunConfigurationType.runConfiguration(
                project,
                EoCompileAction.parameters(maven, plugin, manager.getExplicitProfiles()),
                null
            );
        }
    }

    private static void notifyCannotCompile(
        final Project project, final String reason
    ) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("System Messages")
            .createNotification("Cannot compile EO", reason, NotificationType.WARNING)
            .notify(project);
    }
}
