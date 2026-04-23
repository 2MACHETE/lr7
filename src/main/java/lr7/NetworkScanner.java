package lr7;

import java.io.*;
import java.net.*;

public class NetworkScanner {

    public static void main(String[] args) {
        String baseIp = args.length > 0 ? args[0] : "192.168.1.";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 12345;

        System.out.println("Сканируем сеть " + baseIp + "0/24 на наличие эхо-серверов...");

        for (int i = 1; i <= 254; i++) {
            String ip = baseIp + i;

            try {
                if (ip.equals(getMyIp())) continue;
            } catch (SocketException e) {
                System.err.println("Не удалось определить свой IP: " + e.getMessage());
            }

            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(ip, port), 500);
                System.out.println("Найден эхо-сервер на " + ip);

                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8), true);
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));

                out.println("2 + 3");
                String response = in.readLine();
                System.out.println("  Ответ на '2 + 3': " + response);

            } catch (IOException e) {
            }
        }

        System.out.println("Сканирование завершено.");
    }

    private static String getMyIp() throws SocketException {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }
}