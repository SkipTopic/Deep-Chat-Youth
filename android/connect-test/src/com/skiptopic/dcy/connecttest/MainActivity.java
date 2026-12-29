package com.skiptopic.dcy.connecttest;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    public static final String TAG = "DCYTEST";

    private TextView logView;
    private ScrollView scrollView;
    private Button runBtn;
    private final Handler handler = new Handler();
    private final StringBuffer logBuf = new StringBuffer();
    private volatile boolean running = false;

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        logView = (TextView) findViewById(R.id.log);
        scrollView = (ScrollView) findViewById(R.id.scroll);
        runBtn = (Button) findViewById(R.id.btn_run);
        logView.setKeepScreenOn(true);
        logView.setText("准备就绪，正在自动开始测试...\n");

        runBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startTests();
            }
        });

        Button clearBtn = (Button) findViewById(R.id.btn_clear);
        clearBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (running) return;
                logBuf.setLength(0);
                logView.setText("");
            }
        });

        handler.postDelayed(new Runnable() {
            public void run() {
                startTests();
            }
        }, 1000);
    }

    private void startTests() {
        if (running) return;
        running = true;
        logBuf.setLength(0);
        logView.setText("");
        runBtn.setEnabled(false);
        new Thread(new Runnable() {
            public void run() {
                try {
                    String ip = getIntent().getStringExtra("ip");
                    int port = 0;
                    try {
                        String ps = getIntent().getStringExtra("port");
                        if (ps != null) port = Integer.parseInt(ps);
                    } catch (Throwable ignore) {
                    }
                    TestRunner runner = new TestRunner(new TestRunner.Listener() {
                        public void onLine(String line) {
                            appendLine(line);
                        }
                    }, ip, port, getIntent().getStringExtra("host"), getIntent().getStringExtra("only"));
                    runner.runAll();
                } catch (Throwable t) {
                    appendLine("FATAL: " + CertVerifier.describe(t));
                } finally {
                    handler.post(new Runnable() {
                        public void run() {
                            running = false;
                            runBtn.setEnabled(true);
                        }
                    });
                }
            }
        }, "dcy-connect-test").start();
    }

    private void appendLine(final String line) {
        Log.i(TAG, line);
        handler.post(new Runnable() {
            public void run() {
                logBuf.append(line).append('\n');
                logView.setText(logBuf.toString());
                scrollView.post(new Runnable() {
                    public void run() {
                        scrollView.fullScroll(ScrollView.FOCUS_DOWN);
                    }
                });
            }
        });
    }
}
