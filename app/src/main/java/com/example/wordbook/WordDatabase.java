package com.example.wordbook;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WordDatabase {
    private static WordDatabase instance;
    private List<Word> wordList;
    private int nextId = 1;
    private SharedPreferences prefs;
    private Gson gson;

    private static final String PREF_NAME = "WordBookPrefs";
    private static final String KEY_WORDS = "words";
    private static final String KEY_NEXT_ID = "nextId";

    private WordDatabase(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        load();
    }

    public static synchronized WordDatabase getInstance(Context context) {
        if (instance == null) instance = new WordDatabase(context);
        return instance;
    }

    private void load() {
        String json = prefs.getString(KEY_WORDS, null);
        nextId = prefs.getInt(KEY_NEXT_ID, 1);
        if (json != null) {
            Type type = new TypeToken<List<Word>>(){}.getType();
            wordList = gson.fromJson(json, type);
        } else {
            wordList = new ArrayList<>();
            addSamples();
        }
    }

    private void addSamples() {
        wordList.add(new Word(nextId++, "apple", "사과", "I eat an apple every day."));
        wordList.add(new Word(nextId++, "beautiful", "아름다운", "She is beautiful."));
        wordList.add(new Word(nextId++, "challenge", "도전", "Life is a challenge."));
        wordList.add(new Word(nextId++, "diligent", "부지런한", "He is diligent."));
        wordList.add(new Word(nextId++, "eloquent", "유창한", "She gave an eloquent speech."));
        save();
    }

    private void save() {
        prefs.edit().putString(KEY_WORDS, gson.toJson(wordList)).putInt(KEY_NEXT_ID, nextId).apply();
    }

    public List<Word> getAllWords() { return new ArrayList<>(wordList); }

    public void addWord(Word word) {
        word.setId(nextId++);
        wordList.add(word);
        save();
    }

    public void updateWord(Word updated) {
        for (int i = 0; i < wordList.size(); i++) {
            if (wordList.get(i).getId() == updated.getId()) {
                wordList.set(i, updated);
                break;
            }
        }
        save();
    }

    public void deleteWord(int id) {
        wordList.removeIf(w -> w.getId() == id);
        save();
    }

    public void deleteAll() {
        wordList.clear();
        save();
    }

    public int getWordCount() { return wordList.size(); }

    public List<Word> getWordsForQuiz() {
        List<Word> list = new ArrayList<>(wordList);
        Collections.shuffle(list);
        return list;
    }
}
