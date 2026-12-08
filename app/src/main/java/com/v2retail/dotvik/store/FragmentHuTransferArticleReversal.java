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
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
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
import com.v2retail.commons.SapJsonRows;
import com.v2retail.commons.UIFuncs;
import com.v2retail.commons.Vars;
import com.v2retail.dotvik.R;
import com.v2retail.util.AlertBox;
import com.v2retail.util.SharedPreferencesData;
import com.v2retail.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * Article Reversal (0019 to 0001).
 * Scan HU calls {@link Vars#ZWM_REV_ST_GRT_HU}.
 * SAVE calls {@link Vars#ZWM_REV_ST_GRT_0019_TO_0001}.
 */
public class FragmentHuTransferArticleReversal extends Fragment implements View.OnClickListener {

    private static final String TAG = FragmentHuTransferArticleReversal.class.getName();

    private EditText txtStore;
    private EditText txtScanHu;
    private EditText txtHuTotalQty;
    private EditText txtScanBarcode;
    private EditText txtArticle;
    private EditText txtOpenQty;
    private EditText txtScanQty;
    private EditText txtRevrsdQty;
    private EditText txtShortQty;
    private CheckBox chkCloseHu;

    private AlertBox box;
    private ProgressDialog dialog;
    private FragmentManager fm;
    private Context con;
    private String url = "";
    private String werks = "";
    private String user = "";

    private boolean applyingText;
    private boolean requestInFlight;
    private String validatedHu = "";
    private String currentArticleKey = "";
    private final Map<String, ArticleLine> articlesByKey = new HashMap<>();
    private final Map<String, String> eanToArticleKey = new HashMap<>();
    private final Map<String, Double> scannedQtyByArticle = new HashMap<>();
    private double huTotalQty;
    private double reversedQtyTotal;

    public FragmentHuTransferArticleReversal() {
    }

    public static FragmentHuTransferArticleReversal newInstance() {
        return new FragmentHuTransferArticleReversal();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hu_transfer_article_reversal, container, false);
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

        txtStore = view.findViewById(R.id.txt_hu_reversal_store);
        txtScanHu = view.findViewById(R.id.txt_hu_reversal_scan_hu);
        txtHuTotalQty = view.findViewById(R.id.txt_hu_reversal_hu_total_qty);
        txtScanBarcode = view.findViewById(R.id.txt_hu_reversal_scan_barcode);
        txtArticle = view.findViewById(R.id.txt_hu_reversal_article);
        txtOpenQty = view.findViewById(R.id.txt_hu_reversal_open_qty);
        txtScanQty = view.findViewById(R.id.txt_hu_reversal_scan_qty);
        txtRevrsdQty = view.findViewById(R.id.txt_hu_reversal_revrsd_qty);
        txtShortQty = view.findViewById(R.id.txt_hu_reversal_short_qty);
        chkCloseHu = view.findViewById(R.id.chk_hu_reversal_close_hu);

        Button btnBack = view.findViewById(R.id.btn_hu_reversal_back);
        Button btnSave = view.findViewById(R.id.btn_hu_reversal_save);
        btnBack.setOnClickListener(this);
        btnSave.setOnClickListener(this);

        addInputEvents();
        clearForm();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof Home_Activity) {
            ((Home_Activity) getActivity()).setActionBarTitle("Article Reversal (0019 to 0001)");
        }
        if (txtScanHu != null && validatedHu.isEmpty()) {
            txtScanHu.requestFocus();
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_hu_reversal_back) {
            box.confirmBack(fm, con);
        } else if (id == R.id.btn_hu_reversal_save) {
            save();
        }
    }

    private void addInputEvents() {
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
        txtScanHu.addTextChangedListener(scannerWatcher(new ScanReady() {
            @Override
            public void onScan(String value) {
                acceptHu(value);
            }
        }));

        txtScanBarcode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    UIFuncs.hideKeyboard(getActivity());
                    acceptBarcode(UIFuncs.toUpperTrim(txtScanBarcode));
                    return true;
                }
                return false;
            }
        });
        txtScanBarcode.addTextChangedListener(scannerWatcher(new ScanReady() {
            @Override
            public void onScan(String value) {
                acceptBarcode(value);
            }
        }));
    }

    private TextWatcher scannerWatcher(final ScanReady ready) {
        return new TextWatcher() {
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
                    ready.onScan(value);
                }
            }
        };
    }

    private void acceptHu(String hu) {
        if (requestInFlight) {
            return;
        }
        if (hu == null || hu.isEmpty() || hu.equals(validatedHu)) {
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
        fetchHuArticles(hu);
    }

    private void fetchHuArticles(final String hu) {
        String rfc = Vars.ZWM_REV_ST_GRT_HU;
        String requestUrl = GatewayUrls.noAclJsonRfcUrl(url, rfc);
        if (requestUrl.isEmpty()) {
            dismissProgress();
            requestInFlight = false;
            box.getBox("Err", "Server URL missing. Please log in again.");
            clearHuInput();
            return;
        }

        final JSONObject params = new JSONObject();
        try {
            params.put("bapiname", rfc);
            params.put("IM_USER", user);
            params.put("IM_HU", hu);
            params.put("IM_STORE", werks);
        } catch (JSONException e) {
            dismissProgress();
            requestInFlight = false;
            box.getErrBox(e);
            clearHuInput();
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
                        Log.d(TAG, "article response -> " + response);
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
                                box.getBox("Err", getRfcMessage(response, "HU article fetch failed."));
                                clearHuInput();
                                return;
                            }
                            if (!storeArticleLines(response)) {
                                UIFuncs.errorSound(getContext());
                                box.getBox("No Data", "No article data returned for this HU");
                                clearHuInput();
                                return;
                            }
                            validatedHu = hu;
                            showReversedTotal();
                            disableUnderline(txtScanHu);
                            enableUnderline(txtScanBarcode);
                            applyingText = true;
                            txtScanBarcode.setText("");
                            applyingText = false;
                            txtScanBarcode.requestFocus();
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
        Log.d(TAG, "article payload -> " + params);
    }

    private boolean storeArticleLines(JSONObject response) throws JSONException {
        articlesByKey.clear();
        eanToArticleKey.clear();
        scannedQtyByArticle.clear();
        huTotalQty = 0;
        reversedQtyTotal = 0;
        currentArticleKey = "";

        JSONArray rows = tableArray(response, "ET_DATA");
        if (rows == null) {
            return false;
        }
        int start = SapJsonRows.startIndex(rows, "ARTICLE", "QUNANTITY", "EAN", "PENDING_HU_QTY");
        for (int i = start; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null || SapJsonRows.isMetadataRow(row, "ARTICLE", "QUNANTITY", "QUANTITY", "EAN", "PENDING_HU_QTY")) {
                continue;
            }
            String article = firstValue(row, "ARTICLE");
            String articleKey = normalizeKey(article);
            if (articleKey.isEmpty()) {
                continue;
            }
            double qty = Util.convertStringToDouble(firstValue(row, "QUNANTITY", "QUANTITY"));
            double pendingQty = Util.convertStringToDouble(firstValue(row, "PENDING_HU_QTY"));
            ArticleLine line = articlesByKey.get(articleKey);
            if (line == null) {
                line = new ArticleLine();
                line.article = article.trim();
                line.quantity = qty;
                line.pendingQty = pendingQty;
                articlesByKey.put(articleKey, line);
            } else {
                line.quantity += qty;
                line.pendingQty += pendingQty;
            }
            huTotalQty += qty;
            reversedQtyTotal += pendingQty;

            String ean = firstValue(row, "EAN");
            if ((line.ean == null || line.ean.isEmpty()) && !ean.isEmpty()) {
                line.ean = ean;
            }
            rememberEan(ean, articleKey);
            rememberEan(article, articleKey);
        }
        return !articlesByKey.isEmpty();
    }

    private void rememberEan(String value, String articleKey) {
        String raw = normalize(value);
        String key = normalizeKey(value);
        if (!raw.isEmpty()) {
            eanToArticleKey.put(raw, articleKey);
        }
        if (!key.isEmpty()) {
            eanToArticleKey.put(key, articleKey);
        }
    }

    private void showReversedTotal() {
        txtHuTotalQty.setText(Util.formatDouble(huTotalQty));
        txtRevrsdQty.setText(Util.formatDouble(reversedQtyTotal));
    }

    private static JSONArray tableArray(JSONObject response, String name) {
        if (response == null || name == null) {
            return null;
        }
        if (response.opt(name) instanceof JSONArray) {
            return response.optJSONArray(name);
        }
        Iterator<String> keys = response.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (key != null && key.equalsIgnoreCase(name) && response.opt(key) instanceof JSONArray) {
                return response.optJSONArray(key);
            }
        }
        return null;
    }

    private static String firstValue(JSONObject row, String... names) {
        if (row == null || names == null) {
            return "";
        }
        for (String name : names) {
            if (name == null) {
                continue;
            }
            if (row.has(name)) {
                return row.optString(name, "").trim();
            }
            Iterator<String> keys = row.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (key != null && key.equalsIgnoreCase(name)) {
                    return row.optString(key, "").trim();
                }
            }
        }
        return "";
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeKey(String value) {
        return UIFuncs.removeLeadingZeros(normalize(value));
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
        enableUnderline(txtScanHu);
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

    private void acceptBarcode(String barcode) {
        if (barcode == null || barcode.isEmpty()) {
            return;
        }
        if (validatedHu.isEmpty()) {
            box.getBox("Alert", "Scan HU");
            applyingText = true;
            txtScanBarcode.setText("");
            applyingText = false;
            txtScanHu.requestFocus();
            return;
        }
        String articleKey = findArticleKey(barcode);
        if (articleKey.isEmpty()) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Barcode not found in this HU");
            applyingText = true;
            txtScanBarcode.setText("");
            applyingText = false;
            txtScanBarcode.requestFocus();
            return;
        }
        ArticleLine line = articlesByKey.get(articleKey);
        if (line == null) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Barcode not found in this HU");
            applyingText = true;
            txtScanBarcode.setText("");
            applyingText = false;
            txtScanBarcode.requestFocus();
            return;
        }
        double alreadyScanned = scannedQtyOf(articleKey);
        double nextScanQty = alreadyScanned + 1d;
        if (nextScanQty - line.pendingQty > 0.0001d) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Scanned Qty can't be greater than Art Open Qty");
            applyingText = true;
            txtScanBarcode.setText("");
            applyingText = false;
            showArticleQuantities(line, alreadyScanned);
            txtScanBarcode.requestFocus();
            return;
        }
        scannedQtyByArticle.put(articleKey, nextScanQty);
        currentArticleKey = articleKey;
        if (!normalizeKey(barcode).equals(articleKey)) {
            line.scannedEan = barcode.trim();
        }
        applyingText = true;
        txtScanBarcode.setText("");
        applyingText = false;
        showArticleQuantities(line, nextScanQty);
        txtScanBarcode.requestFocus();
    }

    private String findArticleKey(String barcode) {
        String raw = normalize(barcode);
        String key = normalizeKey(barcode);
        if (eanToArticleKey.containsKey(raw)) {
            return eanToArticleKey.get(raw);
        }
        if (eanToArticleKey.containsKey(key)) {
            return eanToArticleKey.get(key);
        }
        if (articlesByKey.containsKey(key)) {
            return key;
        }
        return "";
    }

    private double scannedQtyOf(String articleKey) {
        Double qty = scannedQtyByArticle.get(articleKey);
        return qty == null ? 0d : qty;
    }

    private void showArticleQuantities(ArticleLine line, double scanQty) {
        double openQty = line.pendingQty;
        double shortQty = openQty - scanQty;
        txtArticle.setText(normalizeKey(line.article));
        txtOpenQty.setText(Util.formatDouble(openQty));
        txtScanQty.setText(Util.formatDouble(scanQty));
        txtShortQty.setText(Util.formatDouble(shortQty));
        showReversedTotal();
    }

    private void save() {
        if (requestInFlight) {
            return;
        }
        if (validatedHu.isEmpty()) {
            box.getBox("Alert", "Scan HU");
            txtScanHu.requestFocus();
            return;
        }
        JSONArray etData = buildSaveData();
        boolean closeHu = chkCloseHu != null && chkCloseHu.isChecked();
        if (!closeHu && (etData == null || etData.length() == 0)) {
            box.getBox("Alert", "Scan barcode or close HU");
            txtScanBarcode.requestFocus();
            return;
        }

        String rfc = Vars.ZWM_REV_ST_GRT_0019_TO_0001;
        String requestUrl = GatewayUrls.noAclJsonRfcUrl(url, rfc);
        if (requestUrl.isEmpty()) {
            box.getBox("Err", "Server URL missing. Please log in again.");
            return;
        }

        final JSONObject params = new JSONObject();
        try {
            params.put("bapiname", rfc);
            params.put("IM_USER", user);
            params.put("IM_HU", validatedHu);
            params.put("IM_STORE", werks);
            params.put("IM_HU_CLOSE", closeHu ? "X" : "");
            params.put("ET_DATA", etData == null ? new JSONArray() : etData);
        } catch (JSONException e) {
            box.getErrBox(e);
            return;
        }

        showProgress("Please wait...");
        requestInFlight = true;

        RequestQueue queue = ApplicationController.getInstance().getRequestQueue();
        JsonObjectRequest request = new SapJsonObjectRequest(Request.Method.POST, requestUrl, params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        dismissProgress();
                        requestInFlight = false;
                        Log.d(TAG, "save response -> " + response);
                        if (!isAdded()) {
                            return;
                        }
                        if (response == null || response.length() == 0) {
                            UIFuncs.errorSound(getContext());
                            box.getBox("Err", "No response from server.");
                            return;
                        }
                        try {
                            if (!isRfcSuccess(response)) {
                                UIFuncs.errorSound(getContext());
                                box.getBox("Err", getRfcMessage(response, "Save failed."));
                                return;
                            }
                            box.getBox("Success", getRfcMessage(response, "Saved"), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    clearForm();
                                }
                            });
                        } catch (JSONException e) {
                            UIFuncs.errorSound(getContext());
                            box.getErrBox(e);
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
        Log.d(TAG, "save payload -> " + params);
    }

    private JSONArray buildSaveData() {
        JSONArray rows = new JSONArray();
        try {
            for (Map.Entry<String, ArticleLine> entry : articlesByKey.entrySet()) {
                ArticleLine line = entry.getValue();
                double scanQty = scannedQtyOf(entry.getKey());
                if (line == null || scanQty <= 0) {
                    continue;
                }
                String ean = line.scannedEan;
                if (ean == null || ean.trim().isEmpty()) {
                    ean = line.ean == null ? "" : line.ean;
                }
                JSONObject row = new JSONObject();
                row.put("ARTICLE", line.article == null ? "" : line.article);
                row.put("QUNANTITY", Util.formatDouble(scanQty));
                row.put("EAN", ean);
                rows.put(row);
            }
        } catch (JSONException e) {
            box.getErrBox(e);
        }
        return rows;
    }

    private void clearForm() {
        validatedHu = "";
        currentArticleKey = "";
        articlesByKey.clear();
        eanToArticleKey.clear();
        scannedQtyByArticle.clear();
        huTotalQty = 0;
        reversedQtyTotal = 0;
        applyingText = true;
        txtStore.setText(werks);
        txtScanHu.setText("");
        txtHuTotalQty.setText("");
        txtScanBarcode.setText("");
        txtArticle.setText("");
        txtOpenQty.setText("");
        txtScanQty.setText("");
        txtRevrsdQty.setText("");
        txtShortQty.setText("");
        chkCloseHu.setChecked(false);
        applyingText = false;
        disableUnderline(txtScanBarcode);
        enableUnderline(txtScanHu);
        txtScanHu.requestFocus();
    }

    private void enableUnderline(EditText view) {
        view.setBackground(ContextCompat.getDrawable(con, R.drawable.input_underline));
        view.setEnabled(true);
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);
    }

    private void disableUnderline(EditText view) {
        view.setBackground(ContextCompat.getDrawable(con, R.drawable.input_underline_disabled));
        view.setEnabled(false);
    }

    private interface ScanReady {
        void onScan(String value);
    }

    private static final class ArticleLine {
        String article;
        String ean;
        String scannedEan;
        double quantity;
        double pendingQty;
    }
}
