package com.example.nextgig.util;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ImageUploadManager {
    private static final String UPLOAD_ENDPOINT =
            "https://api.cloudinary.com/v1_1/evri0liy/image/upload";
    private static final String UPLOAD_PRESET = "nextgig_unsigned";
    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    private static final int BUFFER_SIZE = 8 * 1024;
    private static final String[] ALLOWED_MIME_TYPES = {
            "image/jpeg", "image/png", "image/webp"
    };
    private static final ExecutorService UPLOAD_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public interface UploadCallback {
        void onProgress(int percent);
        void onSuccess(String downloadUrl);
        void onError(String message);
    }

    private ImageUploadManager() {}

    public static void load(ImageView imageView, String imageUrl, @DrawableRes int fallbackResId) {
        Glide.with(imageView)
                .load(imageUrl)
                .placeholder(fallbackResId)
                .error(fallbackResId)
                .fallback(fallbackResId)
                .into(imageView);
    }

    public static void upload(Context context, Uri imageUri, String collection, UploadCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            callback.onError("Sign in before uploading an image.");
            return;
        }
        if (imageUri == null || !collection.matches("artists|venues|events")) {
            callback.onError("Choose a valid image.");
            return;
        }

        String contentType = normalizeContentType(context.getContentResolver().getType(imageUri));
        if (!isAllowedMimeType(contentType)) {
            callback.onError("Choose a JPG, JPEG, PNG, or WebP image.");
            return;
        }

        String folder = "nextgig/" + collection + "/" + user.getUid();
        UPLOAD_EXECUTOR.execute(() -> uploadImage(context, imageUri, contentType, folder, callback));
    }

    private static void uploadImage(Context context, Uri imageUri, String contentType,
                                    String folder, UploadCallback callback) {
        HttpURLConnection connection = null;
        try {
            byte[] imageBytes = readImage(context, imageUri);
            String boundary = "----NextGig" + UUID.randomUUID().toString().replace("-", "");
            byte[] prefix = multipartPrefix(boundary, folder);
            byte[] fileHeader = fileHeader(boundary, contentType);
            byte[] suffix = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
            long contentLength = (long) prefix.length + fileHeader.length + imageBytes.length + suffix.length;

            connection = (HttpURLConnection) new URL(UPLOAD_ENDPOINT).openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            connection.setFixedLengthStreamingMode(contentLength);

            try (OutputStream output = connection.getOutputStream()) {
                output.write(prefix);
                output.write(fileHeader);
                int offset = 0;
                while (offset < imageBytes.length) {
                    int count = Math.min(BUFFER_SIZE, imageBytes.length - offset);
                    output.write(imageBytes, offset, count);
                    offset += count;
                    postProgress(callback, (int) (100L * offset / imageBytes.length));
                }
                output.write(suffix);
            }

            int responseCode = connection.getResponseCode();
            InputStream responseStream = responseCode >= 200 && responseCode < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String response = readResponse(responseStream);
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException(getCloudinaryError(response, responseCode));
            }

            String secureUrl = new JSONObject(response).optString("secure_url", "");
            if (secureUrl.isEmpty()) {
                throw new IOException("Cloudinary response did not contain a secure image URL.");
            }
            postSuccess(callback, secureUrl);
        } catch (Exception error) {
            postError(callback, error.getMessage() != null ? error.getMessage() : "Image upload failed.");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static byte[] readImage(Context context, Uri imageUri) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(imageUri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) throw new IOException("Could not read the selected image.");
            byte[] buffer = new byte[BUFFER_SIZE];
            int total = 0;
            int count;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > MAX_IMAGE_BYTES) {
                    throw new IOException("Image must be no larger than 5 MB.");
                }
                output.write(buffer, 0, count);
            }
            if (total == 0) throw new IOException("The selected image is empty.");
            return output.toByteArray();
        }
    }

    private static byte[] multipartPrefix(String boundary, String folder) {
        String value = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                + UPLOAD_PRESET + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"folder\"\r\n\r\n"
                + folder + "\r\n";
        return value.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] fileHeader(String boundary, String contentType) {
        String extension = "image/png".equals(contentType) ? "png"
                : "image/webp".equals(contentType) ? "webp" : "jpg";
        String value = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"image." + extension + "\"\r\n"
                + "Content-Type: " + contentType + "\r\n\r\n";
        return value.getBytes(StandardCharsets.UTF_8);
    }

    private static String normalizeContentType(String contentType) {
        if (contentType == null) return "";
        String normalized = contentType.toLowerCase(Locale.ROOT);
        return "image/jpg".equals(normalized) ? "image/jpeg" : normalized;
    }

    private static boolean isAllowedMimeType(String contentType) {
        for (String allowedType : ALLOWED_MIME_TYPES) {
            if (allowedType.equals(contentType)) return true;
        }
        return false;
    }

    private static String readResponse(InputStream input) throws IOException {
        if (input == null) return "";
        try (InputStream response = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int count;
            while ((count = response.read(buffer)) != -1) output.write(buffer, 0, count);
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static String getCloudinaryError(String response, int responseCode) {
        try {
            JSONObject json = new JSONObject(response);
            JSONObject error = json.optJSONObject("error");
            if (error != null && !error.optString("message", "").isEmpty()) {
                return error.optString("message");
            }
        } catch (JSONException ignored) {
            // Use the HTTP status when the server response is not valid JSON.
        }
        return "Cloudinary upload failed (HTTP " + responseCode + ").";
    }

    private static void postProgress(UploadCallback callback, int percent) {
        MAIN_HANDLER.post(() -> callback.onProgress(percent));
    }

    private static void postSuccess(UploadCallback callback, String url) {
        MAIN_HANDLER.post(() -> callback.onSuccess(url));
    }

    private static void postError(UploadCallback callback, String message) {
        MAIN_HANDLER.post(() -> callback.onError(message));
    }
}
