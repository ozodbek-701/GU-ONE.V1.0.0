# GU ONE 1.0.0 — yengil Android ilova

GU ONE eski React Native/Expo loyihasi emas. Android Java + tizim WebView ishlatiladi; saytning kontenti, profili va admin paneli yagona GU GO serverida qoladi. Sayt manzili: https://gu-go.pages.dev/ . Yangi SQL, yangi Supabase, Expo token va EAS talab qilinmaydi.

## 1. GitHub orqali APK yig‘ish

1. Yangi bo‘sh GitHub repository oching, masalan GUONE-LITE. Eski loyihani saqlab qo‘ying. Yangi repo ishlatish eski Expo workflow bilan to‘qnashuvni oldini oladi.
2. ZIPni oching. Ichidagi `app`, `build.gradle`, `settings.gradle`, `gradle.properties`, `.github` va boshqa fayllarni repository ildiziga yuklang. `.github/workflows/build-android.yml` albatta yuklangan bo‘lishi kerak (yashirin papka). ZIPni o‘zini emas, ichidagi fayllarni yuklang. GitHub web orqali yashirin papka yuklanmasa, Add file → Create new file → `.github/workflows/build-android.yml` nomi bilan workflow mazmunini nusxalang.
3. Actions → GU ONE Android APK → Run workflow → main → Run workflow.
4. Yashil belgidan so‘ng shu ishning Artifacts bo‘limidagi GU_ONE_1.0.0_APK arxivini yuklab oling va ichidagi APKni oching.
5. Telefoningizda sinov: internet, profil, sayt yangiliklari, qidiruv, xabar, admin, videolar, rasm/fayl yuklash va xatodan qayta yuklash.

GitHub workflow Gradle 8.10.2, JDK 17 va Android SDK 35 ishlatadi. Expo kerak emas. APK hajmi yig‘ilgandan keyin ma’lum bo‘ladi; ichida React Native yoki Expo runtime yo‘q.

### Eski APK bilan moslik

Package nomi `com.gugo.guone` saqlangan. Ko‘rinadigan versiya 1.0.0, ichki versionCode 200. Eski APK imzolash kaliti boshqa bo‘lsa, yangi debug APK uning ustiga o‘rnatilmaydi. Eski ilovani shoshilinch o‘chirmang: avval hisoblaringizga kirish imkoniyati va kerakli lokal ma’lumotlaringiz borligini tekshiring. Oldingi original signing key mavjud bo‘lsa, GitHub Actions secrets ichida GU_KEYSTORE_BASE64, GU_KEYSTORE_PASSWORD, GU_KEY_ALIAS, GU_KEY_PASSWORD berib release APK yig‘ish mumkin. Kalitni repo ichiga qo‘ymang va hech kimga bermang. Eski versionCode 200 dan yuqori bo‘lsa, yangi versionCode undan yuqori qilinishi kerak. Hozirgi workflow sinov APK uchun, Play Store AAB nashri uchun alohida sozlama va tekshiruv zarur.

## 2. Ilovada nimalar bor?

- GU ONE ning oldingi qora/yashil ranglari, G logosi va pastki navigatsiya (asosiy, qidiruv, qo‘shish, suhbat, profil).
- Saytning mavjud interfeysi o‘rta qismda ochiladi. Bu avvalgi 22 ta mustaqil native ekranni qayta yaratmaydi.
- Yangiliklar, videolar, kitoblar, maqolalar, chat, bildirishnomalar saytning haqiqiy sahifalariga olib boradi. Saytda mavjud bo‘lmagan funksiyalar ilovada ham mavjud bo‘lmaydi.
- Admin panel: menyu → Admin panel; GU GO profilidagi mavjud admin panelini ochadi va topilsa shu qismga o‘tkazadi. Admin AI bo‘limi saytning `#ai-admin` sahifasini ochadi. Admin ruxsati serverda tekshirilishi shart; ilova hech kimga admin huquqi bermaydi.
- Fayl tanlash, HTTPS, internet xatosi va qayta yuklash, orqaga qaytish, video fullscreen, tashqi havolalarni brauzerda ochish. PDF va ayrim media havolalari brauzerda ochilishi mumkin. Saytning barcha yuklash usullari va login real qurilmada sinov talab qiladi.
- Sayt o‘zgarsa, ilova keyingi yangi yuklashda saytning hozirgi versiyasini oladi. Yuqoridagi ↻ bilan yangilash mumkin; o‘rtada yozilayotgan post yo‘qolmasligi uchun ilova faol sessiyada majburan avtomatik reload qilmaydi. Saytning kesh qoidalari ham ta’sir qiladi. Native kod, belgi yoki Android ruxsati o‘zgarsa yangi APK talab qilinadi.

## 3. Kirish va ro‘yxatdan o‘tish — saytga moslashtirish

**Eski GU ONE 1.1.4 kirish tizimi boshqa Supabase loyihasida edi.** Ushbu yengil versiyada GU GO sayti hisoblari ishlatiladi. Eski GU ONE hisob/parollari va avvalgi mahalliy sessiyalar avtomatik ko‘chmaydi. GU GO hisoblari serverda o‘zgarishsiz qoladi. WebView sessiyasi ilova qayta ochilganda saqlanadi, saytning odatiy brauzer sessiyasidan mustaqil.

Google embedded WebView kirishini bloklaydi. Buning uchun `site-integration/patch_site.py` saqlangan V6.1 sayt kodiga moslashtirildi: GU ONE ichidagi Google kirish brauzerda PKCE bilan boshlanadi va `guone://auth/callback` orqali ilovaga qaytadi. Email/parol va ro‘yxatdan o‘tish formasi hamda Telegram tugmasi qaytariladi. Bular aynan GU GO Supabase hisoblari bilan ishlaydi. Telegram faqat GU GO Supabase'da `custom:telegram` provider to‘g‘ri sozlangan bo‘lsa ishlaydi; email provider ham yoqilgan bo‘lishi kerak. Apple va telefon kirishi bu variantda qo‘shilmagan (eski 1.1.4 kirish ekranida ham bular yo‘q edi).

Sayt patchi qo‘llanmaguncha saytning Google tugmasi odatiy brauzerda ochilishi mumkin, lekin brauzer sessiyasi ilovaga avtomatik o‘tmaydi. Saytga kirish moslashuvi ishlashi uchun:

1. Cloudflare Pages’dagi **hozirgi** index.html nusxasini oling va zaxiralang. Eski V6.1 fayli bilan yangi saytni almashtirmang.
2. Kompyuterda Python 3 yordamida:
   ```sh
   python site-integration/patch_site.py index.html index.guone.html
   ```
   Skript faqat tanish kod tuzilmasini o‘zgartiradi, mos kelmasa xato beradi va yangi fayl yaratmaydi. Mavjud kodni o‘chirmang.
3. GU GO Supabase → Authentication → URL Configuration → Redirect URLs ichiga `guone://auth/callback` qo‘shing. Google provider sozlamalarini saqlang; Google console’da Supabase’ning odatdagi HTTPS callback manzili qoladi. Site URL o‘zgarmasin.
4. `index.guone.html`ni avval staging/preview orqali sinang. So‘ng tasdiqlangandan keyin index.html nomida GU GO Pages loyihasiga deploy qiling. Agar sayt CSP yoki boshqa frontend skriptlari bilan bog‘liq muammo bo‘lsa, ularni alohida tekshirish zarur.
5. Ilovada Google, email, ro‘yxatdan o‘tish, admin huquqi, oddiy foydalanuvchi huquqi, logout, qayta kirish va saytning brauzer versiyasini tekshiring. Telegram faqat sozlangan provider bo‘lsa sinovdan o‘tkaziladi. Xato bo‘lsa saqlangan original index.html orqali rollback qiling.

Patch brauzer versiyasining Google tugmasini saqlaydi, ilova UA uchun qo‘shimcha kirish variantlarini ko‘rsatadi. U hech qanday Supabase kalitini almashtirmaydi va RLSni o‘zgartirmaydi. Admin ruxsatini serverda boshqarish davom etadi.

## 4. Tekshirilgan va tekshirilmagan

ZIP strukturasi, XML, workflow YAML va patch orqali tayyorlangan sayt JavaScript sintaksisi tekshirildi. Bu muhitda Android SDK/Gradle va tashqi tarmoq yo‘q; shuning uchun APK kompilyatsiya qilinmadi. Jonli saytga kirish, login va real telefon sinovi bajarilmadi. APK hajmi va barcha funksiyalarni kafolatlash mumkin emas.
