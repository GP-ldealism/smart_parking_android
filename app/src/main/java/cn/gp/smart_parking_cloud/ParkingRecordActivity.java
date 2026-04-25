package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class ParkingRecordActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvTitle;
    private LinearLayout recordsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parking_record);

        initViews();
        setupListeners();
        loadParkingRecords();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        recordsContainer = findViewById(R.id.records_container);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadParkingRecords() {
        UserManager userManager = UserManager.getInstance(this);
        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/parkingOrder/records?userId=" + userId;
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null) {
                            runOnUiThread(() -> displayRecords(data));
                        } else {
                            runOnUiThread(() -> showEmptyState());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(ParkingRecordActivity.this, "获取停车记录失败", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(ParkingRecordActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(ParkingRecordActivity.this, "网络错误：" + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void displayRecords(JSONArray records) {
        recordsContainer.removeAllViews();

        for (int i = 0; i < records.length(); i++) {
            try {
                JSONObject record = records.getJSONObject(i);
                MaterialCardView cardView = createRecordCard(record);
                recordsContainer.addView(cardView);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private MaterialCardView createRecordCard(JSONObject record) throws JSONException {
        MaterialCardView cardView = new MaterialCardView(this);
        cardView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        cardView.setCardElevation(2);
        cardView.setRadius(dpToPx(8));
        LinearLayout.LayoutParams cardParams = (LinearLayout.LayoutParams) cardView.getLayoutParams();
        cardParams.setMargins(0, 0, 0, dpToPx(12));
        cardView.setLayoutParams(cardParams);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        // Header: parking lot name, plate number, amount
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        contentLayout.addView(headerLayout, headerParams);

        LinearLayout leftLayout = new LinearLayout(this);
        leftLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        headerLayout.addView(leftLayout, leftParams);

        TextView tvParkingLot = new TextView(this);
        tvParkingLot.setText(record.optString("parkingLotName", "未知停车场"));
        tvParkingLot.setTextSize(16);
        tvParkingLot.setTextColor(getResources().getColor(R.color.text_primary));
        leftLayout.addView(tvParkingLot);

        TextView tvPlateNumber = new TextView(this);
        tvPlateNumber.setText(record.optString("plateNumber", ""));
        tvPlateNumber.setTextSize(14);
        tvPlateNumber.setTextColor(getResources().getColor(R.color.text_secondary));
        LinearLayout.LayoutParams plateParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        plateParams.topMargin = dpToPx(4);
        tvPlateNumber.setLayoutParams(plateParams);
        leftLayout.addView(tvPlateNumber);

        TextView tvAmount = new TextView(this);
        double amount = record.optDouble("amount", 0.0);
        tvAmount.setText(String.format(Locale.getDefault(), "¥%.2f", amount));
        tvAmount.setTextSize(16);
        tvAmount.setTextColor(getResources().getColor(R.color.primary));
        headerLayout.addView(tvAmount);

        // Divider
        View divider = new View(this);
        divider.setBackgroundColor(getResources().getColor(R.color.divider));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                1
        );
        dividerParams.setMargins(0, dpToPx(12), 0, dpToPx(12));
        contentLayout.addView(divider, dividerParams);

        // Entry time
        contentLayout.addView(createTimeRow("入场时间", record.optString("startTime", "")));

        // Exit time
        contentLayout.addView(createTimeRow("离场时间", record.optString("endTime", "")));

        // Duration
        LinearLayout durationRow = new LinearLayout(this);
        durationRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams durationParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        durationParams.topMargin = dpToPx(8);
        contentLayout.addView(durationRow, durationParams);

        TextView tvDurationLabel = new TextView(this);
        tvDurationLabel.setText("停车时长");
        tvDurationLabel.setTextSize(12);
        tvDurationLabel.setTextColor(getResources().getColor(R.color.text_secondary));
        LinearLayout.LayoutParams durationLabelParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        durationRow.addView(tvDurationLabel, durationLabelParams);

        int durationMinutes = record.optInt("durationMinutes", 0);
        String durationText = formatDuration(durationMinutes);
        TextView tvDuration = new TextView(this);
        tvDuration.setText(durationText);
        tvDuration.setTextSize(12);
        tvDuration.setTextColor(getResources().getColor(R.color.text_secondary));
        tvDuration.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);
        LinearLayout.LayoutParams durationValueParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        durationRow.addView(tvDuration, durationValueParams);

        cardView.addView(contentLayout);
        return cardView;
    }

    private LinearLayout createTimeRow(String label, String timeStr) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        row.setLayoutParams(params);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(12);
        tvLabel.setTextColor(getResources().getColor(R.color.text_secondary));
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        row.addView(tvLabel, labelParams);

        TextView tvTime = new TextView(this);
        tvTime.setText(formatTime(timeStr));
        tvTime.setTextSize(12);
        tvTime.setTextColor(getResources().getColor(R.color.text_secondary));
        tvTime.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        row.addView(tvTime, timeParams);

        return row;
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty() || "null".equals(time)) {
            return "";
        }
        try {
            return time.replace("T", " ").substring(0, 19);
        } catch (Exception e) {
            return time;
        }
    }

    private String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + "分钟";
        } else {
            int hours = minutes / 60;
            int remainingMinutes = minutes % 60;
            if (remainingMinutes == 0) {
                return hours + "小时";
            } else {
                return hours + "小时" + remainingMinutes + "分钟";
            }
        }
    }

    private void showEmptyState() {
        recordsContainer.removeAllViews();
        TextView tvEmpty = new TextView(this);
        tvEmpty.setText("暂无停车记录");
        tvEmpty.setTextSize(16);
        tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
        tvEmpty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dpToPx(50), 0, 0);
        recordsContainer.addView(tvEmpty, params);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }
}