package com.skiptopic.dcy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class CardEditActivity extends Activity {
    private Prefs prefs;
    private EditText editName;
    private EditText editPrompt;
    private Button btnDelete;
    private String editId = "";
    private boolean editing = false;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_edit);
        prefs = new Prefs(this);
        editName = (EditText) findViewById(R.id.edit_card_name);
        editPrompt = (EditText) findViewById(R.id.edit_card_prompt);
        btnDelete = (Button) findViewById(R.id.btn_delete);

        String id = getIntent() != null ? getIntent().getStringExtra("card_id") : null;
        Cards.Card existing = id != null && id.length() > 0 ? Cards.find(this, id) : null;
        if (existing != null && !existing.builtIn) {
            editing = true;
            editId = existing.id;
            editName.setText(existing.name);
            editPrompt.setText(existing.prompt);
            ((TextView) findViewById(R.id.txt_card_title)).setText("编辑角色卡");
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            ((TextView) findViewById(R.id.txt_card_title)).setText("添加角色卡");
            btnDelete.setVisibility(View.GONE);
        }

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
        btnDelete.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                confirmDelete();
            }
        });
    }

    private void save() {
        String name = editName.getText().toString().trim();
        String prompt = editPrompt.getText().toString().trim();
        if (name.length() == 0) {
            Ui.toast(this, "请填写角色名称");
            return;
        }
        if (name.length() > 20) name = name.substring(0, 20);
        if (prompt.length() == 0) {
            Ui.toast(this, "请填写角色提示词");
            return;
        }
        if (prompt.length() > 6000) prompt = prompt.substring(0, 6000);
        if (editing) {
            Cards.updateCustom(this, editId, name, prompt);
            Ui.toast(this, "已保存");
        } else {
            Cards.Card card = Cards.addCustom(this, name, prompt);
            prefs.setCardId(card.id);
            Ui.toast(this, "已添加并切换到：" + card.name);
        }
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("删除角色")
                .setMessage("删除后无法恢复，确定要删除吗？")
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Cards.deleteCustom(CardEditActivity.this, editId, prefs);
                        Ui.toast(CardEditActivity.this, "已删除");
                        finish();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
