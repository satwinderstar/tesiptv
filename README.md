# NOVA HD Player

## APK ਬਣਾਓ
- GitHub: ਇਸ ਫੋਲਡਰ ਦੀ ਸਮੱਗਰੀ repo ਦੀ root ਵਿੱਚ push ਕਰੋ (.github ਸਮੇਤ) → Actions → Android Build → artifact ਡਾਊਨਲੋਡ ਕਰੋ।
- Android Studio: ਫੋਲਡਰ Open ਕਰੋ (Gradle 8.7, JDK 17) → Build APK.

## ਸੀਮਾਵਾਂ
- ਇਹ ਕੋਡ compile ਜਾਂ device 'ਤੇ test ਨਹੀਂ ਕੀਤਾ ਗਿਆ।
- Gradle wrapper ਸ਼ਾਮਲ ਨਹੀਂ।
- Website management (PRD ਭਾਗ 7) ਅਤੇ EPG ਸ਼ਾਮਲ ਨਹੀਂ।
- M3U ਵਿੱਚ movie/series ਦੀ ਪਛਾਣ URL ਦੇ /movie/ ਅਤੇ /series/ ਤੋਂ ਹੁੰਦੀ ਹੈ।
- HTTP servers ਲਈ cleartext ਚਾਲੂ ਹੈ; HTTP 'ਤੇ password encrypted ਨਹੀਂ ਜਾਂਦਾ।
- ਸਿਰਫ਼ ਉਹ ਸੇਵਾਵਾਂ ਵਰਤੋ ਜਿਨ੍ਹਾਂ ਦੀ ਤੁਹਾਨੂੰ ਇਜਾਜ਼ਤ ਹੈ।
