package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.util.Log;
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

import cn.gp.smart_parking_cloud.model.ParkingLot;
import cn.gp.smart_parking_cloud.model.ParkingSpace;
import cn.gp.smart_parking_cloud.model.DataProvider;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class FindParkingFragment extends Fragment {
    private static final String TAG = "FindParkingFragment";

    private EditText etSearch;
    private Spinner spinnerSort;
    private ImageView ivFilter;
    private TextView tvResultCount;
    private RecyclerView rvParkingList;
    private LinearLayout llEmpty;
    private MaterialButton btnLocation;

    private List<ParkingLot> parkingLots;
    private List<ParkingLot> filteredParkingLots;
    private ParkingAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: FindParkingFragment created");
        View view = inflater.inflate(R.layout.fragment_find_parking, container, false);

        // 初始化控件
        etSearch = view.findViewById(R.id.et_search);
        spinnerSort = view.findViewById(R.id.spinner_sort);
        ivFilter = view.findViewById(R.id.iv_filter);
        tvResultCount = view.findViewById(R.id.tv_result_count);
        rvParkingList = view.findViewById(R.id.rv_parking_list);
        llEmpty = view.findViewById(R.id.ll_empty);

        // 直接加载数据（使用MainActivity的定位信息）
        loadParkingLots();

        return view;
    }

    private void loadParkingLots() {
        Log.d(TAG, "loadParkingLots: Loading parking lots");
        UserManager userManager = UserManager.getInstance(requireContext());
        String token = userManager.getAuthorizationHeader();
        int userId = userManager.getUserId();

        // 调用智能推荐接口，传递定位信息（从MainActivity获取）
        String endpoint = "/algorithm/recommend?userId=" + userId + "&count=10";
        MainActivity mainActivity = (MainActivity) getActivity();
        if (mainActivity != null && mainActivity.hasLocation()) {
            endpoint += "&latitude=" + mainActivity.getCurrentLatitude() + "&longitude=" + mainActivity.getCurrentLongitude();
            Log.d(TAG, "Using location: " + mainActivity.getCurrentLatitude() + ", " + mainActivity.getCurrentLongitude());
        } else {
            Log.d(TAG, "No location available from MainActivity");
        }

        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getContext() == null) return;
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null) {
                            parkingLots = parseRecommendResults(data);
                            filteredParkingLots = new ArrayList<>(parkingLots);

                            requireActivity().runOnUiThread(() -> {
                                if (adapter != null) {
                                    adapter.notifyDataSetChanged();
                                } else {
                                    rvParkingList.setLayoutManager(new LinearLayoutManager(getContext()));
                                    adapter = new ParkingAdapter(filteredParkingLots);
                                    rvParkingList.setAdapter(adapter);
                                }
                                updateResultCount();
                            });
                        }
                    } else {
                        // 推荐接口失败，使用本地数据
                        loadLocalParkingLots();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    // 解析失败，使用本地数据
                    loadLocalParkingLots();
                }
            }

            @Override
            public void onError(String error) {
                if (getContext() == null) return;
                // 网络错误，使用本地数据
                loadLocalParkingLots();
            }
        });

        // 搜索框文本变化监听
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() >= 2) {
                    // 输入超过2个字符时调用后端搜索
                    searchParkingLots(query);
                } else if (query.isEmpty()) {
                    // 清空时重新加载推荐列表
                    loadParkingLots();
                }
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

    private void loadLocalParkingLots() {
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
    }

    private List<ParkingLot> parseRecommendResults(JSONArray data) throws JSONException {
        List<ParkingLot> lots = new ArrayList<>();
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.getJSONObject(i);
            ParkingLot lot = new ParkingLot();
            lot.setId((int) item.optLong("parkingLotId"));
            lot.setName(item.optString("parkingLotName"));
            lot.setAddress(item.optString("address"));

            // 解析距离（单位：米）
            double distance = item.optDouble("distance", 0);
            lot.setDistanceValue(distance); // 保存原始距离值用于排序
            if (distance > 1000) {
                lot.setDistance(String.format("%.1f公里", distance / 1000));
            } else {
                lot.setDistance(String.format("%.0f米", distance));
            }

            // 解析费率（元/小时）
            double rate = item.optDouble("rate", 0);
            lot.setRate(rate);
            lot.setPrice(String.format("%.2f元/小时", rate));

            // 解析空闲车位
            int freeSpace = item.optInt("freeSpace", 0);
            int totalSpace = item.optInt("totalSpace", 0);
            lot.setFreeSpace(freeSpace);
            lot.setTotalSpace(totalSpace);
            lot.setAvailable(freeSpace);
            lot.setTotal(totalSpace);

            lot.setScore(item.optDouble("score"));
            lot.setRating(item.optDouble("score") * 100); // 设置rating用于显示
            lot.setTip(item.optString("tip"));
            lots.add(lot);
        }

        // 按距离升序排序
        java.util.Collections.sort(lots, (a, b) -> Double.compare(a.getDistanceValue(), b.getDistanceValue()));

        return lots;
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

        String endpoint = "/parkingLot/" + parkingLot.getId() + "/freeSpaces";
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
        android.util.Log.d("FindParkingFragment", "开始获取可用车辆并创建订单");
        UserManager userManager = UserManager.getInstance(requireContext());
        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        android.util.Log.d("FindParkingFragment", "userId: " + userId + ", token: " + (token != null ? "存在" : "null"));

        // 获取可用车辆列表（排除已预约的车辆）
        String endpoint = "/user/" + userId + "/plates/available";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null && data.length() > 0) {
                            // 解析可用车辆列表
                            List<String> availablePlates = new ArrayList<>();
                            List<String> plateNumbers = new ArrayList<>();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                String plateNumber = obj.optString("plateNumber", "");
                                int isDefault = obj.optInt("isDefault", 0);
                                String displayText = plateNumber + (isDefault == 1 ? " (默认)" : "");
                                availablePlates.add(displayText);
                                plateNumbers.add(plateNumber);
                            }
                            
                            // 弹框选择车辆
                            requireActivity().runOnUiThread(() -> showCarSelectionDialog(parkingLot, spaceNo, availablePlates, plateNumbers));
                        } else {
                            requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "暂无可用车辆，请先添加车辆", Toast.LENGTH_LONG).show());
                        }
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

    private void showCarSelectionDialog(ParkingLot parkingLot, String spaceNo, List<String> availablePlates, List<String> plateNumbers) {
        String[] plateArray = availablePlates.toArray(new String[0]);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择车辆")
                .setItems(plateArray, (dialog, which) -> {
                    String selectedPlate = plateNumbers.get(which);
                    android.util.Log.d("FindParkingFragment", "选择车辆: " + selectedPlate);
                    createOrder(parkingLot, spaceNo, selectedPlate);
                })
                .setNegativeButton("取消", null)
                .show();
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
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "网络错误", Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    private void searchParkingLots(String query) {
        UserManager userManager = UserManager.getInstance(requireContext());
        String token = userManager.getAuthorizationHeader();

        // 调用后端搜索接口（从MainActivity获取定位信息）
        String endpoint = "/parkingLot/search?name=" + query;
        MainActivity mainActivity = (MainActivity) getActivity();
        if (mainActivity != null && mainActivity.hasLocation()) {
            endpoint += "&latitude=" + mainActivity.getCurrentLatitude() + "&longitude=" + mainActivity.getCurrentLongitude();
        }

        android.util.Log.d("FindParkingFragment", "搜索接口: " + endpoint);

        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getContext() == null) return;
                android.util.Log.d("FindParkingFragment", "搜索响应: " + response);
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null) {
                            android.util.Log.d("FindParkingFragment", "搜索结果数量: " + data.length());
                            parkingLots = parseSearchResults(data);
                            filteredParkingLots = new ArrayList<>(parkingLots);
                            android.util.Log.d("FindParkingFragment", "解析后停车场数量: " + parkingLots.size());

                            requireActivity().runOnUiThread(() -> {
                                if (adapter != null) {
                                    adapter = new ParkingAdapter(filteredParkingLots);
                                    rvParkingList.setAdapter(adapter);
                                } else {
                                    rvParkingList.setLayoutManager(new LinearLayoutManager(getContext()));
                                    adapter = new ParkingAdapter(filteredParkingLots);
                                    rvParkingList.setAdapter(adapter);
                                }
                                updateResultCount();
                            });
                        } else {
                            android.util.Log.d("FindParkingFragment", "搜索结果为空");
                            requireActivity().runOnUiThread(() -> {
                                parkingLots = new ArrayList<>();
                                filteredParkingLots = new ArrayList<>();
                                if (adapter != null) {
                                    adapter = new ParkingAdapter(filteredParkingLots);
                                    rvParkingList.setAdapter(adapter);
                                }
                                updateResultCount();
                            });
                        }
                    } else {
                        android.util.Log.d("FindParkingFragment", "搜索失败，code: " + code);
                        // 搜索失败，显示空列表
                        requireActivity().runOnUiThread(() -> {
                            parkingLots = new ArrayList<>();
                            filteredParkingLots = new ArrayList<>();
                            if (adapter != null) {
                                adapter = new ParkingAdapter(filteredParkingLots);
                                rvParkingList.setAdapter(adapter);
                            }
                            updateResultCount();
                        });
                    }
                } catch (JSONException e) {
                    android.util.Log.e("FindParkingFragment", "解析JSON失败", e);
                }
            }

            @Override
            public void onError(String error) {
                if (getContext() == null) return;
                android.util.Log.e("FindParkingFragment", "搜索请求失败: " + error);
                // 网络错误，显示空列表
                requireActivity().runOnUiThread(() -> {
                    parkingLots = new ArrayList<>();
                    filteredParkingLots = new ArrayList<>();
                    if (adapter != null) {
                        adapter = new ParkingAdapter(filteredParkingLots);
                        rvParkingList.setAdapter(adapter);
                    }
                    updateResultCount();
                });
            }
        });
    }

    private List<ParkingLot> parseSearchResults(JSONArray data) throws JSONException {
        List<ParkingLot> lots = new ArrayList<>();
        MainActivity mainActivity = (MainActivity) getActivity();
        double currentLat = mainActivity != null ? mainActivity.getCurrentLatitude() : 0;
        double currentLng = mainActivity != null ? mainActivity.getCurrentLongitude() : 0;

        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.getJSONObject(i);
            ParkingLot lot = new ParkingLot();
            lot.setId((int) item.optLong("id"));
            lot.setName(item.optString("name"));
            lot.setAddress(item.optString("address"));

            // 计算距离（如果有定位信息）
            if (currentLat != 0 && currentLng != 0 &&
                item.optDouble("latitude") != 0 && item.optDouble("longitude") != 0) {
                double distance = calculateDistance(
                    currentLat, currentLng,
                    item.optDouble("latitude"), item.optDouble("longitude")
                );
                lot.setDistanceValue(distance);
                if (distance > 1000) {
                    lot.setDistance(String.format("%.1f公里", distance / 1000));
                } else {
                    lot.setDistance(String.format("%.0f米", distance));
                }
            } else {
                lot.setDistance("未知");
                lot.setDistanceValue(Double.MAX_VALUE);
            }

            // 解析费率
            double rate = item.optDouble("rate", 0);
            lot.setRate(rate);
            lot.setPrice(String.format("%.2f元/小时", rate));

            // 解析空闲车位
            int freeSpace = item.optInt("freeSpace", 0);
            int totalSpace = item.optInt("totalSpace", 0);
            lot.setFreeSpace(freeSpace);
            lot.setTotalSpace(totalSpace);
            lot.setAvailable(freeSpace);
            lot.setTotal(totalSpace);

            lots.add(lot);
        }

        // 按距离升序排序
        java.util.Collections.sort(lots, (a, b) -> Double.compare(a.getDistanceValue(), b.getDistanceValue()));

        return lots;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dlat = Math.toRadians(lat2 - lat1);
        double dlon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dlat / 2) * Math.sin(dlat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dlon / 2) * Math.sin(dlon / 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        return 6371 * c * 1000; // 返回米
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
