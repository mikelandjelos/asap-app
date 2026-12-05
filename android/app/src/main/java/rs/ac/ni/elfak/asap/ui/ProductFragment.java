package rs.ac.ni.elfak.asap.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.snackbar.Snackbar;
import rs.ac.ni.elfak.asap.MainActivity;
import rs.ac.ni.elfak.asap.OffContribution;
import rs.ac.ni.elfak.asap.R;
import rs.ac.ni.elfak.asap.ScanSession;

/** Product card plus the labelled, ranked results list; every non-product state has its own message (S7c). */
public final class ProductFragment extends Fragment {

    private View stateBlock;
    private View productBlock;
    private View productCard;
    private MaterialButton productLike;
    private MaterialButton productDislike;
    private View progress;
    private ImageView icon;
    private TextView stateTitle;
    private TextView stateMessage;
    private View retry;
    private View contribute;
    private View contributeNote;
    private ImageView image;
    private TextView name;
    private TextView details;
    private Chip theme;
    private TextView description;
    private TextView meta;
    private TextView resultsTitle;
    private TextView resultsSubtitle;
    private LinearLayout resultsList;
    private TextView attribution;
    private final ScanSession.Listener render = state -> render(ProductUiModel.from(state));

    public ProductFragment() {
        super(R.layout.fragment_product);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        stateBlock = view.findViewById(R.id.state_block);
        productBlock = view.findViewById(R.id.product_block);
        productCard = view.findViewById(R.id.product_card);
        productLike = view.findViewById(R.id.product_like);
        productDislike = view.findViewById(R.id.product_dislike);
        progress = view.findViewById(R.id.state_progress);
        icon = view.findViewById(R.id.state_icon);
        stateTitle = view.findViewById(R.id.state_title);
        stateMessage = view.findViewById(R.id.state_message);
        retry = view.findViewById(R.id.state_retry);
        contribute = view.findViewById(R.id.state_contribute);
        contributeNote = view.findViewById(R.id.state_contribute_note);
        image = view.findViewById(R.id.product_image);
        name = view.findViewById(R.id.product_name);
        details = view.findViewById(R.id.product_details);
        theme = view.findViewById(R.id.product_theme);
        description = view.findViewById(R.id.product_description);
        meta = view.findViewById(R.id.product_meta);
        resultsTitle = view.findViewById(R.id.results_title);
        resultsSubtitle = view.findViewById(R.id.results_subtitle);
        resultsList = view.findViewById(R.id.results_list);
        attribution = view.findViewById(R.id.attribution);
        retry.setOnClickListener(v -> session().retry());
        ViewCompat.setAccessibilityHeading(stateTitle, true);
        ViewCompat.setAccessibilityHeading(name, true);
        ViewCompat.setAccessibilityHeading(resultsTitle, true);
    }

    @Override
    public void onStart() {
        super.onStart();
        session().addListener(render);
    }

    @Override
    public void onStop() {
        session().removeListener(render);
        super.onStop();
    }

    private ScanSession session() {
        return ((MainActivity) requireActivity()).session();
    }

    private void render(ProductUiModel m) {
        boolean product = m.screen == ProductUiModel.Screen.PRODUCT || m.screen == ProductUiModel.Screen.SEARCH_RESULTS;
        productBlock.setVisibility(product ? View.VISIBLE : View.GONE);
        stateBlock.setVisibility(product ? View.GONE : View.VISIBLE);
        if (product) {
            renderProduct(m);
        } else {
            renderState(m);
        }
    }

    private void renderState(ProductUiModel m) {
        boolean loading = m.screen == ProductUiModel.Screen.LOADING;
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        icon.setVisibility(loading ? View.GONE : View.VISIBLE);
        retry.setVisibility(m.retry ? View.VISIBLE : View.GONE);
        String addUrl = m.screen == ProductUiModel.Screen.NOT_FOUND
                ? OffContribution.addUrl(m.barcode, session().lastFormat()) : null;
        contribute.setVisibility(addUrl == null ? View.GONE : View.VISIBLE);
        contributeNote.setVisibility(addUrl == null ? View.GONE : View.VISIBLE);
        contribute.setOnClickListener(addUrl == null ? null : v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(addUrl)));
            } catch (ActivityNotFoundException e) {
                Snackbar.make(v, R.string.contribute_no_browser, Snackbar.LENGTH_LONG).show();
            }
        });
        switch (m.screen) {
            case LOADING:
                if (getView() != null) {
                    getView().scrollTo(0, 0);
                }
                if (m.query != null) {
                    set(getString(R.string.search_loading_title), getString(R.string.search_quoted, m.query), R.drawable.ic_product);
                } else {
                    set(R.string.state_loading_title, getString(R.string.state_loading_message, m.barcode), R.drawable.ic_product);
                }
                break;
            case SEARCH_EMPTY:
                set(getString(R.string.search_empty_title, m.query), getString(R.string.search_empty_message), R.drawable.ic_search_off);
                break;
            case NOT_FOUND:
                set(R.string.state_not_found_title, getString(R.string.state_not_found_message, m.barcode), R.drawable.ic_search_off);
                break;
            case UNAVAILABLE:
                set(R.string.state_unavailable_title, getString(R.string.state_unavailable_message, m.barcode), R.drawable.ic_cloud_off);
                break;
            case OFFLINE:
                set(R.string.state_offline_title, getString(R.string.state_offline_message), R.drawable.ic_cloud_off);
                break;
            case SERVER_ERROR:
                set(R.string.state_server_title, getString(R.string.state_server_message, m.httpStatus), R.drawable.ic_cloud_off);
                break;
            case INVALID_RESPONSE:
                set(R.string.state_invalid_title, getString(R.string.state_invalid_message), R.drawable.ic_cloud_off);
                break;
            default:
                set(R.string.state_none_title, getString(R.string.state_none_message), R.drawable.ic_scan);
        }
    }

    private void set(int title, String message, int iconRes) {
        set(getString(title), message, iconRes);
    }

    private void set(CharSequence title, String message, int iconRes) {
        stateTitle.setText(title);
        stateMessage.setText(message);
        icon.setImageResource(iconRes);
    }

    private void renderProduct(ProductUiModel m) {
        boolean search = m.screen == ProductUiModel.Screen.SEARCH_RESULTS;
        productCard.setVisibility(search ? View.GONE : View.VISIBLE);
        attribution.setText(m.attribution);
        if (search) {
            if (getView() != null) {
                getView().scrollTo(0, 0);
            }
            resultsTitle.setText(getString(R.string.search_results_title, m.query));
            resultsSubtitle.setText(R.string.search_results_subtitle);
            renderRows(m);
            return;
        }
        name.setText(m.name);
        bindRating(productLike, productDislike, m.productId, m.name);
        ImageLoader.get().load(m.imageUrl, image, R.drawable.ic_image_placeholder);
        showOrHide(details, m.details);
        showOrHide(description, m.description);
        theme.setText(m.theme);
        theme.setContentDescription(getString(R.string.theme_description, m.theme));
        meta.setText(getString(R.string.product_meta, m.barcode, m.source));
        switch (m.resultsKind) {
            case PERSONAL:
                resultsTitle.setText(R.string.mode_personal);
                resultsSubtitle.setText(getResources().getQuantityString(
                        R.plurals.results_personal_subtitle, m.historyUsed, m.historyUsed));
                break;
            case SIMILAR:
                resultsTitle.setText(R.string.mode_similar);
                resultsSubtitle.setText(R.string.results_similar_subtitle);
                break;
            default:
                resultsTitle.setText(R.string.mode_empty);
                resultsSubtitle.setText(R.string.results_empty_subtitle);
        }
        renderRows(m);
    }

    private void renderRows(ProductUiModel m) {
        resultsList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (ProductUiModel.Row row : m.rows) {
            View item = inflater.inflate(R.layout.item_result, resultsList, false);
            ((TextView) item.findViewById(R.id.result_rank)).setText(String.valueOf(row.rank));
            ((TextView) item.findViewById(R.id.result_title)).setText(row.title);
            ImageLoader.get().load(row.imageUrl, item.findViewById(R.id.result_image), R.drawable.ic_image_placeholder);
            showOrHide(item.findViewById(R.id.result_subtitle), row.subtitle);
            ((TextView) item.findViewById(R.id.result_theme)).setText(row.theme);
            String reason = reasonText(row);
            showOrHide(item.findViewById(R.id.result_reason), reason);
            String description = getString(R.string.result_description, row.rank, row.title, row.theme);
            item.setContentDescription(reason == null ? description
                    : getString(R.string.result_description_reason, row.rank, row.title, row.theme, reason));
            if (row.barcodeValue != null) {
                item.setOnClickListener(v -> session().open(row.barcodeValue, row.barcodeFormat));
            }
            if (row.productId != null) {
                item.findViewById(R.id.result_rating).setVisibility(View.VISIBLE);
                bindRating(item.findViewById(R.id.result_like), item.findViewById(R.id.result_dislike), row.productId, row.title);
            }
            resultsList.addView(item);
        }
    }

    /** 👍/👎 stored on the device (D-047); tapping the active one again removes the rating. Used by the next request. */
    private void bindRating(MaterialButton like, MaterialButton dislike, String productId, String title) {
        Runnable refresh = () -> {
            String rating = session().history().rating(productId);
            like.setChecked("LIKED".equals(rating));
            dislike.setChecked("DISLIKED".equals(rating));
            like.setIconTint(ColorStateList.valueOf(color(like.isChecked() ? androidx.appcompat.R.attr.colorPrimary
                    : com.google.android.material.R.attr.colorOnSurfaceVariant)));
            dislike.setIconTint(ColorStateList.valueOf(color(dislike.isChecked() ? androidx.appcompat.R.attr.colorError
                    : com.google.android.material.R.attr.colorOnSurfaceVariant)));
            like.setContentDescription(getString(like.isChecked() ? R.string.rating_liked : R.string.rating_like, title));
            dislike.setContentDescription(getString(dislike.isChecked() ? R.string.rating_disliked : R.string.rating_dislike, title));
        };
        like.setOnClickListener(v -> {
            session().history().rate(productId, "LIKED".equals(session().history().rating(productId)) ? null : "LIKED");
            refresh.run();
        });
        dislike.setOnClickListener(v -> {
            session().history().rate(productId, "DISLIKED".equals(session().history().rating(productId)) ? null : "DISLIKED");
            refresh.run();
        });
        refresh.run();
    }

    private int color(int attr) {
        return MaterialColors.getColor(requireView(), attr);
    }

    private String reasonText(ProductUiModel.Row row) {
        if (row.reason == null) {
            return null;
        }
        switch (row.reason) {
            case BECAUSE_YOU_VIEWED:
                return getString(R.string.reason_because_you_viewed, row.reasonProduct);
            case FOR_VARIETY:
                return getString(R.string.reason_for_variety);
            case SAME_THEME:
                return getString(R.string.reason_same_theme);
            default:
                return getString(R.string.reason_similar_to_query);
        }
    }

    private static void showOrHide(View view, String text) {
        TextView tv = (TextView) view;
        tv.setVisibility(text == null ? View.GONE : View.VISIBLE);
        tv.setText(text);
    }
}
