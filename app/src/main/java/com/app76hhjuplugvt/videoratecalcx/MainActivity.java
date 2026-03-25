package com.app76hhjuplugvt.videoratecalcx;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSize, editTextDuration;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSize = findViewById(R.id.editTextSize);
        editTextDuration = findViewById(R.id.editTextDuration);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Bitrate will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBitrate();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateBitrate() {
        String sizeStr = editTextSize.getText().toString().trim();
        String durationStr = editTextDuration.getText().toString().trim();

        if (sizeStr.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, "Enter both size and duration.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double sizeMB = Double.parseDouble(sizeStr);
            double durationSec = Double.parseDouble(durationStr);

            if (sizeMB <= 0 || durationSec <= 0) {
                Toast.makeText(this, "Please enter values greater than zero.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Bitrate in kbps: (size in MB) * 8,388.608 / duration in seconds
            // (8,388.608 = 1024*1024*8 / 1000 converts MB to kilobits)
            double bitrate = (sizeMB * 8388.608) / durationSec;
            DecimalFormat df = new DecimalFormat("#.##");
            resultText = "Bitrate: " + df.format(bitrate) + " kbps";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("VideoRateCalcX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextSize.setText("");
        editTextDuration.setText("");
        resultText = "";
        textResult.setText("Bitrate will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}