package rs.ac.ni.elfak.asap.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import rs.ac.ni.elfak.asap.MainActivity;
import rs.ac.ni.elfak.asap.ManualBarcode;
import rs.ac.ni.elfak.asap.R;
import rs.ac.ni.elfak.asap.ScanSession;
import rs.ac.ni.elfak.asap.history.HistoryStore;

/** Scan entry point (camera or typed barcode, T-012/S4) plus the five most recent distinct products from the device history. */
public final class ScanFragment extends Fragment {

    private static final int RECENT = 5;
    private TextView status;
    private LinearLayout recentList;
    private TextView recentEmpty;
    private TextInputLayout manualLayout;
    private TextInputEditText manualInput;
    private final ScanSession.Listener refresh = state -> {
        if (state.phase == ScanSession.Phase.LOADED) {
            renderRecent();
        } else if (state.phase == ScanSession.Phase.EMPTY_BARCODE) {
            showStatus(R.string.scan_empty);
        } else if (state.phase == ScanSession.Phase.UNSUPPORTED_BARCODE) {
            showStatus(R.string.scan_unsupported);
        }
    };

    public ScanFragment() {
        super(R.layout.fragment_scan);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        status = view.findViewById(R.id.scan_status);
        recentList = view.findViewById(R.id.recent_list);
        recentEmpty = view.findViewById(R.id.recent_empty);
        MaterialButton scan = view.findViewById(R.id.scan_button);
        scan.setOnClickListener(v -> activity().startScan());
        manualLayout = view.findViewById(R.id.manual_layout);
        manualInput = view.findViewById(R.id.manual_input);
        view.findViewById(R.id.manual_button).setOnClickListener(v -> submitManual());
        manualInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterKey = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_GO || enterKey) {
                submitManual();
                return true;
            }
            return false;
        });
        manualInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                manualLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        renderRecent();
    }

    /**
     * One field for both (T-012/S5c): digits, spaces and dashes are a barcode, validated locally and sent exactly like a
     * scan; anything else is a name search.
     */
    private void submitManual() {
        String input = manualInput.getText() == null ? "" : manualInput.getText().toString();
        if (ManualBarcode.looksLikeBarcode(input)) {
            ManualBarcode.Result r = ManualBarcode.parse(input);
            if (!r.isValid()) {
                manualLayout.setError(getString(errorText(r.error)));
                return;
            }
            finishInput();
            activity().session().open(r.value, r.format);
            return;
        }
        String text = input.trim();
        if (text.isEmpty()) {
            manualLayout.setError(getString(R.string.manual_error_empty));
            return;
        }
        if (text.codePointCount(0, text.length()) < 2) {
            manualLayout.setError(getString(R.string.manual_error_short));
            return;
        }
        finishInput();
        activity().session().search(text);
    }

    private void finishInput() {
        manualLayout.setError(null);
        manualInput.setText(null);
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(manualInput.getWindowToken(), 0);
        }
        manualInput.clearFocus();
        showStatus(0);
    }

    private static int errorText(ManualBarcode.Error error) {
        switch (error) {
            case EMPTY:
                return R.string.manual_error_empty;
            case NOT_DIGITS:
                return R.string.manual_error_digits;
            case INVALID_LENGTH:
                return R.string.manual_error_length;
            default:
                return R.string.manual_error_check;
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        activity().setScanStatusListener(this::showStatus);
        activity().session().addListener(refresh);
    }

    /** Tabs are hidden, not destroyed: refresh Recent when shown again (history may have been cleared). */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            renderRecent();
        }
    }

    @Override
    public void onStop() {
        activity().session().removeListener(refresh);
        activity().setScanStatusListener(null);
        super.onStop();
    }

    private MainActivity activity() {
        return (MainActivity) requireActivity();
    }

    private void showStatus(int messageRes) {
        if (status == null) {
            return;
        }
        status.setVisibility(messageRes == 0 ? View.GONE : View.VISIBLE);
        if (messageRes != 0) {
            status.setText(messageRes);
        }
    }

    private void renderRecent() {
        if (recentList == null) {
            return;
        }
        recentList.removeAllViews();
        List<HistoryStore.Entry> entries = activity().session().history().entries();
        Set<String> seen = new HashSet<>();
        for (HistoryStore.Entry e : entries) {
            if (recentList.getChildCount() == RECENT) {
                break;
            }
            if (!seen.add(e.productId) || e.barcodeValue == null) {
                continue;
            }
            MaterialButton item = new MaterialButton(requireContext(), null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            item.setText(e.brand == null ? e.name : e.name + " · " + e.brand);
            item.setAllCaps(false);
            item.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            item.setMinHeight((int) (48 * getResources().getDisplayMetrics().density));
            item.setContentDescription(getString(R.string.recent_item_description, e.name));
            item.setOnClickListener(v -> activity().session().open(e.barcodeValue, e.barcodeFormat));
            recentList.addView(item, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        recentEmpty.setVisibility(recentList.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
