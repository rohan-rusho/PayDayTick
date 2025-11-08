package com.imdash77.amway;

import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText inputSalaryDate;
    private TextView textPayDayTickResult;
    private CardView resultCardPayDayTick;
    private AppCompatButton btnCalculatePayDayTick, btnCopyPayDayTick, btnSharePayDayTick, btnResetPayDayTick;

    private String salaryDateStr = "";
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputSalaryDate = findViewById(R.id.inputSalaryDate);
        textPayDayTickResult = findViewById(R.id.textPayDayTickResult);
        resultCardPayDayTick = findViewById(R.id.resultCardPayDayTick);

        btnCalculatePayDayTick = findViewById(R.id.btnCalculatePayDayTick);
        btnCopyPayDayTick = findViewById(R.id.btnCopyPayDayTick);
        btnSharePayDayTick = findViewById(R.id.btnSharePayDayTick);
        btnResetPayDayTick = findViewById(R.id.btnResetPayDayTick);

        inputSalaryDate.setOnClickListener(view -> showDatePicker(inputSalaryDate));
        btnCalculatePayDayTick.setOnClickListener(view -> calculateCountdown());
        btnCopyPayDayTick.setOnClickListener(view -> copyResultToClipboard());
        btnSharePayDayTick.setOnClickListener(view -> shareResult());
        btnResetPayDayTick.setOnClickListener(view -> resetForm());
    }

    private void showDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    cal.set(year, month, day);
                    String dateStr = sdf.format(cal.getTime());
                    target.setText(dateStr);
                    salaryDateStr = dateStr;
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        picker.show();
    }

    private void calculateCountdown() {
        if(TextUtils.isEmpty(salaryDateStr)) {
            inputSalaryDate.setError("Select salary date");
            return;
        }
        try {
            Calendar now = Calendar.getInstance();
            Calendar salaryDay = Calendar.getInstance();
            salaryDay.setTime(sdf.parse(salaryDateStr));

            long millisLeft = salaryDay.getTimeInMillis() - now.getTimeInMillis();

            if (millisLeft < 0) {
                inputSalaryDate.setError("Salary date must be future");
                return;
            }

            long days = TimeUnit.MILLISECONDS.toDays(millisLeft);
            millisLeft -= TimeUnit.DAYS.toMillis(days);

            long hours = TimeUnit.MILLISECONDS.toHours(millisLeft);
            millisLeft -= TimeUnit.HOURS.toMillis(hours);

            long minutes = TimeUnit.MILLISECONDS.toMinutes(millisLeft);

            String result = "Time remaining:\n" +
                    days + " days, " +
                    hours + " hours, " +
                    minutes + " minutes";

            textPayDayTickResult.setText(result);
            resultCardPayDayTick.setVisibility(View.VISIBLE);
            btnCopyPayDayTick.setVisibility(View.VISIBLE);
            btnSharePayDayTick.setVisibility(View.VISIBLE);

        } catch(Exception e) {
            Toast.makeText(this, "Invalid date", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResultToClipboard() {
        String result = textPayDayTickResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PayDayTick Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textPayDayTickResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "PayDayTick countdown:\n" + result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputSalaryDate.setText("");
        salaryDateStr = "";
        resultCardPayDayTick.setVisibility(View.GONE);
        btnCopyPayDayTick.setVisibility(View.GONE);
        btnSharePayDayTick.setVisibility(View.GONE);
    }
}