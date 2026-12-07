package com.nexilon.terminal;

public class ShellManager {

    public boolean isValid(String command) {
        return command != null && !command.trim().isEmpty();
    }

    public String clean(String command) {
        return command == null ? "" : command.trim();
    }
}
