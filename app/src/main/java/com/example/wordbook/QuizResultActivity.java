package com.example.wordbook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class QuizResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        int correct = getIntent().getIntExtra("correctCount", 0);
        int total = getIntent().getIntExtra("totalCount", 0);
        ArrayList<String> wrongWords = getIntent().getStringArrayListExtra("wrongWords");

        int score = total > 0 ? (correct * 100) / total : 0;

        ((TextView) findViewById(R.id.tvScore)).setText(score + "점");
        ((TextView) findViewById(R.id.tvCorrect)).setText(correct + " / " + total + " 정답");

        TextView tvGrade = findViewById(R.id.tvGrade);
        if (score >= 90) { tvGrade.setText("🏆 완벽해요!"); tvGrade.setTextColor(getColor(R.color.correct_green)); }
        else if (score >= 70) { tvGrade.setText("👍 잘 했어요!"); tvGrade.setTextColor(getColor(R.color.grade_good)); }
        else if (score >= 50) { tvGrade.setText("📚 조금 더 공부해요"); tvGrade.setTextColor(getColor(R.color.grade_normal)); }
        else { tvGrade.setText("💪 다시 도전!"); tvGrade.setTextColor(getColor(R.color.wrong_red)); }

        TextView tvWrong = findViewById(R.id.tvWrongList);
        if (wrongWords != null && !wrongWords.isEmpty()) {
            StringBuilder sb = new StringBuilder("📝 틀린 단어\n\n");
            for (String w : wrongWords) sb.append("• ").append(w).append("\n");
            tvWrong.setText(sb.toString());
        } else {
            tvWrong.setText("🎉 모두 맞혔습니다!");
        }

        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });

        findViewById(R.id.btnGoHome).setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }
}
