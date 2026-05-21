package com.example.lab4variant3;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    private static final int PICK_MEDIA_REQUEST = 100;

    private RadioGroup fileTypeGroup;
    private RadioButton audioRadio, videoRadio;
    private EditText urlEditText;
    private Button chooseButton, playUrlButton, downloadButton, playButton, pauseButton, stopButton;
    private TextView statusTextView;
    private VideoView videoView;

    private Uri selectedUri;
    private boolean isVideo = false;
    private MediaPlayer audioPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createInterface();
    }

    private void createInterface() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 28, 28, 28);
        scrollView.addView(root);

        TextView title = new TextView(this);
        title.setText("Лабораторна робота №4. Варіант 3");
        title.setTextSize(22);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView description = new TextView(this);
        description.setText("Медіаплеєр для аудіо та відео файлів");
        description.setTextSize(16);
        description.setGravity(Gravity.CENTER);
        description.setPadding(0, 8, 0, 24);
        root.addView(description, new LinearLayout.LayoutParams(-1, -2));

        TextView typeLabel = new TextView(this);
        typeLabel.setText("Оберіть тип файлу:");
        typeLabel.setTextSize(16);
        root.addView(typeLabel);

        fileTypeGroup = new RadioGroup(this);
        fileTypeGroup.setOrientation(RadioGroup.HORIZONTAL);

        audioRadio = new RadioButton(this);
        audioRadio.setText("Аудіо");
        audioRadio.setId(View.generateViewId());
        fileTypeGroup.addView(audioRadio);

        videoRadio = new RadioButton(this);
        videoRadio.setText("Відео");
        videoRadio.setId(View.generateViewId());
        fileTypeGroup.addView(videoRadio);

        audioRadio.setChecked(true);
        root.addView(fileTypeGroup);

        chooseButton = new Button(this);
        chooseButton.setText("Обрати файл з пристрою");
        root.addView(chooseButton, new LinearLayout.LayoutParams(-1, -2));

        TextView urlLabel = new TextView(this);
        urlLabel.setText("URL файлу з Інтернету:");
        urlLabel.setTextSize(16);
        urlLabel.setPadding(0, 20, 0, 0);
        root.addView(urlLabel);

        urlEditText = new EditText(this);
        urlEditText.setHint("https://example.com/file.mp3 або file.mp4");
        urlEditText.setSingleLine(true);
        root.addView(urlEditText, new LinearLayout.LayoutParams(-1, -2));

        playUrlButton = new Button(this);
        playUrlButton.setText("Відтворити з Інтернету");
        root.addView(playUrlButton, new LinearLayout.LayoutParams(-1, -2));

        downloadButton = new Button(this);
        downloadButton.setText("Завантажити з Інтернету у внутрішнє сховище");
        root.addView(downloadButton, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setPadding(0, 20, 0, 12);
        root.addView(controls, new LinearLayout.LayoutParams(-1, -2));

        playButton = new Button(this);
        playButton.setText("Play");
        controls.addView(playButton, new LinearLayout.LayoutParams(0, -2, 1));

        pauseButton = new Button(this);
        pauseButton.setText("Pause");
        controls.addView(pauseButton, new LinearLayout.LayoutParams(0, -2, 1));

        stopButton = new Button(this);
        stopButton.setText("Stop");
        controls.addView(stopButton, new LinearLayout.LayoutParams(0, -2, 1));

        statusTextView = new TextView(this);
        statusTextView.setText("Файл не обрано");
        statusTextView.setTextSize(15);
        statusTextView.setPadding(0, 10, 0, 10);
        root.addView(statusTextView, new LinearLayout.LayoutParams(-1, -2));

        videoView = new VideoView(this);
        videoView.setBackgroundColor(Color.BLACK);
        root.addView(videoView, new LinearLayout.LayoutParams(-1, 620));

        chooseButton.setOnClickListener(v -> chooseFile());
        playUrlButton.setOnClickListener(v -> playFromInternet());
        downloadButton.setOnClickListener(v -> downloadFromInternet());
        playButton.setOnClickListener(v -> playMedia());
        pauseButton.setOnClickListener(v -> pauseMedia());
        stopButton.setOnClickListener(v -> stopMedia());

        setContentView(scrollView);
    }

    private void chooseFile() {
        updateSelectedType();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(isVideo ? "video/*" : "audio/*");
        startActivityForResult(intent, PICK_MEDIA_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MEDIA_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedUri = data.getData();
            if (selectedUri != null) {
                getContentResolver().takePersistableUriPermission(
                        selectedUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
                statusTextView.setText("Обрано файл: " + selectedUri.toString());
                Toast.makeText(this, "Файл успішно обрано", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateSelectedType() {
        isVideo = videoRadio.isChecked();
    }

    private void playFromInternet() {
        updateSelectedType();
        String url = urlEditText.getText().toString().trim();
        if (url.isEmpty()) {
            showMessage("Введіть URL файлу");
            return;
        }
        selectedUri = Uri.parse(url);
        statusTextView.setText("Відтворення з Інтернету: " + url);
        playMedia();
    }

    private void downloadFromInternet() {
        updateSelectedType();
        String urlText = urlEditText.getText().toString().trim();
        if (urlText.isEmpty()) {
            showMessage("Введіть URL файлу для завантаження");
            return;
        }

        Toast.makeText(this, "Починається завантаження...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                URL url = new URL(urlText);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> showMessage("Помилка завантаження файлу"));
                    return;
                }

                String extension = isVideo ? ".mp4" : ".mp3";
                File file = new File(getFilesDir(), "downloaded_media" + extension);

                InputStream inputStream = connection.getInputStream();
                FileOutputStream outputStream = new FileOutputStream(file);

                byte[] buffer = new byte[4096];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }

                outputStream.close();
                inputStream.close();
                connection.disconnect();

                runOnUiThread(() -> {
                    selectedUri = Uri.fromFile(file);
                    statusTextView.setText("Файл завантажено у внутрішнє сховище: " + file.getName());
                    Toast.makeText(this, "Файл успішно завантажено", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> showMessage("Не вдалося завантажити файл: " + e.getMessage()));
            }
        }).start();
    }

    private void playMedia() {
        updateSelectedType();
        if (selectedUri == null) {
            showMessage("Спочатку оберіть файл або введіть URL");
            return;
        }

        stopMedia();

        try {
            if (isVideo) {
                videoView.setVideoURI(selectedUri);
                videoView.setOnPreparedListener(mp -> {
                    mp.setLooping(false);
                    videoView.start();
                });
//                videoView.start();
                statusTextView.setText("Відтворюється відео");
            } else {
                audioPlayer = new MediaPlayer();
                audioPlayer.setAudioAttributes(
                        new AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .build()
                );
                audioPlayer.setDataSource(this, selectedUri);
                audioPlayer.setOnPreparedListener(MediaPlayer::start);
                audioPlayer.prepareAsync();
                statusTextView.setText("Відтворюється аудіо");
            }
        } catch (Exception e) {
            showMessage("Помилка відтворення: " + e.getMessage());
        }
    }

    private void pauseMedia() {
        if (isVideo) {
            if (videoView.isPlaying()) {
                videoView.pause();
                statusTextView.setText("Відео призупинено");
            }
        } else {
            if (audioPlayer != null && audioPlayer.isPlaying()) {
                audioPlayer.pause();
                statusTextView.setText("Аудіо призупинено");
            }
        }
    }

    private void stopMedia() {
        if (videoView != null && videoView.isPlaying()) {
            videoView.stopPlayback();
        }

        if (audioPlayer != null) {
            try {
                if (audioPlayer.isPlaying()) {
                    audioPlayer.stop();
                }
                audioPlayer.release();
            } catch (Exception ignored) {
            }
            audioPlayer = null;
        }
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Повідомлення")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        stopMedia();
        super.onDestroy();
    }
}
