package com.example.wordbook;

import java.io.Serializable;

public class Word implements Serializable {
    private int id;
    private String english;
    private String korean;
    private String example;
    private int correctCount;
    private int totalCount;

    public Word(int id, String english, String korean, String example) {
        this.id = id;
        this.english = english;
        this.korean = korean;
        this.example = example;
        this.correctCount = 0;
        this.totalCount = 0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEnglish() { return english; }
    public void setEnglish(String english) { this.english = english; }
    public String getKorean() { return korean; }
    public void setKorean(String korean) { this.korean = korean; }
    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }
    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int correctCount) { this.correctCount = correctCount; }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }

    public String getAccuracyString() {
        if (totalCount == 0) return "미응시";
        int rate = (int)((correctCount * 100.0) / totalCount);
        return rate + "%";
    }
}
