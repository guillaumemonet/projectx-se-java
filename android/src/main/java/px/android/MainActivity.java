package px.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import px.audio.AudioOut;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.AdfImport;
import px.disk.AdfSet;
import px.ui.Key;
import px.ui.MenuScreen;
import px.ui.Music;
import px.ui.Screen;
import px.ui.Start;

/** Le jeu sur Android : choix des disquettes au premier lancement, puis le jeu en plein écran. */
public final class MainActivity extends Activity {

    private static final int PICK_ADFS = 1;

    private FrameLayout root;
    private GameView game;
    private TouchControls touch;
    private final Set<Integer> stick = new HashSet<>();
    private boolean resumed;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        root = new FrameLayout(this);
        setContentView(root);
        AudioOut.install(TrackOut::new);
        System.setProperty("px.adf", new File(getFilesDir(), "adf").getPath());
        System.setProperty("px.hiscores", new File(getFilesDir(), "hiscores.json").getPath());
        developerOptions();
        begin();
    }

    /** Version de développement : {@code adb shell am start -n <application>/px.android.MainActivity --es px.stage 3}. */
    private void developerOptions() {
        Bundle extras = getIntent().getExtras();
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) == 0) return;
        for (String k : new String[]{"px.stage", "px.craft", "px.players", "px.plasma", "px.invincible", "px.skipIntro"}) {
            String v = extras == null ? null : extras.getString(k);
            if (v != null) System.setProperty(k, v); else System.clearProperty(k);
        }
    }

    private static Path disks() {
        return AdfDownload.defaultDir();
    }

    private void begin() {
        boolean present;
        try {
            present = AdfDownload.hasAdfs(disks());
        } catch (IOException ex) {
            present = false;
        }
        if (present) load(); else askForDisks();
    }

    // ------------------------------------------------------------------ disquettes

    private void askForDisks() {
        root.removeAllViews();
        new AlertDialog.Builder(this)
                .setTitle(R.string.disks_title)
                .setMessage(getString(R.string.disks_question, AdfDownload.URL))
                .setPositiveButton(R.string.disks_own, (d, w) -> pick())
                .setNegativeButton(R.string.disks_download, (d, w) -> download())
                .setNeutralButton(R.string.quit, (d, w) -> finishAndRemoveTask())
                .setCancelable(false)
                .show();
    }

    private void refuse(int title, Exception ex) {
        ex.printStackTrace();
        if (isFinishing() || isDestroyed()) return;
        String why = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        new AlertDialog.Builder(this).setTitle(title).setMessage(why)
                .setPositiveButton(R.string.back, (d, w) -> askForDisks()).setCancelable(false).show();
    }

    private TextView message(int text) {
        root.removeAllViews();
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(18);
        v.setGravity(Gravity.CENTER);
        root.addView(v);
        return v;
    }

    private void download() {
        TextView v = message(R.string.downloading);
        work(() -> {
            AdfDownload.ensure(disks(), m -> runOnUiThread(() -> v.setText(m)));
            runOnUiThread(this::load);
        }, R.string.download_failed);
    }

    private void pick() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try {
            startActivityForResult(i, PICK_ADFS);
        } catch (android.content.ActivityNotFoundException ex) {
            refuse(R.string.disks_refused, ex);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent intent) {
        super.onActivityResult(request, result, intent);
        if (request != PICK_ADFS) return;
        List<Uri> uris = new ArrayList<>();
        if (result == RESULT_OK && intent != null) {
            ClipData clip = intent.getClipData();
            if (clip != null) for (int i = 0; i < clip.getItemCount(); i++) uris.add(clip.getItemAt(i).getUri());
            else if (intent.getData() != null) uris.add(intent.getData());
        }
        if (uris.isEmpty()) {
            askForDisks();
            return;
        }
        message(R.string.checking);
        work(() -> {
            AdfImport disks = readDisks(uris);
            runOnUiThread(() -> {
                if (disks.expectedVersion) keep(disks);
                else if (!isFinishing() && !isDestroyed())
                    new AlertDialog.Builder(this).setTitle(R.string.disks_other_title).setMessage(R.string.disks_other)
                            .setPositiveButton(R.string.yes, (d, w) -> keep(disks))
                            .setNegativeButton(R.string.no, (d, w) -> askForDisks()).setCancelable(false).show();
            });
        }, R.string.disks_refused);
    }

    /** Copie provisoire des documents choisis (ce ne sont pas des fichiers pour l'application), puis contrôle. */
    private AdfImport readDisks(List<Uri> uris) throws IOException {
        List<File> copies = new ArrayList<>();
        try {
            List<Path> paths = new ArrayList<>();
            for (Uri u : uris) {
                String name = new File(displayName(u)).getName();
                if (!name.toLowerCase(Locale.ROOT).endsWith(".adf")) continue;
                File f = new File(getCacheDir(), name);
                copies.add(f);
                paths.add(f.toPath());
                try (InputStream in = getContentResolver().openInputStream(u); OutputStream out = new FileOutputStream(f)) {
                    if (in == null) throw new IOException(name + " : illisible");
                    byte[] buf = new byte[65536];
                    int total = 0;
                    for (int n; total <= AdfSet.ADF_SIZE && (n = in.read(buf)) > 0; total += n) out.write(buf, 0, n);
                }
            }
            return AdfImport.read(paths);
        } finally {
            for (File f : copies) if (!f.delete()) f.deleteOnExit();
        }
    }

    private String displayName(Uri u) {
        try (Cursor c = getContentResolver().query(u, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst() && c.getString(0) != null) return c.getString(0);
        }
        return String.valueOf(u.getLastPathSegment());
    }

    private void keep(AdfImport disks) {
        work(() -> {
            disks.copyTo(disks());
            runOnUiThread(this::load);
        }, R.string.disks_refused);
    }

    private interface Job {
        void run() throws Exception;
    }

    private void work(Job job, int errorTitle) {
        new Thread(() -> {
            try {
                job.run();
            } catch (Exception ex) {
                runOnUiThread(() -> refuse(errorTitle, ex));
            }
        }, "px-disks").start();
    }

    // ------------------------------------------------------------------ jeu

    private void load() {
        message(R.string.loading);
        work(() -> {
            long t0 = System.nanoTime();
            ProjectXData data = ProjectXData.load(disks());
            System.out.println("[px] disquettes lues en " + (System.nanoTime() - t0) / 1_000_000 + " ms");
            for (String w : data.warnings()) System.err.println("ATTENTION : " + w);
            runOnUiThread(() -> play(data));
        }, R.string.disks_unreadable);
    }

    private void play(ProjectXData data) {
        if (isFinishing() || isDestroyed()) return;
        root.removeAllViews();
        game = new GameView(this, on -> touch.setText(on), this::finishAndRemoveTask);
        touch = new TouchControls(this, game::key);
        root.addView(game);
        root.addView(touch);
        game.start(Start.first(game, data));
        if (!resumed) game.onPause();
        immersive();
    }

    @Override
    protected void onPause() {
        resumed = false;
        TrackOut.pauseAll(true);
        if (game != null) {
            touch.releaseAll();
            game.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        TrackOut.pauseAll(false);
        if (game != null) game.onResume();
        immersive();
    }

    @Override
    protected void onDestroy() {
        Screen s = game == null ? null : game.screen();
        if (s != null) s.dispose();
        Music.stop();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) immersive();
    }

    @SuppressWarnings("deprecation")              // la seule façon commune à Android 8 et aux suivants
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    // ------------------------------------------------------------------ retour, clavier et manette

    /** Retour : au menu, quitte ; ailleurs, c'est la touche Échap (abandon de la partie). */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (game == null || game.screen() instanceof MenuScreen) {
            finishAndRemoveTask();
            return;
        }
        game.key(Key.ESCAPE, true);
        game.postDelayed(() -> game.key(Key.ESCAPE, false), 120);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = game == null ? Key.UNDEFINED : key(e.getKeyCode());
        if (k == Key.UNDEFINED) return super.dispatchKeyEvent(e);
        if (e.getRepeatCount() == 0) game.key(k, e.getAction() == KeyEvent.ACTION_DOWN);
        return true;
    }

    private static int key(int code) {
        if (code >= KeyEvent.KEYCODE_A && code <= KeyEvent.KEYCODE_Z) return Key.A + code - KeyEvent.KEYCODE_A;
        if (code >= KeyEvent.KEYCODE_0 && code <= KeyEvent.KEYCODE_9) return Key.DIGIT_0 + code - KeyEvent.KEYCODE_0;
        return switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP -> Key.UP;
            case KeyEvent.KEYCODE_DPAD_DOWN -> Key.DOWN;
            case KeyEvent.KEYCODE_DPAD_LEFT -> Key.LEFT;
            case KeyEvent.KEYCODE_DPAD_RIGHT -> Key.RIGHT;
            case KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_DPAD_CENTER,
                 KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT -> Key.CONTROL;
            case KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_SPACE -> Key.SPACE;
            case KeyEvent.KEYCODE_BUTTON_Y -> Key.S;
            case KeyEvent.KEYCODE_BUTTON_START -> Key.P;
            case KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_ESCAPE -> Key.ESCAPE;
            case KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> Key.ENTER;
            case KeyEvent.KEYCODE_DEL -> Key.BACK_SPACE;
            case KeyEvent.KEYCODE_PERIOD -> Key.PERIOD;
            case KeyEvent.KEYCODE_MINUS -> Key.MINUS;
            default -> Key.UNDEFINED;
        };
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent e) {
        if (game == null || !e.isFromSource(InputDevice.SOURCE_JOYSTICK) || e.getActionMasked() != MotionEvent.ACTION_MOVE)
            return super.dispatchGenericMotionEvent(e);
        float x = e.getAxisValue(MotionEvent.AXIS_X) + e.getAxisValue(MotionEvent.AXIS_HAT_X);
        float y = e.getAxisValue(MotionEvent.AXIS_Y) + e.getAxisValue(MotionEvent.AXIS_HAT_Y);
        Set<Integer> now = new HashSet<>();
        TouchControls.directions(x, y, 0.35f, now);
        for (int k : stick) if (!now.contains(k)) game.key(k, false);
        for (int k : now) if (!stick.contains(k)) game.key(k, true);
        stick.clear();
        stick.addAll(now);
        return true;
    }
}
