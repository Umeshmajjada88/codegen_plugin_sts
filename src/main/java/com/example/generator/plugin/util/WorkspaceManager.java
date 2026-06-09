package com.example.generator.plugin.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class WorkspaceManager {

    public Path createWorkspace(
            String projectName)
            throws Exception {

        Path workspace = Paths.get("workspace");

        Files.createDirectories(
                workspace);

        Path serviceWorkspace = workspace.resolve(
                projectName);

        Files.createDirectories(
                serviceWorkspace);

        Path springProject = serviceWorkspace.resolve(
                projectName);

        Files.createDirectories(
                springProject);

        return springProject;
    }
}