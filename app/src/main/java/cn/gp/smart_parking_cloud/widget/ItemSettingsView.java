package cn.gp.smart_parking_cloud.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;

import cn.gp.smart_parking_cloud.R;

public class ItemSettingsView extends LinearLayout {

    public static final int TYPE_ARROW = 0;
    public static final int TYPE_SWITCH = 1;
    public static final int TYPE_VALUE = 2;

    private ImageView ivIcon;
    private TextView tvTitle;
    private View redDot;
    private TextView tvValue;
    private SwitchCompat switchWidget;
    private ImageView ivArrow;

    public ItemSettingsView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public ItemSettingsView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(
                dp2px(context, 16),
                dp2px(context, 14),
                dp2px(context, 16),
                dp2px(context, 14)
        );
        setBackgroundResource(R.drawable.item_settings_bg);

        LayoutInflater.from(context).inflate(R.layout.item_settings, this, true);

        ivIcon = findViewById(R.id.iv_icon);
        tvTitle = findViewById(R.id.tv_title);
        redDot = findViewById(R.id.red_dot);
        tvValue = findViewById(R.id.tv_value);
        switchWidget = findViewById(R.id.switch_widget);
        ivArrow = findViewById(R.id.iv_arrow);
    }

    public void setIcon(int resId) {
        ivIcon.setVisibility(View.VISIBLE);
        ivIcon.setImageResource(resId);
    }

    public void setTitle(String title) {
        tvTitle.setText(title);
    }

    public void setValue(String value) {
        tvValue.setVisibility(View.VISIBLE);
        tvValue.setText(value);
    }

    public void showRedDot(boolean show) {
        redDot.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    public void setType(int type) {
        switch (type) {
            case TYPE_ARROW:
                ivArrow.setVisibility(View.VISIBLE);
                break;
            case TYPE_SWITCH:
                switchWidget.setVisibility(View.VISIBLE);
                tvValue.setVisibility(View.GONE);
                ivArrow.setVisibility(View.GONE);
                break;
            case TYPE_VALUE:
                break;
        }
    }

    public void setSwitchChecked(boolean checked) {
        switchWidget.setChecked(checked);
    }

    public void setOnSwitchChangeListener(CompoundButton.OnCheckedChangeListener listener) {
        switchWidget.setOnCheckedChangeListener(listener);
    }

    public void setOnClickListener(View.OnClickListener listener) {
        setClickable(true);
        super.setOnClickListener(listener);
    }

    private int dp2px(Context context, float dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}