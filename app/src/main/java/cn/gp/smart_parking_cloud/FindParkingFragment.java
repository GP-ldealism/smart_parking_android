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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import cn.gp.smart_parking_cloud.model.ParkingLot;
import cn.gp.smart_parking_cloud.model.DataProvider;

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
        parkingLots = DataProvider.getParkingLotsForFind();
        filteredParkingLots = new ArrayList<>(parkingLots);

        // 设置RecyclerView
        rvParkingList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ParkingAdapter(filteredParkingLots);
        rvParkingList.setAdapter(adapter);

        // 更新结果计数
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

        return view;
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
                    // 模拟预约功能
                    // 这里可以添加实际的预约逻辑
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
