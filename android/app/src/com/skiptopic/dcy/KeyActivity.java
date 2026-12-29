package com.skiptopic.dcy;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

public class KeyActivity extends Activity {
    private EditText editKey;
    private TextView txtStatus;
    private final Handler ui = new Handler();
    private Prefs prefs;
    private volatile boolean testing = false;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.key);
        prefs = new Prefs(this);
        editKey = (EditText) findViewById(R.id.edit_key);
        txtStatus = (TextView) findViewById(R.id.txt_status);
        editKey.setText(prefs.getApiKey());

        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btn_save).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                save();
            }
        });
        findViewById(R.id.btn_test).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                test();
            }
        });
    }

    private void save() {
        String key = editKey.getText().toString().trim();
        if (key.length() == 0) {
            Ui.toast(this, "请填入 API Key");
            return;
        }
        prefs.setApiKey(key);
        Ui.toast(this, "已保存");
        setResult(RESULT_OK);
        finish();
    }

    private void test() {
        if (testing) return;
        final String key = editKey.getText().toString().trim();
        if (key.length() == 0) {
            Ui.toast(this, "请填入 API Key");
            return;
        }
        testing = true;
        txtStatus.setText("正在连接 api.deepseek.com 验证…");
        new Thread(new Runnable() {
            public void run() {
                final String res = Api.verifyKey(key);
                ui.post(new Runnable() {
                    public void run() {
                        testing = false;
                        if (res == null) txtStatus.setText("连接成功，Key 可用");
                        else txtStatus.setText("验证失败：" + res);
                    }
                });
            }
        }, "dcy-verify").start();
    }
}
