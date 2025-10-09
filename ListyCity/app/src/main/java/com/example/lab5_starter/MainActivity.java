package com.example.lab5_starter;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.util.Log;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements CityDialogFragment.CityDialogListener {

    private Button addCityButton;
    private ListView cityListView;

    private ArrayList<City> cityArrayList;
    private ArrayAdapter<City> cityArrayAdapter;

    private FirebaseFirestore db;
    private CollectionReference citiesRef;

    private Button updateButton;
    private Button deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");

        citiesRef.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e("Firestore", error.toString());
            }
            if (value != null && !value.isEmpty()) {
                cityArrayList.clear();
                for (QueryDocumentSnapshot snapshot : value) {
                    String name = snapshot.getString("name");
                    String province = snapshot.getString("province");
                    cityArrayList.add(new City(name, province));
                }
                cityArrayAdapter.notifyDataSetChanged();
            }
        });

        // Set views
        addCityButton = findViewById(R.id.buttonAddCity);
        updateButton = findViewById(R.id.buttonUpdateCity);
        deleteButton = findViewById(R.id.buttonDeleteCity);
        cityListView = findViewById(R.id.listviewCities);

        // create city array
        cityArrayList = new ArrayList<>();
        cityArrayAdapter = new CityArrayAdapter(this, cityArrayList);
        cityListView.setAdapter(cityArrayAdapter);

        // set listeners
        addCityButton.setOnClickListener(view -> {
            CityDialogFragment cityDialogFragment = new CityDialogFragment();
            cityDialogFragment.show(getSupportFragmentManager(),"Add City");
        });

        cityListView.setOnItemClickListener((adapterView, view, i, l) -> {
            updateButton.setVisibility(VISIBLE);
            deleteButton.setVisibility(VISIBLE);
        });

        updateButton.setOnClickListener(v -> {
            int pos = cityListView.getCheckedItemPosition();
            if (pos != AdapterView.INVALID_POSITION) {
                City city = cityArrayAdapter.getItem(pos);
                CityDialogFragment cityDialogFragment = CityDialogFragment.newInstance(city);
                cityDialogFragment.show(getSupportFragmentManager(),"City Details");
            }
        });

        deleteButton.setOnClickListener(v -> {
            int pos = cityListView.getCheckedItemPosition();
            if (pos != AdapterView.INVALID_POSITION) {
                City city = cityArrayAdapter.getItem(pos);
                CityDialogFragment cityDialogFragment = CityDialogFragment.newInstance(city);
                cityDialogFragment.show(getSupportFragmentManager(),"Confirm Delete");
            }
        });
    }

    @Override
    public void updateCity(City city, String title, String year) {
        DocumentReference docRef = citiesRef.document(city.getName());
        city.setName(title);
        city.setProvince(year);

        docRef
            .delete()
            .addOnSuccessListener(v -> {
                DocumentReference updatedDocRef = citiesRef.document(city.getName());
                updatedDocRef.set(city);
                cityArrayAdapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> {
                Log.e("updateCity", "Could not update document: ", e);
            });

        updateButton.setVisibility(INVISIBLE);
        deleteButton.setVisibility(INVISIBLE);
    }

    @Override
    public void addCity(City city){
        cityArrayList.add(city);
        cityArrayAdapter.notifyDataSetChanged();

        DocumentReference docRef = citiesRef.document(city.getName());
        docRef.set(city);
    }

    @Override
    public void deleteCity(City city) {
        DocumentReference docRef = citiesRef.document(city.getName());
        docRef
            .delete()
            .addOnSuccessListener(v -> {
                cityArrayList.remove(city);
                cityArrayAdapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> {
                Log.e("updateCity", "Could not update document: ", e);
            });

        updateButton.setVisibility(INVISIBLE);
        deleteButton.setVisibility(INVISIBLE);
    }
}