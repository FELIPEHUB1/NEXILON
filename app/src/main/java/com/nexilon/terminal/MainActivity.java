package com.nexilon.terminal;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

public class MainActivity extends Activity {

    private LinearLayout root;
    private LinearLayout history;
    private EditText commandInput;
    private ScrollView scroll;
    private TerminalManager terminal;
    private ShellManager shell;

    private final int BG = Color.rgb(9, 11, 20);
    private final int SURFACE = Color.rgb(18, 22, 41);
    private final int PURPLE = Color.rgb(139, 92, 246);
    private final int BLUE = Color.rgb(56, 189, 248);
    private final int WHITE = Color.rgb(241, 245, 249);
    private final int MUTED = Color.rgb(148, 163, 184);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        terminal = new TerminalManager(this);
        shell = new ShellManager();

        buildInterface();
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private void buildInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 12);
        root.setBackgroundColor(BG);

        // Cabeçalho
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(18, 18, 18, 18);
        header.setBackground(background(SURFACE, 22));

        TextView logo = text("NEXILON", 27, WHITE);
        logo.setTypeface(null, Typeface.BOLD);

        TextView subtitle = text(
            "ANDROID DEVELOPMENT TERMINAL",
            10,
            BLUE
        );

        header.addView(logo);
        header.addView(subtitle);

        root.addView(header);

        // Indicador
        TextView status = text(
            "●  TERMINAL FRONTEND  |  TERMUX BACKEND",
            11,
            MUTED
        );

        LinearLayout.LayoutParams statusParams =
            new LinearLayout.LayoutParams(-1, -2);

        statusParams.setMargins(4, 16, 4, 12);
        root.addView(status, statusParams);

        // Área de histórico
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(background(SURFACE, 18));

        history = new LinearLayout(this);
        history.setOrientation(LinearLayout.VERTICAL);
        history.setPadding(14, 14, 14, 14);

        scroll.addView(history);

        LinearLayout.LayoutParams scrollParams =
            new LinearLayout.LayoutParams(
                -1, 0, 1
            );

        root.addView(scroll, scrollParams);

        addLine("NEXILON Terminal v1.0", BLUE);
        addLine("Interface inicializada.", MUTED);
        addLine("Digite um comando abaixo.", MUTED);

        // Atalhos
        TextView shortcuts = text("COMANDOS RÁPIDOS", 11, MUTED);

        LinearLayout.LayoutParams shortcutParams =
            new LinearLayout.LayoutParams(-1, -2);

        shortcutParams.setMargins(0, 14, 0, 8);
        root.addView(shortcuts, shortcutParams);

        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);

        addQuickButton(quick, "PWD", "pwd");
        addQuickButton(quick, "LS", "ls -la");
        addQuickButton(quick, "GIT", "git status");
        addQuickButton(quick, "PYTHON", "python --version");

        root.addView(quick);

        // Entrada
        LinearLayout inputArea = new LinearLayout(this);
        inputArea.setOrientation(LinearLayout.HORIZONTAL);
        inputArea.setGravity(Gravity.CENTER_VERTICAL);
        inputArea.setPadding(10, 6, 6, 6);
        inputArea.setBackground(background(SURFACE, 16));

        commandInput = new EditText(this);
        commandInput.setSingleLine(true);
        commandInput.setTextColor(WHITE);
        commandInput.setHintTextColor(MUTED);
        commandInput.setHint("Digite um comando...");
        commandInput.setTextSize(14);
        commandInput.setBackgroundColor(Color.TRANSPARENT);
        commandInput.setPadding(8, 8, 8, 8);

        inputArea.addView(
            commandInput,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        Button send = new Button(this);
        send.setText("EXECUTAR");
        send.setTextColor(WHITE);
        send.setTextSize(10);
        send.setAllCaps(false);
        send.setBackground(background(PURPLE, 14));

        inputArea.addView(send);

        LinearLayout.LayoutParams inputParams =
            new LinearLayout.LayoutParams(-1, -2);

        inputParams.setMargins(0, 12, 0, 0);
        root.addView(inputArea, inputParams);

        send.setOnClickListener(v -> executeCommand());

        commandInput.setOnEditorActionListener((v, action, event) -> {
            executeCommand();
            return true;
        });

        setContentView(root);

        if (!isTermuxInstalled()) {
            addLine("AVISO: Termux não foi detectado.", Color.YELLOW);
            addLine("Instale o Termux para executar comandos.", MUTED);
        }
    }

    private void addQuickButton(
        LinearLayout parent,
        String label,
        String command
    ) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(9);
        button.setTextColor(BLUE);
        button.setAllCaps(false);
        button.setBackground(background(SURFACE, 12));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, 46, 1);

        params.setMargins(2, 0, 2, 0);

        parent.addView(button, params);

        button.setOnClickListener(v -> {
            commandInput.setText(command);
            executeCommand();
        });
    }

    private void addLine(String value, int color) {
        TextView line = text(value, 12, color);
        line.setTypeface(Typeface.MONOSPACE);
        line.setPadding(0, 4, 0, 4);

        history.addView(line);

        if (scroll != null) {
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        }
    }

    private boolean isTermuxInstalled() {
        try {
            getPackageManager().getPackageInfo("com.termux", 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void executeCommand() {

        String command = shell.clean(
            commandInput.getText().toString()
        );

        if (!shell.isValid(command)) {
            return;
        }

        commandInput.setText("");

        addLine("$ " + command, BLUE);

        if (!isTermuxInstalled()) {
            addLine("ERRO: Instale o Termux primeiro.", Color.RED);
            return;
        }

        try {
            terminal.execute(command);
            addLine("Comando enviado ao Termux.", MUTED);
            addLine("Confira a saída na sessão do Termux.", MUTED);

        } catch (Exception e) {
            addLine(
                "Falha: " + e.getMessage(),
                Color.RED
            );

            Toast.makeText(
                this,
                "Não foi possível executar o comando.",
                Toast.LENGTH_LONG
            ).show();
        }
    }
}
