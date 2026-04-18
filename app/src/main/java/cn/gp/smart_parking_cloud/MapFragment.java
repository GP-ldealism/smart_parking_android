package cn.gp.smart_parking_cloud;

import android.Manifest;
import android.content.pm.PackageManager;
import android.view.MotionEvent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.LatLngBounds;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.MyLocationStyle;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import cn.gp.smart_parking_cloud.model.ParkingLot;
import cn.gp.smart_parking_cloud.model.DataProvider;
import cn.gp.smart_parking_cloud.util.LocationHelper;

public class MapFragment extends Fragment {

    private MapView mapView;
    private AMap aMap;
    private EditText etSearch;
    private RelativeLayout rlLocation;
    private RelativeLayout rlParkingInfo;
    private RelativeLayout rlTip;
    private TextView tvParkingName;
    private TextView tvParkingDistance;
    private TextView tvParkingPrice;
    private TextView tvParkingSpaces;
    private ImageView ivClose;
    private MaterialButton btnNavigate;
    private MaterialButton btnBook;

    private LocationHelper locationHelper;
    private List<ParkingLot> parkingLots;
    private ParkingLot selectedParkingLot;

    private double currentLatitude = 0;
    private double currentLongitude = 0;
    private boolean isLocating = false;
    private boolean isFollowingLocation = true;
    private long lastLocationTime = 0;
    private static final long LOCATION_THROTTLE_MS = 3000;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineLocation = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarseLocation = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);

                if (fineLocation != null && fineLocation) {
                    startLocation();
                } else if (coarseLocation != null && coarseLocation) {
                    startLocation();
                } else {
                    Toast.makeText(getContext(), "定位权限被拒绝，请在设置中开启", Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        locationHelper = new LocationHelper(getContext());

        mapView = view.findViewById(R.id.map);
        mapView.onCreate(savedInstanceState);

        initMap();
        initViews(view);
        loadData();
        addParkingMarkers();

        if (getArguments() != null) {
            handleParkingNavigation(getArguments());
        }

        return view;
    }

    private void handleParkingNavigation(Bundle args) {
        String parkingName = args.getString("parkingName");
        double parkingLat = args.getDouble("parkingLat");
        double parkingLng = args.getDouble("parkingLng");
        String parkingAddress = args.getString("parkingAddress");
        String parkingPrice = args.getString("parkingPrice");
        int parkingAvailable = args.getInt("parkingAvailable");
        int parkingTotal = args.getInt("parkingTotal");

        if (parkingName != null && parkingLat != 0 && parkingLng != 0) {
            ParkingLot parkingLot = new ParkingLot(
                    args.getInt("parkingId"),
                    parkingName,
                    "",
                    parkingAvailable,
                    parkingTotal,
                    parkingPrice,
                    0,
                    parkingAddress,
                    null,
                    parkingLat,
                    parkingLng
            );
            selectedParkingLot = parkingLot;
            showParkingInfo(parkingLot);

            if (aMap != null) {
                aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                        new LatLng(parkingLat, parkingLng), 17));
            }
        }
    }

    private void initMap() {
        if (aMap == null) {
            aMap = mapView.getMap();
        }

        MyLocationStyle myLocationStyle = new MyLocationStyle();
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_MAP_ROTATE);
        myLocationStyle.interval(2000);
        myLocationStyle.showMyLocation(true);
        aMap.setMyLocationStyle(myLocationStyle);
        aMap.setMyLocationEnabled(true);

        aMap.getUiSettings().setZoomControlsEnabled(false);
        aMap.getUiSettings().setMyLocationButtonEnabled(false);
        aMap.getUiSettings().setRotateGesturesEnabled(true);
        aMap.getUiSettings().setCompassEnabled(true);

        aMap.setOnMapTouchListener(new AMap.OnMapTouchListener() {
            @Override
            public void onTouch(MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    disableLocationFollowing();
                }
            }
        });

        aMap.setOnMarkerClickListener(new AMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                Object tag = marker.getObject();
                if (tag instanceof ParkingLot) {
                    selectedParkingLot = (ParkingLot) tag;
                    showParkingInfo(selectedParkingLot);
                }
                return true;
            }
        });
    }

    private void initViews(View view) {
        etSearch = view.findViewById(R.id.et_search);
        rlLocation = view.findViewById(R.id.rl_location);
        rlParkingInfo = view.findViewById(R.id.rl_parking_info);
        rlTip = view.findViewById(R.id.rl_tip);
        tvParkingName = view.findViewById(R.id.tv_parking_name);
        tvParkingDistance = view.findViewById(R.id.tv_parking_distance);
        tvParkingPrice = view.findViewById(R.id.tv_parking_price);
        tvParkingSpaces = view.findViewById(R.id.tv_parking_spaces);
        ivClose = view.findViewById(R.id.iv_close);
        btnNavigate = view.findViewById(R.id.btn_navigate);
        btnBook = view.findViewById(R.id.btn_book);

        rlLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAndRequestLocationPermission();
            }
        });

        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rlParkingInfo.setVisibility(View.GONE);
                rlTip.setVisibility(View.VISIBLE);
            }
        });

        btnNavigate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToParking();
            }
        });

        btnBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) getActivity()).getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_activity_main, new FindParkingFragment())
                        .commit();
            }
        });
    }

    private void loadData() {
        parkingLots = DataProvider.getParkingLotsForMap();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void checkAndRequestLocationPermission() {
        if (isLocating) {
            Toast.makeText(getContext(), "正在定位中，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastLocationTime < LOCATION_THROTTLE_MS) {
            Toast.makeText(getContext(), "操作太频繁，请" + (LOCATION_THROTTLE_MS / 1000) + "秒后再试", Toast.LENGTH_SHORT).show();
            return;
        }

        if (hasLocationPermission()) {
            lastLocationTime = currentTime;
            startLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void startLocation() {
        if (!hasLocationPermission()) {
            Toast.makeText(getContext(), "缺少定位权限", Toast.LENGTH_SHORT).show();
            return;
        }

        isLocating = true;

        locationHelper.startLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationSuccess(double latitude, double longitude) {
                isLocating = false;
                currentLatitude = latitude;
                currentLongitude = longitude;

                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(),
                                    "定位成功: " + latitude + ", " + longitude,
                                    Toast.LENGTH_SHORT).show();
                            moveToCurrentLocation(latitude, longitude);
                            moveCameraToShowAllParkings(latitude, longitude);
                        }
                    });
                }
            }

            @Override
            public void onLocationFail(final String error) {
                isLocating = false;
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "定位失败: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });
    }

    private void disableLocationFollowing() {
        isFollowingLocation = false;
    }

    private void moveToCurrentLocation(double latitude, double longitude) {
        if (aMap != null) {
            isFollowingLocation = true;
            LatLng latLng = new LatLng(latitude, longitude);
            aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));
        }
    }

    private void moveCameraToShowAllParkings(double currentLat, double currentLng) {
        if (aMap == null || parkingLots == null || parkingLots.isEmpty()) return;

        LatLngBounds.Builder builder = LatLngBounds.builder();
        builder.include(new LatLng(currentLat, currentLng));

        for (ParkingLot parkingLot : parkingLots) {
            builder.include(new LatLng(parkingLot.getLat(), parkingLot.getLng()));
        }

        try {
            LatLngBounds bounds = builder.build();
            aMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
        } catch (Exception e) {
            aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(currentLat, currentLng), 14));
        }
    }

    private void navigateToParking() {
        if (currentLatitude == 0 && currentLongitude == 0) {
            Toast.makeText(getContext(), "请先获取定位", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedParkingLot != null) {
            Toast.makeText(getContext(),
                    "导航至: " + selectedParkingLot.getName(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void addParkingMarkers() {
        if (parkingLots == null || aMap == null) return;

        for (ParkingLot parkingLot : parkingLots) {
            LatLng position = new LatLng(parkingLot.getLat(), parkingLot.getLng());

            MarkerOptions markerOptions = new MarkerOptions()
                    .position(position)
                    .title(parkingLot.getName())
                    .snippet(parkingLot.getDistance())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE))
                    .draggable(false);

            Marker marker = aMap.addMarker(markerOptions);
            marker.setObject(parkingLot);
        }
    }

    private void showParkingInfo(ParkingLot parkingLot) {
        tvParkingName.setText(parkingLot.getName());
        tvParkingDistance.setText(parkingLot.getDistance());
        tvParkingPrice.setText(parkingLot.getPrice());
        tvParkingSpaces.setText(parkingLot.getAvailable() + "/" + parkingLot.getTotal());

        rlParkingInfo.setVisibility(View.VISIBLE);
        rlTip.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mapView != null) {
            mapView.onDestroy();
        }
        if (locationHelper != null) {
            locationHelper.stopLocation();
        }
    }
}