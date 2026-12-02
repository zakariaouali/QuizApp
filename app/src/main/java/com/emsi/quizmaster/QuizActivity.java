/*
 * Projet : QuizMaster
 * Fichier : QuizActivity.java
 * Description : Partie de quiz (questions, chronomètre, score et résultat)
 * Responsable(s) :
 * - Fatima Ezzahra Azeroual
 */
package com.emsi.quizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private static final String TAG = "QuizActivity";
    private static final int POINTS_PER_ANSWER = 20;
    private static final long NEXT_DELAY = 1200;

    private static final String STATE_INDEX = "index";
    private static final String STATE_SCORE = "score";
    private static final String STATE_GOOD = "good";
    private static final String STATE_BAD = "bad";
    private static final String STATE_TIME = "time";
    private static final String STATE_FINISHED = "finished";

    private String pseudo;
    private String category;
    private String level;

    private List<Question> questions;
    private long questionDuration;

    private int currentIndex = 0;
    private int score = 0;
    private int goodAnswers = 0;
    private int badAnswers = 0;
    private long timeLeft;
    private boolean answered = false;
    private boolean finished = false;

    private TextView textProgress;
    private TextView textScore;
    private TextView textTimer;
    private TextView textQuestion;
    private ProgressBar progressQuiz;
    private Button[] answerButtons;
    private View layoutGame;
    private View layoutResult;
    private View layoutResultButtons;

    private CountDownTimer timer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable nextQuestion = this::goToNextQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        Log.d(TAG, "onCreate");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        pseudo = getIntent().getStringExtra(Keys.EXTRA_PSEUDO);
        category = getIntent().getStringExtra(Keys.EXTRA_CATEGORY);
        level = getIntent().getStringExtra(Keys.EXTRA_LEVEL);
        getSupportActionBar().setTitle(category);

        questions = QuestionBank.getQuestions(this, category, level);
        questionDuration = QuestionBank.getDuration(this, level);

        textProgress = findViewById(R.id.textProgress);
        textScore = findViewById(R.id.textScore);
        textTimer = findViewById(R.id.textTimer);
        textQuestion = findViewById(R.id.textQuestion);
        progressQuiz = findViewById(R.id.progressQuiz);
        layoutGame = findViewById(R.id.layoutGame);
        layoutResult = findViewById(R.id.layoutResult);
        layoutResultButtons = findViewById(R.id.layoutResultButtons);

        TextView textMeta = findViewById(R.id.textMeta);
        textMeta.setText(getString(R.string.quiz_meta, category, level));
        progressQuiz.setMax(questions.size());

        answerButtons = new Button[]{
                findViewById(R.id.btnAnswer1),
                findViewById(R.id.btnAnswer2),
                findViewById(R.id.btnAnswer3),
                findViewById(R.id.btnAnswer4)
        };
        for (int i = 0; i < answerButtons.length; i++) {
            int index = i;
            answerButtons[i].setOnClickListener(v -> checkAnswer(index));
        }

        Button btnLeaderboard = findViewById(R.id.btnLeaderboard);
        Button btnReplay = findViewById(R.id.btnReplay);
        btnLeaderboard.setOnClickListener(v -> openLeaderboard());
        btnReplay.setOnClickListener(v -> replay());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                askToQuit();
            }
        });

        if (savedInstanceState != null) {
            currentIndex = savedInstanceState.getInt(STATE_INDEX);
            score = savedInstanceState.getInt(STATE_SCORE);
            goodAnswers = savedInstanceState.getInt(STATE_GOOD);
            badAnswers = savedInstanceState.getInt(STATE_BAD);
            timeLeft = savedInstanceState.getLong(STATE_TIME);
            finished = savedInstanceState.getBoolean(STATE_FINISHED);
        } else {
            timeLeft = questionDuration;
        }

        if (finished) {
            showResult();
        } else {
            showQuestion();
        }
    }

    private void showQuestion() {
        answered = false;
        Question question = questions.get(currentIndex);

        textProgress.setText(getString(R.string.quiz_progress, currentIndex + 1, questions.size()));
        progressQuiz.setProgress(currentIndex + 1);
        textQuestion.setText(question.getText());
        updateScore();
        updateTimer();

        String[] answers = question.getAnswers();
        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setText(answers[i]);
            answerButtons[i].setEnabled(true);
            answerButtons[i].setBackgroundResource(R.drawable.bg_answer);
        }
    }

    private void startTimer() {
        stopTimer();
        timer = new CountDownTimer(timeLeft, 250) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft = millisUntilFinished;
                updateTimer();
            }

            @Override
            public void onFinish() {
                timeLeft = 0;
                updateTimer();
                onTimeUp();
            }
        }.start();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void updateTimer() {
        long seconds = (timeLeft + 999) / 1000;
        textTimer.setText(getString(R.string.quiz_timer, (int) seconds));
        int color = seconds <= 5 ? R.color.level_hard : R.color.ink;
        textTimer.setTextColor(ContextCompat.getColor(this, color));
    }

    private void updateScore() {
        textScore.setText(getString(R.string.quiz_score, score));
    }

    private void checkAnswer(int index) {
        if (answered) {
            return;
        }
        answered = true;
        stopTimer();

        int correct = questions.get(currentIndex).getCorrectIndex();
        if (index == correct) {
            score += POINTS_PER_ANSWER;
            goodAnswers++;
        } else {
            badAnswers++;
            answerButtons[index].setBackgroundResource(R.drawable.bg_answer_wrong);
        }
        answerButtons[correct].setBackgroundResource(R.drawable.bg_answer_correct);
        updateScore();
        lockAnswers();
        handler.postDelayed(nextQuestion, NEXT_DELAY);
    }

    private void onTimeUp() {
        if (answered) {
            return;
        }
        answered = true;
        badAnswers++;
        int correct = questions.get(currentIndex).getCorrectIndex();
        answerButtons[correct].setBackgroundResource(R.drawable.bg_answer_correct);
        lockAnswers();
        Toast.makeText(this, R.string.quiz_time_up, Toast.LENGTH_SHORT).show();
        handler.postDelayed(nextQuestion, NEXT_DELAY);
    }

    private void lockAnswers() {
        for (Button button : answerButtons) {
            button.setEnabled(false);
        }
    }

    private void goToNextQuestion() {
        currentIndex++;
        if (currentIndex >= questions.size()) {
            showResult();
        } else {
            timeLeft = questionDuration;
            showQuestion();
            startTimer();
        }
    }

    private void showResult() {
        finished = true;
        stopTimer();
        handler.removeCallbacks(nextQuestion);

        layoutGame.setVisibility(View.GONE);
        layoutResult.setVisibility(View.VISIBLE);
        layoutResultButtons.setVisibility(View.VISIBLE);
        getSupportActionBar().setTitle(R.string.title_result);
        invalidateOptionsMenu();

        TextView textResultTitle = findViewById(R.id.textResultTitle);
        TextView textResultMeta = findViewById(R.id.textResultMeta);
        TextView textFinalScore = findViewById(R.id.textFinalScore);
        TextView textGood = findViewById(R.id.textGood);
        TextView textBad = findViewById(R.id.textBad);

        int total = questions.size();
        int titleRes;
        if (goodAnswers * 5 >= total * 4) {
            titleRes = R.string.result_excellent;
        } else if (goodAnswers * 2 >= total) {
            titleRes = R.string.result_good;
        } else {
            titleRes = R.string.result_low;
        }
        textResultTitle.setText(getString(titleRes, pseudo));
        textResultMeta.setText(getString(R.string.quiz_meta, category, level));
        textFinalScore.setText(String.valueOf(score));
        textGood.setText(String.valueOf(goodAnswers));
        textBad.setText(String.valueOf(badAnswers));
    }

    private void askToQuit() {
        if (finished) {
            finish();
            return;
        }
        pauseGame();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.quiz_quit_title)
                .setMessage(R.string.quiz_quit_message)
                .setCancelable(false)
                .setPositiveButton(R.string.btn_quit, (dialog, which) -> finish())
                .setNegativeButton(R.string.btn_continue, (dialog, which) -> resumeGame())
                .show();
    }

    private void pauseGame() {
        stopTimer();
        handler.removeCallbacks(nextQuestion);
    }

    private void resumeGame() {
        if (finished) {
            return;
        }
        if (answered) {
            handler.postDelayed(nextQuestion, NEXT_DELAY);
        } else {
            startTimer();
        }
    }

    private void openLeaderboard() {
        Intent intent = new Intent(this, LeaderboardActivity.class);
        intent.putExtra(Keys.EXTRA_PSEUDO, pseudo);
        intent.putExtra(Keys.EXTRA_CATEGORY, category);
        intent.putExtra(Keys.EXTRA_LEVEL, level);
        intent.putExtra(Keys.EXTRA_SCORE, score);
        startActivity(intent);
        finish();
    }

    private void replay() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(Keys.EXTRA_PSEUDO, pseudo);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (!finished) {
            getMenuInflater().inflate(R.menu.menu_quiz, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_quit) {
            askToQuit();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        askToQuit();
        return true;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        int index = currentIndex;
        long time = timeLeft;
        boolean done = finished;
        if (!finished && answered) {
            index++;
            time = questionDuration;
            if (index >= questions.size()) {
                done = true;
            }
        }
        outState.putInt(STATE_INDEX, index);
        outState.putInt(STATE_SCORE, score);
        outState.putInt(STATE_GOOD, goodAnswers);
        outState.putInt(STATE_BAD, badAnswers);
        outState.putLong(STATE_TIME, time);
        outState.putBoolean(STATE_FINISHED, done);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        resumeGame();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
        pauseGame();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        pauseGame();
    }
}