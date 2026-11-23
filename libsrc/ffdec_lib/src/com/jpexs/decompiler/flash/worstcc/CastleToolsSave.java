/*
 *  Copyright (C) 2010-2026 JPEXS, All rights reserved.
 * 
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3.0 of the License, or (at your option) any later version.
 * 
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library.
 */
package com.jpexs.decompiler.flash.worstcc;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Saves a SWF into the Castle Crashers game with castle-tools scripts. It runs
 * syncScripts.rb and then compile.rb.
 *
 * @author JPEXS
 */
public final class CastleToolsSave {

    private static final int MAX_OUTPUT_LINES = 200;

    private CastleToolsSave() {
    }

    /**
     * Script run result.
     */
    public static final class Result {

        private final int exitCode;

        private final List<String> output;

        public Result(int exitCode, List<String> output) {
            this.exitCode = exitCode;
            this.output = Collections.unmodifiableList(output);
        }

        public int getExitCode() {
            return exitCode;
        }

        public List<String> getOutput() {
            return output;
        }
    }

    /**
     * Builds the syncScripts.rb command line.
     *
     * @param castleToolsPath castle-tools repository path
     * @param inputFile Input SWF file
     * @param scriptsPath Scripts directory
     * @param skipStructure Skip the script structure sync
     * @return Command line
     */
    public static List<String> buildSyncCommand(String castleToolsPath, String inputFile, String scriptsPath, boolean skipStructure) {
        List<String> command = new ArrayList<>();
        command.add("ruby");
        command.add(new File(castleToolsPath, "syncScripts.rb").getAbsolutePath());
        if (skipStructure) {
            command.add("--skipStructure");
        }
        command.add(inputFile);
        command.add(scriptsPath);
        return command;
    }

    /**
     * Builds the compile.rb command line.
     *
     * @param castleToolsPath castle-tools repository path
     * @param inputFile Input SWF file
     * @param gameDataPath Castle Crashers data directory
     * @return Command line
     */
    public static List<String> buildCompileCommand(String castleToolsPath, String inputFile, String gameDataPath) {
        List<String> command = new ArrayList<>();
        command.add("ruby");
        command.add(new File(castleToolsPath, "compile.rb").getAbsolutePath());
        command.add(inputFile);
        command.add(gameDataPath);
        return command;
    }

    /**
     * Gets the pak file that compile.rb creates for an input SWF.
     *
     * @param inputFile Input SWF file
     * @param gameDataPath Castle Crashers data directory
     * @return Pak file destination
     */
    public static File getPakFile(String inputFile, String gameDataPath) {
        String fileName = new File(inputFile).getName();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex >= 0) {
            fileName = fileName.substring(0, dotIndex);
        }
        fileName = fileName.toLowerCase(Locale.ROOT) + ".pak";
        String subDirectory;
        if (fileName.contains("level")) {
            subDirectory = "levels";
        } else if (fileName.contains("bsp")) {
            subDirectory = "bsps";
        } else {
            subDirectory = "game";
        }
        return new File(new File(gameDataPath), subDirectory + File.separator + fileName);
    }

    /**
     * Runs syncScripts.rb and then compile.rb.
     *
     * @param castleToolsPath castle-tools repository path
     * @param inputFile Input SWF file
     * @param scriptsPath Scripts directory
     * @param gameDataPath Castle Crashers data directory
     * @param skipStructure Skip the script structure sync
     * @param processListener Listener called with the started process, may be
     * null
     * @return Result of the first failing script, or of compile.rb
     * @throws IOException On I/O error
     * @throws InterruptedException On interrupt
     */
    public static Result save(String castleToolsPath, String inputFile, String scriptsPath, String gameDataPath,
            boolean skipStructure, Consumer<Process> processListener) throws IOException, InterruptedException {
        Result syncResult = execute(buildSyncCommand(castleToolsPath, inputFile, scriptsPath, skipStructure), processListener);
        if (syncResult.getExitCode() != 0) {
            return syncResult;
        }
        return execute(buildCompileCommand(castleToolsPath, inputFile, gameDataPath), processListener);
    }

    private static Result execute(List<String> command, Consumer<Process> processListener) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        if (processListener != null) {
            processListener.accept(process);
        }
        List<String> output = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.add(line);
                if (output.size() > MAX_OUTPUT_LINES) {
                    output.remove(0);
                }
            }
        }
        return new Result(process.waitFor(), output);
    }
}
