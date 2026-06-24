package com.example.wordbook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvProgress, tvQuestion, tvFeedback;
    private ProgressBar progressBar;
    private Button btnOption1, btnOption2, btnOption3, btnOption4, btnNext;

    private WordDatabase db;
    private List<Word> quizWords;
    private int currentIndex = 0;
    private int correctCount = 0;
    private ArrayList<String> wrongWords = new ArrayList<>();
    private String currentAnswer = "";
    private boolean answered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        db = WordDatabase.getInstance(this);
        quizWords = db.getWordsForQuiz();

        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        progressBar = findViewById(R.id.progressBar);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnNext = findViewById(R.id.btnNext);

        View.OnClickListener optionClick = v -> {
            if (!answered) checkAnswer(((Button) v).getText().toString(), (Button) v);
        };
        btnOption1.setOnClickListener(optionClick);
        btnOption2.setOnClickListener(optionClick);
        btnOption3.setOnClickListener(optionClick);
        btnOption4.setOnClickListener(optionClick);

        btnNext.setOnClickListener(v -> {
            currentIndex++;
            if (currentIndex < quizWords.size()) showQuestion();
            else showResult();
        });

        showQuestion();
    }

    private void showQuestion() {
        answered = false;
        tvFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        resetColors();

        Word word = quizWords.get(currentIndex);
        currentAnswer = word.getKorean();

        tvProgress.setText((currentIndex + 1) + " / " + quizWords.size());
        progressBar.setMax(quizWords.size());
        progressBar.setProgress(currentIndex + 1);
        tvQuestion.setText(word.getEnglish());

        List<String> options = makeOptions(word);
        btnOption1.setText(options.get(0));
        btnOption2.setText(options.get(1));
        btnOption3.setText(options.get(2));
        btnOption4.setText(options.get(3));
    }

    private List<String> makeOptions(Word correct) {
        List<String> options = new ArrayList<>();
        options.add(correct.getKorean());

        List<Word> others = db.getAllWords();
        others.removeIf(w -> w.getId() == correct.getId());
        Collections.shuffle(others);

        for (int i = 0; i < Math.min(3, others.size()); i++) options.add(others.get(i).getKorean());

        String[] dummy = {"모르는 단어", "없는 뜻", "오답입니다", "틀린 선택"};
        int di = 0;
        while (options.size() < 4) options.add(dummy[di++ % dummy.length]);

        Collections.shuffle(options);
        return options;
    }

    private void checkAnswer(String selected, Button clicked) {
        answered = true;
        Word word = quizWords.get(currentIndex);

        if (selected.equals(currentAnswer)) {
            clicked.setBackgroundColor(getColor(R.color.correct_green));
            tvFeedback.setText("✓ 정답!");
            tvFeedback.setTextColor(getColor(R.color.correct_green));
            correctCount++;
            word.setCorrectCount(word.getCorrectCount() + 1);
        } else {
            clicked.setBackgroundColor(getColor(R.color.wrong_red));
            tvFeedback.setText("✗ 오답! 정답: " + currentAnswer);
            tvFeedback.setTextColor(getColor(R.color.wrong_red));
            wrongWords.add(word.getEnglish() + " → " + currentAnswer);
            for (Button b : new Button[]{btnOption1, btnOption2, btnOption3, btnOption4}) {
                if (b.getText().toString().equals(currentAnswer)) { b.setBackgroundColor(getColor(R.color.correct_green)); break; }
            }
        }

        word.setTotalCount(word.getTotalCount() + 1);
        db.updateWord(word);

        tvFeedback.setVisibility(View.VISIBLE);
        btnNext.setVisibility(View.VISIBLE);
        btnNext.setText(currentIndex == quizWords.size() - 1 ? "결과 보기" : "다음 문제 →");
    }

    private void resetColors() {
        int c = getColor(R.color.option_default);
        btnOption1.setBackgroundColor(c);
        btnOption2.setBackgroundColor(c);
        btnOption3.setBackgroundColor(c);
        btnOption4.setBackgroundColor(c);
    }

    private void showResult() {
        Intent intent = new Intent(this, QuizResultActivity.class);
        intent.putExtra("correctCount", correctCount);
        intent.putExtra("totalCount", quizWords.size());
        intent.putStringArrayListExtra("wrongWords", wrongWords);
        startActivity(intent);
        finish();
    }
}
