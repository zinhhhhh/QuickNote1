package com.pro.quicknote1.util;

import android.text.TextUtils;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.databinding.BindingAdapter;

import com.bumptech.glide.Glide;

public class BindingAdapters {

    @BindingAdapter("imageUrl")
    public static void bindImageUrl(ImageView iv, String url) {
        if (TextUtils.isEmpty(url)) {
            iv.setVisibility(View.GONE);
            iv.setImageDrawable(null);
        } else {
            iv.setVisibility(View.VISIBLE);
            Glide.with(iv.getContext())
                    .load(url)
                    // .placeholder(R.drawable.placeholder_image) // nếu CHƯA có, bỏ 2 dòng này
                    // .error(R.drawable.error_image)
                    .centerCrop()
                    .into(iv);
        }
    }

    @BindingAdapter("relativeTime")
    public static void bindRelativeTime(TextView tv, Long millis) {
        if (millis == null) {
            tv.setText("");
            return;
        }
        CharSequence txt = DateUtils.getRelativeTimeSpanString(
                millis,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
        );
        tv.setText(txt);
    }
}
