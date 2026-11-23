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
import java.util.function.Consumer;

/**
 * Runs the castle-tools bsp.rb script.
 *
 * @author JPEXS
 */
public final class CastleToolsBsp {

    private static final int MAX_OUTPUT_LINES = 200;

    private CastleToolsBsp() {
    }

    /**
     * bsp.rb options.
     */
    public static final class Options {

        private final String name;

        private final boolean auto;

        private final boolean vanilla;

        private final boolean unbalanced;

        private final boolean brec;

        public Options(String name, boolean auto, boolean vanilla, boolean unbalanced, boolean brec) {
            this.name = name;
            this.auto = auto;
            this.vanilla = vanilla;
            this.unbalanced = unbalanced;
            this.brec = brec;
        }

        public String getName() {
            return name;
        }

        public boolean isAuto() {
            return auto;
        }

        public boolean isVanilla() {
            return vanilla;
        }

        public boolean isUnbalanced() {
            return unbalanced;
        }

        public boolean isBrec() {
            return brec;
        }
    }

    /**
     * bsp.rb result.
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
     * Builds the bsp.rb command line.
     *
     * @param castleToolsPath castle-tools repository path
     * @param inputFile Input SWF file
     * @param outputDir Output directory
     * @param options Script options
     * @return Command line
     */
    public static List<String> buildCommand(String castleToolsPath, String inputFile, String outputDir, Options options) {
        List<String> command = new ArrayList<>();
        command.add("ruby");
        command.add(new File(castleToolsPath, "bsp.rb").getAbsolutePath());
        command.add("--name");
        command.add(options.getName());
        if (options.isAuto()) {
            command.add("--auto");
        }
        if (options.isVanilla()) {
            command.add("--vanilla");
        }
        if (options.isUnbalanced()) {
            command.add("--unbalanced");
        }
        if (options.isBrec()) {
            command.add("--brec");
        }
        command.add(inputFile);
        command.add(outputDir);
        return command;
    }

    /**
     * Runs a bsp.rb command and waits for it to finish.
     *
     * @param command Command line
     * @return Result with the exit code and the captured output
     * @throws IOException On I/O error
     * @throws InterruptedException On interrupt
     */
    /**
     * Runs a bsp.rb command and waits for it to finish.
     *
     * @param command Command line
     * @param processListener Listener called with the started process, may be
     * null
     * @return Result with the exit code and the captured output
     * @throws IOException On I/O error
     * @throws InterruptedException On interrupt
     */
    public static Result execute(List<String> command, Consumer<Process> processListener) throws IOException, InterruptedException {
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
