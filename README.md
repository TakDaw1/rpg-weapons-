# RpgWeapons (Paper 1.21.x)

## Build
Butuh JDK 21 + Maven:
    mvn package
Hasil: target/RpgWeapons.jar -> taruh di folder plugins/ server Paper.

## Perintah (permission rpgweapons.admin, default OP)
/rw list
/rw give <id> [pemain]
/rw reload

## Senjata
pedang_api, tombak_petir, busur_angin, tongkat_es, kapak_bayangan
- Klik kiri: serangan biasa (damage custom, crit, combo, finisher tiap hit ke-3)
- Klik kanan: skill (pakai mana + cooldown)
- Busur: Sneak + tembak = 3 panah

## Desain custom (resource pack)
Set custom-models: true di config.yml, lalu di resource pack buat:
assets/rpgweapons/items/<id>.json  (contoh: pedang_api.json)
assets/rpgweapons/models/item/<id>.json
assets/rpgweapons/textures/item/<id>.png
