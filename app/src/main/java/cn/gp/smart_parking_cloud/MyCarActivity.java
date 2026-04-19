package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.gp.smart_parking_cloud.model.CarPlate;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class MyCarActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvTitle;
    private LinearLayout llAddCar;
    private LinearLayout llCarList;

    private List<CarPlate> carList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_car);

        initViews();
        setupListeners();
        loadCars();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        llAddCar = findViewById(R.id.ll_add_car);
        llCarList = findViewById(R.id.ll_car_list);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        llAddCar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCarDialog();
            }
        });
    }

    private void loadCars() {
        UserManager userManager = UserManager.getInstance(this);
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/userManagement/" + userId + "/plates";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "");

                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null) {
                            parseCars(data);
                            runOnUiThread(() -> {
                                if (isFinishing()) return;
                                displayCars();
                            });
                        } else {
                            runOnUiThread(() -> {
                                if (isFinishing()) return;
                                displayCars();
                            });
                        }
                    } else {
                        runOnUiThread(() -> {
                            if (isFinishing()) return;
                            Toast.makeText(MyCarActivity.this, message, Toast.LENGTH_SHORT).show();
                            displayCars();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        if (isFinishing()) return;
                        Toast.makeText(MyCarActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                        displayCars();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    Toast.makeText(MyCarActivity.this, error, Toast.LENGTH_LONG).show();
                    displayCars();
                });
            }
        });
    }

    private void parseCars(JSONArray data) {
        carList.clear();
        for (int i = 0; i < data.length(); i++) {
            try {
                JSONObject obj = data.getJSONObject(i);
                CarPlate car = new CarPlate();
                car.setId(obj.optInt("id", 0));
                car.setUserId(obj.optInt("userId", 0));
                car.setPlateNumber(obj.optString("plateNumber", ""));
                car.setIsDefault(obj.optInt("isDefault", 0));
                car.setStatus(obj.optInt("status", 0));
                carList.add(car);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void displayCars() {
        llCarList.removeAllViews();

        if (carList.isEmpty()) {
            TextView emptyTv = new TextView(this);
            emptyTv.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            emptyTv.setText("暂无车辆，请添加");
            emptyTv.setTextSize(14);
            emptyTv.setTextColor(getResources().getColor(R.color.text_secondary));
            emptyTv.setGravity(android.view.Gravity.CENTER);
            emptyTv.setPadding(0, 32, 0, 32);
            llCarList.addView(emptyTv);
            return;
        }

        for (int i = 0; i < carList.size(); i++) {
            CarPlate car = carList.get(i);
            View carView = createCarCard(car, i);
            llCarList.addView(carView);

            if (i < carList.size() - 1) {
                View spacer = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 12);
                spacer.setLayoutParams(params);
                llCarList.addView(spacer);
            }
        }
    }

    private View createCarCard(final CarPlate car, final int position) {
        MaterialCardView cardView = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(8);
        cardView.setCardElevation(2);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(16, 16, 16, 16);
        contentLayout.setLongClickable(true);

        LinearLayout topLayout = new LinearLayout(this);
        topLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        topLayout.setOrientation(LinearLayout.HORIZONTAL);
        topLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));
        infoLayout.setOrientation(LinearLayout.VERTICAL);

        TextView licensePlateTv = new TextView(this);
        licensePlateTv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        licensePlateTv.setText(car.getPlateNumber());
        licensePlateTv.setTextSize(16);
        licensePlateTv.setTextColor(getResources().getColor(R.color.text_primary));

        TextView brandTv = new TextView(this);
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        brandParams.setMargins(0, 8, 0, 0);
        brandTv.setLayoutParams(brandParams);
        brandTv.setText("车牌号");
        brandTv.setTextSize(14);
        brandTv.setTextColor(getResources().getColor(R.color.text_secondary));

        infoLayout.addView(licensePlateTv);
        infoLayout.addView(brandTv);
        topLayout.addView(infoLayout);

        if (car.isDefaultCar()) {
            TextView defaultTag = new TextView(this);
            defaultTag.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            defaultTag.setText("默认");
            defaultTag.setTextSize(12);
            defaultTag.setTextColor(getResources().getColor(R.color.white));
            defaultTag.setBackgroundColor(getResources().getColor(R.color.primary));
            defaultTag.setPadding(16, 4, 16, 4);
            topLayout.addView(defaultTag);
        }

        ImageView deleteBtn = new ImageView(this);
        deleteBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        deleteBtn.setImageResource(android.R.drawable.ic_menu_delete);
        deleteBtn.setColorFilter(getResources().getColor(R.color.error));
        deleteBtn.setPadding(16, 8, 8, 8);
        deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmDialog(car, position);
            }
        });

        topLayout.addView(deleteBtn);
        contentLayout.addView(topLayout);
        cardView.addView(contentLayout);

        return cardView;
    }

    private void showDeleteConfirmDialog(final CarPlate car, final int position) {
        new AlertDialog.Builder(this)
                .setTitle("删除车辆")
                .setMessage("确定要删除车辆 " + car.getPlateNumber() + " 吗？")
                .setPositiveButton("取消", null)
                .setNegativeButton("删除", (dialog, which) -> {
                    Toast.makeText(MyCarActivity.this, "删除功能待开发", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showAddCarDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_car, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.show();

        TextInputEditText etLicensePlate = dialogView.findViewById(R.id.et_license_plate);
        TextInputEditText etCarBrand = dialogView.findViewById(R.id.et_car_brand);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String licensePlate = etLicensePlate.getText().toString().trim().toUpperCase();

                if (licensePlate.isEmpty()) {
                    Toast.makeText(MyCarActivity.this, "请输入车牌号", Toast.LENGTH_SHORT).show();
                    return;
                }

                addCar(licensePlate, dialog);
            }
        });
    }

    private void addCar(String plateNumber, AlertDialog dialog) {
        UserManager userManager = UserManager.getInstance(this);
        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/userManagement/" + userId + "/plates";
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("userId", userId);
            jsonBody.put("plateNumber", plateNumber);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ApiUtil.post(endpoint, jsonBody.toString(), token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "添加失败");
                    runOnUiThread(() -> {
                        Toast.makeText(MyCarActivity.this, message, Toast.LENGTH_LONG).show();
                        if (code == 20000) {
                            dialog.dismiss();
                            loadCars();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyCarActivity.this, "添加失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyCarActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}