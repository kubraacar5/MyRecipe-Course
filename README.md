# MyRecipe — VS Code / Database First

Java 17, Spring MVC, Thymeleaf, PostgreSQL, Spring Data JPA. Docker, React ve Flyway gerekmez.

## Mac kurulumu

1. VS Code Extension Pack for Java eklentisini yükle. Terminalde `java -version`, `mvn -version`,
   `brew --version` kontrol et. Maven yoksa `brew install maven`.
2. PostgreSQL 16 yoksa `brew install postgresql@16`; ardından `brew services start postgresql@16`. PATH
   için `export PATH="$(brew --prefix postgresql@16)/bin:$PATH"`.
3. DBeaver'da PostgreSQL'e bağlan ve boş bir veritabanı oluştur. Mevcut projede varsayılan veritabanı adı
   `myrecipedb`. Projeyi ilk kez indirdiğinde aşağıdaki komutla yerel ayar dosyanı oluştur.

   ```bash
   cp -n application.properties.example src/main/resources/application.properties
   ```

   Bu dosyadaki `hibernate.connection.url`, `hibernate.connection.username` ve
   `hibernate.connection.password` değerlerini kendi PostgreSQL bağlantına göre düzenle.
   Spring Boot ve Hibernate Tools aynı ayarları kullanır. Git yerel ayar dosyasını yok sayar.
4. Yalnızca boş veritabanında önce [schema.sql](database/schema.sql), ardından
   [seed.sql](database/seed.sql) dosyasını çalıştır. İlk dosya tabloları, ikincisi başlangıç
   kategorilerini ve mutfakları oluşturur.
5. Proje klasöründe `mvn spring-boot:run` ile uygulamayı başlat. Tarayıcıdan http://localhost:8080
   adresini aç.

## Database First

PostgreSQL'de beş tablo bulunur. Kullanıcıların rolleri `app_users.role` alanında saklanır. `recipes`
tablosu sahibini `app_users`, kategorisini `categories`, seçildiyse mutfağını `cuisines` tablosundan
alır. `favorites` kullanıcılarla tarifleri eşleştirir.

Mevcut tablolardan ham modelleri üretmek için proje klasöründe şu komutu çalıştır.

```bash
mvn org.hibernate.tool:hibernate-tools-maven:6.5.2.Final:hbm2java
```

Hibernate Tools çıktıları `database/generated` klasörüne gider. Uygulama
`src/main/java/com/myrecipe/model` altındaki sadeleştirilmiş sınıfları kullanır. Hibernate
`ddl-auto=validate` ile tablo yapısını doğrular.

## Kullanıcı rolleri

Kayıt olan kullanıcı `USER` rolüyle başlar. İlk yönetici için kendi hesabını oluştur ve aşağıdaki örnek
adresi kendi e-posta adresinle değiştirerek DBeaver'da çalıştır.

```sql
UPDATE public.app_users
SET role = 'ADMIN'
WHERE email = 'demo-admin@example.com' AND role = 'USER'
RETURNING email, role;
```

Değişikliği kaydet ve tekrar giriş yap. **Yönetim** panelinde kullanıcıların rolünü `USER` ile `VIEWER`
arasında değiştirebilirsin. Kategori ve mutfak ekleyebilir, adlarına tıklayarak düzenleyebilirsin. Bir
tarifin kullandığı kategori veya mutfak silinemez.

## Demo kontrolü

- Yönetim panelinden bir mutfak ekle. Bir tarife o mutfağı ata ve tarifleri mutfağa göre filtrele.
- Kayıt ol, giriş yap, iki tarif ekle, detayını aç, düzenle, ara ve filtrele.
- AJAX ile bir tarif sil; çıkış yap.
- İkinci hesapla **Tarifler** sayfasında ilk hesabın tarifini aç. Tarif görünmeli, Düzenle ve Sil
  düğmeleri görünmemeli. **Tariflerim** yalnızca ikinci hesabın tariflerini göstermeli.
- Düzenleme yetkisi olan ikinci hesapla ilk hesabın tarifinin düzenleme adresini aç. Sahiplik kontrolü
  404 döndürmeli.
- Giriş yapmadan /recipes adresine git: login sayfası beklenir.
- SQL şemasını ve repository metotlarını göster.

Bu proje Web Programlama dersi için hazırlanmıştır.
