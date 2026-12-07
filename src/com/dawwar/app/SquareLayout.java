package com.dawwar.app;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

public class SquareLayout extends FrameLayout {
    private int maxHeight = 0;

    public SquareLayout(Context c) {
        super(c);
    }

    public SquareLayout(Context c, AttributeSet a) {
        super(c, a);
    }

    public void setMaxHeight(int px) {
        maxHeight = px;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = w;
        if (maxHeight > 0 && h > maxHeight) h = maxHeight;
        setMeasuredDimension(w, h);
        int childW = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY);
        int childH = MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(childW, childH);
        }
    }
}
