package com.skiptopic.dcy;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ChatListActivity extends Activity {
    private Prefs prefs;
    private LinearLayout container;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chat_list);
        prefs = new Prefs(this);
        container = (LinearLayout) findViewById(R.id.list_container);
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btn_settings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(ChatListActivity.this, SettingsActivity.class));
            }
        });
    }

    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        container.removeAllViews();
        ArrayList<Conv> list = Store.list(this);
        if (list.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("还没有聊天记录\n\n点聊天页左上角圆圈开始新对话");
            tv.setTextColor(0xFF8A8F99);
            tv.setTextSize(14);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(0, Ui.dp(this, 60), 0, 0);
            container.addView(tv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            addCard(list.get(i));
        }
    }

    private void addCard(final Conv conv) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_card));
        int pad = Ui.dp(this, 12);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(lp);

        TextView title = new TextView(this);
        title.setText(conv.title != null && conv.title.length() > 0 ? conv.title : Store.fallbackTitle(conv));
        title.setTextColor(0xFF1F2329);
        title.setTextSize(15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 4);
        bottom.setLayoutParams(blp);

        TextView preview = new TextView(this);
        preview.setText(Store.preview(conv));
        preview.setTextColor(0xFF6B7280);
        preview.setTextSize(12);
        preview.setSingleLine(true);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        bottom.addView(preview, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView time = new TextView(this);
        time.setText(formatTime(conv.updated));
        time.setTextColor(0xFF9AA0A6);
        time.setTextSize(11);
        time.setPadding(Ui.dp(this, 8), 0, 0, 0);
        bottom.addView(time, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        card.addView(bottom);

        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                prefs.setCurrentConvId(conv.id);
                finish();
            }
        });
        card.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {
                showMenu(conv);
                return true;
            }
        });
        container.addView(card);
    }

    private void showMenu(final Conv conv) {
        String name = conv.title != null && conv.title.length() > 0 ? conv.title : Store.fallbackTitle(conv);
        new AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(new String[] { "重命名", "删除" }, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) showRename(conv);
                        else confirmDelete(conv);
                    }
                })
                .show();
    }

    private void showRename(final Conv conv) {
        final EditText et = new EditText(this);
        et.setSingleLine(true);
        et.setText(conv.title);
        et.setSelection(et.getText().length());
        FrameLayout fl = new FrameLayout(this);
        int p = Ui.dp(this, 16);
        fl.setPadding(p, Ui.dp(this, 6), p, 0);
        fl.addView(et, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this)
                .setTitle("重命名对话")
                .setView(fl)
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String t = et.getText().toString().trim();
                        if (t.length() > 0) {
                            if (t.length() > 24) t = t.substring(0, 24);
                            conv.title = t;
                            conv.titleLocked = true;
                            Store.save(ChatListActivity.this, conv);
                            refresh();
                        }
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDelete(final Conv conv) {
        new AlertDialog.Builder(this)
                .setTitle("删除对话")
                .setMessage("删除后无法恢复，确定要删除吗？")
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Store.delete(ChatListActivity.this, conv.id);
                        if (conv.id.equals(prefs.getCurrentConvId())) {
                            prefs.setCurrentConvId("");
                        }
                        refresh();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private static String formatTime(long ts) {
        if (ts < 946684800000L) return ""; // before 2000: device clock is obviously wrong
        try {
            return new SimpleDateFormat("MM-dd HH:mm", Locale.US).format(new Date(ts));
        } catch (Throwable t) {
            return "";
        }
    }
}
