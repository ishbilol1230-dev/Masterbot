

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.*;
import java.io.*;

public class Main extends TelegramLongPollingBot {


    private static final String BOT_TOKEN = "7188245788:AAGyaqrdH7PwZrwCR1iGdkx_0nHuWEMsoKc";
    private static final String BOT_USERNAME = "Master_keraklibot";
    private static final Long ADMIN_ID = 7038296036L;


    private Map<Long, String> userStates = new HashMap<>();
    private Map<Long, Map<String, String>> userData = new HashMap<>();
    private Map<Long, String> userCurrentAd = new HashMap<>();


    private Map<String, String> adTypeImages = new HashMap<>();
    private Map<String, String> categoryImages = new HashMap<>();

    public Main() {
        // E'lon turlari rasmlari (URL manbalari)
        adTypeImages.put("house", "https://via.placeholder.com/400x200/4CAF50/FFFFFF?text=🏠+UY+SOTILADI");
        adTypeImages.put("apartment", "https://via.placeholder.com/400x200/2196F3/FFFFFF?text=🏢+KVARTIRA");
        adTypeImages.put("car", "https://via.placeholder.com/400x200/FF9800/FFFFFF?text=🚗+MASHINA");
        adTypeImages.put("phone", "https://via.placeholder.com/400x200/9C27B0/FFFFFF?text=📱+TELEFON");
        adTypeImages.put("computer", "https://via.placeholder.com/400x200/00BCD4/FFFFFF?text=💻+KOMPYUTER");
        adTypeImages.put("furniture", "https://via.placeholder.com/400x200/795548/FFFFFF?text=🛋+MEBEL");

        // Kategoriya rasmlari
        categoryImages.put("create", "https://via.placeholder.com/300x150/4CAF50/FFFFFF?text=📝+REKLAMA+YARATISH");
        categoryImages.put("price", "https://via.placeholder.com/300x150/2196F3/FFFFFF?text=💵+NARX+TAXMINI");
        categoryImages.put("beautify", "https://via.placeholder.com/300x150/FF9800/FFFFFF?text=🎨+CHIROYLI+QILISH");
        categoryImages.put("photo", "https://via.placeholder.com/300x150/9C27B0/FFFFFF?text=🖼+RASM+TAHLILI");
        categoryImages.put("history", "https://via.placeholder.com/300x150/00BCD4/FFFFFF?text=📂+TARIX");
        categoryImages.put("help", "https://via.placeholder.com/300x150/795548/FFFFFF?text=❓+YORDAM");
    }

    // ==================== ASOSIY METHODLAR ====================

    @Override
    public String getBotUsername() { return BOT_USERNAME; }

    @Override
    public String getBotToken() { return BOT_TOKEN; }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                handleMessage(update.getMessage());
            } else if (update.hasCallbackQuery()) {
                handleCallback(update.getCallbackQuery());
            } else if (update.hasMessage() && update.getMessage().hasPhoto()) {
                handlePhotoMessage(update.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== START VA ASOSIY MENYU ====================

    private void handleMessage(org.telegram.telegrambots.meta.api.objects.Message msg) {
        Long chatId = msg.getChatId();
        String text = msg.getText();

        if (text.equals("/start") || text.equals("🏠 Asosiy menyu")) {
            showMainMenu(chatId);
        } else if (text.startsWith("/")) {
            // Command handler - XATO TO'G'RILANDI
            handleCommand(chatId, text);
        } else {
            // State handler - XATO TO'G'RILANDI
            handleState(chatId, text);
        }
    }

    // ==================== YANGI QO'SHILGAN METHODLAR (XATOLARNI TO'G'RILASH) ====================

    private void handleCommand(Long chatId, String command) {
        switch (command) {
            case "/start":
                showMainMenu(chatId);
                break;
            case "/help":
                showHelp(chatId);
                break;
            case "/admin":
                if (chatId.equals(ADMIN_ID)) {
                    showAdminPanel(chatId);
                } else {
                    sendMessage(chatId, "❌ Siz admin emassiz!");
                }
                break;
            case "/stats":
                if (chatId.equals(ADMIN_ID)) {
                    showStats(chatId);
                }
                break;
            default:
                sendMessage(chatId, "❌ Noma'lum buyruq!");
        }
    }

    private void handleState(Long chatId, String text) {
        String state = userStates.get(chatId);
        if (state == null) {
            showMainMenu(chatId);
            return;
        }

        switch (state) {
            case "CREATE_TYPE":
                // User matn orqali ham kiritishi mumkin
                Map<String, String> data = userData.get(chatId);
                if (data == null) {
                    data = new HashMap<>();
                    userData.put(chatId, data);
                }
                data.put("type", text);
                userStates.put(chatId, "CREATE_LOCATION");
                sendMessage(chatId, "📍 *Joylashuvni kiriting:*\n\nMasalan: Toshkent, Yunusobod");
                break;

            case "CREATE_LOCATION":
                userData.get(chatId).put("location", text);
                userStates.put(chatId, "CREATE_PRICE");
                sendMessage(chatId, "💰 *Narxni kiriting:*\n\nMasalan: 50,000 so'm");
                break;

            case "CREATE_PRICE":
                userData.get(chatId).put("price", text);
                userStates.put(chatId, "CREATE_CONDITION");

                // Inline keyboard yuborish
                InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
                List<List<InlineKeyboardButton>> rows = new ArrayList<>();

                List<InlineKeyboardButton> row1 = new ArrayList<>();
                row1.add(createInlineButton("🆕 Yangi", "cond_new"));
                row1.add(createInlineButton("🔧 Ishlaatilgan", "cond_used"));

                List<InlineKeyboardButton> row2 = new ArrayList<>();
                row2.add(createInlineButton("✅ Yaxshi", "cond_good"));
                row2.add(createInlineButton("🛠 Ta'mir kerak", "cond_repair"));

                rows.add(row1);
                rows.add(row2);
                markup.setKeyboard(rows);

                sendMessage(chatId, "⭐ *Holatini tanlang:*", markup);
                break;

            case "CREATE_CONDITION":
                userData.get(chatId).put("condition", text);
                generateAdWithAI(chatId);
                break;

            default:
                showMainMenu(chatId);
        }
    }

    private void showMainMenu(Long chatId) {
        userStates.put(chatId, "MAIN_MENU");

        String welcome = "✨ *AI Real Estate Botga xush kelibsiz!*\n\n" +
                "Quyidagi funksiyalardan birini tanlang:";

        try {
            SendPhoto photo = new SendPhoto();
            photo.setChatId(chatId.toString());
            photo.setPhoto(new InputFile("https://via.placeholder.com/600x300/673AB7/FFFFFF?text=🏠+AI+REAL+ESTATE+BOT"));
            photo.setCaption(welcome);
            photo.setParseMode("Markdown");

            // Inline keyboard yaratish (2x3 tugmalar)
            InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            // 1-qator
            List<InlineKeyboardButton> row1 = new ArrayList<>();
            row1.add(createInlineButton("📝 Reklama yaratish", "create_ad"));
            row1.add(createInlineButton("💵 Narx taxmini", "price_estimate"));

            // 2-qator
            List<InlineKeyboardButton> row2 = new ArrayList<>();
            row2.add(createInlineButton("🎨 Chiroyli qilish", "beautify_ad"));
            row2.add(createInlineButton("🖼 Rasm tahlili", "photo_analysis"));

            // 3-qator
            List<InlineKeyboardButton> row3 = new ArrayList<>();
            row3.add(createInlineButton("📂 Tarixim", "my_ads"));
            row3.add(createInlineButton("❓ Yordam", "help"));

            // 4-qator (faqat admin uchun)
            if (chatId.equals(ADMIN_ID)) {
                List<InlineKeyboardButton> row4 = new ArrayList<>();
                row4.add(createInlineButton("⚙️ Admin Panel", "admin_panel"));
                row4.add(createInlineButton("📊 Statistika", "admin_stats"));
                rows.add(row4);
            }

            rows.add(row1);
            rows.add(row2);
            rows.add(row3);

            markup.setKeyboard(rows);
            photo.setReplyMarkup(markup);

            execute(photo);

        } catch (Exception e) {
            // Agar rasm yuborishda muammo bo'lsa, oddiy xabar yuboramiz
            sendMessageWithKeyboard(chatId, welcome, createMainMenuKeyboard());
        }
    }

    // ==================== INLINE TUGMALAR HANDLER ====================

    private void handleCallback(org.telegram.telegrambots.meta.api.objects.CallbackQuery callback) {
        Long chatId = callback.getMessage().getChatId();
        String data = callback.getData();

        try {
            // Callback ni o'chirish
            execute(new org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery(callback.getId()));

            // Data bo'yicha handler
            switch (data) {
                case "create_ad":
                    startAdCreation(chatId);
                    break;
                case "price_estimate":
                    showPriceEstimateMenu(chatId);
                    break;
                case "beautify_ad":
                    showBeautifyMenu(chatId);
                    break;
                case "photo_analysis":
                    requestPhoto(chatId);
                    break;
                case "my_ads":
                    showMyAds(chatId);
                    break;
                case "help":
                    showHelp(chatId);
                    break;
                case "admin_panel":
                    if (chatId.equals(ADMIN_ID)) showAdminPanel(chatId);
                    break;
                case "admin_stats":
                    if (chatId.equals(ADMIN_ID)) showStats(chatId);
                    break;

                // Reklama yaratish bosqichlari
                case "type_house":
                case "type_apartment":
                case "type_car":
                case "type_phone":
                case "type_computer":
                case "type_furniture":
                    selectAdType(chatId, data.replace("type_", ""));
                    break;

                // Joylashuv tanlash
                case "loc_tashkent":
                case "loc_samarkand":
                case "loc_bukhara":
                case "loc_andijan":
                case "loc_namangan":
                case "loc_fergana":
                    selectLocation(chatId, data.replace("loc_", ""));
                    break;

                // Narx oralig'i
                case "price_1":
                case "price_2":
                case "price_3":
                case "price_4":
                case "price_5":
                    selectPriceRange(chatId, data);
                    break;

                // Holati
                case "cond_new":
                case "cond_used":
                case "cond_good":
                case "cond_repair":
                    selectCondition(chatId, data.replace("cond_", ""));
                    break;

                // To'lov turi
                case "pay_click":
                    showClickPayment(chatId);
                    break;
                case "pay_cash":
                    showCashPayment(chatId);
                    break;
                case "pay_confirm":
                    confirmPayment(chatId);
                    break;

                // Admin funksiyalari
                case "admin_view":
                    showPendingAds(chatId);
                    break;
                case "admin_approve":
                    approveLastAd(chatId);
                    break;
                case "admin_reject":
                    rejectLastAd(chatId);
                    break;

                // Boshqa
                case "back_main":
                    showMainMenu(chatId);
                    break;
                case "back_prev":
                    goBack(chatId);
                    break;

                // Yangi qo'shilgan callback'lar
                case "generate_ad":
                    generateAdWithAI(chatId);
                    break;
                case "edit_ad":
                    sendMessage(chatId, "✏️ E'lonni tahrirlash funksiyasi tez orada qo'shiladi!");
                    break;
                case "send_ad_for_beauty":
                    requestAdForBeautify(chatId);
                    break;
                case "contact_admin_now":
                    contactAdmin(chatId);
                    break;
                case "contact_admin":
                case "contact_phone":
                    showContactInfo(chatId);
                    break;

                // Filter callbacks
                case "filter_approved":
                    showFilteredAds(chatId, "approved");
                    break;
                case "filter_pending":
                    showFilteredAds(chatId, "pending");
                    break;

                // Admin callbacks
                case "admin_approve_1":
                case "admin_approve_2":
                case "admin_approve_3":
                    approveAd(chatId, data.charAt(data.length() - 1));
                    break;
                case "admin_reject_1":
                case "admin_reject_2":
                case "admin_reject_3":
                    rejectAd(chatId, data.charAt(data.length() - 1));
                    break;
                case "admin_approve_all":
                    approveAllAds(chatId);
                    break;
                case "admin_stats_detail":
                    showDetailedStats(chatId);
                    break;
                case "admin_users":
                    showUsersList(chatId);
                    break;
                case "export_excel":
                    exportToExcel(chatId);
                    break;
                case "show_chart":
                    showChart(chatId);
                    break;

                // Price estimate categories
                case "price_houses":
                    showHousePrices(chatId);
                    break;
                case "price_transport":
                    showTransportPrices(chatId);
                    break;
                case "price_electronics":
                    showElectronicsPrices(chatId);
                    break;
                case "price_furniture":
                    showFurniturePrices(chatId);
                    break;
                case "price_apartments":
                    showApartmentPrices(chatId);
                    break;

                // Sample ads
                case "sample_house":
                    showSampleAd(chatId, "house");
                    break;
                case "sample_car":
                    showSampleAd(chatId, "car");
                    break;
                case "sample_phone":
                    showSampleAd(chatId, "phone");
                    break;

                // Tips
                case "tip_photos":
                case "tip_price":
                case "tip_contact":
                case "tip_description":
                    showTip(chatId, data.replace("tip_", ""));
                    break;

                // View ads
                case "view_ad_1":
                case "view_ad_2":
                case "view_ad_3":
                    viewAd(chatId, Integer.parseInt(data.replace("view_ad_", "")));
                    break;

                // Categories
                case "cat_houses":
                case "cat_transport":
                case "cat_electronics":
                case "cat_furniture":
                    showCategoryStats(chatId, data.replace("cat_", ""));
                    break;

                // Price exact
                case "price_exact":
                    requestExactPrice(chatId);
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 1. REKLAMA YARATISH (6 BOSQICH) ====================

    private void startAdCreation(Long chatId) {
        userStates.put(chatId, "CREATE_TYPE");
        userData.put(chatId, new HashMap<>());

        String text = "🎯 *1. Obyekt turini tanlang:*\n\n" +
                "Quyidagilardan birini tanlang:";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("🏠 Uy", "type_house"));
        row1.add(createInlineButton("🏢 Kvartira", "type_apartment"));

        // 2-qator
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🚗 Mashina", "type_car"));
        row2.add(createInlineButton("📱 Telefon", "type_phone"));

        // 3-qator
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("💻 Kompyuter", "type_computer"));
        row3.add(createInlineButton("🛋 Mebel", "type_furniture"));

        // 4-qator (orqaga)
        List<InlineKeyboardButton> row4 = new ArrayList<>();
        row4.add(createInlineButton("⬅️ Orqaga", "back_main"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void selectAdType(Long chatId, String type) {
        Map<String, String> data = userData.get(chatId);
        String emoji = getEmojiForType(type);
        data.put("type", emoji + " " + type.toUpperCase());
        userStates.put(chatId, "CREATE_LOCATION");

        // Joylashuv tanlash tugmalari
        String text = "📍 *2. Joylashuvni tanlang:*\n\n" +
                "Qaysi shaharda?";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("🌇 Toshkent", "loc_tashkent"));
        row1.add(createInlineButton("🏛 Samarqand", "loc_samarkand"));

        // 2-qator
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🕌 Buxoro", "loc_bukhara"));
        row2.add(createInlineButton("🏞 Andijon", "loc_andijan"));

        // 3-qator
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("⛰ Namangan", "loc_namangan"));
        row3.add(createInlineButton("🌸 Farg'ona", "loc_fergana"));

        // 4-qator
        List<InlineKeyboardButton> row4 = new ArrayList<>();
        row4.add(createInlineButton("⬅️ Oldingi", "back_prev"));
        row4.add(createInlineButton("❌ Bekor qilish", "back_main"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void selectLocation(Long chatId, String location) {
        Map<String, String> data = userData.get(chatId);
        String locName = getLocationName(location);
        data.put("location", locName);
        userStates.put(chatId, "CREATE_PRICE");

        // Narx tanlash tugmalari
        String text = "💰 *3. Narx oralig'ini tanlang:*\n\n" +
                "Qancha sotmoqchisiz?";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Narx oralig'lari
        rows.add(createPriceRow("10,000 - 50,000 so'm", "price_1"));
        rows.add(createPriceRow("50,000 - 200,000 so'm", "price_2"));
        rows.add(createPriceRow("200,000 - 500,000 so'm", "price_3"));
        rows.add(createPriceRow("500,000 - 1,000,000 so'm", "price_4"));
        rows.add(createPriceRow("1,000,000+ so'm", "price_5"));

        // Navigatsiya
        List<InlineKeyboardButton> navRow = new ArrayList<>();
        navRow.add(createInlineButton("⬅️ Oldingi", "back_prev"));
        navRow.add(createInlineButton("❌ Bekor qilish", "back_main"));
        rows.add(navRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void selectPriceRange(Long chatId, String priceCode) {
        Map<String, String> data = userData.get(chatId);
        String price = getPriceRange(priceCode);
        data.put("price", price);
        userStates.put(chatId, "CREATE_CONDITION");

        // Holat tanlash
        String text = "⭐ *4. Obyekt holatini tanlang:*\n\n" +
                "Qanday holatda?";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("🆕 Yangi", "cond_new"));
        row1.add(createInlineButton("🔧 Ishlaatilgan", "cond_used"));

        // 2-qator
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("✅ Yaxshi", "cond_good"));
        row2.add(createInlineButton("🛠 Ta'mir kerak", "cond_repair"));

        // 3-qator
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("⬅️ Oldingi", "back_prev"));
        row3.add(createInlineButton("🏁 Tugatish", "generate_ad"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void selectCondition(Long chatId, String condition) {
        Map<String, String> data = userData.get(chatId);
        String condText = getConditionText(condition);
        data.put("condition", condText);

        // AI orqali avtomatik generatsiya qilish
        generateAdWithAI(chatId);
    }

    // ==================== AI GENERATSIYA ====================

    private void generateAdWithAI(Long chatId) {
        Map<String, String> data = userData.get(chatId);

        // Mock AI javobi (haqiqiy loyihada OpenAI API ulashing)
        String aiAd = "🏠 *3-XONALI YANGI KVARTIRA SOTILADI!*\n\n" +
                "📍 *Joylashuv:* " + data.get("location") + "\n" +
                "💰 *Narx:* " + data.get("price") + "\n" +
                "⭐ *Holati:* " + data.get("condition") + "\n\n" +
                "✨ *Qo'shimcha imkoniyatlar:*\n" +
                "• Markaziy isitish\n" +
                "• Konditsioner\n" +
                "• Yangi mebel\n" +
                "• Yer osti avtoturargohi\n\n" +
                "📞 *Bog'lanish:* +99890 123 45 67\n" +
                "⏰ *Ko'rish vaqti:* Har kuni 9:00-18:00\n\n" +
                "#kvartira #sotiladi #" + data.get("location").toLowerCase();

        userCurrentAd.put(chatId, aiAd);
        showGeneratedAd(chatId, aiAd);
    }

    private void showGeneratedAd(Long chatId, String adText) {
        String text = "✅ *Tayyor reklamangiz!*\n\n" + adText +
                "\n\n---\n*Kanalga joylash uchun to'lov qiling:*";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("💳 Click to'lov", "pay_click"));
        row1.add(createInlineButton("💵 Naxt pul", "pay_cash"));

        // 2-qator
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔄 Qayta generatsiya", "generate_ad"));
        row2.add(createInlineButton("✏️ O'zim tuzataman", "edit_ad"));

        // 3-qator
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("🏠 Asosiy menyu", "back_main"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    // ==================== 2. NARX TAXMINI ====================

    private void showPriceEstimateMenu(Long chatId) {
        String text = "💎 *Narx taxmini xizmati*\n\n" +
                "Qaysi obyektning narxini bilmoqchisiz?";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Obyektlar
        rows.add(createCategoryRow("🏠 Uylar", "price_houses"));
        rows.add(createCategoryRow("🚗 Transport", "price_transport"));
        rows.add(createCategoryRow("📱 Elektronika", "price_electronics"));
        rows.add(createCategoryRow("🛋 Mebel", "price_furniture"));
        rows.add(createCategoryRow("🏢 Kvarira", "price_apartments"));

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Orqaga", "back_main"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void showHousePrices(Long chatId) {
        String text = "🏠 *Uylar narxlari (O'zbekiston bozorida):*\n\n" +
                "📍 *Toshkent:*\n" +
                "• 2 xonali: 50,000 - 80,000$\n" +
                "• 3 xonali: 70,000 - 120,000$\n" +
                "• 4 xonali: 100,000 - 200,000$\n\n" +
                "📍 *Viloyatlar:*\n" +
                "• 2 xonali: 30,000 - 50,000$\n" +
                "• 3 xonali: 45,000 - 75,000$\n\n" +
                "📊 *O'rtacha narx:* 60,000$";

        sendMessage(chatId, text);
    }

    private void showTransportPrices(Long chatId) {
        String text = "🚗 *Transport narxlari:*\n\n" +
                "🚘 *Yengil avtomobillar:*\n" +
                "• Chevrolet Cobalt: 10,000 - 15,000$\n" +
                "• Toyota Camry: 18,000 - 25,000$\n" +
                "• Hyundai Sonata: 15,000 - 20,000$\n\n" +
                "🚐 *Yuk mashinalari:*\n" +
                "• Isuzu: 25,000 - 40,000$\n" +
                "• Kamaz: 30,000 - 50,000$\n\n" +
                "🏍 *Mototsikllar:*\n" +
                "• Honda: 2,000 - 5,000$\n" +
                "• Yamaha: 3,000 - 6,000$";

        sendMessage(chatId, text);
    }

    // ==================== 3. CHIROYLI QILISH ====================

    private void showBeautifyMenu(Long chatId) {
        String text = "🎨 *E'lonni chiroyli qilish*\n\n" +
                "Sizning e'loningizni AI yordamida:\n" +
                "✅ Xatolarni to'g'rilaydi\n" +
                "✅ Jo'zibador qiladi\n" +
                "✅ Professional qiladi\n\n" +
                "*Namuna e'lonlar:*";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Namuna e'lonlar
        rows.add(createSampleAdRow("🏠 Uy sotiladi", "sample_house"));
        rows.add(createSampleAdRow("🚗 Mashina sotiladi", "sample_car"));
        rows.add(createSampleAdRow("📱 Telefon sotiladi", "sample_phone"));

        // Yuborish
        List<InlineKeyboardButton> sendRow = new ArrayList<>();
        sendRow.add(createInlineButton("📤 E'lon yuborish", "send_ad_for_beauty"));
        rows.add(sendRow);

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Orqaga", "back_main"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void requestAdForBeautify(Long chatId) {
        userStates.put(chatId, "WAITING_FOR_AD_TEXT");
        sendMessage(chatId, "📝 *E'lon matnini yuboring:*\n\n" +
                "Men uni chiroyli va professional qilib beraman!");
    }

    private void showSampleAd(Long chatId, String type) {
        String sample = "";
        switch (type) {
            case "house":
                sample = "🏠 *Uy sotiladi - Namuna:*\n\n" +
                        "📍 Toshkent, Chilonzor tumani\n" +
                        "💰 Narx: 85,000$\n" +
                        "⭐ Holati: Yangi ta'mir\n" +
                        "📏 Maydon: 150 kv.m, 4 xona\n\n" +
                        "✨ Qo'shimcha: Hamma qulayliklar, hovli, garaj\n\n" +
                        "📞 Bog'lanish: +99890 123 45 67";
                break;
            case "car":
                sample = "🚗 *Mashina sotiladi - Namuna:*\n\n" +
                        "🏎 Model: Chevrolet Cobalt 2022\n" +
                        "💰 Narx: 12,500$\n" +
                        "⭐ Holati: Juda yaxshi\n" +
                        "📈 Probeg: 45,000 km\n\n" +
                        "✨ Qo'shimcha: 1 yil garantiya, to'liq to'lov\n\n" +
                        "📞 Bog'lanish: +99890 987 65 43";
                break;
            case "phone":
                sample = "📱 *Telefon sotiladi - Namuna:*\n\n" +
                        "📲 Model: iPhone 14 Pro Max 256GB\n" +
                        "💰 Narx: 1,200$\n" +
                        "⭐ Holati: Yangi, qutisida\n" +
                        "⚡ Batareya: 100%\n\n" +
                        "✨ Qo'shimcha: 1 yil kafolat, aksessuarlar\n\n" +
                        "📞 Bog'lanish: +99890 555 44 33";
                break;
        }

        sendMessage(chatId, sample);
    }

    // ==================== 4. RASM TAHLILI ====================

    private void requestPhoto(Long chatId) {
        String text = "🖼 *Rasm tahlili*\n\n" +
                "Rasm yuboring, men:\n" +
                "🔍 Obyektni aniqlayman\n" +
                "💰 Narx taxmin qilaman\n" +
                "📝 E'lon matni tuzaman\n\n" +
                "*Namuna:*";

        // Rasm yuborish
        try {
            SendPhoto photo = new SendPhoto();
            photo.setChatId(chatId.toString());
            photo.setPhoto(new InputFile("https://via.placeholder.com/400x300/9C27B0/FFFFFF?text=📸+RASM+YUBORING"));
            photo.setCaption(text);
            photo.setParseMode("Markdown");

            // Tugmalar
            InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            List<InlineKeyboardButton> row = new ArrayList<>();
            row.add(createInlineButton("⬅️ Orqaga", "back_main"));
            rows.add(row);

            markup.setKeyboard(rows);
            photo.setReplyMarkup(markup);

            execute(photo);
        } catch (Exception e) {
            sendMessage(chatId, text);
        }
    }

    // ==================== 5. TARIXIM ====================

    private void showMyAds(Long chatId) {
        String text = "📂 *Yuborgan reklamalarim*\n\n" +
                "📊 *Statistika:*\n" +
                "✅ Tasdiqlangan: 5 ta\n" +
                "⏳ Kutilayotgan: 2 ta\n" +
                "❌ Rad etilgan: 1 ta\n\n" +
                "📝 *So'nggi e'lonlar:*";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // E'lonlar ro'yxati
        rows.add(createAdRow("🏠 Uy - 85,000$ ✅", "view_ad_1"));
        rows.add(createAdRow("🚗 Mashina - 25,000$ ⏳", "view_ad_2"));
        rows.add(createAdRow("📱 iPhone - 1,200$ ✅", "view_ad_3"));

        // Filtrlash
        List<InlineKeyboardButton> filterRow = new ArrayList<>();
        filterRow.add(createInlineButton("✅ Tasdiqlangan", "filter_approved"));
        filterRow.add(createInlineButton("⏳ Kutilayotgan", "filter_pending"));
        rows.add(filterRow);

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Orqaga", "back_main"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void showFilteredAds(Long chatId, String filter) {
        String text = "";
        if (filter.equals("approved")) {
            text = "✅ *Tasdiqlangan reklamalar:*\n\n" +
                    "1. 🏠 Uy - 85,000$\n" +
                    "2. 📱 iPhone - 1,200$\n" +
                    "3. 💻 MacBook - 2,500$";
        } else {
            text = "⏳ *Kutilayotgan reklamalar:*\n\n" +
                    "1. 🚗 Mashina - 25,000$\n" +
                    "2. 🛋 Mebel - 1,500$";
        }

        sendMessage(chatId, text);
    }

    private void viewAd(Long chatId, int adId) {
        String[] ads = {
                "🏠 *Uy - 85,000$* ✅\n\n📍 Toshkent, Yunusobod\n⭐ Yangi ta'mir\n📅 15.12.2023",
                "🚗 *Mashina - 25,000$* ⏳\n\n🏎 Chevrolet Cobalt\n⭐ Juda yaxshi\n📅 16.12.2023",
                "📱 *iPhone - 1,200$* ✅\n\n📲 iPhone 14 Pro Max\n⭐ Yangi, qutisida\n📅 17.12.2023"
        };

        if (adId >= 1 && adId <= 3) {
            sendMessage(chatId, ads[adId - 1]);
        }
    }

    // ==================== 6. YORDAM ====================

    private void showHelp(Long chatId) {
        String text = "❓ *Yordam va Qo'llanma*\n\n" +
                "*📌 Tez boshlash:*\n" +
                "1. 📝 Reklama yaratish - 4 bosqich\n" +
                "2. 💵 To'lov qilish\n" +
                "3. ✅ Kanalga joylanadi\n\n" +
                "*🎯 Maslahatlar:*";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Maslahatlar
        rows.add(createTipRow("📸 Yaxshi rasm qo'ying", "tip_photos"));
        rows.add(createTipRow("💰 Real narx qo'ying", "tip_price"));
        rows.add(createTipRow("📞 Kontakt qo'ying", "tip_contact"));
        rows.add(createTipRow("📝 To'liq yozing", "tip_description"));

        // Bog'lanish
        List<InlineKeyboardButton> contactRow = new ArrayList<>();
        contactRow.add(createInlineButton("👨‍💻 Admin bilan", "contact_admin"));
        contactRow.add(createInlineButton("📞 Qo'ng'iroq", "contact_phone"));
        rows.add(contactRow);

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Orqaga", "back_main"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void showContactInfo(Long chatId) {
        String text = "📞 *Bog'lanish uchun:*\n\n" +
                "👤 *Admin:* @real_estate_admin\n" +
                "📱 *Telefon:* +99890 123 45 67\n" +
                "⏰ *Ish vaqti:* 9:00 - 18:00\n\n" +
                "💬 *Yordam chat:* @real_estate_support";

        sendMessage(chatId, text);
    }

    private void showTip(Long chatId, String tipType) {
        String tip = "";
        switch (tipType) {
            case "photos":
                tip = "📸 *Yaxshi rasm qo'yish maslahatlari:*\n\n" +
                        "1. Yorug'likda suratga oling\n" +
                        "2. Barcha burchaklardan suratga oling\n" +
                        "3. Asosiy xususiyatlarni ko'rsating\n" +
                        "4. Sifatti kameralardan foydalaning\n" +
                        "5. Rasmni toza va aniq qiling";
                break;
            case "price":
                tip = "💰 *Narx belgilash maslahatlari:*\n\n" +
                        "1. Bozor narxini o'rganing\n" +
                        "2. Shunga o'xshash e'lonlarni tekshiring\n" +
                        "3. Obyektning holatini hisobga oling\n" +
                        "4. Kelishuvga tayyor bo'ling\n" +
                        "5. Chegirmaga tayyor bo'ling";
                break;
            case "contact":
                tip = "📞 *Kontakt ma'lumotlari:*\n\n" +
                        "1. Haqiqiy telefon raqamingizni qo'ying\n" +
                        "2. Telegram username'ingizni qo'ying\n" +
                        "3. Ish vaqtini ko'rsating\n" +
                        "4. Qulay aloqa usullarini yozing\n" +
                        "5. Tez javob berishga harakat qiling";
                break;
            case "description":
                tip = "📝 *To'liq tavsif yozish:*\n\n" +
                        "1. Barcha asosiy ma'lumotlarni yozing\n" +
                        "2. Qo'shimcha imkoniyatlarni sanab o'ting\n" +
                        "3. Holatini batafsil tasvirlang\n" +
                        "4. Manzilni aniq yozing\n" +
                        "5. Savol berishga taklif qiling";
                break;
        }

        sendMessage(chatId, tip);
    }

    // ==================== ADMIN PANEL ====================

    private void showAdminPanel(Long chatId) {
        if (!chatId.equals(ADMIN_ID)) return;

        String text = "⚙️ *Admin Panel*\n\n" +
                "📊 *Statistika:*\n" +
                "👥 Foydalanuvchilar: 156\n" +
                "📝 Bugungi e'lonlar: 12\n" +
                "💰 Bugungi daromad: 60,000 so'm\n" +
                "✅ Tasdiqlangan: 8 ta\n\n" +
                "*Boshqaruv:*";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Admin funksiyalari
        rows.add(createAdminRow("👁 Kutilayotganlar", "admin_view"));
        rows.add(createAdminRow("✅ Tasdiqlash", "admin_approve"));
        rows.add(createAdminRow("❌ Rad etish", "admin_reject"));
        rows.add(createAdminRow("📊 Batafsil statistika", "admin_stats_detail"));
        rows.add(createAdminRow("👥 Foydalanuvchilar", "admin_users"));

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Asosiy menyu", "back_main"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void showPendingAds(Long chatId) {
        String text = "⏳ *Kutilayotgan reklamalar:*\n\n" +
                "1. User123: 🏠 Uy - 85,000$\n" +
                "2. User456: 🚗 Mashina - 25,000$\n" +
                "3. User789: 📱 Telefon - 1,200$\n\n" +
                "Harakatni tanlang:";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Har bir e'lon uchun tugmalar
        rows.add(createActionRow("1. ✅ Tasdiqlash", "admin_approve_1", "❌ Rad etish", "admin_reject_1"));
        rows.add(createActionRow("2. ✅ Tasdiqlash", "admin_approve_2", "❌ Rad etish", "admin_reject_2"));
        rows.add(createActionRow("3. ✅ Tasdiqlash", "admin_approve_3", "❌ Rad etish", "admin_reject_3"));

        // Hammasini
        List<InlineKeyboardButton> allRow = new ArrayList<>();
        allRow.add(createInlineButton("✅ Hammasini tasdiqlash", "admin_approve_all"));
        rows.add(allRow);

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Admin panel", "admin_panel"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void approveAd(Long chatId, char adNumber) {
        int adNum = Character.getNumericValue(adNumber);
        String text = "✅ *E'lon #" + adNum + " tasdiqlandi!*\n\n" +
                "Reklama kanalga joylandi.\n" +
                "Foydalanuvchiga xabar yuborildi.";

        sendMessage(chatId, text);

        // Foydalanuvchiga xabar yuborish
        sendMessage(123456789L, "🎉 Reklamangiz tasdiqlandi! Kanalga joylandi.");
    }

    private void rejectAd(Long chatId, char adNumber) {
        int adNum = Character.getNumericValue(adNumber);
        String text = "❌ *E'lon #" + adNum + " rad etildi!*\n\n" +
                "Sabab: Noto'g'ri ma'lumotlar yoki narx.\n" +
                "Foydalanuvchiga xabar yuborildi.";

        sendMessage(chatId, text);

        // Foydalanuvchiga xabar yuborish
        sendMessage(123456789L, "⚠️ Reklamangiz rad etildi. Iltimos, ma'lumotlarni tekshiring.");
    }

    private void approveLastAd(Long chatId) {
        sendMessage(chatId, "✅ Oxirgi reklama tasdiqlandi!");
    }

    private void rejectLastAd(Long chatId) {
        sendMessage(chatId, "❌ Oxirgi reklama rad etildi!");
    }

    private void approveAllAds(Long chatId) {
        sendMessage(chatId, "✅ Barcha reklamalar tasdiqlandi!");
    }

    private void showStats(Long chatId) {
        String text = "📊 *Detal statistika*\n\n" +
                "📈 *Oylik grafik:* ↗️ +15%\n" +
                "💰 *Daromad:* 1,200,000 so'm\n" +
                "👥 *Faollik:* 45 foydalanuvchi/kun\n" +
                "⏱ *O'rtacha vaqt:* 3:45 min\n\n" +
                "*Eng faol kategoriyalar:*";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Kategoriyalar
        rows.add(createStatRow("🏠 Uylar", "45%", "cat_houses"));
        rows.add(createStatRow("🚗 Transport", "25%", "cat_transport"));
        rows.add(createStatRow("📱 Elektronika", "20%", "cat_electronics"));
        rows.add(createStatRow("🛋 Mebel", "10%", "cat_furniture"));

        // Export
        List<InlineKeyboardButton> exportRow = new ArrayList<>();
        exportRow.add(createInlineButton("📊 Excel export", "export_excel"));
        exportRow.add(createInlineButton("📈 Grafik", "show_chart"));
        rows.add(exportRow);

        // Orqaga
        List<InlineKeyboardButton> backRow = new ArrayList<>();
        backRow.add(createInlineButton("⬅️ Admin panel", "admin_panel"));
        rows.add(backRow);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void showDetailedStats(Long chatId) {
        String text = "📊 *Batafsil statistika*\n\n" +
                "📅 *Kunlik:*\n" +
                "• E'lonlar: 12 ta\n" +
                "• Daromad: 60,000 so'm\n" +
                "• Yangi foydalanuvchilar: 8 ta\n\n" +
                "📅 *Haftalik:*\n" +
                "• E'lonlar: 84 ta\n" +
                "• Daromad: 420,000 so'm\n" +
                "• Yangi foydalanuvchilar: 45 ta\n\n" +
                "📅 *Oylik:*\n" +
                "• E'lonlar: 360 ta\n" +
                "• Daromad: 1,800,000 so'm\n" +
                "• Yangi foydalanuvchilar: 156 ta";

        sendMessage(chatId, text);
    }

    private void showUsersList(Long chatId) {
        String text = "👥 *Foydalanuvchilar ro'yxati*\n\n" +
                "1. @user1 - 12 e'lon\n" +
                "2. @user2 - 8 e'lon\n" +
                "3. @user3 - 15 e'lon\n" +
                "4. @user4 - 5 e'lon\n" +
                "5. @user5 - 10 e'lon\n\n" +
                "📊 *Jami:* 156 foydalanuvchi";

        sendMessage(chatId, text);
    }

    private void showCategoryStats(Long chatId, String category) {
        String text = "";
        switch (category) {
            case "houses":
                text = "🏠 *Uylar statistikasi:*\n\n" +
                        "📈 Daromad: 540,000 so'm\n" +
                        "📊 Foiz: 45%\n" +
                        "📝 E'lonlar: 162 ta\n" +
                        "👥 Faol foydalanuvchilar: 45 ta";
                break;
            case "transport":
                text = "🚗 *Transport statistikasi:*\n\n" +
                        "📈 Daromad: 300,000 so'm\n" +
                        "📊 Foiz: 25%\n" +
                        "📝 E'lonlar: 90 ta\n" +
                        "👥 Faol foydalanuvchilar: 25 ta";
                break;
            case "electronics":
                text = "📱 *Elektronika statistikasi:*\n\n" +
                        "📈 Daromad: 240,000 so'm\n" +
                        "📊 Foiz: 20%\n" +
                        "📝 E'lonlar: 72 ta\n" +
                        "👥 Faol foydalanuvchilar: 20 ta";
                break;
            case "furniture":
                text = "🛋 *Mebel statistikasi:*\n\n" +
                        "📈 Daromad: 120,000 so'm\n" +
                        "📊 Foiz: 10%\n" +
                        "📝 E'lonlar: 36 ta\n" +
                        "👥 Faol foydalanuvchilar: 10 ta";
                break;
        }

        sendMessage(chatId, text);
    }

    private void exportToExcel(Long chatId) {
        sendMessage(chatId, "📊 Excel fayli tayyorlanmoqda...\n" +
                "Tayyor bo'lgach, yuboriladi!");
    }

    private void showChart(Long chatId) {
        sendMessage(chatId, "📈 Grafik ko'rinishi tez orada qo'shiladi!");
    }

    // ==================== TO'LOV TIZIMI ====================

    private void showClickPayment(Long chatId) {
        String text = "💳 *Click orqali to'lov*\n\n" +
                "Karta raqami:\n" +
                "```\n" +
                "5614 6825 1378 8143\n" +
                "```\n" +
                "Egasi: *Jumaeva S*\n" +
                "To'lov: *5,000 so'm*\n\n" +
                "To'lov qilganingizdan so'ng, chek rasmini yuboring.";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("✅ To'lov qildim", "pay_confirm"));

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("💵 Naxt pulga o'tish", "pay_cash"));

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("⬅️ Orqaga", "back_prev"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void showCashPayment(Long chatId) {
        String text = "💵 *Naxt to'lov*\n\n" +
                "Admin bilan bog'laning:\n" +
                "👤 @admin_username\n" +
                "📞 +99890 123 45 67\n\n" +
                "To'lov qilganingizdan so'ng, tasdiqlash uchun admin tugmasini bosing.";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("👤 Admin bilan", "contact_admin_now"));

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("💳 Clickga o'tish", "pay_click"));

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("⬅️ Orqaga", "back_prev"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void confirmPayment(Long chatId) {
        String text = "🎉 *To'lov muvaffaqiyatli!*\n\n" +
                "Reklamangiz admin tasdiqini kutyapti.\n" +
                "⏳ *Holat:* Tasdiqlanishi kutilmoqda\n\n" +
                "Admin tasdiqlagach, kanalga joylanadi:\n" +
                "👉 @real_estate_uzb";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("📂 Barcha e'lonlarim", "my_ads"));

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("📝 Yangi reklama", "create_ad"));

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("🏠 Asosiy menyu", "back_main"));

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        markup.setKeyboard(rows);
        sendMessage(chatId, text, markup);
    }

    private void contactAdmin(Long chatId) {
        String text = "👤 *Admin bilan bog'lanish:*\n\n" +
                "Telegram: @real_estate_admin\n" +
                "Telefon: +99890 123 45 67\n" +
                "Email: admin@realestate.uz\n\n" +
                "⏰ *Ish vaqti:* 9:00 - 18:00";

        sendMessage(chatId, text);
    }

    // ==================== YORDAMCHI METHODLAR ====================

    private InlineKeyboardButton createInlineButton(String text, String callback) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callback);
        return button;
    }

    private List<InlineKeyboardButton> createPriceRow(String text, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(text, callback));
        return row;
    }

    private List<InlineKeyboardButton> createCategoryRow(String text, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(text, callback));
        return row;
    }

    private List<InlineKeyboardButton> createSampleAdRow(String text, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(text, callback));
        return row;
    }

    private List<InlineKeyboardButton> createAdRow(String text, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(text, callback));
        return row;
    }

    private List<InlineKeyboardButton> createTipRow(String text, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton("💡 " + text, callback));
        return row;
    }

    private List<InlineKeyboardButton> createAdminRow(String text, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(text, callback));
        return row;
    }

    private List<InlineKeyboardButton> createStatRow(String category, String percent, String callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(category + " - " + percent, callback));
        return row;
    }

    private List<InlineKeyboardButton> createActionRow(String btn1Text, String btn1Callback,
                                                       String btn2Text, String btn2Callback) {
        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(createInlineButton(btn1Text, btn1Callback));
        row.add(createInlineButton(btn2Text, btn2Callback));
        return row;
    }

    private void sendMessage(Long chatId, String text) {
        try {
            SendMessage msg = new SendMessage();
            msg.setChatId(chatId.toString());
            msg.setText(text);
            msg.setParseMode("Markdown");
            execute(msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessage(Long chatId, String text, InlineKeyboardMarkup markup) {
        try {
            SendMessage msg = new SendMessage();
            msg.setChatId(chatId.toString());
            msg.setText(text);
            msg.setParseMode("Markdown");
            msg.setReplyMarkup(markup);
            execute(msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessageWithKeyboard(Long chatId, String text, ReplyKeyboardMarkup keyboard) {
        try {
            SendMessage msg = new SendMessage();
            msg.setChatId(chatId.toString());
            msg.setText(text);
            msg.setParseMode("Markdown");
            msg.setReplyMarkup(keyboard);
            execute(msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ReplyKeyboardMarkup createMainMenuKeyboard() {
        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setResizeKeyboard(true);

        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add("📝 Reklama yaratish");
        row1.add("💵 Narx taxmini");

        KeyboardRow row2 = new KeyboardRow();
        row2.add("🎨 Chiroyli qilish");
        row2.add("🖼 Rasm tahlili");

        KeyboardRow row3 = new KeyboardRow();
        row3.add("📂 Tarixim");
        row3.add("❓ Yordam");

        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        keyboard.setKeyboard(rows);
        return keyboard;
    }

    // Helper methods
    private String getEmojiForType(String type) {
        switch(type) {
            case "house": return "🏠";
            case "apartment": return "🏢";
            case "car": return "🚗";
            case "phone": return "📱";
            case "computer": return "💻";
            case "furniture": return "🛋";
            default: return "📦";
        }
    }

    private String getLocationName(String loc) {
        switch(loc) {
            case "tashkent": return "🌇 Toshkent";
            case "samarkand": return "🏛 Samarqand";
            case "bukhara": return "🕌 Buxoro";
            case "andijan": return "🏞 Andijon";
            case "namangan": return "⛰ Namangan";
            case "fergana": return "🌸 Farg'ona";
            default: return loc;
        }
    }

    private String getPriceRange(String code) {
        switch(code) {
            case "price_1": return "10,000 - 50,000 so'm";
            case "price_2": return "50,000 - 200,000 so'm";
            case "price_3": return "200,000 - 500,000 so'm";
            case "price_4": return "500,000 - 1,000,000 so'm";
            case "price_5": return "1,000,000+ so'm";
            default: return "Kelishilgan narx";
        }
    }

    private String getConditionText(String cond) {
        switch(cond) {
            case "new": return "🆕 Yangi";
            case "used": return "🔧 Ishlaatilgan";
            case "good": return "✅ Yaxshi holatda";
            case "repair": return "🛠 Ta'mir kerak";
            default: return cond;
        }
    }

    private void goBack(Long chatId) {
        String state = userStates.get(chatId);
        if (state == null) {
            showMainMenu(chatId);
            return;
        }

        switch(state) {
            case "CREATE_LOCATION":
                startAdCreation(chatId);
                break;
            case "CREATE_PRICE":
                selectAdType(chatId, userData.get(chatId).get("type").replaceAll("[^\\w]", "").toLowerCase());
                break;
            case "CREATE_CONDITION":
                selectLocation(chatId, userData.get(chatId).get("location").toLowerCase().replace(" ", "_"));
                break;
            default:
                showMainMenu(chatId);
        }
    }

    private void handlePhotoMessage(org.telegram.telegrambots.meta.api.objects.Message msg) {
        Long chatId = msg.getChatId();

        // Rasm tahlili natijasi
        String analysis = "🖼 *Rasm tahlili natijasi:*\n\n" +
                "🔍 *Obyekt:* Kvartira/uy\n" +
                "📏 *Maydon:* 60-75 m² taxminan\n" +
                "⭐ *Holati:* Yangi ta'mir\n" +
                "💰 *Taxminiy narx:* 70,000-85,000$\n\n" +
                "📝 *Tavsiya e'lon matni:*\n" +
                "Yangi ta'mirlangan 3 xonali kvartira sotiladi...";

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("📝 E'lon yaratish", "create_ad"));
        row1.add(createInlineButton("💰 Narxni aniqlash", "price_exact"));

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🖼 Boshqa rasm", "photo_analysis"));
        row2.add(createInlineButton("🏠 Asosiy menyu", "back_main"));

        rows.add(row1);
        rows.add(row2);

        markup.setKeyboard(rows);
        sendMessage(chatId, analysis, markup);
    }

    private void requestExactPrice(Long chatId) {
        userStates.put(chatId, "WAITING_FOR_EXACT_PRICE");
        sendMessage(chatId, "💰 *Aniq narxni bilish uchun:*\n\n" +
                "1. Rasm yuboring, YOKI\n" +
                "2. Obyekt haqida batafsil ma'lumot yozing\n\n" +
                "Masalan: \"2022 yil Chevrolet Cobalt, 45,000 km, yaxshi holatda\"");
    }

    private void showElectronicsPrices(Long chatId) {
        String text = "📱 *Elektronika narxlari:*\n\n" +
                "📲 *Smartfonlar:*\n" +
                "• iPhone 14 Pro Max: 1,200 - 1,500$\n" +
                "• Samsung S23 Ultra: 1,000 - 1,300$\n" +
                "• Xiaomi 13 Pro: 800 - 1,000$\n\n" +
                "💻 *Noutbuklar:*\n" +
                "• MacBook Pro M2: 2,000 - 2,500$\n" +
                "• ASUS ROG: 1,500 - 2,000$\n" +
                "• HP Pavilion: 800 - 1,200$";

        sendMessage(chatId, text);
    }

    private void showFurniturePrices(Long chatId) {
        String text = "🛋 *Mebel narxlari:*\n\n" +
                "🛏️ *Yotoq mebellari:*\n" +
                "• 2 kishilik: 300 - 500$\n" +
                "• 1 kishilik: 150 - 250$\n\n" +
                "🛋️ *Divanlar:*\n" +
                "• 3 o'rinli: 400 - 700$\n" +
                "• Burchakli: 600 - 1,000$\n\n" +
                "🍽️ *Oshxona mebellari:*\n" +
                "• Stol stullar: 500 - 800$\n" +
                "• Shkaf: 300 - 600$";

        sendMessage(chatId, text);
    }

    private void showApartmentPrices(Long chatId) {
        String text = "🏢 *Kvartira narxlari (O'zbekiston):*\n\n" +
                "📍 *Toshkent:*\n" +
                "• 1 xonali: 40,000 - 60,000$\n" +
                "• 2 xonali: 55,000 - 85,000$\n" +
                "• 3 xonali: 70,000 - 120,000$\n\n" +
                "📍 *Viloyat markazlari:*\n" +
                "• 1 xonali: 20,000 - 35,000$\n" +
                "• 2 xonali: 30,000 - 50,000$\n" +
                "• 3 xonali: 45,000 - 70,000$\n\n" +
                "📊 *O'rtacha:* 65,000$";

        sendMessage(chatId, text);
    }

    // ==================== MAIN METHOD ====================

    public static void main(String[] args) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new Main());
            System.out.println("🔥 SUPER BOT ISHGA TUSHDI!");
            System.out.println("🤖 Username: @" + BOT_USERNAME);
            System.out.println("👑 Admin: " + ADMIN_ID);
            System.out.println("🎮 100% TUGMALI INTERFEYS!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}