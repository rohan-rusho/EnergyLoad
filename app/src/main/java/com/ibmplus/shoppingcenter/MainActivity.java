package com.ibmplus.shoppingcenter;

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

    private EditText editTextTasks, editTextEnergy;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasks = findViewById(R.id.editTextTasks);
        editTextEnergy = findViewById(R.id.editTextEnergy);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLoadSuitability();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateLoadSuitability() {
        String tasksStr = editTextTasks.getText().toString().trim();
        String energyStr = editTextEnergy.getText().toString().trim();

        if (tasksStr.isEmpty() || energyStr.isEmpty()) {
            Toast.makeText(this, "Enter both tasks planned and energy level.", Toast.LENGTH_SHORT).show();
            return;
        }

        int tasks, energy;
        try {
            tasks = Integer.parseInt(tasksStr);
            energy = Integer.parseInt(energyStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter whole numbers for both fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tasks < 0) {
            resultText = "Tasks planned can't be negative.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }
        if (energy < 1 || energy > 100) {
            resultText = "Energy level must be 1–100.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Simple model: higher energy can sustain more tasks.
        // Optimal: ratio (energy/tasks) should be around 15 (e.g., 90 energy/6 tasks is 15)
        double ratio = tasks == 0 ? energy : ((double) energy) / tasks;
        double score = 0;
        if (tasks == 0) {
            score = 100;
        } else if (ratio >= 15) {
            score = 100;
        } else if (ratio >= 10) {
            score = 85;
        } else if (ratio >= 7) {
            score = 70;
        } else if (ratio >= 5) {
            score = 55;
        } else if (ratio >= 3) {
            score = 35;
        } else {
            score = 15;
        }
        DecimalFormat df = new DecimalFormat("#");

        String label;
        if (score >= 85) {
            label = "Excellent";
        } else if (score >= 70) {
            label = "Good";
        } else if (score >= 55) {
            label = "Manageable";
        } else if (score >= 35) {
            label = "Challenging";
        } else {
            label = "Too ambitious!";
        }

        resultText = "Load suitability: " + label + " (" + df.format(score) + "/100)";
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("EnergyLoad Result", resultText);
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
        editTextTasks.setText("");
        editTextEnergy.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}