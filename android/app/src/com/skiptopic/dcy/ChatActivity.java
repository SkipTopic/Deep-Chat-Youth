package com.skiptopic.dcy;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.ClipboardManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ChatActivity extends Activity {
    private static final int REQ_KEY = 1;
    private static final int REQ_CAMERA = 2;
    private static final int REQ_GALLERY = 3;
    private static final int REQ_RECORD_PERM = 10;
    private static final int MAX_IMAGE_SIDE = 768;
    private static final int THUMB_SIDE = 220;
    private static final int COLOR_PRIMARY = 0xFF4D6BFE;
    private static final int COLOR_ICON = 0xFF22262E;

    private static final int COLOR_TEXT = 0xFF1F2329;
    private static final int COLOR_SUB = 0xFF6B7280;
    private static final int COLOR_HINT = 0xFF8A8F99;
    private static final int COLOR_ERROR = 0xFFD93025;

    private Prefs prefs;
    private Conv conv;
    private final Handler ui = new Handler();

    private ScrollView scrollView;
    private LinearLayout messagesView;
    private EditText editInput;
    private Button btnSend;
    private ImageButton btnMic;
    private Button btnTalk;
    private TextView txtTitle;
    private LinearLayout attachBar;
    private ImageView attachThumb;

    private String attachedImage;
    private Bitmap attachedBitmap;

    private boolean voiceMode = false;
    private VoiceRecorder recorder;
    private boolean recordingHold = false;
    private boolean transcribing = false;
    private Api.Call transcribeCall;
    private final Runnable voiceTick = new Runnable() {
        public void run() {
            if (!recordingHold || recorder == null) return;
            if (recorder.isLimitReached() || recorder.elapsedMs() >= VoiceRecorder.MAX_SECONDS * 1000L) {
                finishVoiceHold();
                return;
            }
            int sec = (int) (recorder.elapsedMs() / 1000);
            btnTalk.setText("松开 结束（" + sec + " 秒）");
            ui.postDelayed(this, 250);
        }
    };

    private volatile boolean generating = false;
    private Api.Call currentCall;
    private String streamCardId = "";
    private Msg pendingMsg;
    private LinearLayout pendingBubble;
    private TextView pendingTextView;
    private TextView pendingThinkingView;

    private boolean keyPromptShown = false;
    private String lastProviderId;
    private boolean clockWarned = false;
    private boolean renderedShowThinking = false;
    private String debugPrefill;
    private int screenWidth;

    // Streaming text/thinking arrives much faster than the screen needs to refresh on
    // low-end phones; coalesce updates to at most ~16 fps instead of relayout per chunk.
    private static final int STREAM_REFRESH_MS = 60;
    private static final int THINKING_REFRESH_MS = 100;
    private String latestStreamText;
    private String latestStreamThinking;
    private boolean streamTextScheduled = false;
    private boolean streamThinkingScheduled = false;
    private final Runnable flushStreamText = new Runnable() {
        public void run() {
            streamTextScheduled = false;
            if (pendingMsg == null || pendingTextView == null) return;
            String t = latestStreamText;
            if (t == null) return;
            latestStreamText = null;
            boolean follow = isNearBottom();
            pendingTextView.setTextColor(COLOR_TEXT);
            pendingTextView.setText(Markdown.render(t));
            if (follow) scrollToBottom();
        }
    };
    private final Runnable flushStreamThinking = new Runnable() {
        public void run() {
            streamThinkingScheduled = false;
            if (pendingMsg == null || pendingThinkingView == null) return;
            String t = latestStreamThinking;
            if (t == null) return;
            latestStreamThinking = null;
            boolean follow = isNearBottom();
            pendingThinkingView.setText("思考过程：\n" + t);
            if (follow) scrollToBottom();
        }
    };

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyDebugIntent(getIntent());
        setContentView(R.layout.chat);
        prefs = new Prefs(this);
        screenWidth = getResources().getDisplayMetrics().widthPixels;

        scrollView = (ScrollView) findViewById(R.id.scroll);
        messagesView = (LinearLayout) findViewById(R.id.messages);
        editInput = (EditText) findViewById(R.id.edit_input);
        if (debugPrefill != null) {
            editInput.setText(debugPrefill);
            editInput.setSelection(editInput.getText().length());
        }
        btnSend = (Button) findViewById(R.id.btn_send);
        btnMic = (ImageButton) findViewById(R.id.btn_mic);
        btnTalk = (Button) findViewById(R.id.btn_talk);
        txtTitle = (TextView) findViewById(R.id.txt_title);
        attachBar = (LinearLayout) findViewById(R.id.attach_bar);
        attachThumb = (ImageView) findViewById(R.id.attach_thumb);

        findViewById(R.id.btn_new_chat).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                newConversation();
            }
        });
        findViewById(R.id.btn_menu).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (generating) {
                    Ui.toast(ChatActivity.this, "正在回复中，请先停止");
                    return;
                }
                startActivity(new Intent(ChatActivity.this, ChatListActivity.class));
            }
        });
        btnSend.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (generating) stopGeneration();
                else sendMessage();
            }
        });
        findViewById(R.id.btn_attach).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showAttachMenu();
            }
        });
        findViewById(R.id.attach_cancel).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                clearAttachment();
            }
        });
        btnMic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                toggleVoiceMode();
            }
        });
        btnTalk.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getAction();
                if (action == MotionEvent.ACTION_DOWN) {
                    startVoiceHold();
                    return true;
                } else if (action == MotionEvent.ACTION_UP) {
                    if (recordingHold) finishVoiceHold();
                    return true;
                } else if (action == MotionEvent.ACTION_CANCEL) {
                    if (recordingHold) cancelVoiceHold("已取消录音");
                    return true;
                }
                return true;
            }
        });
    }

    // ------------------------------------------------------------- voice input
    private boolean hasRecordPermission() {
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            java.lang.reflect.Method m = getClass().getMethod("checkSelfPermission", String.class);
            Object r = m.invoke(this, "android.permission.RECORD_AUDIO");
            return !(r instanceof Integer) || ((Integer) r).intValue() == 0;
        } catch (Throwable t) {
            return true;
        }
    }

    private void requestRecordPermission() {
        try {
            java.lang.reflect.Method m = getClass().getMethod("requestPermissions",
                    String[].class, int.class);
            m.invoke(this, new String[] { "android.permission.RECORD_AUDIO" }, REQ_RECORD_PERM);
        } catch (Throwable ignore) {
        }
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode != REQ_RECORD_PERM) return;
        boolean granted = grantResults != null && grantResults.length > 0 && grantResults[0] == 0;
        if (granted) Ui.toast(this, "已允许使用麦克风，按住下方按钮说话");
        else Ui.toast(this, "没有麦克风权限，无法使用语音输入");
    }

    private void toggleVoiceMode() {
        if (!Providers.current(prefs).asr) {
            Ui.toast(this, "语音输入目前仅支持 DeepSeek");
            return;
        }
        if (!voiceMode) {
            if (generating) {
                Ui.toast(this, "正在回复中，请先停止");
                return;
            }
            if (!hasRecordPermission()) requestRecordPermission();
            enterVoiceMode();
        } else {
            exitVoiceMode();
        }
    }

    private void enterVoiceMode() {
        voiceMode = true;
        editInput.setVisibility(View.GONE);
        btnSend.setVisibility(View.GONE);
        btnTalk.setVisibility(View.VISIBLE);
        resetTalkButton();
        try { btnMic.setColorFilter(COLOR_PRIMARY, android.graphics.PorterDuff.Mode.SRC_IN); } catch (Throwable ignore) {}
        hideKeyboard();
        Ui.toast(this, "已切换到语音输入：按住下方按钮说话，松开就发送");
    }

    private void exitVoiceMode() {
        if (recordingHold) cancelVoiceHold(null);
        if (transcribing) {
            Api.Call c = transcribeCall;
            if (c != null) c.abort();
            transcribeCall = null;
            transcribing = false;
        }
        voiceMode = false;
        btnTalk.setVisibility(View.GONE);
        editInput.setVisibility(View.VISIBLE);
        btnSend.setVisibility(View.VISIBLE);
        try { btnMic.setColorFilter(COLOR_ICON, android.graphics.PorterDuff.Mode.SRC_IN); } catch (Throwable ignore) {}
        resetTalkButton();
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(editInput.getWindowToken(), 0);
            editInput.clearFocus();
        } catch (Throwable ignore) {
        }
    }

    private void resetTalkButton() {
        if (btnTalk == null) return;
        btnTalk.setText("按住说话");
        btnTalk.setTextColor(COLOR_PRIMARY);
        btnTalk.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_btn_ghost));
    }

    private void startVoiceHold() {
        if (!voiceMode) return;
        if (transcribing) {
            Ui.toast(this, "正在识别，请稍候");
            return;
        }
        if (generating) {
            Ui.toast(this, "正在回复中，请先停止");
            return;
        }
        if (!hasRecordPermission()) {
            requestRecordPermission();
            Ui.toast(this, "请先允许使用麦克风");
            return;
        }
        if (recordingHold) return;
        try {
            VoiceRecorder r = new VoiceRecorder();
            r.start();
            recorder = r;
            recordingHold = true;
            btnTalk.setText("松开 结束");
            btnTalk.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_btn_primary));
            btnTalk.setTextColor(Color.WHITE);
            ui.postDelayed(voiceTick, 250);
        } catch (Throwable t) {
            recorder = null;
            recordingHold = false;
            resetTalkButton();
            String m = t.getMessage();
            Ui.toast(this, "无法开始录音：" + (m == null || m.length() == 0 ? "未知错误" : m));
        }
    }

    private void cancelVoiceHold(String toastMsg) {
        recordingHold = false;
        ui.removeCallbacks(voiceTick);
        VoiceRecorder r = recorder;
        recorder = null;
        if (r != null) {
            try { r.cancel(); } catch (Throwable ignore) {}
        }
        resetTalkButton();
        if (toastMsg != null) Ui.toast(this, toastMsg);
    }

    private static int leInt(byte[] b, int off) {
        return (b[off] & 0xff) | ((b[off + 1] & 0xff) << 8)
                | ((b[off + 2] & 0xff) << 16) | ((b[off + 3] & 0xff) << 24);
    }

    private void finishVoiceHold() {
        if (!recordingHold) return;
        recordingHold = false;
        ui.removeCallbacks(voiceTick);
        final VoiceRecorder r = recorder;
        recorder = null;
        if (r == null) {
            resetTalkButton();
            return;
        }
        long dur = r.elapsedMs();
        Throwable readErr = r.getReadError();
        byte[] wav = null;
        try {
            wav = r.stop();
        } catch (Throwable ignore) {
        }
        if (wav == null) {
            resetTalkButton();
            if (readErr != null) {
                String m = readErr.getMessage();
                Ui.toast(this, "录音失败：" + (m == null || m.length() == 0 ? "未知错误" : m));
            } else {
                Ui.toast(this, "没有录到声音，请再试一次");
            }
            return;
        }
        int sampleRate = wav.length >= 44 ? leInt(wav, 24) : 0;
        int dataBytes = wav.length - 44;
        int minDataBytes = sampleRate > 0 ? (sampleRate * 2 * 2 / 10) : 4000; // >= ~0.2 s of audio
        if (dur < 300 || dataBytes < minDataBytes) {
            resetTalkButton();
            Ui.toast(this, "说话时间太短，请按住多说一会儿");
            return;
        }
        if (!Providers.current(prefs).asr) {
            resetTalkButton();
            Ui.toast(this, "语音输入目前仅支持 DeepSeek");
            return;
        }
        final String key = prefs.getApiKey();
        if (key.length() == 0) {
            resetTalkButton();
            startActivityForResult(new Intent(this, KeyActivity.class), REQ_KEY);
            return;
        }
        final byte[] audio = wav;
        transcribing = true;
        btnTalk.setText("正在识别…");
        btnTalk.setTextColor(0xFF8A8F99);
        btnTalk.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_btn_ghost));
        final Api.Call call = new Api.Call();
        transcribeCall = call;
        new Thread(new Runnable() {
            public void run() {
                final Api.TranscribeResult res = Api.transcribe(key, audio, call);
                ui.post(new Runnable() {
                    public void run() {
                        if (transcribeCall == call) transcribeCall = null;
                        transcribing = false;
                        resetTalkButton();
                        if (isFinishing() || res.stopped || call.aborted) return;
                        if (res.error != null) {
                            Ui.toast(ChatActivity.this, "语音识别失败：" + res.error);
                            return;
                        }
                        final String text = res.text == null ? "" : res.text.trim();
                        if (text.length() == 0) {
                            Ui.toast(ChatActivity.this, "没有听清，请再说一次");
                            return;
                        }
                        editInput.setText(text);
                        if (generating) {
                            Ui.toast(ChatActivity.this, "已识别为文字，先放在输入框里（正在回复中，稍后可发送）");
                            return;
                        }
                        // Send the recognized text as the user's question.
                        sendMessage();
                    }
                });
            }
        }, "dcy-asr").start();
    }

    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        applyDebugIntent(intent);
        if (debugPrefill != null && editInput != null) {
            editInput.setText(debugPrefill);
            editInput.setSelection(editInput.getText().length());
        }
    }

    /** Debug only: lets tests point the app at a local mock server. */
    private void applyDebugIntent(Intent it) {
        Api.resetDefaults();
        debugPrefill = null;
        if (it == null) return;
        String h = it.getStringExtra("dcy_host");
        String p = it.getStringExtra("dcy_port");
        String insec = it.getStringExtra("dcy_insecure");
        boolean debugTarget = false;
        if (h != null && h.length() > 0) {
            Api.host = h;
            debugTarget = true;
        }
        if (p != null && p.length() > 0) {
            debugTarget = true;
            try { Api.port = Integer.parseInt(p); } catch (Throwable ignore) {}
        }
        if (insec != null && ("1".equals(insec) || "true".equals(insec))) {
            Api.insecure = true;
            debugTarget = true;
        }
        Api.debugTarget = debugTarget;
        String prefillHex = it.getStringExtra("dcy_prefill_hex");
        if (prefillHex != null && prefillHex.length() >= 2 && prefillHex.length() % 2 == 0) {
            try {
                byte[] data = new byte[prefillHex.length() / 2];
                for (int i = 0; i < data.length; i++) {
                    data[i] = (byte) Integer.parseInt(prefillHex.substring(i * 2, i * 2 + 2), 16);
                }
                debugPrefill = new String(data, "UTF-8");
            } catch (Throwable ignore) {
            }
        }
    }

    protected void onResume() {
        super.onResume();
        ensureConversation();
        Providers.Provider prov = Providers.current(prefs);
        if (lastProviderId != null && !lastProviderId.equals(prov.id)) {
            keyPromptShown = false;
            if (voiceMode) exitVoiceMode();
            if (!generating) renderAll();
        }
        btnMic.setVisibility(prov.asr ? View.VISIBLE : View.GONE);
        if (!generating && conv != null && prefs.isShowThinking() != renderedShowThinking) {
            renderAll();
        }
        if (prefs.getApiKey().length() == 0 && !keyPromptShown) {
            keyPromptShown = true;
            startActivityForResult(new Intent(this, KeyActivity.class), REQ_KEY);
        }
        if (!clockWarned && !CertVerifier.clockSane()) {
            clockWarned = true;
            Ui.toast(this, "提示：手机日期好像不对，请到 设置→日期和时间 调对");
        }
        lastProviderId = prov.id;
    }

    private void ensureConversation() {
        if (generating) return;
        String cid = prefs.getCurrentConvId();
        boolean same = conv != null && conv.id.equals(cid) && cid.length() > 0;
        if (same) {
            Conv reloaded = Store.load(this, cid);
            if (reloaded != null) {
                if (reloaded.title != null && !reloaded.title.equals(conv.title)) {
                    conv.title = reloaded.title;
                    conv.titleLocked = reloaded.titleLocked;
                    updateTitle();
                }
                return;
            }
            if (conv.messages.size() > 0) {
                // deleted from the chat list
                conv = Store.create(this);
                prefs.setCurrentConvId(conv.id);
                renderAll();
            }
            return;
        }
        Conv loaded = cid.length() > 0 ? Store.load(this, cid) : null;
        if (loaded != null) {
            conv = loaded;
        } else {
            conv = Store.create(this);
            prefs.setCurrentConvId(conv.id);
        }
        renderAll();
    }

    private void updateTitle() {
        txtTitle.setText(conv.title != null && conv.title.length() > 0 ? conv.title : "新对话");
    }

    private int maxBubbleWidth() {
        return (int) (screenWidth * 0.72f);
    }

    private void renderAll() {
        resetStreamFlush();
        messagesView.removeAllViews();
        pendingMsg = null;
        pendingBubble = null;
        pendingTextView = null;
        pendingThinkingView = null;
        renderedShowThinking = prefs.isShowThinking();
        updateTitle();
        if (conv.messages.isEmpty()) {
            TextView hint = new TextView(this);
            Cards.Card activeCard = Cards.active(this, prefs);
            hint.setText(Cards.DEFAULT_ID.equals(activeCard.id)
                    ? "发条消息，开始和 " + Providers.current(prefs).name + " 聊天吧"
                    : "发条消息，开始和" + activeCard.name + "聊天吧");
            hint.setTextColor(COLOR_HINT);
            hint.setTextSize(13);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(0, Ui.dp(this, 24), 0, 0);
            messagesView.addView(hint, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (int i = 0; i < conv.messages.size(); i++) {
            addBubble(conv.messages.get(i), false);
        }
        scrollToBottom();
    }

    private void addBubble(final Msg m, boolean streaming) {
        final boolean user = m.role == Msg.ROLE_USER;

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 3);
        rlp.bottomMargin = Ui.dp(this, 3);
        row.setLayoutParams(rlp);
        row.setGravity(user ? Gravity.RIGHT : Gravity.LEFT);

        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setBackgroundDrawable(getResources().getDrawable(
                user ? R.drawable.bg_bubble_user : R.drawable.bg_bubble_ai));
        int padH = Ui.dp(this, 10);
        int padV = Ui.dp(this, 7);
        bubble.setPadding(padH, padV, padH, padV);
        bubble.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // image (if any)
        if (m.image != null && m.image.length() > 0) {
            Bitmap bmp = PhotoUtil.decodeBase64Thumb(m.image, THUMB_SIDE);
            if (bmp != null) {
                ImageView iv = new ImageView(this);
                iv.setImageBitmap(bmp);
                iv.setAdjustViewBounds(true);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                int w = Math.min(Ui.dp(this, 160), (int) (screenWidth * 0.55f));
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                        w, ViewGroup.LayoutParams.WRAP_CONTENT);
                ilp.bottomMargin = Ui.dp(this, 4);
                bubble.addView(iv, ilp);
            }
        }

        // thinking (assistant, only when the setting is on)
        TextView thinkingView = null;
        if (!user && prefs.isShowThinking()) {
            boolean hasThinking = m.thinking != null && m.thinking.length() > 0;
            if (streaming || hasThinking) {
                thinkingView = new TextView(this);
                thinkingView.setTextSize(12);
                thinkingView.setTextColor(COLOR_HINT);
                thinkingView.setMaxWidth(maxBubbleWidth());
                thinkingView.setText(hasThinking ? ("思考过程：\n" + m.thinking) : "思考过程：\n（等待中…）");
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.bottomMargin = Ui.dp(this, 4);
                bubble.addView(thinkingView, tlp);
            }
        }

        // main text
        TextView textView = null;
        String text = m.text == null ? "" : m.text;
        if (user || text.length() > 0 || streaming || m.errMsg != null) {
            textView = new TextView(this);
            textView.setTextSize(15);
            textView.setMaxWidth(maxBubbleWidth());
            if (user) {
                textView.setTextColor(Color.WHITE);
                textView.setText(text);
            } else if (m.errMsg != null && text.length() == 0) {
                textView.setTextColor(COLOR_ERROR);
                textView.setText("出错了：" + m.errMsg);
            } else if (text.length() > 0) {
                textView.setTextColor(COLOR_TEXT);
                textView.setText(Markdown.render(text));
            } else {
                textView.setTextColor(COLOR_HINT);
                textView.setText("正在思考…");
            }
            bubble.addView(textView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // error line under partial text
        if (!user && m.errMsg != null && text.length() > 0) {
            TextView errView = new TextView(this);
            errView.setTextSize(12);
            errView.setTextColor(COLOR_ERROR);
            errView.setMaxWidth(maxBubbleWidth());
            errView.setText("出错：" + m.errMsg);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = Ui.dp(this, 4);
            bubble.addView(errView, elp);
        }

        row.addView(bubble);
        messagesView.addView(row);

        final String copyText = (text.length() == 0 || user || m.errMsg != null)
                ? text : Markdown.render(text).toString();
        bubble.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {
                if (copyText == null || copyText.length() == 0) return false;
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    cm.setText(copyText);
                    Ui.toast(ChatActivity.this, "已复制");
                } catch (Throwable ignore) {
                }
                return true;
            }
        });

        if (streaming) {
            pendingMsg = m;
            pendingBubble = bubble;
            pendingTextView = textView;
            pendingThinkingView = thinkingView;
        }
    }

    // ------------------------------------------------------------- sending
    private void sendMessage() {
        if (generating) return;
        final Providers.Provider prov = Providers.current(prefs);
        final String key = prefs.getApiKey();
        if (key.length() == 0) {
            startActivityForResult(new Intent(this, KeyActivity.class), REQ_KEY);
            return;
        }
        String text = editInput.getText().toString().trim();
        final String image = attachedImage;
        if (text.length() == 0 && image == null) return;
        final String model = prefs.getModel();
        if (image != null && !prov.supportsVision(model)) {
            Ui.toast(this, "当前模型不支持图片，请到设置切换模型");
            return;
        }
        boolean webSearchEnabled = prefs.isWebSearch();
        if (webSearchEnabled && !prov.supportsWebSearch(model)) {
            if (Providers.DEEPSEEK.equals(prov.id)) {
                Ui.toast(this, "联网搜索目前只支持 deepseek-flash 模型，请到设置切换模型或关闭联网搜索");
                return;
            } else {
                webSearchEnabled = false;
            }
        }
        final boolean webSearch = webSearchEnabled;

        boolean wantTitle = true;
        for (int i = 0; i < conv.messages.size(); i++) {
            Msg m = conv.messages.get(i);
            if (m.role == Msg.ROLE_AI && m.errMsg == null && m.text != null && m.text.trim().length() > 0) {
                wantTitle = false;
                break;
            }
        }
        boolean firstMessage = conv.messages.size() == 0;

        Msg userMsg = new Msg();
        userMsg.role = Msg.ROLE_USER;
        userMsg.text = text;
        userMsg.image = image;
        userMsg.ts = System.currentTimeMillis();
        conv.messages.add(userMsg);
        if (conv.title == null || conv.title.length() == 0) {
            conv.title = Store.fallbackTitle(conv);
            updateTitle();
        }
        if (firstMessage) messagesView.removeAllViews();
        addBubble(userMsg, false);
        editInput.setText("");
        clearAttachment();

        final Cards.Card card = Cards.active(this, prefs);
        final Cards.Turn turn = Cards.beginTurn(this, card, conv, text);

        final Msg aiMsg = new Msg();
        aiMsg.role = Msg.ROLE_AI;
        aiMsg.ts = System.currentTimeMillis();
        if (turn.localReply != null) {
            // Scripted character reply (self-awareness test / "你变了"): no API call needed.
            aiMsg.text = turn.localReply;
            conv.messages.add(aiMsg);
            Store.save(this, conv);
            addBubble(aiMsg, false);
            scrollToBottom();
            return;
        }
        conv.messages.add(aiMsg);
        Store.save(this, conv);
        addBubble(aiMsg, true);
        scrollToBottom();

        generating = true;
        streamCardId = card.id;
        setSendingUi(true);

        final JSONArray messages;
        try {
            messages = buildRequestMessages(aiMsg, prov.isOpenAi());
        } catch (Throwable t) {
            finishWithError(aiMsg, "构造请求失败：" + t.getMessage());
            return;
        }
        final String systemPrompt = Cards.buildSystemPrompt(this, card, conv, turn, prov);
        final String effort = prefs.getEffort();
        final boolean showThinking = prefs.isShowThinking();
        final boolean titleWanted = wantTitle;
        final Api.Call call = new Api.Call();
        currentCall = call;
        final Msg pendingRef = aiMsg;

        new Thread(new Runnable() {
            public void run() {
                Api.StreamResult res = Api.streamMessage(prov, key, model, effort, showThinking, systemPrompt,
                        messages, titleWanted, webSearch, new Api.Listener() {
                            public void onThinking(final String full) {
                                ui.post(new Runnable() {
                                    public void run() {
                                        if (pendingMsg == pendingRef) onStreamThinking(full);
                                    }
                                });
                            }

                            public void onText(final String full) {
                                ui.post(new Runnable() {
                                    public void run() {
                                        if (pendingMsg == pendingRef) onStreamText(full);
                                    }
                                });
                            }

                            public void onTitle(final String title) {
                                ui.post(new Runnable() {
                                    public void run() {
                                        if (conv == null || conv.titleLocked) return;
                                        if (title != null && title.length() > 0) {
                                            conv.title = title;
                                            conv.titleLocked = true;
                                            updateTitle();
                                        }
                                    }
                                });
                            }

                            public void onStatus(final String status) {
                                ui.post(new Runnable() {
                                    public void run() {
                                        if (pendingMsg != pendingRef) return;
                                        if (pendingMsg.text != null && pendingMsg.text.length() > 0) return;
                                        if (pendingTextView != null && status != null && status.length() > 0) {
                                            pendingTextView.setTextColor(COLOR_HINT);
                                            pendingTextView.setText(status);
                                        }
                                    }
                                });
                            }
                        }, call);
                final Api.StreamResult fr = res;
                ui.post(new Runnable() {
                    public void run() {
                        finishStreaming(pendingRef, fr);
                    }
                });
            }
        }, "dcy-chat").start();
    }

    private JSONArray buildRequestMessages(Msg skipAi, boolean openAi) throws Exception {
        // Build "user + usable assistant" pairs; skip failed / empty rounds so the
        // conversation always alternates user / assistant (required by the API).
        ArrayList<Msg> list = new ArrayList<Msg>();
        for (int i = 0; i < conv.messages.size(); i++) {
            Msg m = conv.messages.get(i);
            if (m != skipAi) list.add(m);
        }
        JSONArray arr = new JSONArray();
        for (int i = 0; i < list.size(); i++) {
            Msg m = list.get(i);
            if (m.role == Msg.ROLE_USER) {
                boolean isLast = i == list.size() - 1;
                Msg next = (!isLast && list.get(i + 1).role == Msg.ROLE_AI) ? list.get(i + 1) : null;
                boolean usableReply = next != null && next.errMsg == null && !next.refused
                        && next.text != null && next.text.trim().length() > 0;
                if (!isLast && !usableReply) continue;
                appendUser(arr, m, openAi);
            } else {
                if (m.errMsg != null || m.refused || m.text == null || m.text.trim().length() == 0) continue;
                JSONObject a = new JSONObject();
                a.put("role", "assistant");
                if (openAi) {
                    a.put("content", m.text);
                } else {
                    JSONArray content = new JSONArray();
                    JSONObject tb = new JSONObject();
                    tb.put("type", "text");
                    tb.put("text", m.text);
                    content.put(tb);
                    a.put("content", content);
                }
                arr.put(a);
            }
        }
        return arr;
    }

    private static void appendUser(JSONArray arr, Msg m, boolean openAi) throws Exception {
        JSONObject u = new JSONObject();
        u.put("role", "user");
        boolean hasImage = m.image != null && m.image.length() > 0;
        boolean hasText = m.text != null && m.text.length() > 0;
        if (openAi) {
            if (hasImage) {
                JSONArray content = new JSONArray();
                if (hasText) {
                    JSONObject tb = new JSONObject();
                    tb.put("type", "text");
                    tb.put("text", m.text);
                    content.put(tb);
                }
                JSONObject img = new JSONObject();
                img.put("type", "image_url");
                JSONObject url = new JSONObject();
                url.put("url", "data:image/jpeg;base64," + m.image);
                img.put("image_url", url);
                content.put(img);
                u.put("content", content);
            } else {
                u.put("content", m.text == null ? "" : m.text);
            }
            arr.put(u);
            return;
        }
        if (hasImage) {
            JSONArray content = new JSONArray();
            JSONObject img = new JSONObject();
            img.put("type", "image");
            JSONObject src = new JSONObject();
            src.put("type", "base64");
            src.put("media_type", "image/jpeg");
            src.put("data", m.image);
            img.put("source", src);
            content.put(img);
            if (hasText) {
                JSONObject tb = new JSONObject();
                tb.put("type", "text");
                tb.put("text", m.text);
                content.put(tb);
            }
            u.put("content", content);
        } else {
            u.put("content", m.text == null ? "" : m.text);
        }
        arr.put(u);
    }

    private void onStreamText(String fullText) {
        if (pendingMsg == null) return;
        String shown = Cards.WILL_ID.equals(streamCardId)
                ? Cards.stripMemoryTagsStreaming(fullText) : fullText;
        pendingMsg.text = shown;
        latestStreamText = shown;
        if (!streamTextScheduled) {
            streamTextScheduled = true;
            ui.postDelayed(flushStreamText, STREAM_REFRESH_MS);
        }
    }

    private void onStreamThinking(String fullThinking) {
        if (pendingMsg == null) return;
        pendingMsg.thinking = fullThinking;
        latestStreamThinking = fullThinking;
        if (!streamThinkingScheduled) {
            streamThinkingScheduled = true;
            ui.postDelayed(flushStreamThinking, THINKING_REFRESH_MS);
        }
    }

    private void resetStreamFlush() {
        ui.removeCallbacks(flushStreamText);
        ui.removeCallbacks(flushStreamThinking);
        streamTextScheduled = false;
        streamThinkingScheduled = false;
        latestStreamText = null;
        latestStreamThinking = null;
    }

    /** True when the chat is scrolled at (or very close to) the bottom. */
    private boolean isNearBottom() {
        try {
            View child = scrollView.getChildAt(0);
            if (child == null) return true;
            int diff = child.getBottom() - (scrollView.getScrollY() + scrollView.getHeight());
            return diff <= Ui.dp(this, 40);
        } catch (Throwable t) {
            return true;
        }
    }

    private void finishWithError(Msg aiMsg, String error) {
        generating = false;
        currentCall = null;
        streamCardId = "";
        setSendingUi(false);
        resetStreamFlush();
        aiMsg.errMsg = error;
        removeThinkingPlaceholder();
        if (pendingTextView != null) {
            pendingTextView.setTextColor(COLOR_ERROR);
            pendingTextView.setText("出错了：" + error);
        }
        pendingMsg = null;
        pendingBubble = null;
        pendingTextView = null;
        pendingThinkingView = null;
        Store.save(this, conv);
    }

    private void finishStreaming(Msg aiMsg, Api.StreamResult res) {
        generating = false;
        currentCall = null;
        String cardIdForReply = streamCardId;
        streamCardId = "";
        setSendingUi(false);
        resetStreamFlush();

        aiMsg.text = res.text == null ? "" : res.text;
        aiMsg.thinking = res.thinking == null ? "" : res.thinking;
        if (res.refused) {
            aiMsg.text = "你好，这个问题我暂时无法回答，让我们换个话题再聊聊吧。";
            aiMsg.thinking = "";
            aiMsg.refused = true;
        } else if (Cards.WILL_ID.equals(cardIdForReply)) {
            Cards.Parsed parsed = Cards.extractMemories(aiMsg.text);
            aiMsg.text = parsed.text;
            Cards.addMemories(this, Cards.WILL_ID, parsed.memories);
        }

        if (res.stopped && aiMsg.text.length() == 0) {
            // stopped before any text arrived: drop the empty placeholder
            int idx = conv.messages.indexOf(aiMsg);
            if (idx >= 0) conv.messages.remove(idx);
            if (pendingBubble != null && pendingBubble.getParent() instanceof View) {
                View row = (View) pendingBubble.getParent();
                if (row.getParent() instanceof LinearLayout) {
                    ((LinearLayout) row.getParent()).removeView(row);
                }
            }
            pendingMsg = null;
            pendingBubble = null;
            pendingTextView = null;
            pendingThinkingView = null;
            Store.save(this, conv);
            return;
        }

        if (!res.stopped && res.error != null) {
            aiMsg.errMsg = res.error;
        }
        if (aiMsg.text.length() == 0 && aiMsg.errMsg == null) {
            aiMsg.errMsg = "没有收到回复内容";
        }
        if (res.title != null && res.title.length() > 0 && !conv.titleLocked) {
            conv.title = res.title;
            conv.titleLocked = true;
            updateTitle();
        }

        if (pendingTextView != null) {
            if (aiMsg.errMsg != null && aiMsg.text.length() == 0) {
                pendingTextView.setTextColor(COLOR_ERROR);
                pendingTextView.setText("出错了：" + aiMsg.errMsg);
            } else {
                pendingTextView.setTextColor(COLOR_TEXT);
                pendingTextView.setText(Markdown.render(aiMsg.text));
            }
        }
        if (aiMsg.errMsg != null && aiMsg.text.length() > 0 && pendingBubble != null) {
            TextView errView = new TextView(this);
            errView.setTextSize(12);
            errView.setTextColor(COLOR_ERROR);
            errView.setMaxWidth(maxBubbleWidth());
            errView.setText("出错：" + aiMsg.errMsg);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = Ui.dp(this, 4);
            pendingBubble.addView(errView, elp);
        }
        if (pendingThinkingView != null && aiMsg.thinking.length() > 0) {
            pendingThinkingView.setText("思考过程：\n" + aiMsg.thinking);
        }
        if (aiMsg.thinking.length() == 0) removeThinkingPlaceholder();
        pendingMsg = null;
        pendingBubble = null;
        pendingTextView = null;
        pendingThinkingView = null;
        Store.save(this, conv);
        scrollToBottom();
    }

    /** Drops the gray "思考过程：（等待中…）" placeholder when no thinking arrived (e.g. errors). */
    private void removeThinkingPlaceholder() {
        if (pendingThinkingView == null) return;
        try {
            if (pendingThinkingView.getParent() instanceof ViewGroup) {
                ((ViewGroup) pendingThinkingView.getParent()).removeView(pendingThinkingView);
            }
        } catch (Throwable ignore) {
        }
        pendingThinkingView = null;
    }

    private void stopGeneration() {
        Api.Call c = currentCall;
        if (c != null) c.abort();
    }

    private void setSendingUi(boolean sending) {
        if (sending) {
            btnSend.setText("停止");
            btnSend.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_btn_stop));
        } else {
            btnSend.setText("发送");
            btnSend.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_btn_primary));
        }
    }

    private void newConversation() {
        if (generating) {
            Ui.toast(this, "正在回复中，请先停止");
            return;
        }
        if (conv != null && conv.messages.size() == 0) {
            Ui.toast(this, "已经是新对话");
            return;
        }
        conv = Store.create(this);
        prefs.setCurrentConvId(conv.id);
        renderAll();
        Ui.toast(this, "已开始新对话");
    }

    // ------------------------------------------------------------- images
    private void showAttachMenu() {
        if (generating) {
            Ui.toast(this, "正在回复中，请稍候");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("发送图片")
                .setItems(new String[] { "拍照", "从相册选择" }, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) takePhoto();
                        else pickGallery();
                    }
                })
                .show();
    }

    private void takePhoto() {
        try {
            Intent it = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(it, REQ_CAMERA);
        } catch (Throwable t) {
            Ui.toast(this, "没有找到相机应用");
        }
    }

    private void pickGallery() {
        try {
            Intent it = new Intent(Intent.ACTION_GET_CONTENT);
            it.setType("image/*");
            startActivityForResult(Intent.createChooser(it, "选择图片"), REQ_GALLERY);
        } catch (Throwable t) {
            Ui.toast(this, "没有找到相册应用");
        }
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_KEY) return;
        if (resultCode != RESULT_OK || data == null) return;
        if (requestCode == REQ_CAMERA) {
            try {
                Object extra = data.getExtras() != null ? data.getExtras().get("data") : null;
                if (extra instanceof Bitmap) {
                    setAttachment((Bitmap) extra);
                } else {
                    Ui.toast(this, "没有拍到照片");
                }
            } catch (Throwable t) {
                Ui.toast(this, "读取照片失败");
            }
        } else if (requestCode == REQ_GALLERY) {
            Uri uri = data.getData();
            if (uri == null) return;
            try {
                Bitmap bmp = PhotoUtil.decodeFromUri(getContentResolver(), uri, MAX_IMAGE_SIDE);
                if (bmp != null) setAttachment(bmp);
                else Ui.toast(this, "读取图片失败");
            } catch (Throwable t) {
                Ui.toast(this, "读取图片失败：" + t.getMessage());
            }
        }
    }

    private void setAttachment(Bitmap bmp) {
        if (!Providers.current(prefs).supportsVision(prefs.getModel())) {
            Ui.toast(this, "当前模型不支持图片，发送前请到设置切换模型");
            return;
        }
        try {
            Bitmap small = PhotoUtil.scaleDown(bmp, MAX_IMAGE_SIDE);
            String b64 = PhotoUtil.toJpegBase64(small, 72);
            if (b64 == null || b64.length() == 0) {
                Ui.toast(this, "图片处理失败");
                return;
            }
            attachedImage = b64;
            attachedBitmap = small;
            attachThumb.setImageBitmap(small);
            attachBar.setVisibility(View.VISIBLE);
        } catch (Throwable t) {
            Ui.toast(this, "图片处理失败");
        }
    }

    private void clearAttachment() {
        attachedImage = null;
        try { attachThumb.setImageBitmap(null); } catch (Throwable ignore) {}
        if (attachedBitmap != null) {
            try { attachedBitmap.recycle(); } catch (Throwable ignore) {}
            attachedBitmap = null;
        }
        try { attachBar.setVisibility(View.GONE); } catch (Throwable ignore) {}
    }

    private void scrollToBottom() {
        scrollView.post(new Runnable() {
            public void run() {
                try { scrollView.fullScroll(View.FOCUS_DOWN); } catch (Throwable ignore) {}
            }
        });
    }

    protected void onPause() {
        super.onPause();
        if (recordingHold) cancelVoiceHold(null);
    }

    protected void onDestroy() {
        Api.Call c = currentCall;
        if (c != null) c.abort();
        Api.Call tc = transcribeCall;
        if (tc != null) tc.abort();
        if (recordingHold || recorder != null) cancelVoiceHold(null);
        resetStreamFlush();
        clearAttachment();
        super.onDestroy();
    }
}
