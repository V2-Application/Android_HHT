package com.v2retail.dotvik.dc;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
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
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.v2retail.ApplicationController;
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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Next screen for Crate Wise Putway. Same UI and RFC flow as MSA Crate Putway
 * ({@link Vars#ZWM_CRATE_MSA_BIN_VAL_RFC}, {@link Vars#ZWM_CRATE_PICKING_SAVE_RFC}),
 * with title "Crate Wise Putway". Does not alter {@link FragmentMsaCratePutway}.
 */
public class FragmentCrateWisePutwayNext extends Fragment implements View.OnClickListener {

    private static final String TAG = "FragmentCrateWisePutwayNext";
    private static final String TITLE = "Crate Wise Putway";
    private static final String ARG_EBELN = "EBELN";
    private static final String ARG_MBLNR = "MBLNR";
    private static final String ARG_ET_DATA = "ET_DATA";
    private static final String PREF_LAST_CRATE = "CRATE_WISE_LAST_CRATE";
    private static final String PREF_LAST_BIN = "CRATE_WISE_LAST_BIN";
    private static final String PREF_ASSIGNMENTS = "CRATE_WISE_ASSIGNMENTS";

    private EditText txtMsaBin;
    private EditText txtCrate;
    private EditText txtQty;
    private EditText txtBin;
    private RecyclerView crateList;
    private final List<ScannedRow> rows = new ArrayList<>();
    /** Crates from the quantity RFC, keyed by crate id. */
    private final Map<String, CrateQty> crateCatalog = new LinkedHashMap<>();
    /** Valid bins from MSA bin validation, keyed by bin id so lookup ignores response order. */
    private final Map<String, String> validBins = new LinkedHashMap<>();
    private ScannedAdapter adapter;
    private AlertBox box;
    private SharedPreferencesData prefs;
    private ProgressDialog dialog;
    private String url = "";
    private String werks = "";
    private String user = "";
    private String ebeln = "";
    private String mblnr = "";
    private String etDataJson = "";
    private boolean loadInProgress;
    private boolean saveRequest;
    private boolean msaBinRequest;

    public FragmentCrateWisePutwayNext() {
    }

    public static FragmentCrateWisePutwayNext newInstance(String ebeln, String mblnr, String etData) {
        FragmentCrateWisePutwayNext fragment = new FragmentCrateWisePutwayNext();
        Bundle args = new Bundle();
        args.putString(ARG_EBELN, ebeln);
        args.putString(ARG_MBLNR, mblnr);
        args.putString(ARG_ET_DATA, etData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_crate_wise_putway_next, container, false);
        box = new AlertBox(getContext());
        prefs = new SharedPreferencesData(getContext());
        url = prefs.read("URL");
        werks = prefs.read("WERKS");
        user = prefs.read("USER");
        Bundle args = getArguments();
        if (args != null) {
            ebeln = args.getString(ARG_EBELN, "");
            mblnr = args.getString(ARG_MBLNR, "");
            etDataJson = args.getString(ARG_ET_DATA, "");
        }

        txtMsaBin = view.findViewById(R.id.txt_crate_wise_msa_scan_bin);
        txtCrate = view.findViewById(R.id.txt_crate_wise_crate_scan);
        txtQty = view.findViewById(R.id.txt_crate_wise_crate_qty);
        txtBin = view.findViewById(R.id.txt_crate_wise_bin_scan);
        Button btnBack = view.findViewById(R.id.btn_crate_wise_next_back);
        Button btnSave = view.findViewById(R.id.btn_crate_wise_next_save);
        btnBack.setOnClickListener(this);
        btnSave.setOnClickListener(this);

        txtMsaBin.setOnEditorActionListener(this::onMsaBinDone);
        txtCrate.setOnEditorActionListener(this::onCrateScanDone);
        txtBin.setOnEditorActionListener(this::onBinScanDone);
        UIFuncs.disableKeyInput(txtCrate, txtCrate, getContext());
        UIFuncs.disableKeyInput(txtBin, txtBin, getContext());
        watchScanner(txtMsaBin, () -> validateMsaBin(text(txtMsaBin)));
        watchScanner(txtCrate, () -> applyCrateFromTable(text(txtCrate)));
        watchScanner(txtBin, () -> mapBinToCrate(text(txtBin)));

        crateList = view.findViewById(R.id.rv_crate_wise_scanned_crates);
        crateList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ScannedAdapter(rows);
        crateList.setAdapter(adapter);
        bindPassedQtyRows(view);
        return view;
    }

    @Override
    public void onDestroyView() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
        super.onDestroyView();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof Process_Selection_Activity) {
            ((Process_Selection_Activity) getActivity()).setActionBarTitle(TITLE);
        }
        if (txtMsaBin != null) {
            txtMsaBin.post(() -> txtMsaBin.requestFocus());
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_crate_wise_next_back) {
            openPutawayOperations();
        } else if (id == R.id.btn_crate_wise_next_save) {
            save();
        }
    }

    /** Skip Crate Wise Putway scan screen and return to Putaway Operations. */
    private void openPutawayOperations() {
        FragmentManager fm = getParentFragmentManager();
        int count = fm.getBackStackEntryCount();
        if (count >= 2) {
            fm.popBackStack(fm.getBackStackEntryAt(count - 2).getId(),
                    FragmentManager.POP_BACK_STACK_INCLUSIVE);
            return;
        }
        if (count > 0) {
            fm.popBackStack();
        }
    }

    private boolean onMsaBinDone(TextView textView, int actionId, KeyEvent event) {
        if (!isScanCommit(actionId, event)) {
            return false;
        }
        UIFuncs.hideKeyboard(getActivity());
        validateMsaBin(text(txtMsaBin));
        return true;
    }

    private boolean onCrateScanDone(TextView textView, int actionId, KeyEvent event) {
        if (!isScanCommit(actionId, event)) {
            return false;
        }
        applyCrateFromTable(text(txtCrate));
        return true;
    }

    private boolean onBinScanDone(TextView textView, int actionId, KeyEvent event) {
        if (!isScanCommit(actionId, event)) {
            return false;
        }
        UIFuncs.hideKeyboard(getActivity());
        mapBinToCrate(text(txtBin));
        return true;
    }

    private static boolean isScanCommit(int actionId, KeyEvent event) {
        if (actionId == EditorInfo.IME_ACTION_NEXT || actionId == EditorInfo.IME_ACTION_DONE) {
            return true;
        }
        return event != null
                && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                && event.getAction() == KeyEvent.ACTION_DOWN;
    }

    private void watchScanner(EditText field, Runnable onScan) {
        field.addTextChangedListener(new TextWatcher() {
            private boolean scannerReading;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                scannerReading = before == 0 && start == 0 && count > 3;
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!scannerReading || loadInProgress) {
                    return;
                }
                if (!s.toString().trim().isEmpty()) {
                    onScan.run();
                }
            }
        });
    }

    private void validateMsaBin(String bin) {
        if (loadInProgress) {
            return;
        }
        if (TextUtils.isEmpty(bin)) {
            box.getBox("Alert", "Please scan MSA Bin.");
            txtMsaBin.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(werks)) {
            box.getBox("Alert", "Plant is not configured.");
            return;
        }
        JSONObject args = new JSONObject();
        try {
            loadInProgress = true;
            saveRequest = false;
            msaBinRequest = true;
            args.put("bapiname", Vars.ZWM_CRATE_MSA_BIN_VAL_RFC);
            args.put("IM_USER", user);
            args.put("IM_PLANT", werks);
            args.put("IM_MSA_BIN", bin);
            submitRequest(args);
        } catch (JSONException e) {
            loadInProgress = false;
            msaBinRequest = false;
            UIFuncs.errorSound(getContext());
            box.getErrBox(e);
        }
    }

    private void handleMsaBinResponse(JSONObject responsebody) {
        msaBinRequest = false;
        JSONObject returnobj = responsebody.optJSONObject("EX_RETURN");
        if (returnobj != null) {
            String type = returnobj.optString("TYPE", "");
            if ("E".equalsIgnoreCase(type) || "A".equalsIgnoreCase(type)) {
                UIFuncs.errorSound(getContext());
                box.getBox("Err", returnobj.optString("MESSAGE", "MSA bin validation failed."));
                txtMsaBin.setText("");
                txtMsaBin.requestFocus();
                return;
            }
        }
        validBins.clear();
        JSONArray etData = responsebody.optJSONArray("ET_DATA");
        if (etData != null) {
            for (int i = 0; i < etData.length(); i++) {
                JSONObject item = etData.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String bin = item.optString("LGPLA", "").trim();
                if (!bin.isEmpty()) {
                    validBins.put(binKey(bin), bin);
                }
            }
        }
        Log.d(TAG, "ZWM_CRATE_MSA_BIN_VAL_RFC EX_RETURN -> "
                + (returnobj == null ? "null" : returnobj.toString()));
        Log.d(TAG, "ZWM_CRATE_MSA_BIN_VAL_RFC bin count -> " + validBins.size());
        for (String bin : validBins.values()) {
            Log.d(TAG, "ZWM_CRATE_MSA_BIN_VAL_RFC LGPLA -> " + bin);
        }
        if (validBins.isEmpty()) {
            box.getBox("Alert", "No bin found for the scanned MSA bin.");
            txtMsaBin.requestFocus();
            return;
        }
        placeBinsInSequence();
        txtCrate.requestFocus();
    }

    /**
     * Keeps every crate and quantity in place, and fills the bin column in RFC order
     * so the Bin column is not blank. A bin already assigned via Bin Scan stays on that
     * crate's row and remains at the top.
     */
    private void placeBinsInSequence() {
        Map<String, String> assignedBinByRow = new LinkedHashMap<>();
        for (ScannedRow row : rows) {
            if (row.assigned && !TextUtils.isEmpty(row.crate) && !TextUtils.isEmpty(row.bin)) {
                assignedBinByRow.put(rowKey(row.ebeln, row.mblnr, row.crate), row.bin);
            }
        }
        Set<String> takenBins = new HashSet<>();
        for (String bin : assignedBinByRow.values()) {
            takenBins.add(binKey(bin));
        }
        List<String> openBins = new ArrayList<>();
        for (String bin : validBins.values()) {
            if (!takenBins.contains(binKey(bin))) {
                openBins.add(bin);
            }
        }

        rows.clear();
        // Assigned (Bin Scan) rows stay on top.
        for (Map.Entry<String, String> entry : assignedBinByRow.entrySet()) {
            CrateQty crate = crateCatalog.get(entry.getKey());
            if (crate == null) {
                continue;
            }
            rows.add(new ScannedRow("", entry.getValue(), crate.crate, crate.qty, true,
                    crate.ebeln, crate.mblnr));
        }
        // Fill remaining crates with suggested MSA bins so Bin is not blank.
        int openBinCursor = 0;
        for (CrateQty crate : crateCatalog.values()) {
            if (assignedBinByRow.containsKey(rowKey(crate.ebeln, crate.mblnr, crate.crate))) {
                continue;
            }
            String bin = openBinCursor < openBins.size() ? openBins.get(openBinCursor++) : "";
            rows.add(new ScannedRow("", bin, crate.crate, crate.qty, false,
                    crate.ebeln, crate.mblnr));
        }
        while (openBinCursor < openBins.size()) {
            rows.add(new ScannedRow("", openBins.get(openBinCursor++), "", "", false, "", ""));
        }
        renumberRows();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void logLong(String message) {
        if (message == null) {
            return;
        }
        final int size = 3000;
        for (int start = 0; start < message.length(); start += size) {
            int end = Math.min(message.length(), start + size);
            Log.d(TAG, message.substring(start, end));
        }
    }

    private void bindPassedQtyRows(View view) {
        if (TextUtils.isEmpty(etDataJson)) {
            return;
        }
        try {
            bindQtyRows(new JSONArray(etDataJson), view);
        } catch (JSONException e) {
            UIFuncs.errorSound(getContext());
            box.getErrBox(e);
        }
    }

    private void bindQtyRows(JSONArray etData, View view) {
        rows.clear();
        crateCatalog.clear();
        int alreadyAssigned = 0;
        if (etData != null) {
            for (int i = 0; i < etData.length(); i++) {
                JSONObject item = etData.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String crate = item.optString("CRATE", "").trim();
                String bin = item.optString("LGPLA", "").trim();
                String qty = displayCount(item.opt("SCAN_QTY"));
                String rowEbeln = item.optString("EBELN", ebeln).trim();
                String rowMblnr = item.optString("MBLNR", mblnr).trim();
                if (crate.isEmpty() && bin.isEmpty() && qty.isEmpty()) {
                    continue;
                }
                if (!bin.isEmpty()) {
                    alreadyAssigned++;
                    continue;
                }
                // Keep every scanned crate in catalog and show it in the table (Bin empty until Bin Scan).
                String catalogKey = rowKey(rowEbeln, rowMblnr, crate);
                crateCatalog.put(catalogKey, new CrateQty(crate, qty, rowEbeln, rowMblnr));
                rows.add(new ScannedRow(String.valueOf(rows.size() + 1), "", crate, qty,
                        false, rowEbeln, rowMblnr));
            }
        }
        adapter.notifyDataSetChanged();
        if (crateCatalog.isEmpty()) {
            String message = alreadyAssigned > 0
                    ? "All crates already have a bin assigned."
                    : "No crate quantity found.";
            view.post(() -> {
                if (isAdded()) {
                    box.getBox("Alert", message);
                }
            });
        }
    }

    private static String rowKey(String ebeln, String mblnr, String crate) {
        return binKey(ebeln) + "|" + binKey(mblnr) + "|" + binKey(crate);
    }

    private void submitRequest(JSONObject args) {
        if (url == null || !url.contains("/")) {
            loadInProgress = false;
            saveRequest = false;
            msaBinRequest = false;
            box.getBox("Err", "Gateway URL is not configured");
            return;
        }
        dialog = new ProgressDialog(getContext());
        dialog.setMessage("Please wait...");
        dialog.setCancelable(false);
        dialog.show();

        String rfcUrl = url.substring(0, url.lastIndexOf("/"));
        String rfc = args.optString("bapiname", Vars.ZWM_CRATE_GET_QTY_RFC);
        rfcUrl += "/noacljsonrfcadaptor?bapiname=" + rfc + "&aclclientid=android";
        Log.d(TAG, "payload -> " + args);

        RequestQueue requestQueue = ApplicationController.getInstance().getRequestQueue();
        JsonObjectRequest jsonRequest = new SapJsonObjectRequest(Request.Method.POST, rfcUrl, args,
                responsebody -> {
                    dismissDialog();
                    loadInProgress = false;
                    if (saveRequest) {
                        logLong("ZWM_CRATE_PICKING_SAVE_RFC response -> "
                                + (responsebody == null ? "null" : responsebody.toString()));
                    } else if (msaBinRequest) {
                        logLong("ZWM_CRATE_MSA_BIN_VAL_RFC response -> "
                                + (responsebody == null ? "null" : responsebody.toString()));
                    }
                    if (!isAdded()) {
                        return;
                    }
                    if (responsebody == null || responsebody.length() == 0) {
                        saveRequest = false;
                        msaBinRequest = false;
                        UIFuncs.errorSound(getContext());
                        box.getBox("Err", "No response from Server");
                        return;
                    }
                    if (saveRequest) {
                        handleSaveResponse(responsebody);
                    } else if (msaBinRequest) {
                        handleMsaBinResponse(responsebody);
                    }
                }, error -> {
            dismissDialog();
            loadInProgress = false;
            saveRequest = false;
            msaBinRequest = false;
            if (!isAdded()) {
                return;
            }
            UIFuncs.errorSound(getContext());
            box.getBox("Err", volleyErrorMessage(error));
        }) {
            @Override
            public String getBodyContentType() {
                return "application/json";
            }

            @Override
            public byte[] getBody() {
                return args.toString().getBytes();
            }

            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                return super.parseNetworkResponse(response);
            }
        };
        jsonRequest.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 50000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 1;
            }

            @Override
            public void retry(VolleyError error) {
            }
        });
        requestQueue.add(jsonRequest);
    }

    private void applyCrateFromTable(String crate) {
        if (TextUtils.isEmpty(crate)) {
            box.getBox("Alert", "Please scan Crate.");
            clearCrateScan();
            return;
        }
        CrateQty knownCrate = findAvailableCrateQty(crate);
        if (knownCrate == null) {
            txtQty.setText("");
            UIFuncs.errorSound(getContext());
            boolean inList = findAnyCrateQty(crate) != null;
            box.getBox("Alert", inList
                    ? "Bin already assigned to this crate."
                    : "Crate not found in the list.");
            clearCrateScan();
            return;
        }
        ebeln = knownCrate.ebeln;
        mblnr = knownCrate.mblnr;
        txtQty.setText(knownCrate.qty);
        storeScannedCrate(knownCrate);
        txtBin.requestFocus();
    }

    private CrateQty findAnyCrateQty(String crate) {
        String key = binKey(crate);
        for (CrateQty cq : crateCatalog.values()) {
            if (key.equals(binKey(cq.crate))) {
                return cq;
            }
        }
        return null;
    }

    /** First unassigned catalog entry for this crate id (supports duplicate crate rows). */
    private CrateQty findAvailableCrateQty(String crate) {
        String key = binKey(crate);
        for (CrateQty cq : crateCatalog.values()) {
            if (!key.equals(binKey(cq.crate))) {
                continue;
            }
            if (indexOfAssignedRow(cq.ebeln, cq.mblnr, cq.crate) < 0) {
                return cq;
            }
        }
        return null;
    }

    private int indexOfAssignedRow(String rowEbeln, String rowMblnr, String crate) {
        String crateKey = binKey(crate);
        String ebelnKey = binKey(rowEbeln);
        String mblnrKey = binKey(rowMblnr);
        for (int i = 0; i < rows.size(); i++) {
            ScannedRow row = rows.get(i);
            if (row.assigned
                    && crateKey.equals(binKey(row.crate))
                    && ebelnKey.equals(binKey(row.ebeln))
                    && mblnrKey.equals(binKey(row.mblnr))) {
                return i;
            }
        }
        return -1;
    }

    private void clearCrateScan() {
        txtCrate.setText("");
        txtCrate.requestFocus();
    }

    private void mapBinToCrate(String bin) {
        if (TextUtils.isEmpty(bin)) {
            box.getBox("Alert", "Please scan Bin.");
            clearBinScan(txtBin);
            return;
        }
        if (validBins.isEmpty()) {
            box.getBox("Alert", "Please scan MSA Bin.");
            clearBinScan(txtMsaBin);
            return;
        }
        String crate = text(txtCrate);
        if (TextUtils.isEmpty(crate)) {
            box.getBox("Alert", "Please scan Crate.");
            clearBinScan(txtCrate);
            return;
        }
        CrateQty knownCrate = findAvailableCrateQty(crate);
        if (knownCrate == null) {
            UIFuncs.errorSound(getContext());
            boolean inList = findAnyCrateQty(crate) != null;
            box.getBox("Alert", inList
                    ? "Bin already assigned to this crate."
                    : "Crate not found in the list.");
            clearBinScan(inList ? txtBin : txtCrate);
            return;
        }
        ebeln = knownCrate.ebeln;
        mblnr = knownCrate.mblnr;
        String matchedBin = validBins.get(binKey(bin));
        if (matchedBin == null) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Bin not found in the validated bin list.");
            clearBinScan(txtBin);
            return;
        }
        int crateIndex = indexOfCrateRow(knownCrate.ebeln, knownCrate.mblnr, knownCrate.crate);
        if (crateIndex < 0) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Crate not found in the list.");
            clearBinScan(txtCrate);
            return;
        }
        int binIndex = indexOfBin(matchedBin);
        if (binIndex < 0) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Bin not found in the validated bin list.");
            clearBinScan(txtBin);
            return;
        }
        ScannedRow binRow = rows.get(binIndex);
        if (binRow.assigned) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "This bin is already assigned to another crate.");
            clearBinScan(txtBin);
            return;
        }
        ScannedRow crateRow = rows.get(crateIndex);
        if (crateIndex != binIndex) {
            String displaced = crateRow.bin;
            crateRow.bin = matchedBin;
            binRow.bin = displaced == null ? "" : displaced;
            if (TextUtils.isEmpty(binRow.bin) && TextUtils.isEmpty(binRow.crate)) {
                rows.remove(binIndex);
                if (binIndex < crateIndex) {
                    crateIndex--;
                }
            }
        }
        crateRow.assigned = true;
        crateRow.bin = matchedBin;
        // Move assigned crate+bin row to the top.
        if (crateIndex > 0) {
            rows.remove(crateIndex);
            rows.add(0, crateRow);
            crateIndex = 0;
        }
        renumberRows();
        adapter.notifyDataSetChanged();
        storeScannedBinAssignment(crateRow);
        // Keep Bin input as scanned — cleared only after successful Save.
        if (crateList != null) {
            crateList.scrollToPosition(0);
        }
    }

    private void clearBinScan(EditText focus) {
        txtBin.setText("");
        if (focus != null) {
            focus.requestFocus();
        }
    }

    private void focusCrateScan() {
        if (txtCrate == null) {
            return;
        }
        txtCrate.post(() -> {
            txtCrate.requestFocus();
            UIFuncs.hideKeyboard(getActivity());
        });
    }

    private void renumberRows() {
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).srNo = String.valueOf(i + 1);
        }
    }

    private int indexOfCrate(String crate) {
        CrateQty known = findAvailableCrateQty(crate);
        if (known != null) {
            return -1;
        }
        String key = binKey(crate);
        for (int i = 0; i < rows.size(); i++) {
            ScannedRow row = rows.get(i);
            if (row.assigned && key.equals(binKey(row.crate))) {
                return i;
            }
        }
        return -1;
    }

    private int indexOfCrateRow(String crate) {
        return indexOfCrateRow(ebeln, mblnr, crate);
    }

    private int indexOfCrateRow(String rowEbeln, String rowMblnr, String crate) {
        String crateKey = binKey(crate);
        String ebelnKey = binKey(rowEbeln);
        String mblnrKey = binKey(rowMblnr);
        for (int i = 0; i < rows.size(); i++) {
            ScannedRow row = rows.get(i);
            if (crateKey.equals(binKey(row.crate))
                    && ebelnKey.equals(binKey(row.ebeln))
                    && mblnrKey.equals(binKey(row.mblnr))) {
                return i;
            }
        }
        // Fallback: first unassigned matching crate id.
        for (int i = 0; i < rows.size(); i++) {
            ScannedRow row = rows.get(i);
            if (!row.assigned && crateKey.equals(binKey(row.crate))) {
                return i;
            }
        }
        return -1;
    }

    private int indexOfBin(String bin) {
        String key = binKey(bin);
        for (int i = 0; i < rows.size(); i++) {
            if (key.equals(binKey(rows.get(i).bin))) {
                return i;
            }
        }
        return -1;
    }

    private static String binKey(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.US);
    }

    private static String displayCount(Object raw) {
        if (raw == null || raw == JSONObject.NULL) {
            return "";
        }
        String value = String.valueOf(raw).trim();
        if (value.isEmpty()) {
            return "";
        }
        try {
            double number = Double.parseDouble(value);
            if (number == Math.rint(number)) {
                return String.valueOf((long) number);
            }
        } catch (NumberFormatException ignored) {
        }
        return value;
    }

    private String volleyErrorMessage(VolleyError error) {
        if (error instanceof TimeoutError || error instanceof NoConnectionError) {
            return "Communication Error!";
        } else if (error instanceof AuthFailureError) {
            return "Authentication Error!";
        } else if (error instanceof ServerError) {
            return "Server Side Error!";
        } else if (error instanceof NetworkError) {
            return "Network Error!";
        } else if (error instanceof ParseError) {
            return "Parse Error!";
        }
        return error.toString();
    }

    private void dismissDialog() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }

    private void save() {
        if (loadInProgress) {
            return;
        }
        String crate = text(txtCrate);
        if (TextUtils.isEmpty(crate)) {
            box.getBox("Alert", "Please scan Crate.");
            txtCrate.requestFocus();
            return;
        }
        // Bin must be assigned via Bin Scan — suggested MSA table bins are not enough.
        int assignedIndex = indexOfAssignedRow(ebeln, mblnr, crate);
        if (assignedIndex < 0) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Please scan Bin against this Crate.");
            txtBin.requestFocus();
            return;
        }
        ScannedRow assigned = rows.get(assignedIndex);
        String bin = assigned.bin;
        if (TextUtils.isEmpty(bin)) {
            UIFuncs.errorSound(getContext());
            box.getBox("Alert", "Please scan Bin against this Crate.");
            txtBin.requestFocus();
            return;
        }
        String saveEbeln = !TextUtils.isEmpty(assigned.ebeln) ? assigned.ebeln : ebeln;
        if (TextUtils.isEmpty(saveEbeln)) {
            box.getBox("Alert", "Please select PO No.");
            return;
        }
        if (TextUtils.isEmpty(werks)) {
            box.getBox("Alert", "Plant is not configured.");
            return;
        }
        ebeln = saveEbeln;
        JSONObject args = new JSONObject();
        try {
            loadInProgress = true;
            saveRequest = true;
            msaBinRequest = false;
            args.put("bapiname", Vars.ZWM_CRATE_PICKING_SAVE_RFC);
            args.put("IM_USER", user);
            args.put("IM_PLANT", werks);
            args.put("IM_EBELN", saveEbeln);
            args.put("IM_BIN", bin);
            args.put("IM_CRATE", crate);
            submitRequest(args);
        } catch (JSONException e) {
            loadInProgress = false;
            saveRequest = false;
            UIFuncs.errorSound(getContext());
            box.getErrBox(e);
        }
    }

    private void handleSaveResponse(JSONObject responsebody) {
        saveRequest = false;
        JSONObject returnobj = responsebody.optJSONObject("EX_RETURN");
        Log.d(TAG, "ZWM_CRATE_PICKING_SAVE_RFC EX_RETURN -> "
                + (returnobj == null ? "null" : returnobj.toString()));
        String type = returnobj == null ? "" : returnobj.optString("TYPE", "");
        String message = returnobj == null ? "" : returnobj.optString("MESSAGE", "");
        if ("E".equalsIgnoreCase(type) || "A".equalsIgnoreCase(type)) {
            UIFuncs.errorSound(getContext());
            box.getBox("Err", message);
            return;
        }
        String savedCrate = text(txtCrate);
        removeSavedRow(savedCrate);
        clearStoredAssignment(savedCrate);
        txtCrate.setText("");
        txtQty.setText("");
        txtBin.setText("");
        if (!TextUtils.isEmpty(message)) {
            box.getBox("Success", message, (dialog, which) -> prepareNextScan());
        } else {
            prepareNextScan();
        }
    }

    /** Clear scan fields are already empty; focus Crate for the next scan cycle. */
    private void prepareNextScan() {
        if (txtCrate != null) {
            txtCrate.requestFocus();
        }
        UIFuncs.hideKeyboard(getActivity());
    }

    private void storeScannedCrate(CrateQty crate) {
        if (prefs == null || crate == null) {
            return;
        }
        prefs.write(PREF_LAST_CRATE, crate.crate);
        try {
            JSONObject item = new JSONObject();
            item.put("CRATE", crate.crate);
            item.put("QTY", crate.qty);
            item.put("EBELN", crate.ebeln);
            item.put("MBLNR", crate.mblnr);
            prefs.write(PREF_LAST_CRATE + "_DETAIL", item.toString());
        } catch (JSONException ignored) {
        }
    }

    private void storeScannedBinAssignment(ScannedRow row) {
        if (prefs == null || row == null) {
            return;
        }
        prefs.write(PREF_LAST_CRATE, row.crate);
        prefs.write(PREF_LAST_BIN, row.bin);
        try {
            JSONArray list = readAssignments();
            String key = rowKey(row.ebeln, row.mblnr, row.crate);
            JSONArray updated = new JSONArray();
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String existing = rowKey(item.optString("EBELN", ""),
                        item.optString("MBLNR", ""), item.optString("CRATE", ""));
                if (!key.equals(existing)) {
                    updated.put(item);
                }
            }
            JSONObject item = new JSONObject();
            item.put("CRATE", row.crate);
            item.put("BIN", row.bin);
            item.put("QTY", row.qty);
            item.put("EBELN", row.ebeln);
            item.put("MBLNR", row.mblnr);
            updated.put(item);
            prefs.write(PREF_ASSIGNMENTS, updated.toString());
            prefs.write(PREF_LAST_BIN + "_DETAIL", item.toString());
        } catch (JSONException ignored) {
        }
    }

    private void clearStoredAssignment(String crate) {
        if (prefs == null || TextUtils.isEmpty(crate)) {
            return;
        }
        JSONArray list = readAssignments();
        JSONArray updated = new JSONArray();
        String crateKey = binKey(crate);
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item == null) {
                continue;
            }
            if (!crateKey.equals(binKey(item.optString("CRATE", "")))) {
                updated.put(item);
            }
        }
        prefs.write(PREF_ASSIGNMENTS, updated.toString());
    }

    private JSONArray readAssignments() {
        if (prefs == null) {
            return new JSONArray();
        }
        String raw = prefs.read(PREF_ASSIGNMENTS);
        if (TextUtils.isEmpty(raw)) {
            return new JSONArray();
        }
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private void removeSavedRow(String crate) {
        int index = indexOfAssignedRow(ebeln, mblnr, crate);
        if (index < 0) {
            index = indexOfCrateRow(ebeln, mblnr, crate);
        }
        if (index >= 0) {
            ScannedRow row = rows.remove(index);
            if (!TextUtils.isEmpty(row.bin)) {
                validBins.remove(binKey(row.bin));
            }
            crateCatalog.remove(rowKey(row.ebeln, row.mblnr, row.crate));
        } else {
            crateCatalog.remove(rowKey(ebeln, mblnr, crate));
        }
        renumberRows();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private static String text(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private static class CrateQty {
        final String crate;
        final String qty;
        final String ebeln;
        final String mblnr;

        CrateQty(String crate, String qty, String ebeln, String mblnr) {
            this.crate = crate;
            this.qty = qty;
            this.ebeln = ebeln == null ? "" : ebeln;
            this.mblnr = mblnr == null ? "" : mblnr;
        }
    }

    private static class ScannedRow {
        String srNo;
        String bin;
        String crate;
        String qty;
        boolean assigned;
        String ebeln;
        String mblnr;

        ScannedRow(String srNo, String bin, String crate, String qty) {
            this(srNo, bin, crate, qty, false, "", "");
        }

        ScannedRow(String srNo, String bin, String crate, String qty, boolean assigned) {
            this(srNo, bin, crate, qty, assigned, "", "");
        }

        ScannedRow(String srNo, String bin, String crate, String qty, boolean assigned,
                   String ebeln, String mblnr) {
            this.srNo = srNo;
            this.bin = bin;
            this.crate = crate;
            this.qty = qty;
            this.assigned = assigned;
            this.ebeln = ebeln == null ? "" : ebeln;
            this.mblnr = mblnr == null ? "" : mblnr;
        }
    }

    private static class ScannedAdapter extends RecyclerView.Adapter<ScannedAdapter.RowHolder> {
        private final List<ScannedRow> rows;

        ScannedAdapter(List<ScannedRow> rows) {
            this.rows = rows;
        }

        @NonNull
        @Override
        public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_msa_scanned_crate, parent, false);
            return new RowHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RowHolder holder, int position) {
            ScannedRow row = rows.get(position);
            holder.srNo.setText(row.srNo);
            holder.bin.setText(row.bin);
            holder.crate.setText(row.crate);
            holder.qty.setText(row.qty);
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        static class RowHolder extends RecyclerView.ViewHolder {
            final TextView srNo;
            final TextView bin;
            final TextView crate;
            final TextView qty;

            RowHolder(View itemView) {
                super(itemView);
                srNo = itemView.findViewById(R.id.txt_msa_row_srno);
                bin = itemView.findViewById(R.id.txt_msa_row_bin);
                crate = itemView.findViewById(R.id.txt_msa_row_crate);
                qty = itemView.findViewById(R.id.txt_msa_row_qty);
            }
        }
    }
}
