package com.hominhkhang.k234111eapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CalculatorActivity extends AppCompatActivity {

    private TextView display;
    private String input = "0";
    private Double accumulator = null;
    private String pendingOp = null;
    private Double lastOperand = null;
    private String lastOp = null;
    private boolean isNewEntry = true;
    private boolean isError = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        display = findViewById(R.id.txt_display);

        int[] digitIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };
        for (int id : digitIds) {
            View btn = findViewById(id);
            btn.setOnClickListener(this::onDigitClick);
        }

        findViewById(R.id.btn_dot).setOnClickListener(v -> appendDot());
        findViewById(R.id.btn_plus).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btn_minus).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btn_multiply).setOnClickListener(v -> setOperator("*"));
        findViewById(R.id.btn_divide).setOnClickListener(v -> setOperator("/"));
        findViewById(R.id.btn_equals).setOnClickListener(v -> evaluateEquals());

        findViewById(R.id.btn_ce).setOnClickListener(v -> clearEntry());
        findViewById(R.id.btn_c).setOnClickListener(v -> clearAll());
        findViewById(R.id.btn_del).setOnClickListener(v -> backspace());
        findViewById(R.id.btn_sign).setOnClickListener(v -> toggleSign());
        findViewById(R.id.btn_percent).setOnClickListener(v -> applyPercent());

        findViewById(R.id.btn_reciprocal).setOnClickListener(v -> applyUnary("reciprocal"));
        findViewById(R.id.btn_square).setOnClickListener(v -> applyUnary("square"));
        findViewById(R.id.btn_sqrt).setOnClickListener(v -> applyUnary("sqrt"));

        updateDisplay();
    }

    private void onDigitClick(View view) {
        if (isError) {
            clearAll();
        }
        String digit = ((TextView) view).getText().toString();
        if (isNewEntry) {
            input = "";
            isNewEntry = false;
        }
        if (input.equals("0")) {
            input = digit;
        } else {
            input += digit;
        }
        updateDisplay();
    }

    private void appendDot() {
        if (isError) {
            clearAll();
        }
        if (isNewEntry) {
            input = "0";
            isNewEntry = false;
        }
        if (!input.contains(".")) {
            input += ".";
            updateDisplay();
        }
    }

    private void toggleSign() {
        if (isError) {
            clearAll();
        }
        if (input.startsWith("-")) {
            input = input.substring(1);
        } else if (!input.equals("0")) {
            input = "-" + input;
        }
        updateDisplay();
    }

    private void backspace() {
        if (isError) {
            clearAll();
            return;
        }
        if (isNewEntry) {
            return;
        }
        if (input.length() > 1) {
            input = input.substring(0, input.length() - 1);
        } else {
            input = "0";
            isNewEntry = true;
        }
        updateDisplay();
    }

    private void clearEntry() {
        input = "0";
        isNewEntry = true;
        isError = false;
        updateDisplay();
    }

    private void clearAll() {
        input = "0";
        accumulator = null;
        pendingOp = null;
        lastOp = null;
        lastOperand = null;
        isNewEntry = true;
        isError = false;
        updateDisplay();
    }

    private void setOperator(String op) {
        if (isError) {
            return;
        }
        double current = parseInput();
        if (accumulator == null) {
            accumulator = current;
        } else if (!isNewEntry) {
            accumulator = compute(accumulator, current, pendingOp);
        }
        pendingOp = op;
        input = formatNumber(accumulator);
        isNewEntry = true;
        updateDisplay();
    }

    private void evaluateEquals() {
        if (isError) {
            return;
        }
        double current = parseInput();
        if (pendingOp != null) {
            accumulator = compute(accumulator, current, pendingOp);
            lastOp = pendingOp;
            lastOperand = current;
            pendingOp = null;
        } else if (lastOp != null && lastOperand != null) {
            double base = (accumulator != null) ? accumulator : current;
            accumulator = compute(base, lastOperand, lastOp);
        } else {
            accumulator = current;
        }
        input = formatNumber(accumulator);
        isNewEntry = true;
        updateDisplay();
    }

    private void applyUnary(String op) {
        if (isError) {
            return;
        }
        double current = parseInput();
        double result;
        switch (op) {
            case "reciprocal":
                if (current == 0d) {
                    showError();
                    return;
                }
                result = 1d / current;
                break;
            case "square":
                result = current * current;
                break;
            case "sqrt":
                if (current < 0d) {
                    showError();
                    return;
                }
                result = Math.sqrt(current);
                break;
            default:
                return;
        }
        input = formatNumber(result);
        isNewEntry = true;
        updateDisplay();
    }

    private void applyPercent() {
        if (isError) {
            return;
        }
        double current = parseInput();
        double base = (accumulator != null) ? accumulator : 0d;
        double result = (accumulator != null) ? (base * current / 100d) : (current / 100d);
        input = formatNumber(result);
        isNewEntry = true;
        updateDisplay();
    }

    private double compute(double left, double right, String op) {
        if (op == null) {
            return right;
        }
        switch (op) {
            case "+":
                return left + right;
            case "-":
                return left - right;
            case "*":
                return left * right;
            case "/":
                if (right == 0d) {
                    showError();
                    return left;
                }
                return left / right;
            default:
                return right;
        }
    }

    private double parseInput() {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException ex) {
            return 0d;
        }
    }

    private void showError() {
        isError = true;
        input = "Error";
        updateDisplay();
    }

    private void updateDisplay() {
        display.setText(input);
    }

    private String formatNumber(double value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat format = new DecimalFormat("0.##########", symbols);
        return format.format(value);
    }
}