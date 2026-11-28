# Regression-Tree-Miner: estensione con bot Telegram

Questa cartella contiene il sistema Regression-Tree-Miner (`mapServer` e `mapClient`, invariati) e il bot Telegram `mapBot`, che permette di usarlo da una chat Telegram.

Il bot non reimplementa il protocollo client/server. A ogni `/start` avvia il client console (`mapClient.MainTest`) come processo separato: inoltra allo stdin del client il testo scritto o il pulsante premuto su Telegram, e invia in chat ciò che il client stampa su stdout.

```
Telegram ⇄ [mapBot] ⇄ stdin/stdout ⇄ [mapClient.MainTest] ⇄ socket TCP ⇄ [mapServer]
```

## Come provarlo

**Prerequisiti:** Java 21, Maven, MySQL con il database `MapDB` e l'utente `MapUser`, il driver JDBC di MySQL, il token di un bot creato con @BotFather.

```bash
cd RegressionTreeMinerExtension

# 1. compilare il client
javac -d mapClient/bin $(find mapClient/src -name '*.java')

# 2. compilare e avviare il server (terminale 1)
javac -d mapServer/bin $(find mapServer/src -name '*.java')
java -cp "mapServer/bin:<percorso>/mysql-connector-j.jar" MainTest 8080

# 3a. (facoltativo) avviare il client da console, senza bot (terminale 2)
java -cp mapClient/bin mapClient.MainTest localhost 8080

# 3b. configurare e avviare il bot (terminale 2)
cd mapBot
echo 'BOT_TOKEN=<token>' > .env
mvn -q package
java -jar target/mapBot.jar localhost 8080            # classpath del client predefinito: ../mapClient/bin
# oppure: mvn -q compile exec:java -Dexec.args="localhost 8080"
```

Il bot avvia da solo un processo client per ogni chat, con lo stesso comando del passo 3a. Il client da console serve solo per confrontare il comportamento con quello del bot.

Argomenti del bot: `java -jar mapBot.jar <server-host> <server-port> [client-classpath]`. Il file `.env` va messo nella cartella da cui si avvia il bot ed è ignorato da git.

Su Telegram si usa `/start` per aprire una sessione e `/stop` per chiuderla.
