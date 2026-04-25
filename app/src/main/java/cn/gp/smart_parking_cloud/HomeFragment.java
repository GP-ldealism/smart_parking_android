package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import cn.gp.smart_parking_cloud.model.ParkingLot;
import cn.gp.smart_parking_cloud.model.DataProvider;
import cn.gp.smart_parking_cloud.util.UserManager;

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";

    private TextView tvUserPhone;
    private RelativeLayout rlSearch;
    private LinearLayout llNearby;
    private LinearLayout llBook;
    private LinearLayout llFavorite;
    private LinearLayout llRecord;
    private TextView tvMore;
    private LinearLayout llParkingList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: HomeFragment created");
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 初始化控件
        tvUserPhone = view.findViewById(R.id.tv_user_phone);
        rlSearch = view.findViewById(R.id.rl_search);
        llNearby = view.findViewById(R.id.ll_nearby);
        llBook = view.findViewById(R.id.ll_book);
        llFavorite = view.findViewById(R.id.ll_favorite);
        llRecord = view.findViewById(R.id.ll_record);
        tvMore = view.findViewById(R.id.tv_more);
        llParkingList = view.findViewById(R.id.ll_parking_list);

        // 显示用户手机号
        UserManager userManager = UserManager.getInstance(getActivity());
        if (userManager.isLoggedIn()) {
            String userPhone = userManager.getUsername();
            if (userPhone.isEmpty()) {
                userPhone = userManager.getPhone();
            }
            tvUserPhone.setText(userPhone);
            Log.d(TAG, "User logged in: " + userPhone);
        } else {
            tvUserPhone.setText("188****8888");
            Log.d(TAG, "User not logged in, showing default phone");
        }

        // 搜索框点击事件 - 跳转到找车位页面
        rlSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Search clicked, navigating to FindParkingFragment");
                FindParkingFragment fragment = new FindParkingFragment();
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, fragment)
                        .commit();
            }
        });

        // 快捷操作点击事件
        llNearby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到地图页面
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new MapFragment())
                        .commit();
            }
        });

        llBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到找车位页面
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new FindParkingFragment())
                        .commit();
            }
        });

        llFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到个人中心页面
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new ProfileFragment())
                        .commit();
            }
        });

        llRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到个人中心页面
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new ProfileFragment())
                        .commit();
            }
        });

        // 查看更多点击事件
        tvMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "More clicked, navigating to MapFragment");
                // 跳转到地图页面
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new MapFragment())
                        .commit();
            }
        });

        // 直接加载附近停车场（使用MainActivity的定位信息）
        loadNearbyParkingLots();

        return view;
    }

    // 加载附近停车场数据
    private void loadNearbyParkingLots() {
        Log.d(TAG, "Loading nearby parking lots");
        List<ParkingLot> parkingLots = DataProvider.getNearbyParkingLots();

        // 只显示前3个停车场
        int count = Math.min(parkingLots.size(), 3);
        Log.d(TAG, "Found " + parkingLots.size() + " parking lots, displaying " + count);

        for (int i = 0; i < count; i++) {
            ParkingLot parkingLot = parkingLots.get(i);
            addParkingLotCard(parkingLot);
        }
    }

    // 添加停车场卡片
    private void addParkingLotCard(final ParkingLot parkingLot) {
        // 创建卡片布局
        MaterialCardView cardView = new MaterialCardView(getContext());
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 12);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(8);
        cardView.setCardElevation(2);

        // 创建卡片内容布局
        LinearLayout cardContent = new LinearLayout(getContext());
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        contentParams.setMargins(16, 16, 16, 16);
        cardContent.setLayoutParams(contentParams);
        cardContent.setOrientation(LinearLayout.VERTICAL);

        // 停车场名称和距离
        LinearLayout nameLayout = new LinearLayout(getContext());
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        nameParams.setMargins(0, 0, 0, 8);
        nameLayout.setLayoutParams(nameParams);
        nameLayout.setOrientation(LinearLayout.HORIZONTAL);
        nameLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameTextView = new TextView(getContext());
        nameTextView.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));
        nameTextView.setText(parkingLot.getName());
        nameTextView.setTextSize(16);
        nameTextView.setTextColor(getResources().getColor(R.color.text_primary));
        nameTextView.setTypeface(nameTextView.getTypeface(), android.graphics.Typeface.BOLD);

        TextView priceTextView = new TextView(getContext());
        priceTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        priceTextView.setText(parkingLot.getPrice());
        priceTextView.setTextSize(14);
        priceTextView.setTextColor(getResources().getColor(R.color.primary));
        priceTextView.setTypeface(priceTextView.getTypeface(), android.graphics.Typeface.BOLD);

        nameLayout.addView(nameTextView);
        nameLayout.addView(priceTextView);

        // 距离和评分
        LinearLayout infoLayout = new LinearLayout(getContext());
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        infoParams.setMargins(0, 0, 0, 16);
        infoLayout.setLayoutParams(infoParams);
        infoLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView distanceTextView = new TextView(getContext());
        distanceTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        distanceTextView.setText(parkingLot.getDistance());
        distanceTextView.setTextSize(12);
        distanceTextView.setTextColor(getResources().getColor(R.color.text_secondary));

        TextView separatorTextView = new TextView(getContext());
        separatorTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        separatorTextView.setText(" · ");
        separatorTextView.setTextSize(12);
        separatorTextView.setTextColor(getResources().getColor(R.color.text_secondary));

        TextView ratingTextView = new TextView(getContext());
        ratingTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        ratingTextView.setText(String.valueOf(parkingLot.getRating()));
        ratingTextView.setTextSize(12);
        ratingTextView.setTextColor(getResources().getColor(R.color.text_secondary));

        infoLayout.addView(distanceTextView);
        infoLayout.addView(separatorTextView);
        infoLayout.addView(ratingTextView);

        // 分割线
        View divider = new View(getContext());
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                1
        );
        dividerParams.setMargins(0, 0, 0, 16);
        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(getResources().getColor(R.color.divider));

        // 剩余车位和导航按钮
        LinearLayout bottomLayout = new LinearLayout(getContext());
        LinearLayout.LayoutParams bottomParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        bottomLayout.setLayoutParams(bottomParams);
        bottomLayout.setOrientation(LinearLayout.HORIZONTAL);
        bottomLayout.setGravity(LinearLayout.VERTICAL);
        bottomLayout.setWeightSum(1);

        LinearLayout parkingLayout = new LinearLayout(getContext());
        parkingLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0.7f
        ));
        parkingLayout.setOrientation(LinearLayout.HORIZONTAL);
        parkingLayout.setGravity(LinearLayout.VERTICAL);

        TextView parkingLabelTextView = new TextView(getContext());
        parkingLabelTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        parkingLabelTextView.setText("剩余车位");
        parkingLabelTextView.setTextSize(12);
        parkingLabelTextView.setTextColor(getResources().getColor(R.color.text_secondary));

        TextView availableTextView = new TextView(getContext());
        availableTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        availableTextView.setText(String.valueOf(parkingLot.getAvailable()));
        availableTextView.setTextSize(14);
        availableTextView.setTextColor(getResources().getColor(R.color.success));
        availableTextView.setTypeface(availableTextView.getTypeface(), android.graphics.Typeface.BOLD);

        TextView totalTextView = new TextView(getContext());
        totalTextView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        totalTextView.setText("/ " + parkingLot.getTotal());
        totalTextView.setTextSize(12);
        totalTextView.setTextColor(getResources().getColor(R.color.text_secondary));

        parkingLayout.addView(parkingLabelTextView);
        parkingLayout.addView(availableTextView);
        parkingLayout.addView(totalTextView);

        MaterialButton navButton = new MaterialButton(getContext());
        navButton.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0.3f
        ));
        navButton.setText("导航");
        navButton.setTextSize(12);
        navButton.setTextColor(getResources().getColor(R.color.white));
        navButton.setBackgroundTintList(getResources().getColorStateList(R.color.primary));
        navButton.setCornerRadius(4);

        navButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Bundle bundle = new Bundle();
                bundle.putInt("parkingId", parkingLot.getId());
                bundle.putString("parkingName", parkingLot.getName());
                bundle.putDouble("parkingLat", parkingLot.getLat());
                bundle.putDouble("parkingLng", parkingLot.getLng());
                bundle.putString("parkingAddress", parkingLot.getAddress());
                bundle.putString("parkingPrice", parkingLot.getPrice());
                bundle.putInt("parkingAvailable", parkingLot.getAvailable());
                bundle.putInt("parkingTotal", parkingLot.getTotal());

                MapFragment mapFragment = new MapFragment();
                mapFragment.setArguments(bundle);

                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, mapFragment)
                        .commit();
            }
        });

        bottomLayout.addView(parkingLayout);
        bottomLayout.addView(navButton);

        // 添加到卡片内容
        cardContent.addView(nameLayout);
        cardContent.addView(infoLayout);
        cardContent.addView(divider);
        cardContent.addView(bottomLayout);

        // 添加到卡片
        cardView.addView(cardContent);

        // 添加到列表
        llParkingList.addView(cardView);

        // 卡片点击事件
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到地图页面
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new MapFragment())
                        .commit();
            }
        });
    }
}
