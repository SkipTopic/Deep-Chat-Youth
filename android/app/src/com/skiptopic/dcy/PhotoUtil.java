package com.skiptopic.dcy;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import org.spongycastle.util.encoders.Base64;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

/** Image shrinking / JPEG base64 helpers. Only reads the image the user picked. */
class PhotoUtil {
    private PhotoUtil() {}

    static Bitmap decodeFromUri(ContentResolver cr, Uri uri, int maxSide) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream is = cr.openInputStream(uri);
        if (is == null) throw new Exception("打不开图片");
        try {
            BitmapFactory.decodeStream(is, null, bounds);
        } finally {
            try { is.close(); } catch (Throwable ignore) {}
        }
        int w = bounds.outWidth;
        int h = bounds.outHeight;
        if (w <= 0 || h <= 0) throw new Exception("无法识别图片");
        int sample = 1;
        while (Math.max(w / sample, h / sample) > maxSide * 2) sample *= 2;

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        is = cr.openInputStream(uri);
        Bitmap bmp;
        try {
            bmp = BitmapFactory.decodeStream(is, null, opts);
        } finally {
            try { is.close(); } catch (Throwable ignore) {}
        }
        if (bmp == null) throw new Exception("无法解码图片");
        return scaleDown(bmp, maxSide);
    }

    static Bitmap scaleDown(Bitmap src, int maxSide) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        int m = Math.max(w, h);
        if (m <= maxSide) return src;
        float scale = (float) maxSide / (float) m;
        int nw = Math.max(1, Math.round(w * scale));
        int nh = Math.max(1, Math.round(h * scale));
        Bitmap out = Bitmap.createScaledBitmap(src, nw, nh, true);
        if (out != src) {
            try { src.recycle(); } catch (Throwable ignore) {}
        }
        return out;
    }

    static String toJpegBase64(Bitmap bmp, int quality) throws Exception {
        if (bmp == null) return null;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, quality, bos);
        byte[] data = bos.toByteArray();
        if (data.length == 0) return null;
        return new String(Base64.encode(data), "ASCII");
    }

    static Bitmap decodeBase64Thumb(String b64, int maxSide) {
        try {
            byte[] data = Base64.decode(b64);
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
            int m = Math.max(bounds.outWidth, bounds.outHeight);
            if (m <= 0) return null;
            int sample = 1;
            while (m / sample > maxSide * 2) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length, opts);
            return bmp == null ? null : scaleDown(bmp, maxSide);
        } catch (Throwable t) {
            return null;
        }
    }
}
