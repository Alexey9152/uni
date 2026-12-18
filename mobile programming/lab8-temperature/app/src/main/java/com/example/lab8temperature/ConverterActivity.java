package com.example.lab8temperature;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Locale;

public class ConverterActivity extends AppCompatActivity {

    private static final String KEY_HISTORY = "history";
    private static final int MAX_HISTORY = 20;
    private static final int SWIPE_MIN_DISTANCE = 120;
    private static final int SWIPE_MIN_VELOCITY = 100;

    private TextInputLayout tilTemperature;
    private EditText etTemperature;
    private RadioGroup rgDirection;
    private RadioButton rbFahrenheitToCelsius;
    private RadioButton rbCelsiusToFahrenheit;
    private Spinner spPrecision;
    private CheckBox cbFormula;
    private TextView tvFormula;
    private TextView tvResult;
    private ThermometerView thermometer;
    private ListView lvHistory;
    private final ArrayList<String> history = new ArrayList<>();
    private ArrayAdapter<String> historyAdapter;
    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        tilTemperature = findViewById(R.id.tilTemperature);
        etTemperature = findViewById(R.id.etTemperature);
        rgDirection = findViewById(R.id.rgDirection);
        rbFahrenheitToCelsius = findViewById(R.id.rbFahrenheitToCelsius);
        rbCelsiusToFahrenheit = findViewById(R.id.rbCelsiusToFahrenheit);
        spPrecision = findViewById(R.id.spPrecision);
        cbFormula = findViewById(R.id.cbFormula);
        tvFormula = findViewById(R.id.tvFormula);
        tvResult = findViewById(R.id.tvResult);
        thermometer = findViewById(R.id.thermometer);
        lvHistory = findViewById(R.id.lvHistory);
        Button btnConvert = findViewById(R.id.btnConvert);

        ArrayAdapter<CharSequence> precisionAdapter = ArrayAdapter.createFromResource(
                this, R.array.precision_items, android.R.layout.simple_spinner_item);
        precisionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPrecision.setAdapter(precisionAdapter);
        spPrecision.setSelection(2);

        if (savedInstanceState != null) {
            ArrayList<String> saved = savedInstanceState.getStringArrayList(KEY_HISTORY);
            if (saved != null) {
                history.addAll(saved);
            }
        }
        historyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, history);
        lvHistory.setAdapter(historyAdapter);

        cbFormula.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            tvFormula.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            updateFormula();
        });

        rgDirection.setOnCheckedChangeListener((group, checkedId) -> {
            updateFormula();
            tvFormula.setAlpha(0f);
            tvFormula.animate().alpha(1f).setDuration(300).start();
        });

        btnConvert.setOnClickListener(v -> convert());

        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) {
                    return false;
                }
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dx) > Math.abs(dy)
                        && Math.abs(dx) > SWIPE_MIN_DISTANCE
                        && Math.abs(velocityX) > SWIPE_MIN_VELOCITY) {
                    switchDirection();
                    return true;
                }
                return false;
            }
        });

        updateFormula();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        gestureDetector.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(KEY_HISTORY, history);
    }

    private void switchDirection() {
        if (rbFahrenheitToCelsius.isChecked()) {
            rbCelsiusToFahrenheit.setChecked(true);
        } else {
            rbFahrenheitToCelsius.setChecked(true);
        }
        thermometer.animate().rotationBy(360f).setDuration(500).start();
        Toast.makeText(this, R.string.direction_switched, Toast.LENGTH_SHORT).show();
    }

    private void updateFormula() {
        if (rbFahrenheitToCelsius.isChecked()) {
            tvFormula.setText(getString(R.string.formula_f_to_c));
        } else {
            tvFormula.setText(getString(R.string.formula_c_to_f));
        }
    }

    private void convert() {
        tilTemperature.setError(null);

        String raw = etTemperature.getText().toString().trim();
        if (raw.isEmpty()) {
            showError(getString(R.string.error_empty));
            return;
        }

        Double parsed = TemperatureConverter.parseInput(raw);
        if (parsed == null) {
            showError(getString(R.string.error_not_a_number));
            return;
        }
        double value = parsed;

        int decimals = spPrecision.getSelectedItemPosition();
        String pattern = "%." + decimals + "f";

        if (rbFahrenheitToCelsius.isChecked()) {
            if (!TemperatureConverter.isValidFahrenheit(value)) {
                showError(getString(R.string.error_absolute_zero_f));
                return;
            }
            double celsius = TemperatureConverter.fahrenheitToCelsius(value);
            showResult(String.format(Locale.getDefault(), pattern + " °F = " + pattern + " °C", value, celsius), celsius);
        } else {
            if (!TemperatureConverter.isValidCelsius(value)) {
                showError(getString(R.string.error_absolute_zero_c));
                return;
            }
            double fahrenheit = TemperatureConverter.celsiusToFahrenheit(value);
            showResult(String.format(Locale.getDefault(), pattern + " °C = " + pattern + " °F", value, fahrenheit), value);
        }
    }

    private void showResult(String text, double celsius) {
        tvResult.setText(text);
        tvResult.setAlpha(0f);
        tvResult.setScaleX(0.6f);
        tvResult.setScaleY(0.6f);
        tvResult.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(400)
                .setInterpolator(new OvershootInterpolator())
                .start();

        thermometer.setTemperatureCelsius(celsius);

        history.add(0, text);
        if (history.size() > MAX_HISTORY) {
            history.remove(history.size() - 1);
        }
        historyAdapter.notifyDataSetChanged();
    }

    private void showError(String message) {
        tilTemperature.setError(message);
        tvResult.setText("");
        etTemperature.animate()
                .translationXBy(20f)
                .setDuration(60)
                .withEndAction(() -> etTemperature.animate().translationX(0f).setDuration(60).start())
                .start();
    }
}
