package com.v2retail.commons;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class Vars {

    public static final String UPC_A = "UPC_A";
    public static final String UPC_E = "UPC_E";
    public static final String EAN_8 = "EAN_8";
    public static final String EAN_13 = "EAN_13";
    public static final String RSS_14 = "RSS_14";

    // Other 1D
    public static final String CODE_39 = "CODE_39";
    public static final String CODE_93 = "CODE_93";
    public static final String CODE_128 = "CODE_128";
    public static final String ITF = "ITF";

    public static final String RSS_EXPANDED = "RSS_EXPANDED";

    // 2D
    public static final String QR_CODE = "QR_CODE";
    public static final String DATA_MATRIX = "DATA_MATRIX";
    public static final String PDF_417 = "PDF_417";

    public static final String PAPER_LESS = "paperless";
    public static final String TVS_PAPER_LESS = "tvs_paperless";
    public static final String TVS_PAPER_LESS_LHU = "tvs_paperless_live_hu";
    public static final String TVS_PRINTER = "TVS_PRINTER";
    /** Bluetooth name tokens: existing TVS370 / 4B-2033 series and Newland PP310. */
    public static final String TVS_PRINTER_PREFIX = "4B-2033";
    public static final String PP310_PRINTER_PREFIX = "PP310";
    public static final String LAST_HU = "last_tvs_paperless_hu";

    public static final String BREADCRUMB_DISPLAY_INTERNAL = "Display > Internal";
    public static final String BREADCRUMB_IROD_TO_IROD = "IROD To IROD";
    public static final String PTL_NEW_MODULE_HU_CLOSE = "PTL_NEW_HU_CLOSE";
    /** Optional HU print field; when set, "S-Plant" is printed on the HU label. */
    public static final String HU_PRINT_S_PLANT = "S_PLANT";

    public static final Collection<String> PRODUCT_CODE_TYPES = list(CODE_128, CODE_39, EAN_8, EAN_13, CODE_93, QR_CODE);

    private static List<String> list(String... values) {
        return Collections.unmodifiableList(Arrays.asList(values));
    }
    //QC Cancel Putaway

    public static String PUTAWAY_MODE_QC_FAILED = "Q";
    public static String PUTAWAY_MODE_CANCEL = "C";
    public static String CANCELPUT_VALIDATE_PLANT = "ZECOM_CANCELPUT_VALIDATE_PLANT";
    public static String CANCELPUT_VALIDATE_CRATE = "ZECOM_CANCELPUT_VALIDATE_CRATE";
    public static String CANCELPUT_VALIDATE_BIN = "ZECOM_CANCELPUT_VALIDATE_BIN";
    public static String SAVE_MSA_TO_BIN = "ZECOM_CANCELPUT_MSA_SAVE";
    public static String CANCELPUT_SAVE = "ZECOM_CANCELPUT_SAVE";
    public static String GRT_CRATE_PICK_SECTION_LIST = "ZWM_GET_MSA_SECTION_LIST";
    public static String GRT_CRATE_PICK_LIST = "ZGRT_PICK_GET_TO_LIST";
    public static String GRT_GET_PICK_DATA = "ZGRT_PICK_GET_PICK_DATA";
    public static String GRT_SAVE_PICK_DATA = "ZGRT_PICK_SAVE_PICK_DATA";
    public static String GRT_VALIDATE_CRATE = "ZGRT_PICK_CRATE_VALIDATE";
    public static String GRT_VALIDATE_SAVE_SORT = "ZGRT_PICK_VALIDATE_SAVE_SORT";
    public static String GRT_HU_PICK_VALIDATE = "ZGRT_PICK_VALIDATE_HU";
    public static String GRT_HU_PICK_SAVE = "ZGRT_PICK_SAVE_HU_DATA";
    public static String GRT_ZONE_SORT_VALIDATE_CRATE = "ZGRT_PICK_ZONE_CRATE_VALIDATE";
    public static String GRT_ZONE_SORT_VALIDATE_MSACRATE = "ZGRT_ZONE_MSA_CRATE_VALIDATE";
    public static String GRT_ZONE_SORT_VALIDATE_MSACRATE_SAVE = "ZGRT_PICK_MSA_VALIDATE_SAVE";
    public static String GRT_ZONE_SORT_EMPTY_PICKED_CRATE = "ZGRT_PICK_EMPTY_PICKED_CRATE";
    public static String GRT_ZONE_SORT_CRATE_SAVE = "ZGRT_PICK_ZVALIDATE_SAVE_SORT";
    public static String GRT_PUTAWAY_VALIDATE_CRATE = "ZGRT_RETURN_CRATE_VALIDATE";
    public static String GRT_PUTAWAY_VALIDATE_CRATE_SAVE = "ZGRT_ZONE_CRATE_VALIDATE_SAVE";
    public static String GRT_PUTAWAY_VALIDATE_ARTICLE = "ZGRT_RETURN_GET_EAN_DATA";
    public static String GRT_PUTAWAY_SAVE = "ZGRTRET_SAVE_PUTAWAY_DETAILS";
    public static String GRT_CTOMSA_VALIDATE_CRATE = "ZGRT_CANCELPUT_VALIDATE_CRATE";
    public static String GRT_CTOMSA_VALIDATE_BIN = "ZGRT_CANCELPUT_VALIDATE_BIN";
    public static String GRT_CTOMSA_SAVE = "ZGRTRET_CRATE_TO_MSA_SAVE";
    public static String GRT_STORE_PUTWALL_VALIDATE_STORE = "ZGRT_HU_STORE_VALIDATE";
    public static String GRT_STORE_PUTWALL_VALIDATE_HU = "ZGRT_HU_VALIDATE";
    public static String GRT_SINGLE_PICK_TAG_HU_VALIDATE_STORE = "ZGRT_SIN_STORE_VALIDATE";
    public static String GRT_SINGLE_PICK_TAG_HU_VALIDATE_HU_ZONE = "ZGRT_HU_ZONE_VALIDATE";
    public static String GRT_SINGLE_PICK_CRATE_SIN_VALIDATE = "ZGRT_PICK_CRATE_SIN_VALIDATE";
    public static String GRT_SINGLE_PICK_ZONE_CRATE_SIN_VALIDATE = "ZGRT_ZONE_CRATE_SIN_VALIDATE";
    public static String GRT_MIX_XIN_SORT_VALIDATE = "ZGRT_MIX_SIN_SORT_VALIDATE";
    public static String GRT_SIN_CRATE_COMBO_VALIDATE = "ZGRT_SIN_CRATE_COMBO_VALIDATE";
    public static String GRT_COMBO_ZONE_VALIDATE = "ZGRT_COMBO_ZONE_VALIDATE";
    public static String ZGRT_COMBO_ZONE_MSA_CRATE_VALIDATE = "ZGRT_ZONE_MSA_CRATE_VALIDATE";
    public static String ZCOMBO_VALIDATE_SAVE_SORT = "ZCOMBO_PICK_VALIDATE_SAVE_SORT";
    public static String ZCOMBO_PICK_VALIDATE_HU_SAVE = "ZCOMBO_PICK_VALIDATE_HU_SAVE";
    public static String ZCOMBO_ZONE_CRATE_VALIDATE_SAVE = "ZGRT_ZONE_CRATE_VALIDATE_SAVE";
    public static String ZFMS_SCREEN = "ZFMS_SCREEN";
    public static String ZFMS_CRATE_GET_DATA = "ZFMS_CRATE_GET_DATA";

    public static String PTL_PICK_FULL_CRATE = "F";
    public static String PTL_PICK_PARTIAL = "P";
    public static String PTL_PICK_SECTION_LIST = "ZWM_GET_MSA_SECTION_LIST";
    public static String PTL_GET_PICK_LIST = "ZADVERB_PICK_GET_TO_LIST";
    public static String PTL_GET_PICK_DATA = "ZADVERB_GET_PICK_DATA";
    public static String PTL_VALIDATE_CRATE_FOR_PICKDATA = "ZADVERB_CRATE_VALIDATE";
    public static String PTL_SAVE_PICK_DATA = "ZADVERB_SAVE_PICK_DATA";
    public static String PTL_PUTAWAY_VALIDATE_CRATE = "ZPTL_RETURN_CRATE_VALIDATE";
    public static String PTL_PUTAWAY_VALIDATE_ARTICLE = "ZPTL_RETURN_GET_EAN_DATA";
    public static String PTL_PUTAWAY_SAVE = "ZPTLRET_SAVE_PUTAWAY_DETAILS";
    public static String PTL_CTOMSA_VALIDATE_CRATE = "ZPTL_CANCELPUT_VALIDATE_CRATE";
    public static String PTL_CTOPTL_VALIDATE_CRATE = "ZADVERB_CRATE_VALI_TO_CONV";
    public static String PTL_CTOMSA_VALIDATE_BIN = "ZPTL_CANCELPUT_VALIDATE_BIN";
    public static String PTL_CTOMSA_SAVE = "ZPTLRET_CRATE_TO_MSA_SAVE";
    public static String ZOMINI_PICK_STORE = "ZOMINI_PICK_STORE";
    public static String ZOMINI_BIN_BARCODE_VALIDATE = "ZOMINI_BIN_BARCODE_VALIDATE";
    public static String ZOMINI_PICK_STORE_SAVE_TT = "ZOMINI_PICK_STORE_SAVE_TT";
    public static String ZCOMBO_VALIDATE_PALLETE = "ZCOMBO_VALIDATE_PALLETE";
    public static String ZCOMBO_VALIDATE_CRATE = "ZCOMBO_VALIDATE_CRATE";
    public static String ZCOMBO_VALIDATE_PALLETE_REC = "ZCOMBO_VALIDATE_PALLETE_REC";

    public static String PICKING_WITH_CONS_VALIDATE_PICKLIST = "ZWM_RFC_STORE_PICK_VALIDATE";
    public static String PICKING_WITH_CONS_VALIDATE_SOURCE_BIN = "ZWM_STORE_PICKLIST_BIN";
    public static String PICKING_WITH_CONS_VALIDATE_SCAN_BIN = "ZSDC_STORE_PICKBIN_VALIDATION";
    public static String PICKING_WITH_CONS_SAVE_PICK_DATA = "ZSDC_STORE_PICKBIN_SAVE";

    public static String ZFM_HU_WGT = "ZFM_HU_WGT";
    public static String ZFM_HU_WGT_SAVE = "ZFM_HU_WGT_SAVE";
    public static String ZGRT_HU_VALIDATE_PICK_CLOSE = "ZGRT_HU_VALIDATE_PICK_CLOSE";

    //Store Order Reject
    public static String SAVE_STORE_ORDER_REJECT = "ZECOM_STORE_ORDER_REJECT";

    public static String ZWM_STORE_BIN_001_VALIDATION = "ZWM_STORE_BIN_001_VALIDATION";
    public static String ZWM_STORE_IROD_BIN_POST = "ZWM_STORE_IROD_BIN_POST";
    public static String ZWM_STORE_IROD_ARTICLE_FIND = "ZWM_STORE_IROD_ARTICLE_FIND";
    public static String ZWM_STORE_BIN_STOCK = "ZWM_STORE_BIN_STOCK";
    public static String ZWM_STORE_RETURN_TO_MSA = "ZWM_STORE_RETURN_TO_MSA";

    public static String ZWM_STORE_GANDOLA_VALIDATE = "ZWM_STORE_GANDOLA_VALIDATE";
    public static String ZWM_STORE_IROD_VALIDATE = "ZWM_STORE_IROD_VALIDATE";
    public static String ZWM_STORE_IROD_TAG = "ZWM_STORE_IROD_TAG";
    public static String ZWM_STORE_IROD_DTAG_VALIDATE = "ZWM_STORE_IROD_DTAG_VALIDATE";
    public static String ZWM_STORE_IROD_DTAG = "ZWM_STORE_IROD_DTAG";
    public static String ZWM_STORE_IROD_NATURE = "ZWM_STORE_IROD_NATURE";
    public static String ZWM_STORE_GRT_CATEGORY = "ZWM_STORE_GRT_CATEGORY";
    public static String ZWM_STORE_IROD_NATURE_MAPPING = "ZWM_STORE_IROD_NATURE_MAPPING";

    public static String ZWM_STORE_IROD_PICK_VALIDATE = "ZWM_STORE_IROD_PICK_VALIDATE";
    public static String ZWM_STORE_IROD_PUTWAY_VALIDATE = "ZWM_STORE_IROD_PUTWAY_VALIDATE";
    public static String ZWM_STORE_IROD_PUT = "ZWM_STORE_IROD_PUT";
    public static String ZWM_STORE_IROD_EAN_VALIDATE = "ZWM_STORE_IROD_EAN_VALIDATE";
    public static String ZWM_STORE_IROD_PICK = "ZWM_STORE_IROD_PICK";
    public static String ZWM_STORE_IROD_EMPTY = "ZWM_STORE_IROD_EMPTY";
    public static String ZWM_STORE_IROD_EAN_STOCK_V01 = "ZWM_STORE_IROD_EAN_STOCK_V01";
    public static String ZWM_STORE_IROD_PUTWAY_VALID1 = "ZWM_STORE_IROD_PUTWAY_VALID1";

    public static String ZWM_STORE_IROD_TRAN_VALIDATE = "ZWM_STORE_IROD_TRAN_VALIDATE";
    public static String ZWM_STORE_IROD_GANDOLA_TAG = "ZWM_STORE_IROD_GANDOLA_TAG";
    public static String ZWM_PRINT_HU_TVS = "ZWM_PRINT_HU_TVS";
    /** Outward → HU GRT PRINT — validate Ext. HU and return print data (IM_EXIDV → EX_RETURN, ET_HUDATA/ZWM_STORE_HU_TT). */
    public static String ZWM_STORE_HU_PRINT = "ZWM_STORE_HU_PRINT";
    /** RFC: swap old HU → new HU (FragmentHUSwapPrint). */
    public static String ZWM_HUSWAP = "ZWM_HUSWAP";
    /** RFC: store / DC name (EV_NAME1) for a customer code (IV_KUNNR), used on the HU-swap label. */
    public static String ZGET_CUSTOMER_NAME_RFC = "ZGET_CUSTOMER_NAME_RFC";
    /** Process key for TSPLPrinter HU-swap label layout. */
    public static String HU_SWAP_PROCESS = "HU_SWAP";
    /** Process key for TSPLPrinter Store GRT Process HU label layout. */
    public static String STORE_GRT_PROCESS = "STORE_GRT_PROCESS";

    public static String ZWM_STK_IROD_GANDOLA_0001 = "ZWM_STK_IROD_GANDOLA_0001";
    public static String ZWM_STORE_GRT_FROM_DISP_AREA = "ZWM_STORE_GRT_FROM_DISP_AREA";
    /**
     * Scan GRT Display — save 0018 → 0005
     * (IM_WERKS, IM_LGORT_SRC, IM_LGORT_DEST, IM_WERKS_DES, IM_USER, IM_LGNUM, IM_PACK_MAT, IM_CATEGORY, IT_DATA).
     */
    public static String ZWM_ST_GRT_0018_TO_0005 = "ZWM_ST_GRT_0018_TO_0005";
    /**
     * Scan GRT Picking From Display — save 0001 → 0018.
     * Import: IM_WERKS, IM_LGORT_SRC, IM_LGORT_DEST, IM_WERKS_DES, IM_USER, IM_LGNUM, IM_PACK_MAT, IM_CATEGORY.
     * Tables: IT_DATA. Pack Mat is optional and not collected on this screen.
     */
    public static String ZWM_ST_GRT_0001_TO_0018 = "ZWM_ST_GRT_0001_TO_0018";
    /**
     * HU Transfer (0005 to 0019) — scan HU auto-calls this RFC.
     * Import: IM_USER, IM_WERKS, IM_HU. Export: EX_RETURN (BAPIRET2).
     */
    public static String ZWM_REV_ST_GRT_0005_TO_0019 = "ZWM_REV_ST_GRT_0005_TO_0019";
    /**
     * Article Reversal (0019 to 0001) — after HU scan, load article lines.
     * Import: IM_USER, IM_HU, IM_STORE. Export: EX_RETURN.
     * Table ET_DATA (ZWM_REV_ST_GRT_HU_TT / ZWM_REV_ST_GRT_HU_ST): ARTICLE, QUNANTITY, EAN, PENDING_HU_QTY.
     * Revrsd Qty is the sum of PENDING_HU_QTY.
     */
    public static String ZWM_REV_ST_GRT_HU = "ZWM_REV_ST_GRT_HU";
    /**
     * Article Reversal (0019 to 0001) — save scanned articles.
     * Import: IM_USER, IM_HU, IM_STORE, IM_HU_CLOSE.
     * Table ET_DATA (ZWM_REV_ST_GRT_HU_TT): ARTICLE, QUNANTITY, EAN. Export: EX_RETURN.
     */
    public static String ZWM_REV_ST_GRT_0019_TO_0001 = "ZWM_REV_ST_GRT_0019_TO_0001";
    public static String ZWM_GET_PACKING_MATERIAL = "ZWM_GET_PACKING_MATERIAL";
    /** Store GRT Process — fetch picklist numbers for a source site. Returns table ET_PICKLIST_NO. */
    public static String ZWM_ST_GRT_PICKLIST_RFC = "ZWM_ST_GRT_PICKLIST_RFC";
    /** Store GRT Process — load picklist article/EAN data (ET_DATA, ET_EAN_DATA). */
    public static String ZWM_ST_GRT_GET_PICKLIST_DATA = "ZWM_ST_GRT_GET_PICKLIST_DATA";
    /**
     * Store GRT Process — picked articles against a picklist (IM_PICK, SOURCE_SITE → EX_RETURN).
     * Table IM_DATA (ZWM_GRT_ST_PICK_TT / ZWM_GRT_ST_PICK_STR):
     * PICKLIST_NO, SOURCE_SITE, LGORT, MATNR, EAN11, PICK_QTY, PACK_QTY.
     */
    public static String ZWM_ST_GRT_PICK_DATA = "ZWM_ST_GRT_PICK_DATA";
    /**
     * Store GRT Pick — post a matched article scan.
     * Import table IT_SCAN (ZWM_IT_GRT_SCAN / ZWM_GRT_SCAN_STR):
     * PICKLIST_NO, SOURCE_SITE, LGORT, MATNR, EAN11, PICK_QTY. Export ET_RETURN.
     */
    public static String ZWM_RFC_GRT_STORE_SCAN = "ZWM_RFC_GRT_STORE_SCAN";
    /** Store GRT Process — validate scanned external HU (IM_PLANT, IM_USER, IM_HU → EX_RETURN). */
    public static String ZWM_ST_GRT_EXHU_VALIDATION = "ZWM_ST_GRT_EXHU_VALIDATION";
    /** Store GRT Process — save HU creation (IM_WERKS, IM_LGORT_SRC, IM_WERKS_DES, IM_USER, IM_PACK_MAT, IM_CATEGORY, IT_DATA). */
    public static String ZWM_ST_GRT_HU_CREATION_SAVE = "ZWM_ST_GRT_HU_CREATION_SAVE";
    /**
     * Store GRT Process — update picked articles with packed qty + SAP HU after HU creation.
     * Import IM_DATA (ZWM_GRT_ST_TT / ZWM_GRT_ST_STR): PICKLIST_NO, LGORT, MATNR, PACK_QTY, SAP_HU. Export EX_RETURN.
     */
    public static String ZWM_GRT_ST_SAVE = "ZWM_GRT_ST_SAVE";
    public static String ZWM_STORE_GET_STOCK = "ZWM_STORE_GET_STOCK";
    /**
     * Store Stock Track — FM in SE37: ZWM_STORE_PUSHDATATOSAP_1STOCK.
     * Row structure: ZWM_ST_PUSHTOSAP_1STOCK (EMP_CODE, SITE, GANDOLA, ARTICLE, QUANTITY, …).
     */
    public static String ZWM_STORE_PUSHDATATOSAP_1STOCK = "ZWM_STORE_PUSHDATATOSAP_1STOCK";

    public static String ZGRT_VALIDATE_HU = "ZGRT_VALIDATE_HU";
    public static String ZGRT_VALIDATE_HU_BIN = "ZGRT_VALIDATE_HU_BIN";
    public static String ZWM_VALIDATE_PALATE = "ZWM_VALIDATE_PALATE";
    public static String ZWM_VALIDATE_PALATE_HU = "ZWM_VALIDATE_PALATE_HU";
    public static String ZWM_PALATE_HU_SAVE = "ZWM_PALATE_HU_SAVE";
    public static String ZWM_VALIDATE_PAL_BIN = "ZWM_VALIDATE_PAL_BIN";
    public static String ZWM_VALIDATE_PAL_TO_BIN = "ZWM_VALIDATE_PAL_TO_BIN";

    public static String ZWM_PALATE_VALIDATION = "ZWM_PALATE_VALIDATION";
    public static String ZWM_CRATE_VALIDATION = "ZWM_CRATE_VALIDATION";
    /** GRC Done-Putway Pending — date lookup (IM_USER, IM_PLANT, IM_DATE → EX_RETURN, ET_DATA). */
    public static String ZWM_CRATE_GET_RFC = "ZWM_CRATE_GET_RFC";
    /** GRC Crate Details — scan crate (IM_USER, IM_PLANT, IM_CRATE → EX_RETURN, ET_DATA[EBELN, MBLNR, CRATE_COUNT, VENDOR_NAME]). */
    public static String ZWM_CRATE_GET_DATA_RFC = "ZWM_CRATE_GET_DATA_RFC";
    /** Crate Wise Putway — scan crate (IM_USER, IM_WERKS, IM_CRATE → EX_RETURN, ET_DATA[EBELN, CRATE, MBLNR]). */
    public static String ZWM_CRATE_DETAILS_GET_RFC = "ZWM_CRATE_DETAILS_GET_RFC";
    /** GRC Done-Putway Pending — scan MBLNR (IM_USER, IM_PLANT, IM_MBLNR → EX_RETURN, EX_NO_CRATE). */
    public static String ZWM_CRATE_PEN_RFC = "ZWM_CRATE_PEN_RFC";
    /** GRC Done-Putway Pending — empty bins (IM_USER, IM_PLANT → EX_RETURN, ET_DATA[SECTION, EMPTY_BIN]). */
    public static String ZWM_CRATE_COUNT_RFC = "ZWM_CRATE_COUNT_RFC";
    /** GRC Done-Putway Pending Next (IM_USER, IM_PLANT, IM_EBELN, IM_MBLNR → EX_RETURN, ET_DATA[CRATE, LGPLA, SCAN_QTY]). */
    public static String ZWM_CRATE_GET_QTY_RFC = "ZWM_CRATE_GET_QTY_RFC";
    /** MSA Crate Putway — MSA Scan Bin (IM_USER, IM_PLANT, IM_MSA_BIN → EX_RETURN, ET_DATA[LGPLA]). */
    public static String ZWM_CRATE_MSA_BIN_VAL_RFC = "ZWM_CRATE_MSA_BIN_VAL_RFC";
    /** GRT Putway-MSA Bin — scan MSA bin (IM_USER, IM_PLANT, IM_BIN → EX_RETURN, ET_DATA[LGPLA]). */
    public static String ZWM_GRT_PUTWAY_BIN_RFC = "ZWM_GRT_PUTWAY_BIN_RFC";
    /** GRT Putway-MSA Bin — scan crate (IM_USER, IM_PLANT, IM_CRATE → EX_RETURN, EX_QTY, EX_CRATE). */
    public static String ZWM_GRT_PUTWAY_CRATE_RFC = "ZWM_GRT_PUTWAY_CRATE_RFC";
    /** GRT Putway-MSA Bin — save (IM_WERKS, IM_CRATE, IM_LGPLA, IM_USER → EX_RETURN). */
    public static String ZWM_RFC_GRT_PUTWAY_POST = "ZWM_RFC_GRT_PUTWAY_POST";
    /** MSA Crate Putway — save (IM_USER, IM_PLANT, IM_EBELN, IM_BIN, IM_CRATE → EX_RETURN). */
    public static String ZWM_CRATE_PICKING_SAVE_RFC = "ZWM_CRATE_PICKING_SAVE_RFC";
    /** Crate Putway — scan crate validate (IM_USER, IM_PLANT, IM_CRATE) → EX_RETURN. */
    public static String ZWM_CRATE_STK_VALIDATE = "ZWM_CRATE_STK_VALIDATE";
    /** Crate Putway — scan bin validate (IM_USER, IM_PLANT, IM_BIN) → EX_RETURN. */
    public static String ZWM_BIN_STK_VALIDATE = "ZWM_BIN_STK_VALIDATE";
    /** Store V11 to MSA Putaway — validate bin (IM_USER, IM_PLANT, IM_BIN → EX_RETURN). */
    public static String ZWM_SAMPLE_BIN_VAL = "ZWM_SAMPLE_BIN_VAL";
    /** Store V11 to MSA Putaway — validate crate (IM_USER, IM_PLANT, IM_CRATE → EX_RETURN). */
    public static String ZWM_SAMPLE_CRATE_VAL = "ZWM_SAMPLE_CRATE_VAL";
    /** Store V11 to MSA Putaway — validate article EAN (IM_USER, IM_EAN11 → EX_RETURN, EX_ART). */
    public static String ZWM_SAMPLE_ART_VAL = "ZWM_SAMPLE_ART_VAL";
    /** Store V11 to MSA Putaway — save (IM_USER, IM_PLANT, IM_BIN → EX_RETURN). */
    public static String ZWM_SAPMLE_V11_H01_SAVE_RFC = "ZWM_SAPMLE_V11_H01_SAVE_RFC";
    /** Store V11 to MSA Putaway — save (IM_USER, IM_PLANT, IM_BIN, IM_CRATE, IM_FILE, ET_DATA[EAN11, MATNR, MENGE] → EX_RETURN). */
    public static String ZWM_SAPMLE_PUTWAY_V11_H01 = "ZWM_SAPMLE_PUTWAY_V11_H01";
    /** HO Picking From MSA To (Smpl) — Putaway save (IM_USER, IM_PLANT, IM_BIN, IM_CRATE, ET_DATA[EAN11, MATNR, MENGE] → EX_RETURN). */
    public static String ZWM_SAPMLE_PICKING_H01_V11 = "ZWM_SAPMLE_PICKING_H01_V11";
    /** RePutway save (IM_USER, IM_PLANT, IM_BIN, IM_CRATE, IM_FILE, ET_DATA[EAN11, MATNR, MENGE] → EX_RETURN). */
    public static String ZWM_SAPMLE_RE_PUTWAY_V11_H01 = "ZWM_SAPMLE_RE_PUTWAY_V11_H01";
    /** Crate Putway — save crate to bin (IM_USER, IM_PLANT, IM_CRATE, IM_BIN) → EX_RETURN. */
    public static String ZWM_CRATE_STK_PUT_BIN_RFC = "ZWM_CRATE_STK_PUT_BIN_RFC";
    public static String ZWM_SAVE_PAL_CRATE = "ZWM_SAVE_PAL_CRATE";

    public static String ZWM_PALATE_RECEIVE = "ZWM_PALATE_RECEIVE";
    public static String ZWM_EXTERNAL_HU_VALIDATE = "ZWM_EXTERNAL_HU_VALIDATE";
    public static String ZWM_ACTUAL_HU_SAVE = "ZWM_ACTUAL_HU_SAVE";
    /** Inbound → Excess HU Save — scan HU (IM_WERKS, IM_HU → EX_RETURN). */
    public static String ZINV_STORE_ACCESS = "ZINV_STORE_ACCESS";
    /** Inbound → Store Short HU Movement — get HU list (IM_PLANT, IM_INVOICE → EX_RETURN, ET_HU[HU]). */
    public static String ZINV_GET_HU_LIST = "ZINV_GET_HU_LIST";
    /** Inbound → Store Short HU Movement — SAVE / post HU to 0003 (IM_HU, IM_STORE, IM_INVOICE → EX_RETURN). */
    public static String ZINV_POST_HU_0003 = "ZINV_POST_HU_0003";
    /** Inward → V01 HU TRF PRINT — get HU (IM_USER, IM_PLANT, IM_PO, IM_CRATE → EX_RETURN, EX_HU). */
    public static String ZWM_V01_HUTRF_RFC = "ZWM_V01_HUTRF_RFC";
    /** MSA & V01 Picklist Picking — V01-HU picklist numbers (IM_USER, IM_PLANT → EX_RETURN, ET_PICKLIST.PICK_NO). */
    public static String ZWM_V01_GET_PICKLIST = "ZWM_V01_GET_PICKLIST";
    /** V01 HU sorting — scan HU (IM_USER, IM_PLANT, IM_PICKLIST, IM_HU → EX_RETURN, ET_DATA). */
    public static String ZWM_V01_HU_GET_RFC = "ZWM_V01_HU_GET_RFC";
    /** V01 HU sorting — validate MSA bin (IM_USER, IM_PLANT, IM_LGPLA → EX_RETURN). */
    public static String ZWM_V01_MSA_BIN_VALIDATE = "ZWM_V01_MSA_BIN_VALIDATE";
    /** V01 HU sorting — save (IM_USER, IM_PLANT, IM_MSA_BIN, IM_HU, IM_PICKLIST, ET_DATA → EX_RETURN). */
    public static String ZWM_V01_SAVE_RFC = "ZWM_V01_SAVE_RFC";
    /** Outward → GRT HU Creation Print — validate D. Plant (IM_PLANT → EX_RETURN). */
    public static String ZWM_GRT_PLANT_VALIDATE = "ZWM_GRT_PLANT_VALIDATE";
    /** Outward → GRT HU Creation Print — validate HU (IM_HU → EX_RETURN). */
    public static String ZWM_GRT_HU_VALIDATE = "ZWM_GRT_HU_VALIDATE";
    /** Outward → GRT HU Creation Print — save (IM_USER, IM_EXIDV, IM_SWERKS, IM_DWERKS → EX_RETURN, EX_HU). */
    public static String ZWM_GRT_STORE_HU = "ZWM_GRT_STORE_HU";
    /** Outward → GRT Pallet HU Picking — picklists (IM_USER, IM_PLANT, IM_DESKTOP → EX_RETURN, ET_PICKLIST). */
    public static String ZWM_GRT_HU_GET_PICKIST = "ZWM_GRT_HU_GET_PICKIST";
    /** Outward → GRT Pallet HU Picking — picklist details (IM_USER, IM_PLANT, IM_PICKLIST → EX_RETURN, ET_DATA). */
    public static String ZWM_GRT_HU_PICK_DET = "ZWM_GRT_HU_PICK_DET";
    /** Outward → GRT Pallet HU Picking — validate pallet (IM_USER, IM_PLANT, IM_PALETTE → EX_RETURN). */
    public static String ZWM_GRT_HU_PAL_VAL = "ZWM_GRT_HU_PAL_VAL";
    /** Outward → GRT Pallet HU Picking — validate bin (IM_USER, IM_PLANT, IM_BIN → EX_RETURN). */
    public static String ZWM_GRT_HU_BIN_VAL = "ZWM_GRT_HU_BIN_VAL";
    /** Outward → GRT Pallet HU Picking — validate HU (IM_USER, IM_PLANT, IM_HU → EX_RETURN). */
    public static String ZWM_GRT_HU_VAL = "ZWM_GRT_HU_VAL";
    /** Outward → GRT Pallet HU Picking — save HU (IM_USER, IM_HU, IM_PLANT → EX_RETURN). */
    public static String ZWM_GRT_HU_SAVE = "ZWM_GRT_HU_SAVE";

    public static String ZWM_BIN_VALIDATION_PUT = "ZWM_BIN_VALIDATION_PUT";
    public static String ZWM_HU_VALIDATION_PUT = "ZWM_HU_VALIDATION_PUT";

    /** Inventory → Scan Hu (Article) — HU scan (IM_HU, IM_USER, IM_PLANT) → ET_ERROR, ET_ATICLES, ET_EAN. */
    public static String ZWM_SCAN_HU = "ZWM_SCAN_HU";
    /** Inventory → Scan Hu (Article) — save (IM_USER, IM_PLANT, IM_HU, IM_ARTICLES) → ET_ERROR. */
    public static String ZWM_SAVE_HU = "ZWM_SAVE_HU";

    public static String ZWM_PICKLIST_PPPN = "ZWM_PICKLIST_PPPN";
    public static String ZWM_PICK_SAVE_RFC = "ZWM_PICK_SAVE_RFC";

    public static String ZWM_USER_AUTHORITY_CHECK = "ZWM_USER_AUTHORITY_CHECK";
    /** App update check — IV_APP_NAME=ANDROID_HHT → EV_APP_NAME / EV_APP_VERSION / EV_APP_URL */
    public static String ZGET_VENDOR_HU_DATA_RFC = "ZGET_VENDOR_HU_DATA_RFC";
    public static String ZWM_INV_GRC_VALIDATION = "ZWM_INV_GRC_VALIDATION";
    public static String ZWM_INV_GRC_HUB_SAVE = "ZWM_INV_GRC_HUB_SAVE";

    public static String ZHUB_HU_VALIDATION_RFC = "ZHUB_HU_VALIDATION_RFC";
    public static String ZDIS_HU_DC_HUB_PRO_RFC = "ZDIS_HU_DC_HUB_PRO_RFC";

    // ── HUB: HU Stock Review at Hub ─────────────────────────────────────────
    public static String ZWM_HU_STOCK_REV_RFC = "ZWM_HU_STOCK_REV_RFC";

    // ── HUB: HU Picking at Hub ──────────────────────────────────────────────
    public static String ZWM_HUB_HU_PICKING_RFC = "ZWM_HUB_HU_PICKING_RFC";

    // ── HUB: HU Putway at Hub ───────────────────────────────────────────────
    public static String ZWM_HUB_HU_PUTWAY_RFC = "ZWM_HUB_HU_PUTWAY_RFC";

    public static String ZWM_PTL_GET_ZONE = "ZWM_PTL_GET_ZONE";
    public static String ZWM_GET_MSA_SECTION_LIST = "ZWM_GET_MSA_SECTION_LIST";
    public static String ZGRT_PICK_GET_TO_LIST_PTL = "ZGRT_PICK_GET_TO_LIST_PTL";
    public static String ZGRT_PICK_GET_TO_LIST_PTL_V2 = "ZGRT_PICK_GET_TO_LIST_PTL_V2";
    public static String ZWM_PTL_GET_TO_DETAILS = "ZWM_PTL_GET_TO_DETAILS";
    public static String ZWM_PTL_PALETTE_VALIDATE = "ZWM_PTL_PALETTE_VALIDATE";
    public static String ZWM_PTL_CRATE_VALIDATE = "ZWM_PTL_CRATE_VALIDATE";
    public static String ZWM_PTL_BIN_VALIDATE = "ZWM_PTL_BIN_VALIDATE";
    public static String ZWM_PTL_MSA_CRATE_VALIDATE = "ZWM_PTL_MSA_CRATE_VALIDATE";
    public static String ZWM_PTL_MSA_CRATE_VALIDATE_V2 = "ZWM_PTL_MSA_CRATE_VALIDATE_V2";
    public static String ZWM_PTL_V06_V09 = "ZWM_PTL_V06_V09";

    public static String ZWM_PTL_FLOOR_STAGING_RFC = "ZWM_PTL_FLOOR_STAGING_RFC";
    public static String ZWM_PTL_FLOOR_RECEIVING_RFC = "ZWM_PTL_FLOOR_RECEIVING_RFC";
    public static String ZWM_PTL_STORE_STAGING_RFC = "ZWM_PTL_STORE_STAGING_RFC";

    public static String    ZWM_PTL_ZONE_REC = "ZWM_PTL_ZONE_REC";

    public static String ZWM_PTL_VALIDATE_STORE = "ZWM_PTL_VALIDATE_STORE";
    public static String ZWM_PTL_VALIDATE_HU = "ZWM_PTL_VALIDATE_HU";

    public static String ZWM_PTL_HU_VALIDATE_CLOSE = "ZWM_PTL_HU_VALIDATE_CLOSE";
    public static String ZWM_PTL_TVS_HU_PRINT = "ZWM_PTL_TVS_HU_PRINT";
    public static String ZWM_PTL_TVS_HU_PRINT_2 = "ZWM_PTL_TVS_HU_PRINT_2";

    public static String ZWM_PTL_ZONE_CRATE_VALIDATE = "ZWM_PTL_ZONE_CRATE_VALIDATE";
    public static String ZWM_PTL_ZONE_HU_VALIDATE = "ZWM_PTL_ZONE_HU_VALIDATE";

    // PTL — Article Putway Store Wise (FLR Station based flow, redesign 2026-05-09)
    // Step 1: validate the scanned FLR Station; SAP returns the HUB to display.
    public static String ZWM_PTL_STATION_VALIDATE = "ZWM_PTL_STATION_VALIDATE";
    // Step 2: validate scanned crate against the FLR Station + HUB; SAP returns
    //         ET_DATA (article/store/floor rows) and ET_EAN_DATA (barcodes).
    public static String ZWM_PTL_STATION_CRATE_VALIDATE = "ZWM_PTL_STATION_CRATE_VALIDATE";

    public static String ZWM_PTL_FLR_STG_PAL_VALIDAT_V2 = "ZWM_PTL_FLR_STG_PAL_VALIDAT_V2";
    public static String ZWM_PTL_FLR_STG_CRT_VALID_V2 = "ZWM_PTL_FLR_STG_CRT_VALID_V2";
    public static String ZGRT_PICK_GET_TO_LIST_PTL_V3 = "ZGRT_PICK_GET_TO_LIST_PTL_V3";
    public static String ZWM_PTL_CRATE_VALIDATE_V2 = "ZWM_PTL_CRATE_VALIDATE_V2";

    public static String ZPTL_GET_DATA_FROM_BIN_RFC = "ZPTL_GET_DATA_FROM_BIN_RFC";
    public static String ZWM_PTL_BIN_VALIDATE_V3 = "ZWM_PTL_BIN_VALIDATE_V3";
    public static String ZWM_PTL_MSA_CRATE_VALIDATE_V3 = "ZWM_PTL_MSA_CRATE_VALIDATE_V3";
    public static String ZWM_PTL_FLR_STG_PAL_VALIDAT_V3 = "ZWM_PTL_FLR_STG_PAL_VALIDAT_V3";
    public static String ZWM_PTL_FLR_STG_CRT_VALID_V3 = "ZWM_PTL_FLR_STG_CRT_VALID_V3";
    public static String ZPTL_FLR_TAG_BIN_VAL_RFC_V3 = "ZPTL_FLR_TAG_BIN_VAL_RFC_V3";
    public static String ZPTL_PLT_VALIDATE_BIN_TAG_RFC = "ZPTL_PLT_VALIDATE_BIN_TAG_RFC";
    public static String ZPTL_GF_SEC_RFC_V3 = "ZPTL_GF_SEC_RFC_V3";
    public static String ZWM_PTL_FLOOR_RECEIVING_RFC_V3 = "ZWM_PTL_FLOOR_RECEIVING_RFC_V3";
    public static String ZPTL_STN_LIST_RCV_AT_HUBSTN_V3 = "ZPTL_STN_LIST_RCV_AT_HUBSTN_V3";
    public static String ZPTL_PLT_RCV_AT_HUBSTN_RFC = "ZPTL_PLT_RCV_AT_HUBSTN_RFC";
    public static String ZWM_PTL_HUBSTN_DATA_RFC_V3 = "ZWM_PTL_HUBSTN_DATA_RFC_V3";
    public static String ZWM_PTL_CRT_TAG_VAL_RFC_V3 = "ZWM_PTL_CRT_TAG_VAL_RFC_V3";
    public static String ZWM_PTL_CRATE_VALIDATE_V3 = "ZWM_PTL_CRATE_VALIDATE_V3";
    public static String ZWM_PTL_SZ_PALATE_VALIDATE_V3 = "ZWM_PTL_SZ_PALATE_VALIDATE_V3";
    public static String ZWM_PTL_MZ_SART_HUBCRT_VALI_V3 = "ZWM_PTL_MZ_SART_HUBCRT_VALI_V3";
    public static String ZWM_PTL_GET_ZONE_STATION_V3 = "ZWM_PTL_GET_ZONE_STATION_V3";
    public static String ZWM_PTL_VALIDATE_STORE_V3 = "ZWM_PTL_VALIDATE_STORE_V3";
    public static String ZWM_PTL_VALIDATE_HU_V3 = "ZWM_PTL_VALIDATE_HU_V3";
    public static String ZWM_PTL_PLT_VAL_AT_ZONE_FL = "ZWM_PTL_PLT_VAL_AT_ZONE_FL";
    public static String ZWM_PTL_PLT_REC_AT_ZONE_FL = "ZWM_PTL_PLT_REC_AT_ZONE_FL";
    public static String ZWM_PTL_PLT_REC_AT_ZONE_SRT_V3 = "ZWM_PTL_PLT_REC_AT_ZONE_SRT_V3";
    public static String ZGRT_PICK_GET_PICK_DATA_V4 = "ZGRT_PICK_GET_PICK_DATA_V4";
    public static String ZWM_PTL_CRATE_VALIDATE_V4 = "ZWM_PTL_CRATE_VALIDATE_V4";
    public static String ZWM_PTL_MSA_CRATE_VALIDATE_V4 = "ZWM_PTL_MSA_CRATE_VALIDATE_V4";
    /** PTL short crate / empty bin (IM_USER, IM_PLANT, IM_BIN, IM_PICKLIST); export ES_RETURN + table ZWM_PTL_NEW_SHORT_CRATE_RFC (TANUM, MESSAGE...). */
    public static String ZWM_PTL_NEW_SHORT_CRATE_RFC = "ZWM_PTL_NEW_SHORT_CRATE_RFC";
    public static String ZWM_PTL_PLT_REC_AT_ZONE_SRT_V4 = "ZWM_PTL_PLT_REC_AT_ZONE_SRT_V4";
    public static String ZWM_PTL_ZONE_CRATE_VALIDATE_V3 = "ZWM_PTL_ZONE_CRATE_VALIDATE_V3";
    public static String ZWM_PTL_ZONE_HU_VALIDATE_V3 = "ZWM_PTL_ZONE_HU_VALIDATE_V3";
    /** Import table on {@link #ZWM_PTL_ZONE_HU_VALIDATE_V3} — line type {@code ZWM_PTL_MSA_CRATE_ST}. */
    public static String ZWM_PTL_ZONE_HU_VALIDATE_V3_TABLE = "IT_DATA";
    /** PTL HU Packing & Weighing — scan HU validate (IM_USER, IM_WERKS, IM_HU); export EX_DATA (ZWM_PTL_MSA_CRATE_TT row). */
    public static String ZWM_PTL_HUPACKING_HU_VALIDATE = "ZWM_PTL_HUPACKING_HU_VALIDATE";
    /** PTL HU Packing & Weighing — persist weight (IM_USER, IM_WERKS, IM_HU, IM_WEIGHT). */
    public static String ZWM_PTL_HUPACKING_HU_SAVE = "ZWM_PTL_HUPACKING_HU_SAVE";
    /** PTL V60/V61 — pallet validate (IM_USER, IM_PLANT, IM_PALETTE). */
    public static String ZWM_PTL_PALATE_V60_V61 = "ZWM_PTL_PALATE_V60_V61";
    /** Packed HU PND TRF Floor DCLA — scan HU validate (IM_USER, IM_PLANT, IM_HU); export ES_HUB, ES_STORE, EX_RETURN. */
    public static String ZWM_PTL_HU_V6LIDATE_RFC = "ZWM_PTL_HU_V6LIDATE_RFC";
    /** PTL V60/V61 — Packed HU PND TRF Floor DCLA save (IM_USER, IM_PLANT, IM_PALETTE, IM_HU)
     *  → EX_HUB, EX_STORE, EX_PALETTE_CNT, EX_RETURN. */
    public static String ZWM_PTL_HU_V60_V61 = "ZWM_PTL_HU_V60_V61";
    /** PTL V61/V62 — Floor DCLA (IM_USER, IM_PLANT, IM_PALETTE) → EX_HUB, EX_STORE, EX_PALETTE_CNT, EX_RETURN. */
    public static String ZWM_PTL_HU_V61_V62 = "ZWM_PTL_HU_V61_V62";
    /** PTL V62/V63 — Ground floor DCLA (IM_USER, IM_PLANT, IM_PALETTE) → EX_HUB, EX_STORE, EX_PALETTE_CNT, EX_RETURN. */
    public static String ZWM_PTL_HU_V62_V63 = "ZWM_PTL_HU_V62_V63";
    /** PTL V63/V64 — PND Lorry Loading Staging (IM_USER, IM_PLANT, IM_PALETTE) → EX_HUB, EX_STORE, EX_PALETTE_CNT, EX_RETURN. */
    public static String ZWM_PTL_HU_V63_V64 = "ZWM_PTL_HU_V63_V64";
    /** PTL V64/V65 — Lorry Loading Processing (IM_USER, IM_PLANT, IM_PALETTE) → EX_HUB, EX_STORE, EX_PALETTE_CNT, EX_RETURN. */
    public static String ZWM_PTL_HU_V64_V65 = "ZWM_PTL_HU_V64_V65";
    /** PTL-GRT Floor HUB Wise Crate Tag — scan HUB validate (IM_USER, IM_PLANT, IM_HUB) → EX_RETURN. */
    public static String ZWM_PTL_GRT_HUB_VALIDATE = "ZWM_PTL_GRT_HUB_VLDT";
    /** PTL-GRT Floor HUB Wise Crate Tag — scan crate validate (IM_USER, IM_PLANT, IM_FLOOR, IM_HUB, IM_CRATE, IM_ZONE) → EX_RETURN. */
    public static String ZWM_PTL_GRT_HUB_CRATE_VALIDATE = "ZWM_PTL_GRT_HUB_CRATE_VLDT";
    /** PTL-GRT Hub Sorting — MSA crate validate (IM_USER, IM_WERKS, IM_CRATE) → EX_RETURN, ET_DATA, ET_EAN_DATA. */
    public static String ZWM_PTL_GRT_MSA_CRATE_VALIDATE = "ZWM_PTL_GRT_MSA_CRATE_VALIDATE";
    /** PTL-GRT Hub Sorting — tag crate at HUB (IM_USER, IM_WERKS, IM_SOURCE_CRATE, IT_DATA) → EX_RETURN. */
    public static String ZWM_PTL_HUB_ARTICLE_TAG_CRATE = "ZWM_PTL_HUB_ARTICLE_TAG_CRATE";
    /** PTL-GRT Hub Sorting — save cached crate details (IM_USER, IM_WERKS, IM_CRATE, IM_MSA_CRATE, IM_NATURE, IT_DATA/ZECOM_CANCEL_QC_PUTAWAY_ST) → EX_RETURN. */
    public static String ZGRTRET_SAVE_CRATE_DETAILS = "ZGRTRET_SAVE_CRATE_DETAILS";
    /** PTL-GRT Hub Sorting — EMPTY button short close (IM_USER, IM_PLANT, IM_MSA_CRATE) → EX_RETURN. */
    public static String ZMM_V24_SHORT_CL_RFC = "ZMM_V24_SHORT_CL_RFC";
    /** PTL-GRT HUB HU/Crate Closed — close crate (IM_USER, IM_PLANT, IM_FLOOR, IM_CRATE) → EX_RETURN. */
    public static String ZWM_PTL_GRT_CRATE_CLOSE = "ZWM_PTL_GRT_CRATE_CLOSE";
    /** PTL-GRT Palette Tag With Crate — validate palette (IM_USER, IM_PALETTE, IM_PLANT, IM_FLOOR) → EX_RETURN. */
    public static String ZWM_PTL_GRT_HUB_PALLATE_VALIDA = "ZWM_PTL_GRT_HUB_PALLATE_VALIDA";
    /** PTL-GRT Palette Tag With Crate — tag crate to palette (IM_USER, IM_WERKS, IM_FLOOR, IM_CRATE, IM_PALETTE) → EX_RETURN. */
    public static String ZWM_PTL_GRT_HUB_CRATE_PAL_TAG = "ZWM_PTL_GRT_HUB_CRATE_PAL_TAG";
    public static String ZSTORE_DISCOUNT_GET_EAN_DATA = "ZSTORE_DISCOUNT_GET_EAN_DATA";
    public static String ZSTORE_DISCOUNT_SAVE_EAN_DATA = "ZSTORE_DISCOUNT_SAVE_EAN_DATA";
    public static String ZSDC_DIRECT_FLR_RFC = "ZSDC_DIRECT_FLR_RFC";
    public static String ZSDC_DIRECT_ART_VAL_BARCOD_RFC = "ZSDC_DIRECT_ART_VAL_BARCOD_RFC";
    /** Article Transfer (V01 To 0001 / V01 To 0008) — HU validate (IM_USER, IM_PLANT, IM_HU → EX_RETURN, EX_HU, ET_HU_ART_DATA, ET_EAN_ART_DATA). */
    public static String ZSDC_DIRECT_HU_VALIDATE_RFC = "ZSDC_DIRECT_HU_VALIDATE_RFC";
    /** Article Transfer (V01 To 0001) — barcode validate (IM_USER, IM_STORE_CODE, IM_BARCODE, IM_HU → EX_RETURN, EX_BARCODE). */
    public static String ZSDC_DIRECT_ARTICLE_VAL_RFC = "ZSDC_DIRECT_ARTICLE_VAL_RFC";
    /** Article Transfer (V01 To 0001) — save (IM_USER, IM_STORE_CODE, IM_HU, IM_CHK, ET_DATA). */
    public static String ZSDC_DIRECT_ART_V01_0001_RFC = "ZSDC_DIRECT_ART_V01_0001_RFC";
    /** Article Transfer (V01 To 0008) — save (IM_USER, IM_STORE_CODE, IM_HU, ET_DATA). */
    public static String ZSDC_DIRECT_ART_V01_0008_RFC = "ZSDC_DIRECT_ART_V01_0008_RFC";
    /** Article Transfer (0008 To 0001) — barcode validate (IM_WERKS, IM_BARCODE → EX_RETURN, EX_DATA/ZSDC_BARCODE_TT). */
    public static String ZSDC_DIRECT_BARCODE_VAL_RFC = "ZSDC_DIRECT_BARCODE_VAL_RFC";
    /** Article Transfer (0008 To 0001) — save (IM_WERKS, IT_BARCODE/ZSDC_BCODE_TT → EX_RETURN). */
    public static String ZSDC_DIRECT_0008_0001_RFC = "ZSDC_DIRECT_0008_0001_RFC";
    public static String ZSDC_DIRECT_ART_VAL1_SAVE1_RFC = "ZSDC_DIRECT_ART_VAL1_SAVE1_RFC";
    public static String ARTICLE_LOOKUP_URL = "https://sap-api.v2retail.net/api/article-lookup";
    public static String ZBIN_GRT_HU_VALIDATION = "ZBIN_GRT_HU_VALIDATION";
    public static String ZBIN_GRT_PICKLIST_VALIDATION = "ZBIN_GRT_PICKLIST_VALIDATION";
    public static String ZBIN_GRT_BIN_DATA = "ZBIN_GRT_BIN_DATA";
    public static String ZBIN_GRT_DATA_SAVE = "ZBIN_GRT_DATA_SAVE";
    public static String ZWM_CRATE_IDENTIFIER_RFC = "ZWM_CRATE_IDENTIFIER_RFC";
    public static String ZWM_BIN_IDENTIFIER_RFC = "ZWM_BIN_IDENTIFIER_RFC";
    public static String ZSDC_DIRECT_HU_VAL_RFC = "ZSDC_DIRECT_HU_VAL_RFC";
    public static String ZSDC_DIRECT_SAVE_RFC = "ZSDC_DIRECT_SAVE_RFC";
    public static String ZWM_GET_STOCK_BIN = "ZWM_GET_STOCK_BIN";
    public static String ZWM_GET_STOCK_TAKE_ID = "ZWM_GET_STOCK_TAKE_ID";

    // ── MSA Live Stock Take save RFCs (split per architectural request 2026-05-05) ────
    // SUBMIT button   → Vars.ZWM_STK_ADJ_MSA_BIN     → SAP RFC ZWM_STK_ADJ_MSA_BIN     (normal save with scanned articles)
    // EMPTY BIN button → Vars.ZWM_STK_ADJ_MSA_BIN_EMP → SAP RFC ZWM_STK_ADJ_MSA_BIN_EMP (mark BIN as empty; SAP wrapper that delegates to the original RFC for now)
    // Both RFCs exist on DEV + QA. _EMP must be transported to PROD before stores can use Empty Bin.
    public static String ZWM_STK_ADJ_MSA_BIN     = "ZWM_STK_ADJ_MSA_BIN";
    public static String ZWM_STK_ADJ_MSA_BIN_EMP = "ZWM_STK_ADJ_MSA_BIN_EMP";

    public static String ZWM_LIVE_STOCK_SCANNING = "ZWM_LIVE_STOCK_SCANNING";
    /** CLA Vehicle Loading — transporter dropdown (export ET_TRANSPORT_DET: VENDOR, NAME1). */
    public static String ZWM_TRANSPORTER_DETAILS_RFC = "ZWM_TRANSPORTER_DETAILS_RFC";
    /** CLA Vehicle Loading — hub-wise store list (IM_USER, IM_PLANT, IM_HUB → ET_STORES: PLAN, HUB). */
    public static String ZWM_HUBWISE_STORE_LIST_RFC = "ZWM_HUBWISE_STORE_LIST_RFC";
    /** CLA Vehicle Loading — HU selection on NEXT (→ ET_HULIST: ZHU_UNSCANNED). */
    public static String ZWM_HU_SELECTION_RFC = "ZWM_HU_SELECTION_RFC";
    /** CLA Vehicle Loading — save scanned / removed HU (→ HU_LIST). */
    public static String ZWM_SAVE_SCANNEDHULIST_RFC = "ZWM_SAVE_SCANNEDHULIST_RFC";

    // ── Gate Entry Lot Putaway — Box Putaway to Pallet ─────────────────────────────
    /** Gate Entry Lot Putaway — load open gate entries (IM_USER, IM_WERKS, IM_DOCNO → ET_Data.DOCNO). */
    public static String ZWM_GET_GATE_ENTRY_LIST_RFC = "ZWM_GET_GATE_ENTRY_LIST_RFC";
    /** Gate Entry Lot Putaway — PO + vendor invoice for selected gate entry (IM_USER, IM_GATE, IM_WERKS → ET_Data.VPONO, INVNO). */
    public static String ZWM_GET_GATE_ENTRY_DATA_RFC = "ZWM_GET_GATE_ENTRY_DATA_RFC";
    /** Gate Entry Lot Putaway — validate pallet (IM_USER, IM_GATE, IM_WERKS, IM_PALL). */
    public static String ZWM_GET_GATE_ENTRY_PALLATE_RFC = "ZWM_GET_GATE_ENTRY_PALLATE_RFC";
    /** Gate Entry Lot Putaway — submit box with weight (IM_USER, IM_GATE, IM_WERKS, IM_PALL, IM_BOX, IM_WEIGHT). */
    public static String ZWM_GATE_BOX3N = "ZWM_GATE_BOX3N";
    /** Gate Entry Lot Putaway — complete / save gate entry (IM_USER, IM_GATE, IM_WERKS). */
    public static String ZWM_GATE_SAVE3_N = "ZWM_GATE_SAVE3_N";
    /** Pallet Putaway to BIN — validate pallet (IM_USER, IM_WERKS, IM_PALL). */
    public static String ZWM_GATE_PALLATE_VALIDATE3_N = "ZWM_GATE_PALLATE_VALIDATE3_N";
    /** Pallet Putaway to BIN — validate BIN / putway (IM_USER, IM_WERKS, IM_PALL, IM_BIN). */
    public static String ZWM_GATE_BIN_VALIDATION3_N = "ZWM_GATE_BIN_VALIDATION3_N";

    // ── LOT Picking (Pallet Picking from BIN) ────────────────────────────────────
    /** LOT Picking — load open gate entries (IM_USER, IM_PLANT → ET_DATA.EDOCNO). */
    public static String ZWM_GET_GATE_ENTRY_LIST4_RFC = "ZWM_GET_GATE_ENTRY_LIST4_RFC";
    /** LOT Picking — PO + table for selected gate entry (IM_USER, IM_PLANT, IM_GET → EX_PO, ET_Data). */
    public static String ZWM_GET_GATE_ENTRY_DATA4_RFC = "ZWM_GET_GATE_ENTRY_DATA4_RFC";
    /** LOT Picking — validate BIN before pick (IM_USER, IM_PLANT, IM_GET, IM_BIN). */
    public static String ZWM_GATE_BIN_VALIDATION4_N = "ZWM_GATE_BIN_VALIDATION4_N";
    /** LOT Picking — validate pallet / pick transaction (IM_USER, IM_PLANT, IM_GET, IM_PALETTE, IM_BIN). */
    public static String ZWM_GATE_PALLATE_VALIDATE4_N = "ZWM_GATE_PALLATE_VALIDATE4_N";

    // ── DC Unloading: HU Scanning & Putway to Pallet ─────────────────────────────
    /** DC Unloading — validate scanned HU (IM_USER, IM_PLANT, IM_HU → ET_DATA, EX_RETURN). */
    public static String ZVND_UNLOAD_HU_VALIDATE_RFC = "ZVND_UNLOAD_HU_VALIDATE_RFC";
    /** DC Unloading — validate pallet against HU (IM_USER, IM_PLANT, IM_HU, IM_PALL → EX_RETURN). */
    public static String ZVND_UNLOAD_PALLATE_VALIDATION = "ZVND_UNLOAD_PALLATE_VALIDATION";
    /** DC Unloading — save HU to pallet (IM_USER, IM_PARMS → EX_RETURN). */
    public static String ZVND_UNLOAD_SAVE_RFC = "ZVND_UNLOAD_SAVE_RFC";

    // ── DC Inbound: HU Putway to BIN ─────────────────────────────────────────────
    /** Inbound Putway to BIN — validate destination BIN (IM_USER, IM_PLANT, IM_BIN → EX_RETURN). */
    public static String ZVND_PUTWAY_BIN_VAL_RFC = "ZVND_PUTWAY_BIN_VAL_RFC";
    /** Inbound Putway to BIN — validate palette (IM_USER, IM_PLANT, IM_BIN, IM_PALL → ET_DATA, EX_RETURN). */
    public static String ZVND_PUTWAY_PALETTE_VAL_RFC = "ZVND_PUTWAY_PALETTE_VAL_RFC";
    /** Inbound Putway to BIN — save (IM_USER, IT_DATA: PLANT/LGPLA/PALETTE → EX_RETURN). */
    public static String ZVND_PUTWAY_SAVE_DATA_RFC = "ZVND_PUTWAY_SAVE_DATA_RFC";

    // ── DC Inbound: VND Box Put to BIN ───────────────────────────────────────────
    // Scan HU (client-side) → Scan BIN → ZVND_HU_PUTWAY_BIN_RFC (I_WERKS, I_HU, I_BIN → ES_RETURN).
    /** VND Box Put to BIN — put HU into destination BIN (I_WERKS, I_HU, I_BIN → ES_RETURN BAPIRET2). */
    public static String ZVND_HU_PUTWAY_BIN_RFC = "ZVND_HU_PUTWAY_BIN_RFC";

    // ── DC Inbound: HU Picking from BIN (GateLot2) ────────────────────────────────
    /** HU Picking from BIN — validate picklist (IM_USER, IM_PLANT, IM_PICKLIST → ET_DATA, EX_RETURN). */
    public static String ZVND_GATELOT2_PICKLIST_VAL_RFC = "ZVND_GATELOT2_PICKLIST_VAL_RFC";
    /** HU Picking from BIN — validate BIN (IM_USER, IM_PLANT, IM_PICKLIST, IM_BIN → EX_RETURN). */
    public static String ZVND_GATELOT2_BIN_VAL_RFC = "ZVND_GATELOT2_BIN_VAL_RFC";
    /** HU Picking from BIN — validate palette (IM_USER, IM_PLANT, IM_PICKLIST, IM_BIN, IM_PALL → EX_RETURN). */
    public static String ZVND_GATELOT2_PALETTE_VAL_RFC = "ZVND_GATELOT2_PALETTE_VAL_RFC";
    /** HU Picking from BIN — save pick transaction (IM_USER, IT_DATA → EX_RETURN). */
    public static String ZVND_GATELOT2_SAVE_DATA_RFC = "ZVND_GATELOT2_SAVE_DATA_RFC";

    // ── DC Inbound: PUT01 HU Wise Scanning ───────────────────────────────────────
    /** PUT01 — validate scanned HU (IM_HU, IM_USER, IM_PLANT → Data.ET_DATA, Status). */
    public static String ZVND_PUT01_HU_VAL_RFC = "ZVND_PUT01_HU_VAL_RFC";
    /** PUT01 — save HU scan after validate (IM_USER, IT_DATA → Status). */
    public static String ZVND_PUT01_SAVE_DATA_RFC = "ZVND_PUT01_SAVE_DATA_RFC";

    // ── DC Inbound: HU Print & Putway to Pallet ──────────────────────────────────
    /** HU Print & Putway — validate pallet (IM_USER, IM_PLANT, IM_PALL → EX_RETURN). */
    public static String ZWM_VND_PAL_VALD = "ZWM_VND_PAL_VALD";
    /** HU Print & Putway — validate PO and return boxes (IM_PO → EX_DATA ZTT_PO_HU, EX_RETURN). */
    public static String ZWM_VND_HU_PO_VLDT = "ZWM_VND_HU_PO_VLDT";
    /** HU Print & Putway — print HU for a box (IM_PO, IM_BOX → IM_HU, EX_RETURN). */
    public static String ZWM_VND_HU_PRINT = "ZWM_VND_HU_PRINT";

    // ── DC Inbound: PUT01 HU ART Wise Scanning ───────────────────────────────────
    /** PUT01 ART — validate Vendor HU (IM_HU → EX_RETURN BAPIRET2). */
    public static String ZWM_VND_HU_VAL_RFC = "ZWM_VND_HU_VAL_RFC";
    /** PUT01 ART — validate crate with Vendor HU (same params as ZWM_VALIDATE_CRATE). */
    public static String ZWM_VALIDATE_CRATE_VND_HU = "ZWM_VALIDATE_CRATE_VND_HU";
    /** PUT01 ART — save scan data with Vendor HU (IM_VND_HU + PO fields → EX_RETURN). */
    public static String ZWM_PO_SCAN_DATA_SAVE_VND_HU = "ZWM_PO_SCAN_DATA_SAVE_VND_HU";

    // ── Store Inbound: HU Wise Gate Entry ────────────────────────────────────────
    /** HU Wise Gate Entry — validate invoice before HU scan (IM_WERKS, IM_VBELN → EX_RETURN). */
    public static String ZWM_HU_WISE_INVOICE_VAL = "ZWM_HU_WISE_INVOICE_VAL";
    /** HU Wise Gate Entry — update gate entry per HU scan (IT_GATE_ENTRY → EV_SUBRC, EV_MESSAGE). */
    public static String Z_HU_GATE_ENTRY_UPDATE = "Z_HU_GATE_ENTRY_UPDATE";

    // ── Store: Article Consumption ─────────────────────────────────────────────────
    /** Article Consumption — validate scanned EAN (IV_EAN, IV_WERKS → EV_MATNR, EV_MEINS, EV_QTY, EV_SUBRC, EV_MSG). */
    public static String ZRFC_ART_CONS_VALIDATE_EAN = "ZRFC_ART_CONS_VALIDATE_EAN";
    /** Article Consumption — post scan data (IV_WERKS, IV_LGORT, IV_REF_DOC, IT_SCAN_ITEMS → EV_MBLNR, EV_MJAHR, EV_SUBRC, EV_MSG). */
    public static String ZRFC_ART_CONS_POST = "ZRFC_ART_CONS_POST";
}



