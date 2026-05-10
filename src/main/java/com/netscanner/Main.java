package com.netscanner;

import com.netscanner.cli.CommandLineInterface;

/**
 * @author Gabriel
 * @version 1.0.0
 */
public class Main {

    public static void main(String[] args) {
        CommandLineInterface cli = new CommandLineInterface();
        cli.run(args);
    }
}
