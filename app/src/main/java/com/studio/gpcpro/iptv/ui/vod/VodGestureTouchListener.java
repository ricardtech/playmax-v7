package com.studio.gpcpro.iptv.ui.vod;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

/* JADX INFO: loaded from: classes3.dex */
public final class VodGestureTouchListener extends GestureDetector.SimpleOnGestureListener implements View.OnTouchListener {
    private final VodPlayerActivity activity;
    private final GestureDetector detector;

    public VodGestureTouchListener(VodPlayerActivity vodPlayerActivity) {
        this.activity = vodPlayerActivity;
        this.detector = new GestureDetector(vodPlayerActivity, this);
    }

    @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
    public boolean onDoubleTap(MotionEvent motionEvent) {
        VodPlayerActivity vodPlayerActivity = this.activity;
        if (vodPlayerActivity == null) {
            return false;
        }
        if (motionEvent.getX() < vodPlayerActivity.getWindow().getDecorView().getWidth() / 2) {
            vodPlayerActivity.seekRelative(-10000L);
            Toast.makeText(vodPlayerActivity, "⏪ -10s", 0).show();
            return true;
        }
        vodPlayerActivity.seekRelative(10000L);
        Toast.makeText(vodPlayerActivity, "⏩ +10s", 0).show();
        return true;
    }

    @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
    public boolean onDown(MotionEvent motionEvent) {
        return true;
    }

    @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
    public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
        VodPlayerActivity vodPlayerActivity = this.activity;
        if (vodPlayerActivity == null) {
            return true;
        }
        vodPlayerActivity.toggleControls();
        return true;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        GestureDetector gestureDetector = this.detector;
        return gestureDetector != null && gestureDetector.onTouchEvent(motionEvent);
    }
}
