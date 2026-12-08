package com.v2retail.dotvik.store;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.v2retail.ApplicationController;
import com.v2retail.commons.GatewayUrls;
import com.v2retail.commons.SapJsonObjectRequest;
import com.v2retail.commons.UIFuncs;
import com.v2retail.commons.Vars;
import com.v2retail.dotvik.R;
import com.v2retail.util.AlertBox;
import com.v2retail.util.SharedPreferencesData;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Inbound → Excess HU Save.
 * Scan HU auto-calls ZINV_STORE_ACCESS (IM_USER, IM_WERKS, IM_HU → EX_RETURN).
 */
public class StoreAccessHuFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = StoreAccessHuFragment.class.getName();

    private TextView tvSaved, tvSessionCount;
    private EditText etStore, etScanHu;
    private ListView lvScannedHu;
    private Button btnClear, btnBack;

    private AlertBox box;
    private ProgressDialog dialog;
    private FragmentManager fm;
    private String url = "";
    private String werks = "";
    private String user = "";
    private boolean scanInProgress = false;

    private final List<ScannedHu> scannedList = new ArrayList<>();
    private ScannedHuAdapter adapter;

    public StoreAccessHuFragment() {
    }

    public static StoreAccessHuFragment newInstance() {
        return new StoreAccessHuFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_store_access_hu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof Home_Activity) {
            ((Home_Activity) getActivity()).setActionBarTitle("Excess HU Save");
        }
        if (etScanHu != null) {
            etScanHu.requestFocus();
        }
    }

    private void init(View view) {
        Context con = getContext();
        box = new AlertBox(con);
        fm = getFragmentManager();

        tvSaved = view.findViewById(R.id.tv_saved);
        tvSessionCount = view.findViewById(R.id.tv_session_count);
        etStore = view.findViewById(R.id.et_store);
        etScanHu = view.findViewById(R.id.et_scan_hu);
        lvScannedHu = view.findViewById(R.id.lv_scanned_hu);
        btnClear = view.findViewById(R.id.btn_clear);
        btnBack = view.findViewById(R.id.btn_back);

        SharedPreferencesData data = new SharedPreferencesData(con);
        url = data.read("URL");
        werks = data.read("WERKS");
        user = data.read("USER");
        etStore.setText(werks == null ? "" : werks);

        adapter = new ScannedHuAdapter();
        lvScannedHu.setAdapter(adapter);

        btnClear.setOnClickListener(this);
        btnBack.setOnClickListener(this);

        etScanHu.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    onHuScanned();
                    return true;
                }
                return false;
            }
        });
        etScanHu.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN) {
                    return false;
                }
                if (keyCode == KeyEvent.KEYCODE_ENTER) {
                    onHuScanned();
                    return true;
                }
                return false;
            }
        });

        refreshSession();
        etScanHu.requestFocus();
    }

    private void onHuScanned() {
        if (scanInProgress) {
            return;
        }

        String hu = etScanHu.getText() == null ? "" : etScanHu.getText().toString().trim();
        if (hu.isEmpty()) {
            box.getBox("Alert", "Scan HU");
            etScanHu.requestFocus();
            return;
        }
        if (werks == null || werks.trim().isEmpty()) {
            box.getBox("Alert", "Store / Plant missing. Please log in again.");
            return;
        }
        if (user == null || user.trim().isEmpty()) {
            box.getBox("Alert", "User missing. Please log in again.");
            return;
        }

        for (ScannedHu row : scannedList) {
            if (hu.equalsIgnoreCase(row.saveHu)) {
                box.getBox("Alert", "HU already scanned");
                clearHuInput();
                return;
            }
        }

        hideKeyboard();
        callStoreAccessRfc(hu);
    }

    private void callStoreAccessRfc(final String hu) {
        String rfc = Vars.ZINV_STORE_ACCESS;
        String requestUrl = GatewayUrls.noAclJsonRfcUrl(url, rfc);
        if (requestUrl.isEmpty()) {
            box.getBox("Err", "Server URL missing. Please log in again.");
            return;
        }

        final JSONObject params = new JSONObject();
        try {
            params.put("bapiname", rfc);
            params.put("IM_USER", user);
            params.put("IM_WERKS", werks);
            params.put("IM_HU", hu);
        } catch (JSONException e) {
            box.getErrBox(e);
            return;
        }

        showProgress("Please wait...");
        scanInProgress = true;
        etScanHu.setEnabled(false);

        RequestQueue queue = ApplicationController.getInstance().getRequestQueue();
        JsonObjectRequest request = new SapJsonObjectRequest(Request.Method.POST, requestUrl, params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        dismissProgress();
                        scanInProgress = false;
                        etScanHu.setEnabled(true);
                        Log.d(TAG, "response -> " + response);

                        if (response == null || response.length() == 0) {
                            UIFuncs.errorSound(getContext());
                            box.getBox("Err", "No response from server.");
                            etScanHu.requestFocus();
                            return;
                        }

                        try {
                            if (!isRfcSuccess(response)) {
                                UIFuncs.errorSound(getContext());
                                String message = getRfcMessage(response, "HU access failed.");
                                showSaved(message, false);
                                box.getBox("Err", message);
                                clearHuInput();
                                return;
                            }

                            ScannedHu row = new ScannedHu();
                            row.saveHu = hu;
                            scannedList.add(0, row);

                            String msg = getRfcMessage(response, "Saved: " + hu);
                            showSaved(msg, true);
                            refreshSession();
                            clearHuInput();
                        } catch (JSONException e) {
                            UIFuncs.errorSound(getContext());
                            box.getErrBox(e);
                            etScanHu.requestFocus();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        dismissProgress();
                        scanInProgress = false;
                        etScanHu.setEnabled(true);
                        UIFuncs.errorSound(getContext());
                        String message = "Network error";
                        if (error != null && error.getMessage() != null && !error.getMessage().isEmpty()) {
                            message = error.getMessage();
                        }
                        box.getBox("Err", message);
                        etScanHu.requestFocus();
                    }
                }) {
            @Override
            public String getBodyContentType() {
                return "application/json";
            }

            @Override
            public byte[] getBody() {
                return params.toString().getBytes();
            }

            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                return super.parseNetworkResponse(response);
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
        Log.d(TAG, "payload -> " + params);
    }

    private static boolean isRfcSuccess(JSONObject response) throws JSONException {
        if (response.has("EX_RETURN") && response.get("EX_RETURN") instanceof JSONObject) {
            JSONObject exReturn = response.getJSONObject("EX_RETURN");
            String type = exReturn.optString("TYPE", "");
            return !"E".equalsIgnoreCase(type) && !"A".equalsIgnoreCase(type);
        }
        return true;
    }

    private static String getRfcMessage(JSONObject response, String fallback) throws JSONException {
        if (response.has("EX_RETURN") && response.get("EX_RETURN") instanceof JSONObject) {
            String message = response.getJSONObject("EX_RETURN").optString("MESSAGE", "").trim();
            if (!message.isEmpty()) {
                return message;
            }
        }
        return fallback;
    }

    private void showSaved(String message, boolean ok) {
        if (tvSaved == null) {
            return;
        }
        tvSaved.setVisibility(View.VISIBLE);
        tvSaved.setText(message);
        tvSaved.setBackgroundColor(ok ? 0xFFEEF6EC : 0xFFFEECEC);
        tvSaved.setTextColor(ok ? 0xFF2E7D32 : 0xFFB71C1C);
    }

    private void clearHuInput() {
        etScanHu.setText("");
        etScanHu.requestFocus();
    }

    private void hideKeyboard() {
        if (getActivity() == null || etScanHu == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etScanHu.getWindowToken(), 0);
        }
    }

    private void showProgress(String message) {
        if (dialog == null) {
            dialog = new ProgressDialog(getContext());
            dialog.setCancelable(false);
        }
        dialog.setMessage(message);
        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    private void dismissProgress() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    private void clearSession() {
        scannedList.clear();
        etScanHu.setText("");
        tvSaved.setVisibility(View.GONE);
        tvSaved.setText("");
        refreshSession();
        etScanHu.requestFocus();
    }

    private void refreshSession() {
        tvSessionCount.setText("Scanned HUs (this session): " + scannedList.size());
        adapter.notifyDataSetChanged();
    }

    private void goBack() {
        if (fm != null) {
            fm.popBackStack();
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_clear) {
            clearSession();
        } else if (id == R.id.btn_back) {
            goBack();
        }
    }

    private static class ScannedHu {
        String saveHu;
    }

    private class ScannedHuAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return scannedList.size();
        }

        @Override
        public Object getItem(int position) {
            return scannedList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_store_access_hu, parent, false);
            }
            ScannedHu row = scannedList.get(position);
            TextView tvSr = convertView.findViewById(R.id.tv_sr);
            TextView tvSaveHu = convertView.findViewById(R.id.tv_save_hu);
            tvSr.setText(String.valueOf(scannedList.size() - position));
            tvSaveHu.setText(row.saveHu);
            return convertView;
        }
    }
}
