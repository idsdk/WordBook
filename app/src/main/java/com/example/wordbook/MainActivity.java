package com.example.wordbook;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final int REQUEST_ADD = 1001;
    public static final int REQUEST_EDIT = 1002;

    private RecyclerView recyclerView;
    private WordAdapter adapter;
    private TextView tvEmptyMessage, tvWordCount;
    private WordDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = WordDatabase.getInstance(this);

        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        tvWordCount = findViewById(R.id.tvWordCount);
        recyclerView = findViewById(R.id.recyclerView);

        adapter = new WordAdapter(this,
            word -> {
                Intent intent = new Intent(this, AddWordActivity.class);
                intent.putExtra("mode", "edit");
                intent.putExtra("word", word);
                startActivityForResult(intent, REQUEST_EDIT);
            },
            word -> new AlertDialog.Builder(this)
                .setTitle("단어 삭제")
                .setMessage("\"" + word.getEnglish() + "\" 를 삭제할까요?")
                .setPositiveButton("삭제", (d, w) -> { db.deleteWord(word.getId()); loadWords(); })
                .setNegativeButton("취소", null)
                .show()
        );

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddWordActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, REQUEST_ADD);
        });

        findViewById(R.id.btnStartQuiz).setOnClickListener(v -> {
            if (db.getWordCount() < 2) {
                Toast.makeText(this, "단어가 최소 2개 필요합니다.", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, QuizActivity.class));
        });

        loadWords();
    }

    private void loadWords() {
        List<Word> words = db.getAllWords();
        adapter.setWords(words);
        tvWordCount.setText("총 " + words.size() + "개");
        tvEmptyMessage.setVisibility(words.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(words.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadWords();
            Toast.makeText(this, requestCode == REQUEST_ADD ? "단어 추가됨!" : "단어 수정됨!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear_all) {
            new AlertDialog.Builder(this)
                .setTitle("전체 삭제")
                .setMessage("모든 단어를 삭제할까요?")
                .setPositiveButton("삭제", (d, w) -> { db.deleteAll(); loadWords(); })
                .setNegativeButton("취소", null)
                .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWords();
    }
}
