package com.example.wordbook;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AddWordActivity extends AppCompatActivity {

    private EditText etEnglish, etKorean, etExample;
    private WordDatabase db;
    private Word editingWord;
    private String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_word);

        db = WordDatabase.getInstance(this);
        etEnglish = findViewById(R.id.etEnglish);
        etKorean = findViewById(R.id.etKorean);
        etExample = findViewById(R.id.etExample);

        Intent intent = getIntent();
        mode = intent.getStringExtra("mode");

        TextView tvTitle = findViewById(R.id.tvTitle);
        Button btnSave = findViewById(R.id.btnSave);

        if ("edit".equals(mode)) {
            editingWord = (Word) intent.getSerializableExtra("word");
            tvTitle.setText("단어 수정");
            btnSave.setText("수정 완료");
            etEnglish.setText(editingWord.getEnglish());
            etKorean.setText(editingWord.getKorean());
            etExample.setText(editingWord.getExample());
            etEnglish.setEnabled(false);
        }

        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnCancel).setOnClickListener(v -> { setResult(RESULT_CANCELED); finish(); });
    }

    private void save() {
        String english = etEnglish.getText().toString().trim().toLowerCase();
        String korean = etKorean.getText().toString().trim();
        String example = etExample.getText().toString().trim();

        if (TextUtils.isEmpty(english)) { etEnglish.setError("영단어를 입력하세요"); etEnglish.requestFocus(); return; }
        if (TextUtils.isEmpty(korean)) { etKorean.setError("뜻을 입력하세요"); etKorean.requestFocus(); return; }

        if ("edit".equals(mode) && editingWord != null) {
            editingWord.setKorean(korean);
            editingWord.setExample(example);
            db.updateWord(editingWord);
        } else {
            db.addWord(new Word(0, english, korean, example));
        }

        setResult(RESULT_OK);
        finish();
    }
}
