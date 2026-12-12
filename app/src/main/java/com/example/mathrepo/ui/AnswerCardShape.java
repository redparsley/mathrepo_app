package com.example.mathrepo.ui;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;

import com.example.mathrepo.R;

import java.util.Arrays;

/** The native ShapeDrawable layers used for the fill and outline of an answer card. */
public final class AnswerCardShape {
    private AnswerCardShape() {}

    public static Drawable create(Context context, boolean correct, boolean wrong) {
        float radius = context.getResources().getDimension(R.dimen.math_card_radius);
        int fill = context.getColor(correct ? R.color.math_correct
                : wrong ? R.color.math_wrong : R.color.math_card);
        if (!correct && !wrong) {
            return rounded(fill, radius);
        }
        int stroke = context.getResources().getDimensionPixelSize(R.dimen.math_answer_outline);
        int outline = context.getColor(correct ? R.color.math_correct_mark : R.color.math_wrong_mark);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{
                rounded(outline, radius), rounded(fill, Math.max(0, radius - stroke))
        });
        layers.setLayerInset(1, stroke, stroke, stroke, stroke);
        return layers;
    }

    private static ShapeDrawable rounded(int color, float radius) {
        float[] corners = new float[8];
        Arrays.fill(corners, radius);
        ShapeDrawable shape = new ShapeDrawable(new RoundRectShape(corners, null, null));
        shape.getPaint().setColor(color);
        return shape;
    }
}
