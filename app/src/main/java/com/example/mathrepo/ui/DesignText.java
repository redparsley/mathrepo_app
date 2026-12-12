package com.example.mathrepo.ui;

import android.graphics.Typeface;
import android.text.Annotation;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.core.content.res.ResourcesCompat;

import com.example.mathrepo.R;

/** Applies the display face to the marked words while keeping body text in Sansation. */
public final class DesignText {
    private DesignText() {}

    public static void apply(TextView view, @StringRes int textId) {
        SpannableString text = new SpannableString(view.getContext().getText(textId));
        Typeface script = ResourcesCompat.getFont(view.getContext(), R.font.great_vibes_regular);
        for (Annotation tag : text.getSpans(0, text.length(), Annotation.class)) {
            if ("font".equals(tag.getKey()) && "script".equals(tag.getValue())) {
                text.setSpan(new MetricAffectingSpan() {
                    @Override public void updateDrawState(TextPaint paint) { paint.setTypeface(script); }
                    @Override public void updateMeasureState(TextPaint paint) { paint.setTypeface(script); }
                }, text.getSpanStart(tag), text.getSpanEnd(tag), text.getSpanFlags(tag));
                text.removeSpan(tag);
            }
        }
        view.setText(text);
    }
}
