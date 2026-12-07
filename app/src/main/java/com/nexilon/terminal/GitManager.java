package com.nexilon.terminal;

public class GitManager {

    public String getStatusCommand() {
        return "git status";
    }

    public String getUpdateCommand() {
        return "git pull";
    }

    public String getVersionCommand() {
        return "git --version";
    }
}
