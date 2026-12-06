# Theme labels review (k=150, after the D-053 re-run)

The category-text fix changed 336 product texts; k-means (same rule, same seed) then produced a different partition. Names were carried by member overlap where a new category shares >= 80 % of its products with one old category and the name is still unique; the other 67 were re-drafted by the assistant from the evidence below and were accepted by the user on 2026-12-06 after a sample check. Source of truth: `ml/theme_labels.json`.

To review: 0, 1, 3, 5, 8, 12, 14, 15, 16, 19, 20, 21, 22, 23, 26, 27, 28, 29, 30, 33, 35, 43, 52, 53, 57, 58, 65, 67, 69, 70, 72, 73, 82, 84, 86, 87, 89, 93, 94, 95, 99, 101, 103, 105, 109, 113, 115, 116, 117, 118, 119, 121, 123, 125, 128, 130, 131, 132, 133, 134, 135, 136, 139, 140, 141, 145, 146

| # | Name | Size | Main leaf categories (share) | Examples | Note |
|---|---|---|---|---|---|
| 0 | Perfumes & eaux de toilette | 134 | Eau de toilette (36%), Perfumes (18%), Women perfumes (14%) | Homme élégant eau de toilett; Miss Dior; Y | **review** (was "Deodorants & perfumes", 81% overlap) |
| 1 | Sweet biscuits & cakes | 522 | Biscuits (40%), Cakes (11%), Chocolate biscuits (7%) | Home cake; Sugar Free Choc Chip Cookies; Wafers | **review** (was "Sweet biscuits & cakes", 58% overlap) |
| 2 | Cat food & treats | 363 | Cat food (94%), Cat biscuits (1%), 猫粮 (1%) | Sélection aux poissons en ge; RC cat food urinary care; Ultima chats stérilisés d'in | carried |
| 3 | Desserts | 240 | Desserts (20%), Frozen desserts (11%), Dairy desserts (10%) | Edelmarzipan; Liegeois de fruits; King classic | **review** (was "Desserts & jellies", 70% overlap) |
| 4 | Colas & soft drinks | 219 | Sweetened beverages (50%), Diet cola soft drink (15%), Diet sodas (5%) | Coca-Cola Zero; Sola isošport; Coca Cola | carried |
| 5 | Shampoos & conditioners | 909 | Shampoos (59%), Shampoo (5%), Hair conditioners (4%) | Black hair shampoo; Shampooing antipelliculaire ; Dry Shampoo | **review** (was "Shampoos", 64% overlap) |
| 6 | Free-range eggs | 65 | Variable-size-eggs-by-batch (100%) | 6 oeufs bio; 12 œufs frais Perrette datés; 10 œufs bio Le Gavot de poul | carried |
| 7 | Toiletries & soaps | 696 | Cosmetic-products (94%), Medicine (2%), Soap (0%) | X-tra fresco; Body Wash; Facial cream | carried |
| 8 | Bacon & pork pâtés | 309 | Pork (7%), Pork Pâtés (6%), Bacon (5%) | Saucisses de Francfort Bio; Filet de bacon fumé; Filet de bacon fumé | **review** (was "Sausages", 31% overlap) |
| 9 | Vitamins & supplements | 492 | Dietary supplements (59%), Vitamins (17%), Dietary Supplements (8%) | Silicium Source Végétale 100; Womens Multivitamin Gummies ; Vitamin D3 | carried |
| 10 | Tapenades & cheese spreads | 317 | Salted spreads (35%), Cheese spreads (13%), Black tapenades (11%) | Tapenade aux olives vertes; K-takeit veggie Bio Brotaufs; Crème de pois chiches | carried |
| 11 | Soups | 223 | Dehydrated soups (38%), Soups (19%), Fish soups (11%) | Dalmatian soup; Suppe mit Rind; Soupe de Poissons | carried |
| 12 | Minced meat & meatballs | 169 | Fresh ground beef steaks (11%), Frozen ground beef preparations (7%), Swedish-style pork and beef meat balls (5%) | Rinder-Hackfleisch; Hirschmedaillons; Emincés en gelée au poulet,  | **review** (was "Fresh meat & home dishes", 44% overlap) |
| 13 | Foie gras | 328 | Whole foies gras from ducks (41%), Whole foies gras (23%), Block of foie gras (17%) | Foie gras d'Oie entier; Bloc de Foie Gras de Canard ; Foie gras de canard entier d | carried |
| 14 | Toothpaste & toothbrushes | 438 | Toothpaste (39%), Toothpastes (35%), Toothbrushes (13%) | Zendium Dentifrice Protectio; Xylitol Toothpaste; Close up denti 75ml red | **review** (was "Toothpaste", 68% overlap) |
| 15 | Coffee, nuts & pantry | 550 | Coffees (10%), Nuts (6%), Spices (4%) | Coffee, whole beans; Pateu vegetal cu masline; Roślinne kawałki o smaku tuń | **review** (was "Dried fruits & pantry", 72% overlap) |
| 16 | Sugars | 400 | Sugars (17%), White sugars (11%), Cane-sugar (9%) | Sucre de canne blond; Azúcar Refinado; white sugar | **review** (was "Sugar & sweeteners", 99% overlap) |
| 17 | Ice creams & sorbets | 477 | Ice creams (37%), Ice cream cones (7%), Ice creams and sorbets (6%) | Bûche de Noël L'Amandière, V; Buche Périgourdine 6 parts; Crème glacée Chocolat morcea | carried |
| 18 | Beers & ciders | 587 | Beers (45%), Craft beers (10%), Non-alcoholic beers (7%) | krapuziner premium lager; Premium Pils; jagdgeselle | carried |
| 19 | Hams | 350 | White hams (32%), Raw-cured-ham (16%), Hams (12%) | HERTA LE BON PARIS Jambon à ; Prosciutto Cotto Di Alta Qua; ALDI Tesoros del Sur Jamón S | **review** (was "Cooked ham", 68% overlap) |
| 20 | Mustard & mayonnaise | 107 | Groceries (87%), Dijon mustards (7%), Filled croissants (3%) | Mayonnaise bocal de 200ml, 1; La moutarde de Dijon; Moutarde de Dijon | **review** (was "Sauces & condiments", 88% overlap) |
| 21 | Salads & ready meals | 679 | Salads (16%), Microwave meals (13%), Pots (2%) | Tuna Salad Quinoa; Salade Snacking Bol Caesar 2; Insalatissime ceci | **review** (was "Salads & ready meals", 50% overlap) |
| 22 | Salty snacks & appetizers | 206 | Appetizers (28%), Salty snacks (12%), Salted peanuts (7%) | Snack day salted chips; Miez Floarea-Soarelui copt ș; Cacahuètes | **review** (was "Salty snacks & appetizers", 63% overlap) |
| 23 | Sauces & condiments | 733 | Groceries (99%), Salsas-de-soja (0%), Tabasco-pepper (0%) | Tomato al Gusto Basilikum; Mayonnaise; Passata di pomodoro | **review** (was "Sauces & condiments", 67% overlap) |
| 24 | Frozen pizza | 372 | Frozen pizzas (35%), Pizzas (8%), Frozen pies (7%) | Pizza aux 3 Fromages Bio; Pizza Maxi Gourmande Fromage; Pizza Fajitas poulet + poivr | carried |
| 25 | Chips & fries | 401 | Potato crisps (29%), Crisps (27%), Corn chips (18%) | Linsen Chips Sweet Chili; Kuorrutetut lohkoperunat val; chio ketchup style chips | carried |
| 26 | Meat substitutes | 294 | Meat analogues (24%), Vegetarian sausages (9%), Prepared meat cuts substitutes (8%) | Veggiegriller; So Fingers; Crousti Panés Tomates, Olive | **review** (was "Meat substitutes", 71% overlap) |
| 27 | Dry cat food | 249 | Dry cat food (51%), Dry pet food (34%), Pet food (5%) | Whiskal Anti-Hairball; Delice au saumon, thon et au; Free Range Chicken Snacks | **review** (was "Dry pet food", 91% overlap) |
| 28 | Sandwiches | 288 | Raw vegetable sandwiches (25%), Toasted ham sandwich topped with grated  (18%), Ham and cheese sandwiches (16%) | Club Jambon Beurre; XXL jambon emmental; Sandwich Pain Suédois - Jamb | **review** (was "Ham & cheese sandwiches", 78% overlap) |
| 29 | Milks & broths | 149 | Cow milks (55%), Liquid chicken broths (10%), Lactose-free milk (8%) | Caldo de cocido; K-Vreau din Romania Lapte de; Lapte de consum semidegresat | **review** (was "Milk & dairy drinks", 58% overlap) |
| 30 | Cleaning supplies & toys | 183 | cleaning-equipment-and-supplies (75%), musical-instruments-and-games-and-toys-a (20%), Cleaning-equipment-and-supplies (3%) | Omo liq jasmin 2,6l 52w; Omo Lessive Liquide Jasmin &; 71025 - Minifigures Series 1 | **review** (was "Laundry liquids & softeners", 79% overlap) |
| 31 | Mineral waters | 263 | Natural mineral waters (37%), Mineral waters (20%), Carbonated mineral waters (10%) | Gazirana prirodna mineralna ; Hydra aloe vera; Keia, Apă Minerală Naturală  | carried |
| 32 | Spices & dressings | 514 | Groceries (98%), Croissants (0%), Croasant (0%) | Fine Salt; Olives ail et Basilic; Pesto Genovese mit Pinienker | carried |
| 33 | Fruit juices | 369 | Fruit juices (24%), Orange juices (11%), Juices and nectars (7%) | Motni jabolčni sok; Pulpy Orange Juice; 100% juice tropic | **review** (was "Fruit juices", 77% overlap) |
| 34 | Protein bars | 282 | Protein bars (81%), Energy bars (10%), Протеинов-бар (3%) | Smart Bar White Choc Blondie; Cleanbar Cookie Dough; Energy Bar apple & Ginger | carried |
| 35 | Butter, margarine & nut butters | 257 | Butters (31%), Peanut butters (21%), Margarines (16%) | vaj; Light Margarin; Unt cu conținut redus de gră | **review** (was "Butter & ghee", 52% overlap) |
| 36 | Yogurts | 617 | Yogurts (48%), Fruit yogurts (9%), Drinkable-yogurts (9%) | Voćni jogurt Naranča-mrkva; LCA sadni tekoči jogurt jabo; Plantun pineapple & mango | carried |
| 37 | Candies & sweets | 267 | Bonbons (24%), Candy chocolate bars (11%), Chocolates (10%) | Reese's 2 Peanut Butter Cups; fara gluten; Coconut Collection | carried |
| 38 | Honey | 158 | Honeys (92%), Honey-based preparations (7%) | Miel de sapin; Röhn Honig; MIELS | carried |
| 39 | Cheeses | 418 | Cheeses (62%), Cow cheeses (7%), Cream cheeses (5%) | Gaşcaval Napolact 240g; SALAMI CHEESE; trapist polutverdi sir s kor | carried |
| 40 | Hazelnut cocoa spreads | 228 | Cocoa and hazelnuts spreads (83%), Milk chocolates with hazelnuts (6%), Chocolates with hazelnuts (3%) | Pâte à tartiner; ChocoMix; AUCHAN TARTINER CACAO et NOI | carried |
| 41 | Smoked salmon | 143 | Smoked salmons from farming (82%), Salmon steaks (6%), Salmons from farming (4%) | Saumon Atlantique Fumé; Plaisir Extra - Saumon Fumé ; Saumon fumé le Norvège | carried |
| 42 | Cocoa powders | 243 | Cocoa powders (74%), Cocoa and chocolate powders (9%), Cocoa powder for beverages with sugar (4%) | Kakao; Kakao u prahu; Nesquik | carried |
| 43 | Crêpes & pancakes | 226 | Plain buckwheat crepes (38%), Crêpes (23%), Pancakes (14%) | Paysan Breton - Les Crêpes a; 4 Galettes de Blé Noir Tradi; Pancakes | **review** (was "Crêpes & pancakes", 59% overlap) |
| 44 | Uncategorised groceries | 199 | Null (100%) | Kosher Dills; English Toffee Caramel Ice C; Salted Cashews Halves & Piec | carried |
| 45 | Baking & dessert mixes | 192 | Pastry helpers (24%), Cooking helpers (22%), Fondants (15%) | Préparation pour moelleux ch; Chocolat liquide; Pate a sucre | carried |
| 46 | Shower & hair gels | 205 | Shower gels (68%), Hair Gel (9%), Shampoos + Shower gels (5%) | Ready to win, fan edition; share Orangenblüte & weißer ; Le gel lavant sans savon | carried |
| 47 | Cereals & rice cakes | 114 | Breakfast cereals (57%), Extruded cereals (14%), Porridge (13%) | Cornexi zabkása(piros gyümöl; Cini Minis; Pirov pops | carried |
| 48 | Wet wipes | 78 | Baby wipes (66%), Moist wipes (26%), Wet-wipes (3%) | Soft & cream; babylove Feuchte Waschlappen; Lingettes pocket visage et m | carried |
| 49 | Drink syrups | 188 | Syrups (97%), Thee (0%), Zero-syrup (0%) | Rasberry syrup; Searoop duindoorn meidoorn s; Bio-Sirup Rhabarber | carried |
| 50 | Books & publications | 237 | Published products (90%), Printed publications (8%), travel-guides (0%) | My hero academia; J’adore la mode; Passeport CM1 au CM2 | carried |
| 51 | Olive oils & margarines | 65 | Virgin olive oils (58%), Extra-virgin olive oils (18%), Olive oils (10%) | Natives Olivenol Extra; extra devicansko maslinovo u; Brachia and friends | carried |
| 52 | Frozen meals | 499 | Frozen ready-made meals (27%), Microwave meals (12%), Refrigerated meals (7%) | Macaroni aux Boulettes de Bœ; Peas; Poêlée surgelée asiatique cu | **review** (was "Frozen meals", 69% overlap) |
| 53 | Canned fish | 228 | Canned tunas (16%), Canned herrings (14%), Tuna chunks (10%) | Zarte Heringsfilets Frischkä; Sandwich Thono; Applaws - Aliment Humide En  | **review** (was "Canned meals & fish", 74% overlap) |
| 54 | Eggs | 164 | Eggs (46%), Fresh eggs (17%), Chicken eggs (16%) | 10 ouă ecologice, categoria ; Huevos frescos; 10 nestfrische Landeier | carried |
| 55 | Muesli & granola | 151 | Mueslis (50%), Mueslis with fruits (23%), Mueslis with chocolate (11%) | Knusper müsli; Low Sugar Granola; Beeren Müsli | carried |
| 56 | Puddings & rice pudding | 200 | Puddings (45%), Rice puddings (26%), Vanilla flavored rice pudding (7%) | Schoko+Stückchen Pudding Sch; Vanilla Flavour Pudding; Riz au Lait de Brebis | carried |
| 57 | Pickles & salted snacks | 462 | Salted-snacks (99%), Salted-canapes (0%), Sauces-relish (0%) | Pickled Jalapeno Peppers; Kosher dill spears; Hamburger Dill Chips Pickles | **review** (was "Salty snacks & appetizers", 100% overlap) |
| 58 | Chicken products | 440 | Chickens (10%), Microwave meals (7%), Chicken sandwiches (7%) | Quenelles de volaille de l'A; Șuncă piept pui sissi 170g; Kananpojan minuuttipihvi, ma | **review** (was "Chicken products", 61% overlap) |
| 59 | Hand & body creams | 311 | Hand creams (52%), Body creams (24%), Body oils (7%) | Crème fouettée corps hydrata; Performance Bio Body Oil; strawberry gelato Handcreme | carried |
| 60 | Cereal & snack bars | 159 | Bars (37%), Cereal bars (26%), Chocolate cereal bars (5%) | Corny big choco-banana; ENERGY; Muesli bars chocolate | carried |
| 61 | Baking decorations | 302 | Baking-decorations (98%), Brotbelag (0%), Broodbeleg (0%) | Candy Melts; Organic White Chocolate Baki; Halloween Decorating Candies | carried |
| 62 | Chocolate milk drinks | 154 | Chocolate milks (37%), Filled milk chocolates (10%), Milk chocolates (8%) | Leche sabor chocolate; Milk chocolate filled with s; Milka oréo | carried |
| 63 | Deodorants & perfumes | 202 | Deodorants (59%), Roll-on deodorants (16%), Anti-perspirants (11%) | REXONA Déodorant Femme Spray; Antitranspirant Narta Homme ; Natur protect anti-traces bl | carried |
| 64 | Coffee & capsules | 96 | Coffee capsules (32%), Nespresso-compatible coffee capsules (31%), Senseo-compatible coffee capsules (11%) | Nocciolo; Ethiopia; Vienna lungo | carried |
| 65 | Facial care & creams | 427 | Sour creams (18%), Facial creams (12%), Face masks (8%) | Active Energy Hydro Gesichts; 3 En 1 Nettoyant - Gommage -; TOPIALYSE Baume lavant | **review** (was "Hand & body creams", 34% overlap) |
| 66 | Festive & Advent treats | 194 | Advent calendars (41%), Easter-food (13%), Festive foods (11%) | Mulled wine jelly; Calendrier de l'Avent; Osterlamm | carried |
| 67 | Chocolate & flavoured ice cream | 106 | Chocolate ice cream tubs (42%), Coffee ice cream tubs (12%), Rum and raisins ice cream tubs (6%) | Bambino Pasas al Ron; DoubleChocolatSauce chocolat; CARTE D'OR Glace Crème Glacé | **review** (was "Ice cream tubs", 100% overlap) |
| 68 | Terrines | 125 | Terrines (80%), Fish terrines (8%), Fish-terrine (4%) | Terrine morvandelle aux cèpe; la terrine forestière aux ch; Verrine de Savoie aux herbes | carried |
| 69 | Salami & sausages | 519 | Salami (16%), Sausages (13%), Pâté (6%) | Wudy XXL; Burger meat 4UDS Mixta Pavo+; Patelina | **review** (was "Sausages", 50% overlap) |
| 70 | Waters & energy drinks | 367 | Beverages (26%), Waters (21%), Energy drinks (17%) | S-BUDGET Energy Drink Classi; prirodni kiseljak; Lisbeth | **review** (was "Waters & energy drinks", 79% overlap) |
| 71 | Tortillas | 183 | Mexican-dinner-mixes (98%), Tortillas (0%), Tacos (0%) | Tortilla; 100% whole wheat flour torti; Burrito style flour tortilla | carried |
| 72 | Books | 109 | Books (91%), Print Books (4%), Magazines (0%) | Auf dem Bauernhof; Première histoire de la mode; Julie | **review** (was "Video games & books", 86% overlap) |
| 73 | Wafers | 219 | Stuffed wafers (17%), Wafers (15%), Chocolate stuffed wafers (13%) | Joe Choco Dreams chocolate c; Napolitane umplute cu cremă ; Konafetto | **review** (was "Wafers", 57% overlap) |
| 74 | Pies & tarts | 211 | Pies (30%), Apple pies (16%), Norman-style pies (9%) | Free range chicken & ham pie; Bramley Apple Pies; Tartes potimarron châtaigne | carried |
| 75 | Pet food & treats | 242 | Pet-food (99%), Pet food (0%) | Poulet; Big Bully; Selection | carried |
| 76 | Tielles & savoury pies | 52 | Squid and spicy tomato sauce pie (76%), Two-crust-pies (19%), Double crust pies (3%) | Tourtes basquaises Coudène; Tielles sétoises A l'encorne; Roast Chicken, Ham Hock & Le | carried |
| 77 | Lip balms | 171 | Lip balms (77%), Lip-cosmetics (17%), Lip cosmetics (1%) | Color Riche extraordinaire 2; Lip Repair Unscented Lip Bal; La véritable crème de Laponi | carried |
| 78 | Fish products | 466 | Fish fingers (6%), Preparations-made-from-fish-meat (6%), Caviars (4%) | MSC œufs de saumon sauvage; Mackerel fillet in Greek sau; Penne cabillaud et saumon fu | carried |
| 79 | Cat & dog food | 755 | Cat food (46%), Dog food (35%), Adult cat food (5%) | Salmon Flavor; Mixed pack; Mini biscuits fourrés au boe | carried |
| 80 | Biscuits & crackers | 359 | Biscuits (44%), Crackers (Appetizers) (20%), Chocolate biscuits (7%) | Jaffa buttons; BABY BISCOTO con prugne; Soft Collagen Cookie Vanilla | carried |
| 81 | Sodas & lemonades | 220 | Sodas (47%), Sweetened beverages (16%), Lemonade (11%) | fanta zero 2l; Seezüngle Kirsche; Pepsi Twist Can | carried |
| 82 | Milk & body milk | 484 | Milks (27%), Body milks (11%), UHT Milks (11%) | Lagano jutro mlijeko; Latte in polvere per lattant; Mleko | **review** (was "Milk & dairy drinks", 77% overlap) |
| 83 | Sunscreen | 296 | Sunscreen (78%), In-sun protections (10%), After Sun Care (4%) | Sun Lip Protect; Australian Sunscreen; Sonnenmilch 30 (hoch) | carried |
| 84 | Tomato sauces & passata | 136 | Tomato sauces (19%), Tomato pastes (7%), Tomatoes (7%) | Kuvani paradajz Klasik; tomates concassées Lidl; Śledź w sosie pomidorowym | **review** (was "Pasta & tomato sauces", 26% overlap) |
| 85 | Savoury spreads | 117 | Spreads (76%), Spreadable fats (22%), Консервирана-храна (0%) | Brotaufstrich aus Dorschkavi; Welsh Spreadable; Paprika-Creme | carried |
| 86 | Canned meals & soups | 379 | Canned meals (13%), Canned meats (8%), Canned soups (7%) | Virágoskút Bio Ételízesítő; Ma recette façon Cassoulet 1; Tripes à la mode de Caen | **review** (was "Canned meals & fish", 62% overlap) |
| 87 | Frozen fries | 191 | Frozen-fries (78%), Frozen-cooked-dauphine-potato (4%), Frozen fried potatoes (3%) | Golden Allumettes; Crousti' Express Long Frites; Just au four Classique | **review** (was "Chips & fries", 69% overlap) |
| 88 | Nail polish | 106 | Nail-polish (72%), Nail-polish-remover (14%), Nail polishes (10%) | Vernis à ongles laque Brilla; Gel Couture Top Coat Platinu; Miracle Gel Matte Top Coat | carried |
| 89 | Honeys | 421 | Liquid honeys (24%), Flower honeys (23%), Acacia honeys (8%) | Miel de Fleurs; Miel de flores; Miel de Flores | **review** (was "Flower honeys", 74% overlap) |
| 90 | Dry pasta | 121 | Durum wheat spaghetti (15%), Durum wheat pasta (11%), Penne rigate (10%) | Whole Wheat Penne Rigate; Spaghetti; Spaghetti Ristorante 8 | carried |
| 91 | Teas & iced teas | 157 | Teas (31%), Herbal teas (14%), Kombuchas (13%) | Jagode & vanilija; Kombucha; Ceai renostip | carried |
| 92 | Hummus & dips | 77 | Hummus (77%), Groceries (7%), Classic hummus (5%) | Humus masline; Hummus Cu Muguri De Pin; Humus ecologic în stil liban | carried |
| 93 | Dry dog food & biscuits | 194 | Dry dog food (44%), Dry pet food (29%), Dog biscuit (19%) | Biscrok Multi Mix; Wird geladen …; Meat Stick Indyk | **review** (was "Dry pet food", 96% overlap) |
| 94 | Rice, pasta & flour | 328 | Puffed rice cakes (7%), Rices (7%), Pastas (5%) | Camolino riz; Bulgur; PURE SESAME OIL | **review** (was "Bread & flour", 65% overlap) |
| 95 | Lasagne | 152 | Bolognese lasagne (28%), Vegetarian lasagne (13%), Bolognese sauces (11%) | Plat cuisiné Lasagne à la bo; Lasagnes aux Deux Saumons; Dafgårds Karins Vegetariska  | **review** (was "Microwave ready meals", 19% overlap) |
| 96 | Cooking fats & lard | 134 | Fats (76%), Broths (23%), Oil (0%) | Olijf; Huile bio pour cuisson; Culinair voor bakken, koken  | carried |
| 97 | Assorted groceries | 224 | Cottage cheeses (12%), Gouda (8%), Feta (7%) | Galbani Paesano; Bergbaron Cheese; apa plata de copii | carried |
| 98 | Bread & flour | 345 | Breads (28%), Sliced breads (9%), Wheat flatbreads (8%) | Tortilla; Tortilje; Super soft sandwich wholemea | carried |
| 99 | Body care & soaps | 61 | Corps (83%), Body (9%), Hygiene-intime (1%) | Déodorant; Véritable savon au lait d'ân; Savon surgras gommant sésame | **review** (was "Cooking fats & lard", 87% overlap) |
| 100 | Chocolate bars & pralines | 284 | Chocolates (45%), Milk chocolates (26%), Chocolate candies (14%) | tko Original Breakfast Choco; Dark Chocolate; 40% Cocoa Chocolate | carried |
| 101 | Free-range & fresh eggs | 431 | Fresh eggs (34%), Free-range chicken eggs (23%), Medium-eggs (10%) | Münsterländer Originale; 6 Vesper Eier; Oeufs datés du jour de ponte | **review** (was "Free-range eggs", 100% overlap) |
| 102 | Protein powders | 384 | Protein powders (52%), Bodybuilding supplements (22%), Protein shakes (13%) | Evo Whey Chocolate And Orang; Mammoth; Essential amino 9 | carried |
| 103 | Face care | 91 | Visage (80%), Face (16%), Yeux (2%) | Masque; Nourishing eye patch; keracnyl | **review** (was "Makeup", 98% overlap) |
| 104 | Diapers | 111 | Diapers (94%), Pacifier Wipes (1%), Diapering (0%) | Baby; Baby-dry 4+ Maxi+ 9-18kg; Baby-Dry Maat 8 13-18 kg | carried |
| 105 | Candies & confectionery | 260 | Candies (41%), Confectioneries (30%), Sweet snacks (8%) | Tiramisu cake; Tic Tac orange; Fruit sticks Limited edition | **review** (was "Sweets & popcorn", 55% overlap) |
| 106 | Balsamic vinegar | 71 | Balsamic vinegars of Modena (77%), Balsamic vinegars (11%), Groceries (5%) | Vinaigre balsamique de Modèn; Aceto Balsamico; Aceto balsamico di Modena IG | carried |
| 107 | Detergents & cleaners | 157 | Liquid detergent (40%), Laundry detergents (20%), Detergents (15%) | Lessive; Le chat l’expert jardin d’ét; Zalo Ultra dish soap | carried |
| 108 | Sweetened drinks | 374 | Sweetened beverages (56%), Unsweetened beverages (10%), Artificially sweetened beverages (5%) | Schweppes Vișine și Piper Ne; Sirop Grenadine; Black Cherry Energy Drink | carried |
| 109 | Dark & white chocolate | 159 | Dark chocolates (50%), White chocolates (12%), Dark chocolates with sweeteners (5%) | Red mandarin + dark chocolat; dark & mango; Choco Drops | **review** (was "Chocolate bars & pralines", 63% overlap) |
| 110 | Soaps & mouthwash | 230 | Soaps (46%), Mouthwashes (9%), Liquid soaps (7%) | Creme Soft Savon Soin; Tartar Control Mouthwash; Ice Fresh | carried |
| 111 | Pestos & mustards | 444 | Mayonnaises (14%), Mustards (13%), Sauces (6%) | Zutat: Sauce - Pfannen Sahne; French Garlic; Mustar cu leustean | carried |
| 112 | Stock cubes & broths | 148 | Groceries (68%), Bouillon cubes (12%), Broth stock (5%) | Bouillon de Volaille; Préparation pour Kho Tiêu; Beef Stock | carried |
| 113 | Baby food | 407 | From 6 months (18%), Baby foods (8%), Main meals for babies (7%) | Assiette Petits Pois Veau Ma; Cuatro frutas con yogur; Petits pots carotte, potimar | **review** (was "Baby dishes & cereals", 48% overlap) |
| 114 | Canned sardines & tuna | 152 | Sardines in olive oil (20%), Tuna in olive oil (14%), Sardines in oil (11%) | Jadranska sardina u biljnom ; les petites sardines; Tuna Fillets in brine | carried |
| 115 | Assorted meals & groceries | 615 | Tinned Mackerels (5%), Dauphiné-style creamed potatoes au grati (2%), Cassoulets with duck confit (2%) | 2 Escalopes de Veau à la mil; OLYMPUS Goat milk 3.7% fat; Ananas kocke | **review** (was "Fresh meat & home dishes", 46% overlap) |
| 116 | Yeast & baking aids | 323 | Baker's yeast (16%), Yeast (13%), Gelatin (12%) | Hornsalt; Arome Vanille 1 l; agar-agar imo | **review** (was "Yeast & gelatin", 78% overlap) |
| 117 | Wet pet food | 289 | Wet cat food (59%), Wet dog food (26%), Wet pet food (5%) | La Carte du Marché, Terrines; Creamy Snack; Lamb | **review** (was "Wet cat food", 70% overlap) |
| 118 | Instant coffee & drinks | 152 | Instant coffees (44%), Instant beverages (15%), Instant chocolate powders (9%) | Gold Selection; Ice Coffee Double Espresso; Nescafé classic 3 in 1 | **review** (was "Coffee & capsules", 86% overlap) |
| 119 | Assorted accessories & hardware | 654 | Batteries (4%), Ponytail Holders (4%), Male condoms (3%) | Patchkabel Cat6 S/FTP weiß 7; Discreet M; 16 barrettes cheveux | **review** (was "Accessories & hardware", 36% overlap) |
| 120 | Video games & books | 122 | Video games (50%), Toys (8%), Games (6%) | Cyberpunk 2077 (Day One Edit; Puzzle 1500 Pittoresque Notr; Minivilles | carried |
| 121 | Italian cheeses | 121 | Mozzarella (56%), Mascarpone (11%), Grana Padano (9%) | Grana Padano; Grill mozzarella, natúr; Mozzarella | **review** (was "Mozzarella", 61% overlap) |
| 122 | Kefir & yogurt drinks | 153 | Kefir (53%), Sana (18%), Fermented milk drinks (9%) | Kefir bianco naturale da ber; sana; BIO Kravské kefírové mléko z | carried |
| 123 | Chocolate-covered snacks | 380 | Bars-covered-with-chocolate (11%), Chocolate confectionery with dairy filli (4%), Filled crêpes with chocolate (4%) | Jabocke; Lovita Classic Cookies Dark ; Figurina din ciocolata Santa | **review** (was "Chocolate-covered snacks", 76% overlap) |
| 124 | Makeup | 149 | Makeup (18%), Mascara (12%), Foundations (11%) | Neeta mehendi cone; Hide the blemish concealer; Démaquillant Express Yeux et | carried |
| 125 | Seeds & plant oils | 94 | Sunflower oils (25%), Sunflower seeds (13%), Coconut oils (10%) | Roasted white sunflower seed; Vital; Ulei de Cocoa Bio | **review** (was "Sunflower & pumpkin seeds", 77% overlap) |
| 126 | Agave & maple syrups | 172 | Agave syrups (36%), Maple syrups (27%), Molasses (5%) | pomegranate molasses; Melasse De Pommes; Amber-rich Map’e Syrup | carried |
| 127 | Plant-based drinks | 239 | Almond-based drinks (13%), Oat-based drinks (13%), Soy-based drinks (9%) | Erbsen Barista; Milk 2,8%; Coconut Tree brand original  | carried |
| 128 | Pies, tarts & croissants | 215 | Croissants (16%), Tartlets (11%), Lemon meringue pies (8%) | Tarte aux pommes; Tarte tatin aux pommes; Luxury All Butter Mince Pies | **review** (was "Pies & tarts", 53% overlap) |
| 129 | Potato crisps | 43 | Potato crisps in sunflower oil (90%), Wavy potato crisps (4%), Salt and malt vinegar crisps (2%) | lays cașcaval; Lays chips sour cream and di; čipi čips | carried |
| 130 | Veggie patties & falafel | 239 | Vegetarian patties (25%), Vegan patties (9%), Country-style Pâtés (8%) | Galette végétale a base de s; Galettes Céréales Sarrasin C; Charal Label rouge steaks ha | **review** (was "Veggie burgers & sausages", 65% overlap) |
| 131 | Lard & animal fats | 146 | Lards (34%), Animal fats (16%), Duck fat (13%) | Ghee; Just Lard; Cod Liver Oil | **review** (was "Cooking fats & lard", 68% overlap) |
| 132 | Books & comics | 150 | Published products (100%) | Livre trop cool je conseille; Blake et Mortimer la vallée ; Jean de ta mère | **review** (was "Books & publications", 100% overlap) |
| 133 | Wines & spirits | 173 | Wines (23%), Red wines (10%), White wines (6%) | Royal Vodka; Traminac mirisavi; gin | **review** (was "Beers & ciders", 64% overlap) |
| 134 | Dessert & baking mixes | 222 | Mixes for jelly desserts (27%), Dessert mixes (26%), Cake mixes (12%) | Mazapán; Mistura para Panquecas em Pó; Préparation pour pâte à crêp | **review** (was "Baking & dessert mixes", 60% overlap) |
| 135 | Tabletop sweeteners | 103 | Tabletop sweeteners (62%), Xylitol (9%), Sugar substitutes (7%) | Cukier brzozowy; Xylit; GV Edulcolorante de Mesa | **review** (was "Sugar & sweeteners", 99% overlap) |
| 136 | Jams & marmalades | 102 | Jams (36%), Strawberry jams (11%), Apricot jams (9%) | Confitura extra de frutos ro; Džem Smokva i rogač; extra džem brusnica | **review** (was "Jams & sweet spreads", 86% overlap) |
| 137 | Dog food & treats | 344 | Dog food (80%), Fish food (4%), Bird food (4%) | Sausage Links - Beef Flavor; Royal Canin Educ Friandises ; Bouchées en sauce bœuf | carried |
| 138 | Ketchup | 172 | Groceries (47%), Ketchup (40%), Tomato Ketchup (12%) | jalapeño ketchup; KEČAP KETCHUP BLAGI TOMICO 5; Tomato Ketchup | carried |
| 139 | Herring & pickles | 83 | Herring fillets (26%), Gherkins (16%), Smoked Atlantic herring fillet (13%) | Cucumbers in brine; Heringsfilet in Tomaten-Papr; Filets de harengs fumés au b | **review** (was "Smoked fish", 46% overlap) |
| 140 | Smoked salmon & trout | 223 | Smoked salmons (21%), Smoked trouts (18%), Wild smoked salmons (9%) | Sandwich Pain Polaire - Saum; Filet losos; File somon afumat și feliat | **review** (was "Smoked fish", 57% overlap) |
| 141 | Vanilla & mixed ice cream | 205 | Ice cream tubs (48%), Vanilla ice cream tubs (24%), Ice cream bars (13%) | Glace Marbrée Amarena; Pistacho; Quattro Čokolada | **review** (was "Ice cream tubs", 86% overlap) |
| 142 | Oats & corn flakes | 203 | Rolled oats (29%), Corn flakes (25%), Extruded cereals (9%) | zobene pahuljice; Corn flakes; Cocoa flakes cereals | carried |
| 143 | Jams & sweet spreads | 178 | Chocolate spreads (38%), Milk jams (17%), Sweet spreads (9%) | Benutti hazelnut & cocoa cre; Biscoff Smooth; Pralinutta Hazelnut spread | carried |
| 144 | Shrimps & prawns | 84 | Shrimps (44%), Prawns (23%), Brown shrimp (8%) | Crevettes Entières Cuites Ré; kozice; Crevettes grises | carried |
| 145 | Instant & free-from foods | 555 | Peanuts (6%), Products without gluten (6%), Instant noodles (4%) | Taboulé oriental; Electrolytes; Cacahuetes con cáscara tosta | **review** (was "Instant & free-from foods", 27% overlap) |
| 146 | Iced teas | 93 | Iced teas (74%), Sweetened beverages (17%), Peach flavored iced teas (5%) | Green tea with honey; Nestea Mango; olympus ice tea | **review** (was "Teas & iced teas", 94% overlap) |
| 147 | Burgers & wraps | 174 | Sandwiches (27%), Hamburgers (17%), Wraps (11%) | Tramezzini; Wrap Poulet Basilic; Tortilla Wraps Weizen-Mais | carried |
| 148 | Sweets & popcorn | 168 | Snacks (52%), Meals (19%), Popcorn (18%) | Choco&Nuts bar; Friskies Cookies; Corny Free Weiße Schoko | carried |
| 149 | Office & household supplies | 231 | Pet litter (9%), Feminine Pads & Protectors (7%), General Office Supplies (6%) | Pastilles de Javel; alcool menager; Serviette Ultra Mince avec a | carried |
