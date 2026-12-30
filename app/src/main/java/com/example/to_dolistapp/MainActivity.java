package com.example.to_dolistapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etTaskInput;
    private TextView tvRemainingCount;
    private List<Task> taskList;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTaskInput = findViewById(R.id.etTaskInput);
        Button btnAddTask = findViewById(R.id.btnAddTask);
        tvRemainingCount = findViewById(R.id.tvRemainingCount);
        RecyclerView rvTasks = findViewById(R.id.rvTasks);

        taskList = new ArrayList<>();
        adapter = new TaskAdapter(taskList, this::updateRemainingCount);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);

        // Add task button
        btnAddTask.setOnClickListener(v -> addTask());

        // Swipe left or right to delete
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                taskList.remove(position);
                adapter.notifyItemRemoved(position);
                updateRemainingCount();
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(rvTasks);

        updateRemainingCount();
    }

    private void addTask() {
        String title = etTaskInput.getText().toString().trim();
        if (title.isEmpty()) {
            etTaskInput.setError("Enter a task");
            return;
        }
        taskList.add(0, new Task(title));
        adapter.notifyItemInserted(0);
        etTaskInput.setText("");
        updateRemainingCount();
    }

    private void updateRemainingCount() {
        int remaining = 0;
        for (Task task : taskList) {
            if (!task.isCompleted()) {
                remaining++;
            }
        }
        String label = (remaining == 1) ? "1 task remaining" : remaining + " tasks remaining";
        tvRemainingCount.setText(label);
    }
}