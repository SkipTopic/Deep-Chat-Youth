package com.skiptopic.dcy;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

public class KeyActivity extends Activity {
    private EditText editKey;
    private EditText editCustomBase;
    private EditText editCustomModel;
    private TextView txtStatus;
    private TextView txtKeyTitle;
    private TextView txtKeyDesc;
    private TextView txtKeyBottom;
    private TextView txtProviderNote;
    private TextView lblModel;
    private Spinner spProvider;
    private Spinner spModel;
    private View groupCustom;
    private ArrayAdapter<Providers.Provider> providerAdapter;
    private ArrayAdapter<Providers.Model> modelAdapter;
    private Providers.Provider[] providers;
    private Providers.Provider currentProvider;
    private boolean binding = false;
    private final Handler ui = new Handler();
    private Prefs prefs;
    private volatile boolean testing = false;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.key);
        prefs = new Prefs(this);

        editKey = (EditText) findViewById(R.id.edit_key);
        editCustomBase = (EditText) findViewById(R.id.edit_custom_base);
        editCustomModel = (EditText) findViewById(R.id.edit_custom_model);
        txtStatus = (TextView) findViewById(R.id.txt_status);
        txtKeyTitle = (TextView) findViewById(R.id.txt_key_title);
        txtKeyDesc = (TextView) findViewById(R.id.txt_key_desc);
        txtKeyBottom = (TextView) findViewById(R.id.txt_key_bottom);
        txtProviderNote = (TextView) findViewById(R.id.txt_provider_note);
        lblModel = (TextView) findViewById(R.id.lbl_model);
        spProvider = (Spinner) findViewById(R.id.sp_provider);
        spModel = (Spinner) findViewById(R.id.sp_model);
        groupCustom = findViewById(R.id.group_custom);

        providers = Providers.all();
        currentProvider = Providers.find(prefs.getProvider());

        providerAdapter = new ArrayAdapter<Providers.Provider>(this, R.layout.spinner_item, providers);
        providerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spProvider.setAdapter(providerAdapter);
        binding = true;
        spProvider.setSelection(indexOfProvider(currentProvider.id), false);
        binding = false;
        spProvider.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (binding) return;
                Object item = parent.getItemAtPosition(pos);
                if (!(item instanceof Providers.Provider)) return;
                Providers.Provider p = (Providers.Provider) item;
                if (currentProvider != null && p.id.equals(currentProvider.id)) return;
                currentProvider = p;
                loadProvider(p);
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        loadProvider(currentProvider);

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

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }

    private int indexOfProvider(String id) {
        if (id == null) return 0;
        for (int i = 0; i < providers.length; i++) {
            if (providers[i] != null && id.equals(providers[i].id)) return i;
        }
        return 0;
    }

    private static int indexOfModel(Providers.Provider p, String modelId) {
        if (p == null || modelId == null || p.models == null) return -1;
        for (int i = 0; i < p.models.length; i++) {
            if (p.models[i] != null && modelId.equals(p.models[i].id)) return i;
        }
        return -1;
    }

    private void loadProvider(Providers.Provider p) {
        if (p == null) p = Providers.find(Providers.DEEPSEEK);
        currentProvider = p;
        binding = true;
        if (p.custom) {
            lblModel.setVisibility(View.GONE);
            spModel.setVisibility(View.GONE);
            groupCustom.setVisibility(View.VISIBLE);
            editCustomBase.setText(prefs.getCustomBaseUrl());
            editCustomModel.setText(prefs.getModel(Providers.CUSTOM));
            modelAdapter = new ArrayAdapter<Providers.Model>(this, R.layout.spinner_item,
                    new Providers.Model[0]);
            modelAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
            spModel.setAdapter(modelAdapter);
        } else {
            lblModel.setVisibility(View.VISIBLE);
            spModel.setVisibility(View.VISIBLE);
            groupCustom.setVisibility(View.GONE);
            modelAdapter = new ArrayAdapter<Providers.Model>(this, R.layout.spinner_item, p.models);
            modelAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
            spModel.setAdapter(modelAdapter);
            int idx = indexOfModel(p, prefs.getModel(p.id));
            spModel.setSelection(idx >= 0 ? idx : 0, false);
        }
        editKey.setText(prefs.getApiKey(p.id));
        editKey.setHint(nonNull(p.keyHint));
        txtKeyTitle.setText(nonNull(p.keyTitle));
        if (p.custom) {
            txtKeyDesc.setText("Key 只保存在本机 App 的私有目录里，不会上传到任何第三方。请填写服务商提供的 API Key。");
        } else {
            txtKeyDesc.setText("Key 只保存在本机 App 的私有目录里，不会上传到任何第三方。可以在 "
                    + nonNull(p.keyUrl) + " 登录后创建。");
        }
        txtProviderNote.setText(nonNull(p.note));
        txtKeyBottom.setText("说明：测试连接只会向 "
                + (p.custom ? "你填写的 Base URL" : nonNull(p.host))
                + " 发送一次只读请求（不产生费用），用来确认 Key 和网络是否可用。");
        txtStatus.setText("");
        binding = false;
    }

    private void save() {
        Providers.Provider p = currentProvider;
        if (p == null) return;
        String key = editKey.getText().toString().trim();
        if (key.length() == 0) {
            Ui.toast(this, "请填入 API Key");
            return;
        }
        String model;
        String base = null;
        if (p.custom) {
            base = editCustomBase.getText().toString().trim();
            if (!Providers.isValidBaseUrl(base)) {
                Ui.toast(this, "Base URL 格式不对，应类似 https://example.com/v1");
                return;
            }
            model = editCustomModel.getText().toString().trim();
            if (model.length() == 0) {
                Ui.toast(this, "请填入模型名");
                return;
            }
        } else {
            Object sel = spModel.getSelectedItem();
            if (sel instanceof Providers.Model) {
                model = ((Providers.Model) sel).id;
            } else {
                model = null;
            }
            if (model == null || model.length() == 0) model = p.defaultModel;
        }
        prefs.setProvider(p.id);
        prefs.setApiKey(p.id, key);
        prefs.setModel(p.id, model);
        if (p.custom) prefs.setCustomBaseUrl(base);
        Ui.toast(this, "已保存");
        setResult(RESULT_OK);
        finish();
    }

    private void test() {
        if (testing) return;
        final Providers.Provider current = currentProvider;
        if (current == null) return;
        final String testProviderId = current.id;
        final String key = editKey.getText().toString().trim();
        final Providers.Provider testProvider;
        if (current.custom) {
            String base = editCustomBase.getText().toString().trim();
            if (!Providers.isValidBaseUrl(base)) {
                Ui.toast(this, "Base URL 格式不对，应类似 https://example.com/v1");
                return;
            }
            String model = editCustomModel.getText().toString().trim();
            if (model.length() == 0) {
                Ui.toast(this, "请填入模型名");
                return;
            }
            testProvider = Providers.custom(base, model);
        } else {
            testProvider = current;
        }
        if (key.length() == 0) {
            Ui.toast(this, "请填入 API Key");
            return;
        }
        testing = true;
        txtStatus.setText("正在连接 "
                + (testProvider.custom ? "你填写的地址" : nonNull(testProvider.host)) + " 验证…");
        new Thread(new Runnable() {
            public void run() {
                String res;
                try {
                    res = Api.verifyKey(testProvider, key);
                } catch (Throwable t) {
                    res = Api.friendlyError(t);
                }
                final String finalRes = res;
                ui.post(new Runnable() {
                    public void run() {
                        testing = false;
                        if (isFinishing()) return;
                        Providers.Provider now = currentProvider;
                        if (now == null || !testProviderId.equals(now.id)) return;
                        if (finalRes == null) {
                            txtStatus.setText("连接成功，Key 可用");
                        } else {
                            txtStatus.setText("验证失败：" + finalRes);
                        }
                    }
                });
            }
        }, "dcy-verify").start();
    }
}
