package com.gitavani.app;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.gitavani.app.network.GitaApi;
import com.gitavani.app.network.RetrofitClient;
import com.gitavani.app.network.Verse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvChapterVerse;
    private TextView tvSanskrit;
    private TextView tvTranslation;
    private Button buttonGetAnswer;
    private ProgressBar progressBar;
    private com.google.android.material.switchmaterial.SwitchMaterial switchLanguage;
    private Verse currentVerse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvChapterVerse = findViewById(R.id.tvChapterVerse);
        tvSanskrit = findViewById(R.id.tvSanskrit);
        tvTranslation = findViewById(R.id.tvTranslation);
        buttonGetAnswer = findViewById(R.id.buttonGetAnswer);
        progressBar = findViewById(R.id.progressBar);
        switchLanguage = findViewById(R.id.switchLanguage);

        buttonGetAnswer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchRandomVerse();
            }
        });

        switchLanguage.setOnCheckedChangeListener((buttonView, isChecked) -> updateVerseText());
    }

    private void updateVerseText() {
        if (currentVerse == null)
            return;

        if (switchLanguage.isChecked()) {
            tvTranslation.setText(currentVerse.getMeaningHindi());
        } else {
            // Displaying Meaning (English) which contains word-by-word translation or prose
            tvTranslation.setText(currentVerse.getMeaning());
        }
    }

    private void fetchRandomVerse() {
        progressBar.setVisibility(View.VISIBLE);
        buttonGetAnswer.setEnabled(false);

        GitaApi api = RetrofitClient.getApi();
        Call<Verse> call = api.getRandomVerse();

        call.enqueue(new Callback<Verse>() {
            @Override
            public void onResponse(Call<Verse> call, Response<Verse> response) {
                progressBar.setVisibility(View.GONE);
                buttonGetAnswer.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    currentVerse = response.body();
                    tvChapterVerse
                            .setText("Chapter " + currentVerse.getChapter() + ", Verse " + currentVerse.getVerse());
                    tvSanskrit.setText(currentVerse.getSanskritText());
                    updateVerseText();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to retrieve verse", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Verse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                buttonGetAnswer.setEnabled(true);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
