package com.v2retail.dotvik.store;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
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

/**
 * HU Transfer (0005 to 0019).
 * Scan HU auto-calls {@link Vars#ZWM_REV_ST_GRT_0005_TO_0019}
 * (IM_USER, IM_WERKS, IM_HU → EX_RETURN).
 */
public class FragmentHuTransfer0005To0019 extends Fragment implements View.OnClickListener {

    private static final String TAG = FragmentHuTransfer0005To0019.class.getName();

    private EditText txtStore;
    private EditText txtScanHu;
    private AlertBox box;
    private ProgressDialog dialog;
    private FragmentManager fm;
    private Context con;
    private String url = "";
    private String werks = "";
    private String user = "";
    private boolean applyingText;
    private boolean requestInFlight;

    public FragmentHuTransfer0005To0019() {
    }

    public static FragmentHuTransfer0005To0019 newInstance() {
        return new FragmentHuTransfer0005To0019();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hu_transfer_0005_to_0019, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        con = getContext();
        box = new AlertBox(con);
        fm = getFragmentManager();

        SharedPreferencesData data = new SharedPreferencesData(con);
        url = data.read("URL");
        werks = data.read("WERKS");
        user = data.read("USER");

        txtStore = view.findViewById(R.id.txt_hu_transfer_store);
        txtScanHu = view.findViewById(R.id.txt_hu_transfer_scan_hu);
        Button btnBack = view.findViewById(R.id.btn_hu_transfer_back);
        btnBack.setOnClickListener(this);

        txtStore.setText(werks);
        addHuScanEvents();
        txtScanHu.requestFocus();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof Home_Activity) {
            ((Home_Activity) getActivity()).setActionBarTitle("HU Transfer (0005 to 0019)");
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btn_hu_transfer_back) {
            box.confirmBack(fm, con);
        }
    }

    private void addHuScanEvents() {
        txtScanHu.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    UIFuncs.hideKeyboard(getActivity());
                    acceptHu(UIFuncs.toUpperTrim(txtScanHu));
                    return true;
                }
                return false;
            }
        });
        txtScanHu.addTextChangedListener(new TextWatcher() {
            boolean scannerReading;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                scannerReading = (before == 0 && start == 0) && count > 3;
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (applyingText || !scannerReading) {
                    return;
                }
                String value = s.toString().toUpperCase().trim();
                if (!value.isEmpty()) {
                    acceptHu(value);
                }
            }
        });
    }

    private void acceptHu(String hu) {
        if (requestInFlight || hu == null || hu.isEmpty()) {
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
        applyingText = true;
        txtScanHu.setText(hu);
        applyingText = false;
        callTransferRfc(hu);
    }

    private void callTransferRfc(final String hu) {
        String rfc = Vars.ZWM_REV_ST_GRT_0005_TO_0019;
        String requestUrl = GatewayUrls.noAclJsonRfcUrl(url, rfc);
        if (requestUrl.isEmpty()) {
            box.getBox("Err", "Server URL missing. Please log in again.");
            clearHuInput();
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
        requestInFlight = true;
        txtScanHu.setEnabled(false);

        RequestQueue queue = ApplicationController.getInstance().getRequestQueue();
        JsonObjectRequest request = new SapJsonObjectRequest(Request.Method.POST, requestUrl, params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        dismissProgress();
                        requestInFlight = false;
                        Log.d(TAG, "response -> " + response);
                        if (!isAdded()) {
                            return;
                        }
                        if (response == null || response.length() == 0) {
                            UIFuncs.errorSound(getContext());
                            box.getBox("Err", "No response from server.");
                            clearHuInput();
                            return;
                        }
                        try {
                            if (!isRfcSuccess(response)) {
                                UIFuncs.errorSound(getContext());
                                box.getBox("Err", getRfcMessage(response, "HU transfer failed."));
                                clearHuInput();
                                return;
                            }
                            box.getBox("Success", getRfcMessage(response, "HU transferred"),
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            clearHuInput();
                                        }
                                    });
                        } catch (JSONException e) {
                            UIFuncs.errorSound(getContext());
                            box.getErrBox(e);
                            clearHuInput();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        dismissProgress();
                        requestInFlight = false;
                        if (!isAdded()) {
                            return;
                        }
                        UIFuncs.errorSound(getContext());
                        String message = "Network error";
                        if (error != null && error.getMessage() != null && !error.getMessage().isEmpty()) {
                            message = error.getMessage();
                        }
                        box.getBox("Err", message);
                        clearHuInput();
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
            String type = response.getJSONObject("EX_RETURN").optString("TYPE", "");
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

    private void clearHuInput() {
        applyingText = true;
        txtScanHu.setText("");
        applyingText = false;
        txtScanHu.setEnabled(true);
        txtScanHu.requestFocus();
    }

    private void showProgress(String message) {
        if (!isAdded()) {
            return;
        }
        if (dialog == null) {
            dialog = new ProgressDialog(con);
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
}
