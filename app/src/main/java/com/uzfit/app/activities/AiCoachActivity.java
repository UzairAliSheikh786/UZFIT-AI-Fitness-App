package com.uzfit.app.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.uzfit.app.R;
import com.uzfit.app.data.DatabaseHelper;
import com.uzfit.app.data.SampleDataProvider;
import com.uzfit.app.data.SessionManager;

/**
 * Interactive on-device AI Coach chat screen grounded in real SQLite stats and
 * SharedPreferences goal (no external paid API key required).
 */
public class AiCoachActivity extends AppCompatActivity {

    private LinearLayout llMessages;
    private ScrollView svChat;
    private EditText etInput;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_coach);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_ai_coach);
        toolbar.setNavigationOnClickListener(v -> finish());

        llMessages = findViewById(R.id.ll_coach_messages);
        svChat = findViewById(R.id.sv_coach_chat);
        etInput = findViewById(R.id.et_coach_input);

        addBubble("Hello " + sessionManager.getUserName()
                + "! Ask me for today's workout plan, squat/push-up/curl cues, or a review of your SQLite progress.", false);

        findViewById(R.id.btn_coach_send).setOnClickListener(v -> {
            String text = etInput.getText().toString().trim();
            if (!text.isEmpty()) {
                sendQuestion(text);
                etInput.setText("");
            }
        });

        findViewById(R.id.btn_prompt_plan).setOnClickListener(v -> sendQuestion("Give me today's workout plan"));
        findViewById(R.id.btn_prompt_squat).setOnClickListener(v -> sendQuestion("Squat form cues"));
        findViewById(R.id.btn_prompt_progress).setOnClickListener(v -> sendQuestion("Check my progress and ROM"));
    }

    private void sendQuestion(String question) {
        addBubble(question, true);
        String reply = SampleDataProvider.generateCoachReply(
                question,
                sessionManager.getPrimaryGoal(),
                dbHelper.getTotalSessions(),
                dbHelper.getTotalReps(),
                dbHelper.getAverageRom()
        );
        addBubble(reply, false);
    }

    private void addBubble(String text, boolean isUser) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(14f);
        bubble.setPadding(36, 26, 36, 26);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = 14;
        params.gravity = isUser ? Gravity.END : Gravity.START;
        params.setMargins(isUser ? 96 : 0, 14, isUser ? 0 : 72, 0);
        bubble.setLayoutParams(params);

        if (isUser) {
            bubble.setBackgroundColor(ContextCompat.getColor(this, R.color.uz_accent));
            bubble.setTextColor(ContextCompat.getColor(this, R.color.uz_on_accent));
        } else {
            bubble.setBackgroundResource(R.drawable.bg_card);
            bubble.setTextColor(ContextCompat.getColor(this, R.color.uz_text_primary));
        }

        llMessages.addView(bubble);
        svChat.post(() -> svChat.fullScroll(View.FOCUS_DOWN));
    }
}
