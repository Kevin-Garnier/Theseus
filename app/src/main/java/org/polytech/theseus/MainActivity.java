package org.polytech.theseus;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import org.polytech.theseus.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    Model model;
    private ActivityMainBinding binding;
    private BluetoothAdapter adapter;
    private final ActivityResultLauncher<Intent> enable_bt = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            Log.d(TAG, "Bluetooth change detected");
            if (result.getResultCode() == Activity.RESULT_OK) {
                adapter.enable();
            } else {
                Log.d(TAG, "onActivityResult() : Bluetooth Not Enabled");
                Toast.makeText(getApplicationContext(), R.string.bluetooth_not_enabled, Toast.LENGTH_LONG).show();
                finish();
            }
        }
    });
    private ActivityResultLauncher<IntentSenderRequest> activityResultLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BluetoothManager manager = getSystemService(BluetoothManager.class);
        adapter = manager.getAdapter();
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        model = new ViewModelProvider(this).get(Model.class);
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home)
                .build();
        ActionBar actionBar = getSupportActionBar();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);
        actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM
                | ActionBar.DISPLAY_SHOW_TITLE);
        actionBar.setCustomView(R.layout.custom_action_bar);

        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                Intent data = result.getData();
                if (result.getResultCode() == Activity.RESULT_OK && data != null) {
                    BluetoothDevice device = data.getParcelableExtra(CompanionDeviceManager.EXTRA_DEVICE);

                    if (device != null) {
                        model.getBluetoothService().getValue().connect(device);
                    }
                }
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (adapter != null) adapter.cancelDiscovery();
    }

    public void discover() {
        Log.d(TAG, "Discovery begin");
        CompanionDeviceManager manager = (CompanionDeviceManager) getSystemService(COMPANION_DEVICE_SERVICE);
        BluetoothDeviceFilter filter = new BluetoothDeviceFilter.Builder().build();
        AssociationRequest request = new AssociationRequest.Builder().addDeviceFilter(filter).build();
        Toast.makeText(getApplicationContext(), "Discovery begin", Toast.LENGTH_LONG).show();
        manager.associate(request, new CompanionDeviceManager.Callback() {
            @Override
            public void onDeviceFound(IntentSender chooserLauncher) {
                Log.i(TAG, "Device found");
                Toast.makeText(getApplicationContext(), "Device found", Toast.LENGTH_LONG).show();
                try {
                    IntentSenderRequest request = new IntentSenderRequest.Builder(chooserLauncher).build();
                    activityResultLauncher.launch(request);
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Intent wasn't send", Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Intent wasn't send", e);
                }
            }

            @Override
            public void onFailure(CharSequence error) {
                Log.e(TAG, "onFailure () :" + error);
            }
        }, null);

    }

}