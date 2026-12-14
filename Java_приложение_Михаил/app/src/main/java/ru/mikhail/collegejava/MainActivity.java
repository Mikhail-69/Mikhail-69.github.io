package ru.mikhail.collegejava;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public final class MainActivity extends AppCompatActivity {
    private static final String PRIVACY_URL = "https://mikhail-69.github.io/privacy.html";

    private final CounterModel counterModel = new CounterModel();
    private EditText inputText;
    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.input_text);
        resultText = findViewById(R.id.result_text);
        FloatingActionButton actionButton = findViewById(R.id.fab_action);
        TextView privacyLink = findViewById(R.id.privacy_link);

        resultText.setText("Нажатий: 0");
        actionButton.setOnClickListener(view -> {
            String message = counterModel.buildMessage(inputText.getText().toString());
            resultText.setText(message);
        });
        privacyLink.setOnClickListener(view -> startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))));
    }
}
