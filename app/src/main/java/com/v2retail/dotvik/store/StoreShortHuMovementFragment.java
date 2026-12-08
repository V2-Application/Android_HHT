package com.v2retail.dotvik.store;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Inbound → Store Access HU GRC.
 * Invoice scan auto-calls ZINV_GET_HU_LIST (IM_USER, IM_PLANT, IM_INVOICE → EX_RETURN, ET_HU.HU)
 * SAVE: ZINV_POST_HU_0003 (IM_USER, IM_HU, IM_STORE, IM_INVOICE → EX_RETURN)
 */
public class StoreShortHuMovementFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = StoreShortHuMovementFragment.class.getName();

    private EditText etStore, etInvoice;
    private Button btnSave, btnClear, btnBack;
    private Spinner spHu;
    private TextView tvSelectHuLabel, tvStatus;
    private View llHuSection;

    private AlertBox box;
    private ProgressDialog dialog;
    private FragmentManager fm;
    private String url = "";
    private String werks = "";
    private String user = "";
    private boolean requestInProgress = false;
    private boolean suppressSpinnerCallback = false;

    private final List<ShortHuItem> huList = new ArrayList<>();
    private ArrayAdapter<String> huAdapter;
    private ShortHuItem selectedHu;

    public StoreShortHuMovementFragment() {
    }

    public static StoreShortHuMovementFragment newInstance() {
        return new StoreShortHuMovementFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_store_short_hu_movement, container, false);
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
            ((Home_Activity) getActivity()).setActionBarTitle("Store Access HU GRC");
        }
        if (etInvoice != null) {
            etInvoice.requestFocus();
        }
    }

    private void init(View view) {
        Context con = getContext();
        box = new AlertBox(con);
        fm = getFragmentManager();

        etStore = view.findViewById(R.id.et_store);
        etInvoice = view.findViewById(R.id.et_invoice);
        btnSave = view.findViewById(R.id.btn_save);
        btnClear = view.findViewById(R.id.btn_clear);
        btnBack = view.findViewById(R.id.btn_back);
        spHu = view.findViewById(R.id.sp_hu);
        tvSelectHuLabel = view.findViewById(R.id.tv_select_hu_label);
        tvStatus = view.findViewById(R.id.tv_status);
        llHuSection = view.findViewById(R.id.ll_hu_section);

        SharedPreferencesData data = new SharedPreferencesData(con);
        url = data.read("URL");
        werks = data.read("WERKS");
        user = data.read("USER");
        etStore.setText(werks == null ? "" : werks);

        huAdapter = new ArrayAdapter<>(con, R.layout.item_get_hu_spinner, new ArrayList<String>());
        huAdapter.setDropDownViewResource(R.layout.item_get_hu_spinner);
        spHu.setAdapter(huAdapter);

        btnSave.setOnClickListener(this);
        btnClear.setOnClickListener(this);
        btnBack.setOnClickListener(this);
        setSaveEnabled(false);

        spHu.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressSpinnerCallback) {
                    return;
                }
                if (position < 0 || position >= huList.size()) {
                    clearHuSelection();
                    return;
                }
                selectedHu = huList.get(position);
                setSaveEnabled(true);
                hideStatus();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                clearHuSelection();
            }
        });

        etInvoice.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    onGetHu();
                    return true;
                }
                return false;
            }
        });
        etInvoice.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN) {
                    return false;
                }
                if (keyCode == KeyEvent.KEYCODE_ENTER) {
                    onGetHu();
                    return true;
                }
                return false;
            }
        });
        // HHT wedge scanners paste the barcode without Enter — detect bulk insert and auto-call RFC
        etInvoice.addTextChangedListener(new TextWatcher() {
            boolean scannerReading = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                scannerReading = before == 0 && start == 0 && count > 2;
                if (!scannerReading) {
                    // Manual edit after a previous fetch — clear stale HU list
                    if (!huList.isEmpty()) {
                        resetHuSelection();
                        hideStatus();
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (scannerReading) {
                    onGetHu();
                }
            }
        });

        etInvoice.requestFocus();
    }

    private void onGetHu() {
        if (requestInProgress) {
            return;
        }

        String invoice = textOf(etInvoice);
        if (invoice.isEmpty()) {
            box.getBox("Alert", "Enter Invoice No.");
            etInvoice.requestFocus();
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

        hideKeyboard();
        callGetHuRfc(invoice);
    }

    private void callGetHuRfc(final String invoice) {
        String rfc = Vars.ZINV_GET_HU_LIST;
        String requestUrl = GatewayUrls.noAclJsonRfcUrl(url, rfc);
        if (requestUrl.isEmpty()) {
            box.getBox("Err", "Server URL missing. Please log in again.");
            return;
        }

        final JSONObject params = new JSONObject();
        try {
            params.put("bapiname", rfc);
            params.put("IM_USER", user);
            params.put("IM_PLANT", werks);
            params.put("IM_INVOICE", invoice);
        } catch (JSONException e) {
            box.getErrBox(e);
            return;
        }

        showProgress("Fetching HUs...");
        requestInProgress = true;
        setInputsEnabled(false);

        RequestQueue queue = ApplicationController.getInstance().getRequestQueue();
        JsonObjectRequest request = new SapJsonObjectRequest(Request.Method.POST, requestUrl, params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        dismissProgress();
                        requestInProgress = false;
                        setInputsEnabled(true);
                        Log.d(TAG, "GET response -> " + response);

                        if (response == null || response.length() == 0) {
                            UIFuncs.errorSound(getContext());
                            box.getBox("Err", "No response from server.");
                            etInvoice.requestFocus();
                            return;
                        }

                        try {
                            if (!isRfcSuccess(response)) {
                                UIFuncs.errorSound(getContext());
                                String message = getRfcMessage(response, "Unable to fetch HUs.");
                                showStatus(message, false);
                                box.getBox("Err", message);
                                resetHuSelection();
                                etInvoice.requestFocus();
                                return;
                            }

                            List<ShortHuItem> items = parseHuList(response);
                            if (items.isEmpty()) {
                                UIFuncs.errorSound(getContext());
                                box.getBox("Alert", "No non-GRC HU found for this invoice.");
                                resetHuSelection();
                                etInvoice.requestFocus();
                                return;
                            }

                            bindHuList(items);
                            hideStatus();
                        } catch (JSONException e) {
                            UIFuncs.errorSound(getContext());
                            box.getErrBox(e);
                            etInvoice.requestFocus();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        dismissProgress();
                        requestInProgress = false;
                        setInputsEnabled(true);
                        UIFuncs.errorSound(getContext());
                        box.getBox("Err", networkMessage(error));
                        etInvoice.requestFocus();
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
        Log.d(TAG, "GET payload -> " + params);
    }

    private void onSave() {
        if (requestInProgress) {
            return;
        }
        if (selectedHu == null) {
            box.getBox("Alert", "Select an HU");
            return;
        }

        String invoice = textOf(etInvoice);
        if (invoice.isEmpty()) {
            box.getBox("Alert", "Enter Invoice No.");
            etInvoice.requestFocus();
            return;
        }
        if (user == null || user.trim().isEmpty()) {
            box.getBox("Alert", "User missing. Please log in again.");
            return;
        }

        hideKeyboard();
        callSaveRfc(invoice, selectedHu);
    }

    private void callSaveRfc(final String invoice, final ShortHuItem hu) {
        String rfc = Vars.ZINV_POST_HU_0003;
        String requestUrl = GatewayUrls.noAclJsonRfcUrl(url, rfc);
        if (requestUrl.isEmpty()) {
            box.getBox("Err", "Server URL missing. Please log in again.");
            return;
        }

        final JSONObject params = new JSONObject();
        try {
            params.put("bapiname", rfc);
            params.put("IM_USER", user);
            params.put("IM_HU", hu.hu);
            params.put("IM_STORE", werks);
            params.put("IM_INVOICE", invoice);
        } catch (JSONException e) {
            box.getErrBox(e);
            return;
        }

        showProgress("Saving...");
        requestInProgress = true;
        setInputsEnabled(false);

        RequestQueue queue = ApplicationController.getInstance().getRequestQueue();
        JsonObjectRequest request = new SapJsonObjectRequest(Request.Method.POST, requestUrl, params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        dismissProgress();
                        requestInProgress = false;
                        setInputsEnabled(true);
                        Log.d(TAG, "SAVE response -> " + response);

                        if (response == null || response.length() == 0) {
                            UIFuncs.errorSound(getContext());
                            box.getBox("Err", "No response from server.");
                            return;
                        }

                        try {
                            if (!isRfcSuccess(response)) {
                                UIFuncs.errorSound(getContext());
                                String message = getRfcMessage(response, "Save failed.");
                                showStatus(message, false);
                                box.getBox("Err", message);
                                return;
                            }

                            String message = getRfcMessage(response, "HU posted to 0003 successfully.");
                            showStatus(message, true);
                            removeSelectedHuFromList();
                        } catch (JSONException e) {
                            UIFuncs.errorSound(getContext());
                            box.getErrBox(e);
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        dismissProgress();
                        requestInProgress = false;
                        setInputsEnabled(true);
                        UIFuncs.errorSound(getContext());
                        box.getBox("Err", networkMessage(error));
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
        Log.d(TAG, "SAVE payload -> " + params);
    }

    private void bindHuList(List<ShortHuItem> items) {
        huList.clear();
        huList.addAll(items);

        List<String> labels = new ArrayList<>();
        for (ShortHuItem item : items) {
            labels.add(item.displayLabel());
        }

        suppressSpinnerCallback = true;
        huAdapter.clear();
        huAdapter.addAll(labels);
        huAdapter.notifyDataSetChanged();
        spHu.setSelection(0);
        suppressSpinnerCallback = false;

        tvSelectHuLabel.setText("GET HU's");
        llHuSection.setVisibility(View.VISIBLE);

        selectedHu = huList.get(0);
        setSaveEnabled(true);
    }

    private void removeSelectedHuFromList() {
        if (selectedHu == null) {
            return;
        }
        int index = huList.indexOf(selectedHu);
        if (index >= 0) {
            huList.remove(index);
        }

        if (huList.isEmpty()) {
            resetHuSelection();
            etInvoice.setText("");
            etInvoice.requestFocus();
            return;
        }

        List<String> labels = new ArrayList<>();
        for (ShortHuItem item : huList) {
            labels.add(item.displayLabel());
        }

        suppressSpinnerCallback = true;
        huAdapter.clear();
        huAdapter.addAll(labels);
        huAdapter.notifyDataSetChanged();
        spHu.setSelection(0);
        suppressSpinnerCallback = false;

        tvSelectHuLabel.setText("GET HU's");
        selectedHu = huList.get(0);
        setSaveEnabled(true);
    }

    private void clearHuSelection() {
        selectedHu = null;
        setSaveEnabled(false);
    }

    private void resetHuSelection() {
        huList.clear();
        suppressSpinnerCallback = true;
        huAdapter.clear();
        huAdapter.notifyDataSetChanged();
        suppressSpinnerCallback = false;
        llHuSection.setVisibility(View.GONE);
        tvSelectHuLabel.setText("GET HU's");
        clearHuSelection();
    }

    private void clearAll() {
        etInvoice.setText("");
        hideStatus();
        resetHuSelection();
        etInvoice.requestFocus();
    }

    private List<ShortHuItem> parseHuList(JSONObject response) throws JSONException {
        List<ShortHuItem> items = new ArrayList<>();
        if (!(response.has("ET_HU") && response.get("ET_HU") instanceof JSONArray)) {
            return items;
        }

        JSONArray arr = response.getJSONArray("ET_HU");
        for (int i = 0; i < arr.length(); i++) {
            JSONObject row = arr.getJSONObject(i);
            ShortHuItem item = ShortHuItem.fromJson(row);
            if (item.hu.isEmpty() || isHeaderRow(item.hu)) {
                continue;
            }
            items.add(item);
        }
        return items;
    }

    private static boolean isHeaderRow(String hu) {
        return "HU".equalsIgnoreCase(hu) || "EXIDV".equalsIgnoreCase(hu);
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

    private void showStatus(String message, boolean ok) {
        if (tvStatus == null) {
            return;
        }
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText(message);
        tvStatus.setBackgroundColor(ok ? 0xFFEEF6EC : 0xFFFEECEC);
        tvStatus.setTextColor(ok ? 0xFF2E7D32 : 0xFFB71C1C);
    }

    private void hideStatus() {
        if (tvStatus != null) {
            tvStatus.setVisibility(View.GONE);
            tvStatus.setText("");
        }
    }

    private void setSaveEnabled(boolean enabled) {
        btnSave.setEnabled(enabled);
        btnSave.setAlpha(enabled ? 1f : 0.45f);
    }

    private void setInputsEnabled(boolean enabled) {
        etInvoice.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        btnBack.setEnabled(enabled);
        spHu.setEnabled(enabled);
        if (!enabled) {
            btnSave.setEnabled(false);
            btnSave.setAlpha(0.45f);
        } else {
            setSaveEnabled(selectedHu != null);
        }
    }

    private void hideKeyboard() {
        if (getActivity() == null || etInvoice == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etInvoice.getWindowToken(), 0);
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

    private void goBack() {
        if (fm != null) {
            fm.popBackStack();
        }
    }

    private static String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }

    private static String networkMessage(VolleyError error) {
        if (error != null && error.getMessage() != null && !error.getMessage().isEmpty()) {
            return error.getMessage();
        }
        return "Network error";
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_save) {
            onSave();
        } else if (id == R.id.btn_clear) {
            clearAll();
        } else if (id == R.id.btn_back) {
            goBack();
        }
    }

    private static class ShortHuItem {
        String hu = "";

        static ShortHuItem fromJson(JSONObject row) {
            ShortHuItem item = new ShortHuItem();
            item.hu = firstNonEmpty(
                    row.optString("HU", ""),
                    row.optString("EXIDV", ""));
            return item;
        }

        String displayLabel() {
            return hu;
        }
    }
}
