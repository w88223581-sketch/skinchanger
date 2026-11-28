# Skin Changer (Fabric 1.21.1)

- กด K ในเกมเพื่อเปิดหน้าตั้งค่า
- วางไฟล์สกิน .png ไว้ที่ `.minecraft/skinchanger/skins/` (สี่เหลี่ยมจัตุรัส 64–4096, หารด้วย 64 ลงตัว)
- ส่วนสูง 120–200 ซม. ใช้ attribute `scale` (ฝั่งเซิร์ฟเวอร์ต้องมีม็อดนี้ด้วย; เล่นคนเดียวใช้ได้เลย)

## Build
ใช้ Gradle wrapper จาก https://fabricmc.net/develop/template (ใส่ mod id = skinchanger, 1.21.1)
แล้วคัดลอกโฟลเดอร์ `src` + `build.gradle` + `gradle.properties` ทับ จากนั้นรัน `./gradlew build`
ไฟล์ม็อดอยู่ที่ `build/libs/skinchanger-1.0.0.jar`
