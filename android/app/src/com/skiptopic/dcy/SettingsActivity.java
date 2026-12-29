package com.skiptopic.dcy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private Prefs prefs;
    private TextView txtKey;
    private TextView txtCard;
    private Spinner spProvider;
    private Spinner spModel;
    private TextView lblModel;
    private View groupCustom;
    private EditText editCustomBase;
    private EditText editCustomModel;
    private TextView txtProviderNote;
    private View groupEffort;
    private View groupWebSearch;
    private RadioGroup rgEffort;
    private ArrayAdapter<Providers.Provider> providerAdapter;
    private ArrayAdapter<Providers.Model> modelAdapter;
    private Providers.Provider[] providers;
    private Providers.Provider currentProvider;
    private boolean binding = false;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);
        prefs = new Prefs(this);
        txtKey = (TextView) findViewById(R.id.txt_key_value);
        txtCard = (TextView) findViewById(R.id.txt_card_value);
        spProvider = (Spinner) findViewById(R.id.sp_provider);
        spModel = (Spinner) findViewById(R.id.sp_model);
        lblModel = (TextView) findViewById(R.id.lbl_model);
        groupCustom = findViewById(R.id.group_custom);
        editCustomBase = (EditText) findViewById(R.id.edit_custom_base);
        editCustomModel = (EditText) findViewById(R.id.edit_custom_model);
        txtProviderNote = (TextView) findViewById(R.id.txt_provider_note);
        groupEffort = findViewById(R.id.group_effort);
        groupWebSearch = findViewById(R.id.group_web_search);
        rgEffort = (RadioGroup) findViewById(R.id.rg_effort);

        currentProvider = Providers.current(prefs);
        providers = Providers.all();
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
                if (p.id.equals(prefs.getProvider())) return;
                // Keep unsaved custom input before leaving the custom provider.
                saveCustomInput();
                prefs.setProvider(p.id);
                currentProvider = Providers.find(p.id);
                refreshProviderUi();
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spModel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (binding) return;
                Providers.Provider p = currentProvider;
                if (p == null || p.custom) return;
                Object item = parent.getItemAtPosition(pos);
                if (!(item instanceof Providers.Model)) return;
                String modelId = ((Providers.Model) item).id;
                if (modelId.equals(prefs.getModel(p.id))) return;
                prefs.setModel(p.id, modelId);
                if (Providers.DEEPSEEK.equals(p.id) && prefs.isWebSearch()
                        && !Api.MODEL_FLASH.equals(modelId)) {
                    Ui.toast(SettingsActivity.this, "提示：联网搜索目前只支持 deepseek-flash 模型");
                }
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });

        refreshEffort();
        rgEffort.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rb_none) prefs.setEffort("none");
                else if (checkedId == R.id.rb_low) prefs.setEffort("low");
                else if (checkedId == R.id.rb_max) prefs.setEffort("max");
                else prefs.setEffort("high");
            }
        });

        CheckBox cb = (CheckBox) findViewById(R.id.cb_thinking);
        cb.setChecked(prefs.isShowThinking());
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.setShowThinking(isChecked);
            }
        });

        CheckBox cbSearch = (CheckBox) findViewById(R.id.cb_web_search);
        cbSearch.setChecked(prefs.isWebSearch());
        cbSearch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.setWebSearch(isChecked);
                if (isChecked && deepSeekNonFlash()) {
                    Ui.toast(SettingsActivity.this, "提示：联网搜索目前只支持 deepseek-flash 模型");
                }
            }
        });

        findViewById(R.id.row_key).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, KeyActivity.class));
            }
        });

        findViewById(R.id.row_card).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, CardsActivity.class));
            }
        });

        findViewById(R.id.row_clear).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                confirmClear();
            }
        });

        findViewById(R.id.row_about).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showAbout();
            }
        });
    }

    protected void onResume() {
        super.onResume();
        currentProvider = Providers.current(prefs);
        refreshProviderUi();
        refreshCard();
    }

    protected void onPause() {
        super.onPause();
        saveCustomInput();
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

    /** Caller must hold binding == true. */
    private void rebuildModelAdapter(Providers.Provider p) {
        modelAdapter = new ArrayAdapter<Providers.Model>(this, R.layout.spinner_item, p.models);
        modelAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spModel.setAdapter(modelAdapter);
        int idx = indexOfModel(p, prefs.getModel(p.id));
        spModel.setSelection(idx >= 0 ? idx : 0, false);
    }

    private void refreshProviderUi() {
        Providers.Provider p = currentProvider;
        if (p == null) p = Providers.current(prefs);
        currentProvider = p;
        binding = true;
        int provIdx = indexOfProvider(p.id);
        if (spProvider.getSelectedItemPosition() != provIdx) {
            spProvider.setSelection(provIdx, false);
        }
        if (p.custom) {
            groupCustom.setVisibility(View.VISIBLE);
            lblModel.setVisibility(View.GONE);
            spModel.setVisibility(View.GONE);
            editCustomBase.setText(prefs.getCustomBaseUrl());
            editCustomModel.setText(prefs.getModel(Providers.CUSTOM));
        } else {
            groupCustom.setVisibility(View.GONE);
            lblModel.setVisibility(View.VISIBLE);
            spModel.setVisibility(View.VISIBLE);
            rebuildModelAdapter(p);
        }
        txtProviderNote.setText(p.note == null ? "" : p.note);
        boolean deepseek = Providers.DEEPSEEK.equals(p.id);
        groupEffort.setVisibility(deepseek ? View.VISIBLE : View.GONE);
        groupWebSearch.setVisibility(deepseek ? View.VISIBLE : View.GONE);
        binding = false;
        refreshKey();
    }

    private void refreshEffort() {
        String effort = prefs.getEffort();
        int effortId = "none".equals(effort) ? R.id.rb_none
                : ("low".equals(effort) ? R.id.rb_low
                : ("max".equals(effort) ? R.id.rb_max : R.id.rb_high));
        rgEffort.check(effortId);
    }

    private void refreshCard() {
        Cards.Card card = Cards.active(this, prefs);
        txtCard.setText(card.name);
    }

    private void refreshKey() {
        String k = prefs.getApiKey();
        if (k.length() == 0) txtKey.setText("未设置");
        else if (k.length() <= 8) txtKey.setText("已设置");
        else txtKey.setText(k.substring(0, 3) + "…" + k.substring(k.length() - 4));
    }

    private boolean deepSeekNonFlash() {
        Providers.Provider p = currentProvider;
        if (p == null) p = Providers.find(prefs.getProvider());
        if (!Providers.DEEPSEEK.equals(p.id)) return false;
        return !Api.MODEL_FLASH.equals(prefs.getModel(Providers.DEEPSEEK));
    }

    /** Saves the custom Base URL / model name currently in the edit fields. */
    private void saveCustomInput() {
        Providers.Provider p = currentProvider;
        if (p == null || !p.custom) return;
        String base = editCustomBase == null ? "" : editCustomBase.getText().toString().trim();
        prefs.setCustomBaseUrl(base);
        String model = editCustomModel == null ? "" : editCustomModel.getText().toString().trim();
        if (model.length() > 0) prefs.setModel(Providers.CUSTOM, model);
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("清空所有聊天记录")
                .setMessage("清空后无法恢复，确定要清空吗？")
                .setPositiveButton("清空", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Store.deleteAll(SettingsActivity.this);
                        prefs.setCurrentConvId("");
                        Ui.toast(SettingsActivity.this, "已清空所有聊天记录");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_launcher)
                .setTitle("关于 常青 AI")
                .setMessage("版本 0.3.0\n\n"
                        + "常青 AI（Evergreen Chat）——老安卓手机也能用的多模型 AI 聊天工具，原名 DeepSeek 青春版。\n\n"
                        + "支持 DeepSeek、通义千问、Kimi、智谱 GLM、小米 MiMo、硅基流动、OpenRouter、MiniMax、蚂蚁 MaaS 及自定义 OpenAI 兼容服务。\n\n"
                        + "作者：SkipTopic\n"
                        + "一个喜欢《超验骇客》、想让老手机“永葆青春”的人，用纯 Java 写了这个给老安卓手机用的 AI 聊天工具。\n\n"
                        + "感谢 DeepSeek 开源。\n\n"
                        + "• 支持流式聊天、语音输入、Markdown 排版、联网搜索、发图片\n"
                        + "• 支持多家服务商，可分别保存 Key 和模型，也可自定义 OpenAI 兼容接口\n"
                        + "• 角色卡：内置“科学家威尔”，也可以添加自己的角色和提示词\n"
                        + "• 只申请联网和麦克风权限\n"
                        + "• 聊天记录、角色卡、记忆和设置只保存在本机 App 私有目录，卸载即删除\n"
                        + "• 不读取、不修改手机里的任何文件\n"
                        + "• 不需要 root、不需要登录账号，填自己的 API Key 就能用")
                .setPositiveButton("知道了", null)
                .show();
    }
}
