package com.example.quizgate;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

public class QuizGateService extends AccessibilityService {
    private static final String[] TARGETS = {
        "com.sankuai.meituan",
        "me.ele",
        "com.jingdong.app.mall",
        "com.xunmeng.pinduoduo",
        "com.taobao.taobao",
        "com.taobao.idlefish",
        "com.taobao.litetao",
        "com.dianping.v1",
        "com.sankuai.meituan.takeoutnew",
        "com.smzdm.client.android"
    };

    private long lastTrigger = 0;
    private String lastPackage = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkg = event.getPackageName();
        Log.d("QuizGate", "event pkg=" + pkg);
        if (pkg == null) return;
        String p = pkg.toString();
        boolean target = false;
        for (String t : TARGETS) {
            if (t.equals(p)) {
                target = true;
                break;
            }
        }
        if (!target) return;
        long now = System.currentTimeMillis();
        if (p.equals(lastPackage) && now - lastTrigger < 3000) return;
        lastPackage = p;
        lastTrigger = now;
        if (QuizActivity.isPassed(this, p)) return;
        Log.d("QuizGate", "start quiz for " + p);
        Intent i = new Intent(this, QuizActivity.class);
        i.putExtra("target", p);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    @Override
    public void onInterrupt() {
    }
}
