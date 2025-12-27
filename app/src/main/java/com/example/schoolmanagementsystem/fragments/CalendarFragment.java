package com.example.schoolmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.adapters.EventAdapter;
import com.example.schoolmanagementsystem.models.Event;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Calendar Fragment
 * Displays school events and calendar
 */
public class CalendarFragment extends Fragment {

    private RecyclerView rvEvents;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;

    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews(view);
        loadEvents();

        return view;
    }

    private void initViews(View view) {
        rvEvents = view.findViewById(R.id.rv_events);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        fabAdd = view.findViewById(R.id.fab_add);

        rvEvents.setLayoutManager(new LinearLayoutManager(getContext()));

        // Hide add button for now (only admins should add events)
        fabAdd.setVisibility(View.GONE);
    }

    private void loadEvents() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getEvents(new FirebaseHelper.OnCompleteListener<List<Event>>() {
            @Override
            public void onSuccess(List<Event> events) {
                progressBar.setVisibility(View.GONE);
                if (events != null && !events.isEmpty()) {
                    showEmpty(false);
                    EventAdapter adapter = new EventAdapter(getContext(), events);
                    rvEvents.setAdapter(adapter);
                } else {
                    showEmpty(true);
                }
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                showEmpty(true);
            }
        });
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvEvents.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}

