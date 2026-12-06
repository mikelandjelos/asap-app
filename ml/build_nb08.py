"""Generate notebooks/08_dataset_profile.ipynb: descriptive profile of the catalog (material for the report's dataset
section). Read-only; chooses no parameters, so it has no decision rules."""
import nbformat as nbf

md, code = nbf.v4.new_markdown_cell, nbf.v4.new_code_cell
nb = nbf.v4.new_notebook()
nb.cells = [
    md("# 08 — Dataset profile\n\n"
       "Describes the 40,000-product catalog the system runs on: where it comes from, how much of each source was "
       "eligible and selected, how complete the records are, which languages the packaging is in, how the taxonomy "
       "groups and the product categories (clusters) are distributed, and how fresh the records are. It also restates "
       "the live-lookup probe results of notebook 00. Nothing here selects a parameter; every number is descriptive.\n\n"
       "**Language of the front label** is read from the front-image file name in the export (`front_<lang>`), i.e. "
       "the language the contributor declared for that photo. It is a proxy, not language detection."),
    code("import json, re, time, platform\nfrom collections import Counter\nfrom pathlib import Path\n"
         "import numpy as np, pandas as pd, matplotlib\nmatplotlib.use('Agg')\nimport matplotlib.pyplot as plt\n"
         "ROOT = Path.cwd().parent if Path.cwd().name == 'notebooks' else Path.cwd()\n"
         "OUT = ROOT / 'notebooks/results/08_dataset_profile'; OUT.mkdir(parents=True, exist_ok=True)\n"
         "P = ROOT / 'data/processed'\n"
         "cat = pd.DataFrame([json.loads(l) for l in (P / 'catalog.jsonl').read_text(encoding='utf-8').splitlines()])\n"
         "man = json.loads((ROOT / 'data/catalog_manifest.json').read_text())\n"
         "images = json.loads((P / 'images.json').read_text())\n"
         "clusters = np.load(P / 'cluster_labels.npy'); labels = json.loads((ROOT / 'ml/theme_labels.json').read_text())['labels']\n"
         "assert len(cat) == len(clusters) == man['total']\n"
         "SRC = {'open_food_facts': 'Open Food Facts', 'open_beauty_facts': 'Open Beauty Facts', "
         "'open_pet_food_facts': 'Open Pet Food Facts', 'open_products_facts': 'Open Products Facts'}\n"
         "cat['src'] = cat.source.map(SRC)\n"
         "env = {'python': platform.python_version(), 'pandas': pd.__version__, 'products': len(cat), "
         "'catalog_sha256': man['catalog_sha256'], 'run_utc': time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime())}; env"),
    md("## 1. Sources: eligible, selected, from the region"),
    code("rows = []\nfor s, st in man['stats'].items():\n"
         "    rows.append({'source': SRC[s], 'eligible': st['eligible_unique'], 'taxonomy_groups_total': st['strata_total'],\n"
         "                 'taxonomy_groups_kept': len(st['strata_kept']), 'selected': st['selected'], 'from_region': st['region_selected']})\n"
         "sources = pd.DataFrame(rows).set_index('source')\nsources['selected_share_of_eligible_%'] = (100 * sources.selected / sources.eligible).round(2)\n"
         "sources.loc['Total'] = sources.sum(numeric_only=True); sources.loc['Total', 'selected_share_of_eligible_%'] = round(100 * len(cat) / sources.loc['Total', 'eligible'], 2)\n"
         "sources"),
    md("## 2. Field completeness"),
    code("cat['has_brand'] = cat.brand.str.len() > 0\ncat['has_description'] = cat.description.str.len() > 0\n"
         "cat['has_labels'] = cat.labels.str.len() > 0\ncat['has_image'] = cat.id.isin(images)\n"
         "cat['category_depth'] = cat.categories.map(len)\n"
         "fields = ['has_brand', 'has_description', 'has_labels', 'has_image']\n"
         "completeness = (100 * cat.groupby('src')[fields].mean()).round(1)\ncompleteness.loc['All'] = (100 * cat[fields].mean()).round(1)\n"
         "completeness['OFF completeness score (median)'] = list(cat.groupby('src').completeness.median().round(2)) + [round(cat.completeness.median(), 2)]\n"
         "completeness"),
    code("lengths = pd.DataFrame({'name_chars': cat.name.str.len(), 'description_chars': cat.description.str.len().where(cat.has_description)})\n"
         "lengths.describe(percentiles=[0.5, 0.9]).round(1)"),
    md("## 3. Language of the front label (proxy)"),
    code("def lang(url):\n    m = re.search(r'/front_([a-z]{2})[.]', url or '')\n    return m.group(1) if m else None\n"
         "cat['front_lang'] = cat.id.map(lambda i: lang(images.get(i)))\n"
         "langs = cat.front_lang.value_counts(normalize=True).mul(100).round(1)\n"
         "lang_top = langs.head(12); lang_summary = {'with_image_language': int(cat.front_lang.notna().sum()), 'distinct_languages': int(cat.front_lang.nunique()),\n"
         "    'top': lang_top.to_dict(), 'region_languages_%': round(float(langs.reindex(['sr', 'hr', 'bs', 'sl', 'mk', 'hu', 'ro', 'bg']).fillna(0).sum()), 1)}\n"
         "lang_summary"),
    md("## 4. Taxonomy groups and product categories"),
    code("top_groups = cat.top_category.str.replace('en:', '', regex=False).value_counts().head(15)\n"
         "sizes = pd.Series(Counter(clusters.tolist())).sort_values(ascending=False)\n"
         "cats = pd.DataFrame({'label': [labels[str(c)] for c in sizes.index], 'size': sizes.values})\n"
         "cat_summary = {'k': int(len(sizes)), 'min': int(sizes.min()), 'median': int(sizes.median()), 'max': int(sizes.max()),\n"
         "    'largest': cats.head(10).to_dict('records'), 'smallest': cats.tail(5).to_dict('records'),\n"
         "    'source_mixed_categories': int(sum(cat.groupby(clusters).source.nunique() > 1))}\n"
         "top_groups, cat_summary"),
    md("## 5. Freshness of records"),
    code("year = pd.to_datetime(pd.to_numeric(cat.last_modified_t, errors='coerce'), unit='s').dt.year\n"
         "fresh = year.value_counts().sort_index(); fresh_summary = {'median_year': int(year.median()), 'share_modified_since_2023_%': round(float(100 * (year >= 2023).mean()), 1)}\n"
         "fresh_summary"),
    md("## 6. Live lookup (restated from notebook 00)\nProducts outside the catalog are looked up live. Notebook 00 probed both providers on a small, "
       "hand-picked set; the numbers below are copied from its summary, not re-measured."),
    code("nb00 = json.loads((ROOT / 'notebooks/results/00_source_probes/summary.json').read_text())\nlive = {'completeness': nb00['completeness'], 'latency_ms': nb00['latency_ms']}; live"),
    md("## 7. Figures"),
    code("fig, ax = plt.subplots(2, 2, figsize=(11, 7.5))\n"
         "completeness[fields].drop('All').T.plot.bar(ax=ax[0, 0], rot=0); ax[0, 0].set_ylabel('% of products'); ax[0, 0].set_title('Field completeness by source'); ax[0, 0].legend(fontsize=7)\n"
         "lang_top.plot.bar(ax=ax[0, 1], color='#2e7d32', rot=0); ax[0, 1].set_ylabel('% of products with an image'); ax[0, 1].set_title('Language of the front label')\n"
         "ax[1, 0].hist(sizes.values, bins=30, color='#2e7d32'); ax[1, 0].set_xlabel('products per category'); ax[1, 0].set_ylabel('categories'); ax[1, 0].set_title(f'Category sizes (k = {len(sizes)})')\n"
         "fresh.plot.bar(ax=ax[1, 1], color='#2e7d32'); ax[1, 1].set_xlabel('year of last modification'); ax[1, 1].set_ylabel('products'); ax[1, 1].set_title('Record freshness')\n"
         "fig.tight_layout(); fig.savefig(OUT / 'dataset_profile.png', dpi=130)"),
    md("## 8. Summary"),
    code("sources.to_csv(OUT / 'sources.csv'); completeness.to_csv(OUT / 'completeness.csv'); cats.to_csv(OUT / 'category_sizes.csv', index=False)\n"
         "summary = {'env': env, 'sources': sources.reset_index().to_dict('records'), 'completeness_%': completeness.reset_index().to_dict('records'),\n"
         "           'lengths': lengths.describe(percentiles=[0.5, 0.9]).round(1).to_dict(), 'front_label_language': lang_summary,\n"
         "           'taxonomy_top_groups': top_groups.to_dict(), 'categories': cat_summary, 'freshness': fresh_summary, 'live_lookup_nb00': live}\n"
         "(OUT / 'summary.json').write_text(json.dumps(summary, indent=1, ensure_ascii=False, default=str) + '\\n'); summary['front_label_language'], summary['categories']['median']"),
]
nb.metadata["kernelspec"] = {"name": "python3", "display_name": "Python 3", "language": "python"}
nbf.write(nb, "notebooks/08_dataset_profile.ipynb")
