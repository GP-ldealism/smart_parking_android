package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.gp.smart_parking_cloud.model.CarPlate;
import cn.gp.smart_parking_cloud.model.ParkingLot;
import cn.gp.smart_parking_cloud.model.ParkingSpace;
import cn.gp.smart_parking_cloud.model.DataProvider;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class FindParkingFragment extends Fragment {

    private EditText etSearch;
    private Spinner spinnerSort;
    private ImageView ivFilter;
    private TextView tvResultCount;
    private RecyclerView rvParkingList;
    private LinearLayout llEmpty;

    private List<ParkingLot> parkingLots;
    private List<ParkingLot> filteredParkingLots;
    private ParkingAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_find_parking, container, false);

        // 初始化控件
        etSearch = view.findViewById(R.id.et_search);
        spinnerSort = view.findViewById(R.id.spinner_sort);
        ivFilter = view.findViewById(R.id.iv_filter);
        tvResultCount = view.findViewById(R.id.tv_result_count);
        rvParkingList = view.findViewById(R.id.rv_parking_list);
        llEmpty = view.findViewById(R.id.ll_empty);

        // 加载停车场数据
        loadParkingLots();

        return view;
    }

    private void loadParkingLots() {
        parkingLots = DataProvider.getParkingLotsForFind();
        filteredParkingLots = new ArrayList<>(parkingLots);

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        } else {
            rvParkingList.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new ParkingAdapter(filteredParkingLots);
            rvParkingList.setAdapter(adapter);
        }

        updateResultCount();

        // 搜索框文本变化监听
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterParkingLots(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // 筛选按钮点击事件
        ivFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 模拟筛选功能
                // 这里可以添加实际的筛选逻辑
            }
        });


    }

    // 过滤停车场列表
    private void filterParkingLots(String query) {
        filteredParkingLots.clear();

        if (query.isEmpty()) {
            filteredParkingLots.addAll(parkingLots);
        } else {
            for (ParkingLot parkingLot : parkingLots) {
                if (parkingLot.getName().toLowerCase().contains(query.toLowerCase()) ||
                        parkingLot.getAddress().toLowerCase().contains(query.toLowerCase())) {
                    filteredParkingLots.add(parkingLot);
                }
            }
        }

        adapter.notifyDataSetChanged();
        updateResultCount();
    }

    // 更新结果计数
    private void updateResultCount() {
        tvResultCount.setText("找到 " + filteredParkingLots.size() + " 个停车场");

        if (filteredParkingLots.isEmpty()) {
            llEmpty.setVisibility(View.VISIBLE);
            rvParkingList.setVisibility(View.GONE);
        } else {
            llEmpty.setVisibility(View.GONE);
            rvParkingList.setVisibility(View.VISIBLE);
        }
    }

    private void bookParking(ParkingLot parkingLot) {
        UserManager userManager = UserManager.getInstance(requireContext());
        if (!userManager.isLoggedIn()) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_LONG).show();
            return;
        }

        loadFreeSpaces(parkingLot);
    }

    private void loadFreeSpaces(ParkingLot parkingLot) {
        UserManager userManager = UserManager.getInstance(requireContext());
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/parkingLot/" + parkingLot.getId() + "/free-spaces";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getContext() == null) return;
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        List<ParkingSpace> spaces = new ArrayList<>();
                        if (data != null) {
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                ParkingSpace space = new ParkingSpace();
                                space.setId(obj.optInt("id", 0));
                                space.setParkingLotId(obj.optInt("parkingLotId", 0));
                                space.setSpaceNo(obj.optString("spaceNo", ""));
                                space.setType(obj.optInt("type", 0));
                                space.setStatus(obj.optInt("status", 0));
                                spaces.add(space);
                            }
                        }
                        requireActivity().runOnUiThread(() -> showSpaceSelectDialog(parkingLot, spaces));
                    } else {
                        requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "获取车位失败", Toast.LENGTH_LONG).show());
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "获取车位失败", Toast.LENGTH_LONG).show());
                }
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "网络错误：" + error, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void showSpaceSelectDialog(ParkingLot parkingLot, List<ParkingSpace> spaces) {
        if (spaces == null || spaces.isEmpty()) {
            Toast.makeText(getContext(), "暂无可用车位", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] spaceNos = new String[spaces.size()];
        for (int i = 0; i < spaces.size(); i++) {
            spaceNos[i] = spaces.get(i).getSpaceNo() + " (" + spaces.get(i).getTypeText() + ")";
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择车位")
                .setItems(spaceNos, (dialog, which) -> {
                    String selectedSpace = spaces.get(which).getSpaceNo();
                    android.util.Log.d("FindParkingFragment", "选择车位: " + selectedSpace);
                    getDefaultCarPlateAndCreateOrder(parkingLot, selectedSpace);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void getDefaultCarPlateAndCreateOrder(ParkingLot parkingLot, String spaceNo) {
        android.util.Log.d("FindParkingFragment", "开始获取车牌并创建订单");
        UserManager userManager = UserManager.getInstance(requireContext());
        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        android.util.Log.d("FindParkingFragment", "userId: " + userId + ", token: " + (token != null ? "存在" : "null"));

        String endpoint = "/userManagement/" + userId + "/plates";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        String defaultPlate = null;
                        if (data != null) {
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                if (obj.optInt("isDefault", 0) == 1) {
                                    defaultPlate = obj.optString("plateNumber", "");
                                    break;
                                }
                            }
                            if (defaultPlate == null && data.length() > 0) {
                                defaultPlate = data.getJSONObject(0).optString("plateNumber", "");
                            }
                        }
                        final String plateNumber = defaultPlate;
                        requireActivity().runOnUiThread(() -> createOrder(parkingLot, spaceNo, plateNumber));
                    } else {
                        requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "获取车辆信息失败", Toast.LENGTH_LONG).show());
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "获取车辆信息失败", Toast.LENGTH_LONG).show());
                }
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "网络错误：" + error, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void createOrder(ParkingLot parkingLot, String spaceNo, String plateNumber) {
        android.util.Log.d("FindParkingFragment", "创建订单: parkingLotId=" + parkingLot.getId() + ", spaceNo=" + spaceNo + ", plateNumber=" + plateNumber);
        if (plateNumber == null || plateNumber.isEmpty()) {
            Toast.makeText(requireContext(), "请先添加车辆", Toast.LENGTH_LONG).show();
            return;
        }

        UserManager userManager = UserManager.getInstance(requireContext());
        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/parkingOrder/create";
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("userId", userId);
            jsonBody.put("parkingLotId", parkingLot.getId());
            jsonBody.put("spaceNo", spaceNo);
            jsonBody.put("plateNumber", plateNumber);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        ApiUtil.post(endpoint, jsonBody.toString(), token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                android.util.Log.d("FindParkingFragment", "创建订单响应: " + response);
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "");
                    requireActivity().runOnUiThread(() -> {
                        if (code == 20000) {
                            Toast.makeText(requireContext(), "预约成功：" + message, Toast.LENGTH_LONG).show();
                            loadParkingLots();
                        } else {
                            Toast.makeText(requireContext(), "预约失败：" + message, Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                    requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "创建订单失败", Toast.LENGTH_LONG).show());
                }
            }

            @Override
            public void onError(String error) {
                android.util.Log.d("FindParkingFragment", "创建订单错误: " + error);
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "网络错误：" + error, Toast.LENGTH_LONG).show());
            }
        });
    }

    // 停车场适配器
    private class ParkingAdapter extends RecyclerView.Adapter<ParkingAdapter.ParkingViewHolder> {

        private List<ParkingLot> parkingLots;

        public ParkingAdapter(List<ParkingLot> parkingLots) {
            this.parkingLots = parkingLots;
        }

        @NonNull
        @Override
        public ParkingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_parking, parent, false);
            return new ParkingViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ParkingViewHolder holder, int position) {
            ParkingLot parkingLot = parkingLots.get(position);

            holder.tvName.setText(parkingLot.getName());
            holder.tvAddress.setText(parkingLot.getAddress());
            holder.tvDistance.setText(parkingLot.getDistance());
            holder.tvPrice.setText(parkingLot.getPrice());
            holder.tvSpaces.setText(parkingLot.getAvailable() + "/" + parkingLot.getTotal());
            holder.tvRating.setText(String.valueOf(parkingLot.getRating()));

            // 设置剩余车位颜色
            if (parkingLot.getAvailable() > 30) {
                holder.tvSpaces.setTextColor(getResources().getColor(R.color.success));
            } else if (parkingLot.getAvailable() > 10) {
                holder.tvSpaces.setTextColor(getResources().getColor(R.color.warning));
            } else {
                holder.tvSpaces.setTextColor(getResources().getColor(R.color.error));
            }

            // 导航按钮点击事件
            holder.btnNavigate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 跳转到地图页面
                    ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_activity_main, new MapFragment())
                            .commit();
                }
            });

            // 预约按钮点击事件
            holder.btnBook.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bookParking(parkingLot);
                }
            });
        }

        @Override
        public int getItemCount() {
            return parkingLots.size();
        }

        public class ParkingViewHolder extends RecyclerView.ViewHolder {

            private TextView tvName;
            private TextView tvAddress;
            private TextView tvDistance;
            private TextView tvPrice;
            private TextView tvSpaces;
            private TextView tvRating;
            private MaterialButton btnNavigate;
            private MaterialButton btnBook;

            public ParkingViewHolder(@NonNull View itemView) {
                super(itemView);

                tvName = itemView.findViewById(R.id.tv_name);
                tvAddress = itemView.findViewById(R.id.tv_address);
                tvDistance = itemView.findViewById(R.id.tv_distance);
                tvPrice = itemView.findViewById(R.id.tv_price);
                tvSpaces = itemView.findViewById(R.id.tv_spaces);
                tvRating = itemView.findViewById(R.id.tv_rating);
                btnNavigate = itemView.findViewById(R.id.btn_navigate);
                btnBook = itemView.findViewById(R.id.btn_book);
            }
        }
    }
}
