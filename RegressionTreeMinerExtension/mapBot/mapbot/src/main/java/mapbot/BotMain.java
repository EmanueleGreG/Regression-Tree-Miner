package mapbot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;

public final class BotMain {
    public static void main(String[] args) throws Exception {
        String token = System.getenv("BOT_TOKEN");
        String clientCp = System.getenv("CLIENT_CP");
        String host = System.getenv().getOrDefault("SERVER_HOST", " localhost"); 
        int port = Integer.parseInt(System.getenv().getOrDefault("SERVER_HOST", "8080"));

        if (token == null || clientCp == null) {
            System.err.println("[!] token or clientCp are not setted correctly");
            return ;
        }

        MapBot bot = new MapBot(new OkHttpTelegramClient(token), clientCp, host, port);
        Runtime.getRuntime().addShutdownHook(new Thread(bot::closeAll));

        try (TelegramBotsLongPollingApplication app = new TelegramBotsLongPollingApplication()) {
            app.registerBot(token, bot);
            System.out.println("Bot started (server " + host + ":" + port + ")");
            Thread.currentThread().join();
        }
    }
}
