package com.v2retail.dotvik.store;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.v2retail.dotvik.R;

/**
 * Outbound → HU Transfer menu.
 * Opens HU Transfer (0005 to 0019) and Article Reversal (0019 to 0001).
 */
public class MenuHuTransfer extends Fragment implements View.OnClickListener {

    public MenuHuTransfer() {
    }

    public static MenuHuTransfer newInstance() {
        return new MenuHuTransfer();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.menu_hu_transfer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button huTransfer = view.findViewById(R.id.btn_menu_hu_transfer_0005_0019);
        Button articleReversal = view.findViewById(R.id.btn_menu_article_reversal_0019_0001);
        huTransfer.setOnClickListener(this);
        articleReversal.setOnClickListener(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof Home_Activity) {
            ((Home_Activity) getActivity()).setActionBarTitle("HU Transfer");
        }
    }

    @Override
    public void onClick(View view) {
        Fragment fragment = null;
        int id = view.getId();
        if (id == R.id.btn_menu_hu_transfer_0005_0019) {
            fragment = FragmentHuTransfer0005To0019.newInstance();
        } else if (id == R.id.btn_menu_article_reversal_0019_0001) {
            fragment = FragmentHuTransferArticleReversal.newInstance();
        }
        if (fragment != null && getFragmentManager() != null) {
            FragmentTransaction ft = getFragmentManager().beginTransaction();
            ft.replace(R.id.home, fragment, "hu_transfer");
            ft.addToBackStack("hu_transfer");
            ft.commit();
        }
    }
}
