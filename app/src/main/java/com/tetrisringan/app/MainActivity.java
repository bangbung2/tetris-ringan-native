package com.tetrisringan.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Android-native edition: no WebView or HTML execution. */
public class MainActivity extends Activity {
    private final TetrisEngine game = new TetrisEngine();
    private final Handler handler = new Handler();
    private BoardView board;
    private TextView stats;
    private Button play, hold;
    private SharedPreferences prefs;
    private int best;
    private long lastTick, fallTime;
    private boolean resumed;
    private String lastStats = "";
    private final Runnable ticker = new Runnable() {
        public void run() {
            if (!resumed) return;
            long now = SystemClock.uptimeMillis();
            long dt = Math.min(250, now - lastTick); lastTick = now;
            if (game.active()) {
                game.elapsed += dt; fallTime += dt;
                if (fallTime >= game.interval()) { fallTime = 0; game.down(false); }
                refresh();
            }
            handler.postDelayed(this, 40);
        }
    };
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(11,16,32));
        getWindow().setNavigationBarColor(Color.rgb(11,16,32));
        prefs = getSharedPreferences("tetris_native", MODE_PRIVATE);
        best = prefs.getInt("best", 0);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(11,16,32));
        root.setPadding(dp(10), dp(4), dp(10), dp(6));
        TextView title = new TextView(this);
        title.setText("TETRIS RINGAN  ·  NATIVE 1.4.2");
        title.setTextSize(17); title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER); title.setPadding(0, dp(4), 0, dp(4));
        root.addView(title);
        stats = new TextView(this);
        stats.setTextColor(Color.rgb(190,210,235)); stats.setTextSize(13);
        stats.setGravity(Gravity.CENTER);
        stats.setPadding(0, dp(3), 0, dp(3));
        root.addView(stats);
        board = new BoardView(this);
        board.setContentDescription("Papan Tetris. Ketuk untuk mulai atau putar balok. Usap untuk bergerak.");
        root.addView(board, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout actions = row(root);
        play = button(actions, "MAIN", () -> {
            if (!game.started || game.over) { game.start(); fallTime = 0; }
            else game.paused = !game.paused;
            refresh();
        }, false);
        hold = button(actions, "SIMPAN", () -> game.swapHold(), false);
        button(actions, "ULANG", () -> {
            if (!game.started || game.over) { game.start(); fallTime = 0; }
            else {
                game.paused = true; refresh();
                new AlertDialog.Builder(this).setMessage("Mulai permainan baru?")
                    .setPositiveButton("Mulai baru", (d,w) -> { game.start(); fallTime = 0; refresh(); })
                    .setNegativeButton("Batal", (d,w) -> { game.paused = false; refresh(); })
                    .setOnCancelListener(d -> { game.paused = false; refresh(); }).show();
            }
        }, false);
        LinearLayout controls = row(root);
        button(controls, "◀", () -> game.move(-1), true).setContentDescription("Geser kiri");
        button(controls, "▶", () -> game.move(1), true).setContentDescription("Geser kanan");
        button(controls, "↻", () -> game.rotate(), false).setContentDescription("Putar");
        button(controls, "▼", () -> game.down(true), true).setContentDescription("Turun");
        button(controls, "JATUH", () -> { game.drop(); fallTime = 0; }, false).setContentDescription("Jatuhkan langsung");
        TextView foot = new TextView(this);
        foot.setText("Offline · Tanpa iklan · Tanpa WebView");
        foot.setGravity(Gravity.CENTER); foot.setTextSize(11);
        foot.setTextColor(Color.rgb(145,163,186));
        root.addView(foot);
        setContentView(root);
        refresh();
    }
    private LinearLayout row(LinearLayout root) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }
    private Button button(LinearLayout row, String label, Runnable action, boolean repeat) {
        Button button = new Button(this);
        button.setText(label); button.setTextSize(12); button.setAllCaps(false);
        button.setMinWidth(0); button.setMinimumWidth(0);
        button.setPadding(dp(2), 0, dp(2), 0);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(36,52,79)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(52), 1);
        p.setMargins(dp(2), 0, dp(2), 0); row.addView(button, p);
        if (!repeat) button.setOnClickListener(v -> { action.run(); refresh(); });
        else button.setOnTouchListener(new View.OnTouchListener() {
            private boolean pressed;
            private final Runnable again = new Runnable() {
                public void run() {
                    if (pressed && resumed) { action.run(); refresh(); handler.postDelayed(this, 85); }
                }
            };
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    pressed = true; v.setPressed(true); action.run(); refresh(); handler.postDelayed(again, 260); return true;
                }
                if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                    pressed = false; v.setPressed(false); handler.removeCallbacks(again);
                    if (event.getActionMasked() == MotionEvent.ACTION_UP) v.performClick();
                    return true;
                }
                return true;
            }
        });
        return button;
    }
    private void refresh() {
        if (game.score > best) { best = game.score; prefs.edit().putInt("best", best).apply(); }
        String text = "Skor " + game.score + "   ·   Terbaik " + best + "\nLevel " + game.level() + "   ·   Garis " + game.lines + "   ·   " + (game.elapsed/60000) + ":" + String.format(java.util.Locale.US, "%02d", (game.elapsed/1000)%60);
        if (!text.equals(lastStats)) { stats.setText(text); lastStats = text; }
        play.setText(!game.started || game.over ? "MAIN" : game.paused ? "LANJUT" : "JEDA");
        hold.setAlpha(game.held ? .45f : 1f);
        board.invalidate();
    }
    @Override protected void onResume() {
        super.onResume(); resumed = true; lastTick = SystemClock.uptimeMillis(); handler.post(ticker);
    }
    @Override protected void onPause() {
        resumed = false; handler.removeCallbacksAndMessages(null);
        if (game.active()) game.paused = true;
        if (board != null) refresh();
        super.onPause();
    }
    @Override public void onBackPressed() {
        if (game.active()) { game.paused = true; refresh(); }
        else super.onBackPressed();
    }

    private final class BoardView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] colors = {0, 0xff22d3ee, 0xff60a5fa, 0xfffb923c, 0xfffacc15, 0xff4ade80, 0xffc084fc, 0xfff87171};
        private float cell, bx, by, touchX, touchY;
        BoardView(Context context) { super(context); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        private void rect(Canvas c, float x, float y, float w, float h, int color) {
            paint.setColor(color); paint.setStyle(Paint.Style.FILL); c.drawRect(x,y,x+w,y+h,paint);
        }
        private void text(Canvas c, String s, float x, float y, float size, int color, boolean bold) {
            paint.setStyle(Paint.Style.FILL); paint.setColor(color); paint.setTextSize(size);
            paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT); c.drawText(s,x,y,paint);
        }
        private void block(Canvas c, float x, float y, float size, int type, boolean ghost) {
            if (ghost) {
                paint.setColor(colors[type + 1]); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1, size * .055f));
                c.drawRect(x+2,y+2,x+size-2,y+size-2,paint); paint.setStyle(Paint.Style.FILL);
            } else {
                rect(c,x+1,y+1,size-2,size-2,colors[type+1]);
                rect(c,x+2,y+2,size-4,Math.max(1,size*.10f),0x55ffffff);
                rect(c,x+2,y+size*.82f,size-4,Math.max(1,size*.10f),0x33000000);
            }
        }
        private void preview(Canvas c, int type, float x, float y, float unit) {
            if (type < 0) { text(c,"—",x,y+unit,unit,0xff94a3b8,false); return; }
            int[] cells = TetrisEngine.cells(type,0);
            for(int i=0;i<8;i+=2) block(c,x+cells[i]*unit,y+cells[i+1]*unit,unit,type,false);
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (getWidth() < 1 || getHeight() < 1) return;
            cell = Math.min((getHeight()-dp(10))/20f, (getWidth()-dp(16))/14.7f);
            if (cell <= 0) return;
            bx = (getWidth()-cell*14.4f)/2; by = (getHeight()-cell*20)/2;
            rect(canvas,bx-1,by-1,10*cell+2,20*cell+2,0xff30425d);
            rect(canvas,bx,by,10*cell,20*cell,0xff070d19);
            paint.setColor(0xff142035); paint.setStrokeWidth(1);
            for (int i=1;i<10;i++) canvas.drawLine(bx+i*cell,by,bx+i*cell,by+20*cell,paint);
            for (int i=1;i<20;i++) canvas.drawLine(bx,by+i*cell,bx+10*cell,by+i*cell,paint);
            for (int row=0;row<20;row++) for(int col=0;col<10;col++)
                if(game.board[row][col]>0) block(canvas,bx+col*cell,by+row*cell,cell,game.board[row][col]-1,false);
            if (game.started && !game.over) {
                int[] cells = TetrisEngine.cells(game.type,game.rotation);
                int ghost = game.ghostY();
                for(int i=0;i<8;i+=2) {
                    if(ghost+cells[i+1]>=0) block(canvas,bx+(game.x+cells[i])*cell,by+(ghost+cells[i+1])*cell,cell,game.type,true);
                    if(game.y+cells[i+1]>=0) block(canvas,bx+(game.x+cells[i])*cell,by+(game.y+cells[i+1])*cell,cell,game.type,false);
                }
            }
            float sx = bx+10.5f*cell;
            text(canvas,"BERIKUT",sx,by+cell,cell*.52f,0xffcbd5e1,true);
            preview(canvas,game.next(),sx,by+1.8f*cell,cell*.82f);
            text(canvas,"SIMPAN",sx,by+5.5f*cell,cell*.52f,0xffcbd5e1,true);
            preview(canvas,game.hold,sx,by+6.3f*cell,cell*.82f);
            text(canvas,"KETUK",sx,by+11*cell,cell*.5f,0xff94a3b8,true);
            text(canvas,"Putar",sx,by+12*cell,cell*.55f,0xff94a3b8,false);
            text(canvas,"USAP",sx,by+14*cell,cell*.5f,0xff94a3b8,true);
            text(canvas,"Pindah",sx,by+15*cell,cell*.55f,0xff94a3b8,false);
            text(canvas,"Atas:",sx,by+17*cell,cell*.55f,0xff94a3b8,false);
            text(canvas,"jatuh",sx,by+18*cell,cell*.55f,0xff94a3b8,false);
            if (!game.started || game.paused || game.over) {
                rect(canvas,bx,by,10*cell,20*cell,0xdd070d19);
                String heading = !game.started ? "SIAP MAIN?" : game.over ? "GAME OVER" : "JEDA";
                paint.setTypeface(Typeface.DEFAULT_BOLD); paint.setTextSize(cell*.9f); paint.setColor(Color.WHITE);
                canvas.drawText(heading,bx+(10*cell-paint.measureText(heading))/2,by+9*cell,paint);
                String hint = game.paused && !game.over ? "Ketuk untuk lanjut" : "Ketuk untuk mulai";
                paint.setTypeface(Typeface.DEFAULT); paint.setTextSize(cell*.57f); paint.setColor(0xff94a3b8);
                canvas.drawText(hint,bx+(10*cell-paint.measureText(hint))/2,by+10.5f*cell,paint);
            }
        }
        @Override public boolean onTouchEvent(MotionEvent event) {
            if(event.getActionMasked()==MotionEvent.ACTION_DOWN) { touchX=event.getX(); touchY=event.getY(); return true; }
            if(event.getActionMasked()==MotionEvent.ACTION_UP) {
                if (!game.started || game.over) { game.start(); fallTime=0; }
                else if (game.paused) game.paused=false;
                else {
                    float dx=event.getX()-touchX, dy=event.getY()-touchY;
                    if(Math.max(Math.abs(dx),Math.abs(dy))<dp(18)) { performClick(); game.rotate(); }
                    else if(Math.abs(dx)>Math.abs(dy)) {
                        int count=Math.max(1,(int)(Math.abs(dx)/Math.max(1,cell)));
                        for(int i=0;i<Math.min(10,count);i++) game.move(dx>0?1:-1);
                    } else if(dy<0) { game.drop(); fallTime=0; }
                    else { for(int i=0;i<3;i++) game.down(true); }
                }
                refresh(); return true;
            }
            return true;
        }
        @Override public boolean performClick() { super.performClick(); return true; }
    }
}
