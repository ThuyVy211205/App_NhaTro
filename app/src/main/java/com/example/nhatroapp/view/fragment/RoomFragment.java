package com.example.nhatroapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.view.RoomAdapter;
import com.example.nhatroapp.view.RoomDetailActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomFragment extends Fragment implements RoomAdapter.OnRoomClickListener {

    private EditText etSearchRoom;
    private RecyclerView rvRoomsList;
    private RoomAdapter adapter;
    private final List<Room> fullList = new ArrayList<>();
    private final List<Room> displayList = new ArrayList<>();
    private int initialFilterStatus = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_room, container, false);

        if (getArguments() != null) {
            initialFilterStatus = getArguments().getInt("EXTRA_FILTER_STATUS", 0);
        }

        etSearchRoom = view.findViewById(R.id.etSearchRoom);
        rvRoomsList  = view.findViewById(R.id.rvRoomsList);

        adapter = new RoomAdapter(displayList, this);
        rvRoomsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRoomsList.setAdapter(adapter);

        setupSearch();
        loadDataFromSqlServer();

        return view;
    }

    private void loadDataFromSqlServer() {
        ApiClient.getApiService().getAllRooms().enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RoomController.getInstance().setRoomList(response.body());
                    fullList.clear();
                    fullList.addAll(response.body());
                    filter(etSearchRoom.getText().toString());
                } else {
                    useCachedRooms();
                }
            }

            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                useCachedRooms();
            }
        });
    }

    private void useCachedRooms() {
        fullList.clear();
        fullList.addAll(RoomController.getInstance().getRoomList());
        filter(etSearchRoom.getText().toString());
    }

    private void setupSearch() {
        etSearchRoom.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String kw) {
        String query = kw.toLowerCase().trim();
        displayList.clear();

        for (Room r : fullList) {
            boolean matchQuery = query.isEmpty()
                    || (r.getRoomCode() != null && r.getRoomCode().toLowerCase().contains(query))
                    || (r.getRoomName() != null && r.getRoomName().toLowerCase().contains(query));

            boolean matchFilter = (initialFilterStatus == 0)
                    || (initialFilterStatus == 1 && r.isAvailable())
                    || (initialFilterStatus == 2 && r.isBooked())
                    || (initialFilterStatus == 3 && r.isOccupied());

            if (matchQuery && matchFilter) {
                displayList.add(r);
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(int position) {
        if (position >= 0 && position < displayList.size()) {
            Room room = displayList.get(position);
            Intent intent = new Intent(requireContext(), RoomDetailActivity.class);
            intent.putExtra("EXTRA_ROOM", room);
            intent.putExtra(RoomDetailActivity.EXTRA_ROOM_ID, room.getId());
            startActivity(intent);
        }
    }
}
