# PMF ChatBot

PMF ChatBot je konzolna Spring Boot aplikacija koja šalje pitanja modelu Gemini. Za pokretanje su potrebni **JDK 21**, **Maven 3.6.3 ili noviji** i sopstveni Gemini API ključ.

## 1. Kreiraj Gemini API ključ

1. Prijavi se svojim Google nalogom na stranicu [API Keys u Google AI Studio-u](https://aistudio.google.com/api-keys).
2. Klikni na **Create API key**. Izaberi postojeći Google Cloud projekat ili kreiraj novi. Ako ćeš koristiti postojeći File Search Store, izaberi projekat kome taj store pripada.
3. Kopiraj vrednost novog ključa. Aplikacija preko ključa pristupa projektu, pa je ključ jedini podatak o projektu koji joj treba.

[Google dokumentacija za Gemini API ključeve](https://ai.google.dev/gemini-api/docs/api-key)

## 2. Postavi ključ kao promenljivu okruženja

Aplikacija čita ključ iz promenljive **`CHATBOT_CLIENT_API_KEY`**. U `chatbot-core/src/main/resources/application.properties` ostaje referenca na promenljivu. Stvarni ključ čuvaj van projekta i van Git repozitorijuma.

```properties
chatbot.client-api-key=${CHATBOT_CLIENT_API_KEY:}
```

**PowerShell (Windows)**

```powershell
$env:CHATBOT_CLIENT_API_KEY = "ovde-nalepi-svoj-kljuc"
```

**Bash (Linux, macOS ili WSL)**

```bash
export CHATBOT_CLIENT_API_KEY='ovde-nalepi-svoj-kljuc'
```

Ovo podešavanje važi za trenutni terminal i procese koje pokreneš iz njega. Ako aplikaciju pokrećeš iz IntelliJ IDEA, otvori **Run → Edit Configurations**, izaberi konfiguraciju za `PmfChatbotApplication` i dodaj `CHATBOT_CLIENT_API_KEY` u **Environment variables**. Konfiguraciju sa ključem drži lokalno.

## 3. Pokreni aplikaciju

U istom terminalu pređi u koren projekta, gde je glavni `pom.xml`, pa pokreni:

```shell
mvn clean verify
java -jar chatbot-core/target/chatbot-core-0.0.1-SNAPSHOT-exec.jar
```

Kad se pojavi upit `Pitanje:`, unesi pitanje i pritisni Enter. Svako pitanje se obrađuje samostalno. Za izlaz unesi `/exit`.

U IntelliJ IDEA možeš i da otvoriš glavni `pom.xml` kao Maven projekat i pokreneš klasu `PmfChatbotApplication` iz modula `chatbot-core`, uz prethodno podešenu promenljivu okruženja.

## Podešavanja

Podešavanja su u `chatbot-core/src/main/resources/application.properties`.

| Podešavanje | Namena |
|---|---|
| `chatbot.client-type` | Izbor klijenta. Ova iteracija implementira `gemini`. |
| `chatbot.client-api-key` | Vrednost iz `CHATBOT_CLIENT_API_KEY`. |
| `chatbot.model` | Ime modela. Može se podesiti i preko `CHATBOT_MODEL`. |
| `chatbot.gemini.file-search-store-id` | Opcioni resurs oblika `fileSearchStores/...`. Može se zadati preko `CHATBOT_FILE_SEARCH_STORE_ID`. |

Kada je store podešen, odabrani model mora da podržava File Search i strukturirani izlaz u istom pozivu. Kada je vrednost prazna, model odgovara iz opšteg znanja. Dokumenti se uvoze u store izvan aplikacije.

`ChatService` koristi interfejs `LlmClient`. `GeminiClient` koristi Spring AI za običan upit i Google Gen AI SDK za poziv sa File Search-om i obradu referenci. Rezultat sadrži status, Markdown i listu izvora. Testovi koriste AssertJ i rade bez API ključa.
