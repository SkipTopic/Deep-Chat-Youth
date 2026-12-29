package com.skiptopic.dcy;

import java.util.ArrayList;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CardsActivity extends Activity {
    private Prefs prefs;
    private LinearLayout container;
    private String activeId = "";

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cards);
        prefs = new Prefs(this);
        container = (LinearLayout) findViewById(R.id.cards_container);
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btn_add_card).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(CardsActivity.this, CardEditActivity.class));
            }
        });
    }

    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        Cards.Card active = Cards.active(this, prefs);
        activeId = active.id;
        container.removeAllViews();
        ArrayList<Cards.Card> list = Cards.all(this);
        for (int i = 0; i < list.size(); i++) {
            Cards.Card card = list.get(i);
            addCardView(card, card.id.equals(activeId));
        }
    }

    private void addCardView(final Cards.Card card, boolean selected) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundDrawable(getResources().getDrawable(
                selected ? R.drawable.bg_card_selected : R.drawable.bg_card));
        int pad = Ui.dp(this, 12);
        box.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 8);
        box.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = new TextView(this);
        name.setText(card.name);
        name.setTextSize(15);
        name.setTextColor(0xFF1F2329);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView state = new TextView(this);
        state.setText(selected ? "✓ 使用中" : "点击使用");
        state.setTextSize(12);
        state.setTextColor(selected ? 0xFF4D6BFE : 0xFF9AA0A6);
        if (selected) state.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(state, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(top, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView desc = new TextView(this);
        desc.setText(Cards.description(this, card));
        desc.setTextColor(0xFF6B7280);
        desc.setTextSize(12);
        desc.setPadding(0, Ui.dp(this, 4), 0, 0);
        box.addView(desc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        box.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String before = prefs.getCardId();
                prefs.setCardId(card.id);
                if (!before.equals(card.id)) Ui.toast(CardsActivity.this, "已切换到：" + card.name);
                refresh();
            }
        });
        if (!Cards.DEFAULT_ID.equals(card.id)) {
            box.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    if (Cards.WILL_ID.equals(card.id)) showWillMenu();
                    else showCustomMenu(card);
                    return true;
                }
            });
        }
        container.addView(box);
    }

    private void showWillMenu() {
        final ArrayList<String> mem = Cards.getMemories(this, Cards.WILL_ID);
        String[] items = mem.isEmpty()
                ? new String[] { "查看记忆" }
                : new String[] { "查看记忆", "清空记忆" };
        new AlertDialog.Builder(this)
                .setTitle("科学家威尔的记忆")
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) showWillMemories(mem);
                        else confirmClearMemories();
                    }
                })
                .show();
    }

    private void showWillMemories(ArrayList<String> mem) {
        StringBuilder sb = new StringBuilder();
        if (mem.isEmpty()) {
            sb.append("还没有记住任何内容。\n\n威尔会在聊天中慢慢记住你提到的喜好和重要信息；切换回默认角色后，这些记忆也会保留。");
        } else {
            sb.append("威尔目前记住了 ").append(mem.size()).append(" 条：\n\n");
            for (int i = 0; i < mem.size(); i++) {
                sb.append("• ").append(mem.get(i)).append("\n");
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("威尔的记忆")
                .setMessage(sb.toString())
                .setPositiveButton("知道了", null)
                .show();
    }

    private void confirmClearMemories() {
        new AlertDialog.Builder(this)
                .setTitle("清空威尔的记忆")
                .setMessage("清空后威尔会忘记之前记住的喜好，确定要清空吗？")
                .setPositiveButton("清空", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Cards.clearMemories(CardsActivity.this, Cards.WILL_ID);
                        Ui.toast(CardsActivity.this, "已清空威尔的记忆");
                        refresh();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showCustomMenu(final Cards.Card card) {
        new AlertDialog.Builder(this)
                .setTitle(card.name)
                .setItems(new String[] { "编辑角色", "删除角色" }, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) {
                            Intent it = new Intent(CardsActivity.this, CardEditActivity.class);
                            it.putExtra("card_id", card.id);
                            startActivity(it);
                        } else {
                            confirmDelete(card);
                        }
                    }
                })
                .show();
    }

    private void confirmDelete(final Cards.Card card) {
        new AlertDialog.Builder(this)
                .setTitle("删除角色")
                .setMessage("删除“" + card.name + "”后无法恢复，确定要删除吗？")
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Cards.deleteCustom(CardsActivity.this, card.id, prefs);
                        Ui.toast(CardsActivity.this, "已删除：" + card.name);
                        refresh();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
