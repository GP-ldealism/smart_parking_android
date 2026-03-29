package cn.gp.smart_parking_cloud;

import android.Manifest;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    private static final int REQUEST_CODE_TAKE_PHOTO = 101;
    private static final int REQUEST_CODE_PERMISSION = 102;

    private ShapeableImageView ivAvatar;
    private TextView tvUserPhone;
    private TextView tvMemberLevel;
    private MaterialCardView cardVip;
    private LinearLayout llMyCar;
    private LinearLayout llMyWallet;
    private LinearLayout llParkingRecord;
    private LinearLayout llFavorite;
    private LinearLayout llNotification;
    private LinearLayout llOrder;
    private LinearLayout llSettings;
    private LinearLayout llHelp;
    private MaterialButton btnLogout;

    private String mCurrentPhotoPath;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sharedPreferences = getActivity().getSharedPreferences("user", getActivity().MODE_PRIVATE);

        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUserPhone = view.findViewById(R.id.tv_user_phone);
        tvMemberLevel = view.findViewById(R.id.tv_member_level);
        cardVip = view.findViewById(R.id.card_vip);
        llMyCar = view.findViewById(R.id.ll_my_car);
        llMyWallet = view.findViewById(R.id.ll_my_wallet);
        llParkingRecord = view.findViewById(R.id.ll_parking_record);
        llFavorite = view.findViewById(R.id.ll_favorite);
        llNotification = view.findViewById(R.id.ll_notification);
        llOrder = view.findViewById(R.id.ll_order);
        llSettings = view.findViewById(R.id.ll_settings);
        llHelp = view.findViewById(R.id.ll_help);
        btnLogout = view.findViewById(R.id.btn_logout);

        String userPhone = sharedPreferences.getString("userPhone", "138****8888");
        tvUserPhone.setText(userPhone);

        loadAvatar();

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

        llMyWallet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), MyWalletActivity.class));
            }
        });

        llParkingRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), ParkingRecordActivity.class));
            }
        });

        llFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), MyFavoriteActivity.class));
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
                Toast.makeText(getContext(), "我的订单", Toast.LENGTH_SHORT).show();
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
                sharedPreferences.edit().clear().apply();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                startActivity(intent);
                getActivity().finish();
            }
        });

        return view;
    }

    private void showAvatarPickDialog() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
        View bottomView = getLayoutInflater().inflate(R.layout.dialog_avatar_pick, null);
        bottomSheetDialog.setContentView(bottomView);

        LinearLayout llTakePhoto = bottomView.findViewById(R.id.ll_take_photo);
        LinearLayout llPickFromGallery = bottomView.findViewById(R.id.ll_pick_from_gallery);

        llTakePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                takePhoto();
            }
        });

        llPickFromGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                pickFromGallery();
            }
        });

        bottomSheetDialog.show();
    }

    private void takePhoto() {
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(),
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CODE_PERMISSION);
        } else {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(getActivity().getPackageManager()) != null) {
                File photoFile = null;
                try {
                    photoFile = createImageFile();
                } catch (IOException ex) {
                    Toast.makeText(getContext(), "创建照片文件失败", Toast.LENGTH_SHORT).show();
                }
                if (photoFile != null) {
                    Uri photoURI = FileProvider.getUriForFile(getContext(),
                            "cn.gp.smart_parking_cloud_android.fileprovider",
                            photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                    startActivityForResult(takePictureIntent, REQUEST_CODE_TAKE_PHOTO);
                }
            }
        }
    }

    private void pickFromGallery() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(),
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_CODE_PERMISSION);
            } else {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
            }
        } else {
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(),
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_CODE_PERMISSION);
            } else {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        mCurrentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void loadAvatar() {
        String avatarPath = sharedPreferences.getString("avatarPath", null);
        if (avatarPath != null) {
            File imgFile = new File(avatarPath);
            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(avatarPath);
                ivAvatar.setImageBitmap(myBitmap);
            }
        }
    }

    private void saveAvatar(Bitmap bitmap) {
        try {
            File file = new File(getActivity().getFilesDir(), "avatar.jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            sharedPreferences.edit().putString("avatarPath", file.getAbsolutePath()).apply();

            ivAvatar.setImageBitmap(bitmap);
            Toast.makeText(getContext(), "头像更新成功", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(getContext(), "头像保存失败", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == getActivity().RESULT_OK) {
            if (requestCode == REQUEST_CODE_TAKE_PHOTO) {
                if (mCurrentPhotoPath != null) {
                    Bitmap bitmap = BitmapFactory.decodeFile(mCurrentPhotoPath);
                    saveAvatar(bitmap);
                }
            } else if (requestCode == REQUEST_CODE_PICK_IMAGE) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                getActivity().getContentResolver(), selectedImage);
                        saveAvatar(bitmap);
                    } catch (IOException e) {
                        Toast.makeText(getContext(), "图片加载失败", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getContext(), "权限已授权", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "权限被拒绝，无法完成操作", Toast.LENGTH_SHORT).show();
            }
        }
    }
}