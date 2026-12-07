package com.nexilon.terminal;

import android.content.Context;
import android.content.Intent;

public class TerminalManager {

    private final Context context;

    public TerminalManager(Context context) {
        this.context = context;
    }

    public void execute(String command) {
        Intent intent = new Intent();
        intent.setClassName(
            "com.termux",
            "com.termux.app.RunCommandService"
        );

        intent.setAction("com.termux.RUN_COMMAND");

        intent.putExtra(
            "com.termux.RUN_COMMAND_PATH",
            "/data/data/com.termux/files/usr/bin/bash"
        );

        intent.putExtra(
            "com.termux.RUN_COMMAND_ARGUMENTS",
            new String[]{"-lc", command}
        );

        intent.putExtra(
            "com.termux.RUN_COMMAND_WORKDIR",
            "/data/data/com.termux/files/home"
        );

        intent.putExtra(
            "com.termux.RUN_COMMAND_BACKGROUND",
            false
        );

        context.startService(intent);
    }
}
