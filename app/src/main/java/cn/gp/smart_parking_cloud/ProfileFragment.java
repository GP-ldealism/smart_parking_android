package cn.gp.smart_parking_cloud;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class ProfileFragment extends Fragment {

    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    private static final int REQUEST_CODE_TAKE_PHOTO = 101;

    private ShapeableImageView ivAvatar;
    private TextView tvUserPhone;
    private TextView tvMemberLevel;
    private TextView tvParkingCount;
    private TextView tvParkingDuration;
    private TextView tvCarCount;
    private TextView tvTotalAmount;
    private MaterialCardView cardVip;
    private LinearLayout llMyCar;
    private LinearLayout llParkingRecord;
    private LinearLayout llNotification;
    private LinearLayout llOrder;
    private LinearLayout llSettings;
    private LinearLayout llHelp;
    private MaterialButton btnLogout;

    private String mCurrentPhotoPath;
    private SharedPreferences sharedPreferences;
    private SharedPreferences avatarPreferences;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    takePhoto();
                } else {
                    Toast.makeText(getContext(), "相机权限被拒绝", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> galleryPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    pickFromGallery();
                } else {
                    Toast.makeText(getContext(), "相册权限被拒绝", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> cameraResultLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Activity activity = getActivity();
                if (activity != null && result.getResultCode() == activity.RESULT_OK) {
                    if (mCurrentPhotoPath != null) {
                        Bitmap bitmap = BitmapFactory.decodeFile(mCurrentPhotoPath);
                        saveAvatar(bitmap);
                    }
                }
            });

    private final ActivityResultLauncher<Intent> galleryResultLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Activity activity = getActivity();
                if (activity != null && result.getResultCode() == activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImage = result.getData().getData();
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                requireContext().getContentResolver(), selectedImage);
                        saveAvatar(bitmap);
                    } catch (IOException e) {
                        Toast.makeText(getContext(), "图片加载失败", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getContext() == null || getActivity() == null) return view;

        sharedPreferences = getActivity().getSharedPreferences("user", getActivity().MODE_PRIVATE);
        avatarPreferences = getActivity().getSharedPreferences("avatar", getActivity().MODE_PRIVATE);

        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUserPhone = view.findViewById(R.id.tv_user_phone);
        tvMemberLevel = view.findViewById(R.id.tv_member_level);
        tvParkingCount = view.findViewById(R.id.tv_parking_count);
        tvParkingDuration = view.findViewById(R.id.tv_parking_duration);
        tvCarCount = view.findViewById(R.id.tv_car_count);
        tvTotalAmount = view.findViewById(R.id.tv_total_amount);
        cardVip = view.findViewById(R.id.card_vip);
        llMyCar = view.findViewById(R.id.ll_my_car);
        llParkingRecord = view.findViewById(R.id.ll_parking_record);
        llNotification = view.findViewById(R.id.ll_notification);
        llOrder = view.findViewById(R.id.ll_order);
        llSettings = view.findViewById(R.id.ll_settings);
        llHelp = view.findViewById(R.id.ll_help);
        btnLogout = view.findViewById(R.id.btn_logout);

        UserManager userManager = UserManager.getInstance(getActivity());
        if (userManager.isLoggedIn()) {
            String userPhone = userManager.getUsername();
            if (userPhone.isEmpty()) {
                userPhone = userManager.getPhone();
            }
            tvUserPhone.setText(userPhone);
        } else {
            tvUserPhone.setText("188****8888");
        }

        loadAvatar();
        loadStatistics();
        loadCarCount();

        ivAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAvatarPickDialog();
            }
        });

        cardVip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });

        llMyCar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), MyCarActivity.class));
            }
        });


        llParkingRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), ParkingRecordActivity.class));
            }
        });


        llNotification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), NotificationActivity.class));
            }
        });

        llOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), MyOrderActivity.class));
            }
        });

        llSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), SettingsActivity.class));
            }
        });

        llHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), HelpFeedbackActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserManager.getInstance(getActivity()).logout();
                sharedPreferences.edit().clear().apply();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                if (getActivity() != null) {
                    getActivity().finish();
                }
            }
        });

        return view;
    }

    private void showAvatarPickDialog() {
        if (getContext() == null) return;

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
        View bottomView = getLayoutInflater().inflate(R.layout.dialog_avatar_pick, null);
        bottomSheetDialog.setContentView(bottomView);

        LinearLayout llTakePhoto = bottomView.findViewById(R.id.ll_take_photo);
        LinearLayout llPickFromGallery = bottomView.findViewById(R.id.ll_pick_from_gallery);

        llTakePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                checkCameraAndTakePhoto();
            }
        });

        llPickFromGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                checkGalleryAndPick();
            }
        });

        bottomSheetDialog.show();
    }

    private void checkCameraAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        } else {
            takePhoto();
        }
    }

    private void checkGalleryAndPick() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                galleryPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            } else {
                pickFromGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                galleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            } else {
                pickFromGallery();
            }
        }
    }

    private void takePhoto() {
        if (getContext() == null || getActivity() == null) return;

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getActivity().getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(getContext(), "创建照片文件失败", Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(requireContext(),
                        "cn.gp.smart_parking_cloud.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraResultLauncher.launch(takePictureIntent);
            }
        }
    }

    private void pickFromGallery() {
        if (getContext() == null) return;

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryResultLauncher.launch(intent);
    }

    private File createImageFile() throws IOException {
        if (getActivity() == null) throw new IOException("Activity is null");

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        mCurrentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void loadAvatar() {
        if (ivAvatar == null || getContext() == null) return;

        UserManager userManager = UserManager.getInstance(getActivity());
        String userPhone = userManager.getUsername();
        if (userPhone.isEmpty()) {
            userPhone = userManager.getPhone();
        }
        android.util.Log.d("ProfileFragment", "loadAvatar: userPhone=" + userPhone);
        String avatarPath = avatarPreferences.getString("avatar_" + userPhone, null);
        android.util.Log.d("ProfileFragment", "loadAvatar: avatarPath=" + avatarPath);
        if (avatarPath != null) {
            File imgFile = new File(avatarPath);
            android.util.Log.d("ProfileFragment", "loadAvatar: file exists=" + imgFile.exists());
            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(avatarPath);
                ivAvatar.setImageBitmap(myBitmap);
                return;
            }
        }
        ivAvatar.setImageResource(R.mipmap.ic_launcher);
    }

    private void loadStatistics() {
        if (getContext() == null) return;

        UserManager userManager = UserManager.getInstance(getContext());
        if (!userManager.isLoggedIn()) {
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/user/statistics/" + userId;
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getContext() == null) return;
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONObject data = jsonResponse.optJSONObject("data");
                        if (data != null) {
                            int totalCount = data.optInt("totalCount", 0);
                            int totalDurationMinutes = data.optInt("totalDurationMinutes", 0);
                            double totalAmount = data.optDouble("totalAmount", 0);

                            int hours = totalDurationMinutes / 60;
                            String durationText = hours > 0 ? hours + "h" : totalDurationMinutes + "m";

                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    tvParkingCount.setText(String.valueOf(totalCount));
                                    tvParkingDuration.setText(durationText);
                                    tvTotalAmount.setText(String.format("¥%.0f", totalAmount));
                                });
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
            }
        });
    }

    private void loadCarCount() {
        if (getContext() == null) return;

        UserManager userManager = UserManager.getInstance(getContext());
        if (!userManager.isLoggedIn()) {
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/userManagement/" + userId + "/plates";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getContext() == null) return;
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        int carCount;
                        if (data != null) {
                            carCount = data.length();
                        } else {
                            carCount = 0;
                        }

                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                tvCarCount.setText(carCount + "辆");
                            });
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                if (getContext() == null) return;
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        tvCarCount.setText("0辆");
                    });
                }
            }
        });
    }

    private void saveAvatar(Bitmap bitmap) {
        if (getActivity() == null || getContext() == null) return;

        UserManager userManager = UserManager.getInstance(getActivity());
        String userPhone = userManager.getUsername();
        if (userPhone.isEmpty()) {
            userPhone = userManager.getPhone();
        }
        android.util.Log.d("ProfileFragment", "saveAvatar: userPhone=" + userPhone);
        try {
            File file = new File(getActivity().getFilesDir(), "avatar_" + userPhone + ".jpg");
            android.util.Log.d("ProfileFragment", "saveAvatar: file path=" + file.getAbsolutePath());
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            avatarPreferences.edit().putString("avatar_" + userPhone, file.getAbsolutePath()).apply();
            android.util.Log.d("ProfileFragment", "saveAvatar: saved to avatarPreferences");

            ivAvatar.setImageBitmap(bitmap);
            Toast.makeText(getContext(), "头像更新成功", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(getContext(), "头像保存失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}