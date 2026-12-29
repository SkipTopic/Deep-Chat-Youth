package com.skiptopic.dcy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioGroup;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private Prefs prefs;
    private TextView txtKey;
    private TextView txtCard;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);
        prefs = new Prefs(this);
        txtKey = (TextView) findViewById(R.id.txt_key_value);
        txtCard = (TextView) findViewById(R.id.txt_card_value);

        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });

        RadioGroup rgModel = (RadioGroup) findViewById(R.id.rg_model);
        rgModel.check(Api.MODEL_PRO.equals(prefs.getModel()) ? R.id.rb_pro : R.id.rb_flash);
        rgModel.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                prefs.setModel(checkedId == R.id.rb_pro ? Api.MODEL_PRO : Api.MODEL_FLASH);
            }
        });

        RadioGroup rgEffort = (RadioGroup) findViewById(R.id.rg_effort);
        String effort = prefs.getEffort();
        int effortId = "none".equals(effort) ? R.id.rb_none
                : ("low".equals(effort) ? R.id.rb_low
                : ("max".equals(effort) ? R.id.rb_max : R.id.rb_high));
        rgEffort.check(effortId);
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
                if (isChecked && Api.MODEL_PRO.equals(prefs.getModel())) {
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
        refreshKey();
        refreshCard();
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
                .setTitle("关于 DeepSeek 青春版")
                .setMessage("版本 0.2.2\n\n作者：SkipTopic\n一个喜欢《超验骇客》、想让老手机“永葆青春”的人，用纯 Java 写了这个给老安卓手机用的 DeepSeek 聊天工具。\n\n感谢 DeepSeek 开源。\n\n• 支持流式聊天、语音输入、Markdown 排版、联网搜索、发图片\n• 角色卡：内置“科学家威尔”，也可以添加自己的角色和提示词\n• 只申请联网和麦克风权限\n• 聊天记录、角色卡、记忆和设置只保存在本机 App 私有目录，卸载即删除\n• 不读取、不修改手机里的任何文件\n• 不需要 root、不需要登录账号，填自己的 API Key 就能用")
                .setPositiveButton("知道了", null)
                .show();
    }
}
