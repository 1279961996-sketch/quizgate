package com.example.quizgate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

public class QuizActivity extends Activity {
    private static final String PREFS = "quizgate";
    private static final long PASS_MS = 60_000L;

    private int a, b, answer;
    private EditText input;
    private TextView question;
    private String target;
    private int wrong = 0;

    public static boolean isPassed(Context ctx, String pkg) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, MODE_PRIVATE);
        long until = sp.getLong("pass_" + pkg, 0);
        return until > System.currentTimeMillis();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        target = getIntent().getStringExtra("target");
        if (target == null) {
            finish();
            return;
        }
        Random r = new Random();
        a = 2 + r.nextInt(9);
        b = 2 + r.nextInt(9);
        answer = a * b;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(60, 60, 60, 60);
        root.setBackgroundColor(0xFF111111);

        TextView title = new TextView(this);
        title.setText("做题才能打开");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        question = new TextView(this);
        question.setText(a + " × " + b + " = ?");
        question.setTextColor(0xFFFFFFFF);
        question.setTextSize(48);
        question.setGravity(Gravity.CENTER);
        question.setPadding(0, 60, 0, 60);
        root.addView(question);

        input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setTextSize(36);
        input.setHint("输入答案");
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    check();
                    return true;
                }
                return false;
            }
        });
        root.addView(input);

        Button submit = new Button(this);
        submit.setText("提交");
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                check();
            }
        });
        root.addView(submit);

        Button home = new Button(this);
        home.setText("回桌面");
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goHome();
            }
        });
        root.addView(home);

        setContentView(root);
    }

    private void check() {
        String s = input.getText().toString().trim();
        if (s.isEmpty()) return;
        int v;
        try {
            v = Integer.parseInt(s);
        } catch (Exception e) {
            v = -1;
        }
        if (v == answer) {
            SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
            sp.edit().putLong("pass_" + target, System.currentTimeMillis() + PASS_MS).apply();
            Intent launch = getPackageManager().getLaunchIntentForPackage(target);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                startActivity(launch);
            }
            finish();
        } else {
            wrong++;
            input.setText("");
            if (wrong >= 3) {
                goHome();
            } else {
                question.setText("答错了，再试一次\n" + a + " × " + b + " = ?");
            }
        }
    }

    private void goHome() {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_HOME);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }

    @Override
    public void onBackPressed() {
        goHome();
    }
}
